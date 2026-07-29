#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

COMPOSE_CMD=(docker compose)
if ! docker compose version &>/dev/null; then
  COMPOSE_CMD=(docker-compose)
fi

MYSQL_CONTAINER="db-flyway-mysql"
BACKEND_PID=""
FRONT_PID=""

cleanup() {
  echo ""
  echo "==> Encerrando processos locais..."
  if [[ -n "$BACKEND_PID" ]] && kill -0 "$BACKEND_PID" 2>/dev/null; then
    kill "$BACKEND_PID" 2>/dev/null || true
  fi
  if [[ -n "$FRONT_PID" ]] && kill -0 "$FRONT_PID" 2>/dev/null; then
    kill "$FRONT_PID" 2>/dev/null || true
  fi
}
trap cleanup EXIT INT TERM

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Erro: comando '$1' não encontrado no PATH." >&2
    exit 1
  fi
}

require_cmd docker

ensure_node() {
  local required_version="20.19.0"
  local nvm_dir="${NVM_DIR:-$HOME/.nvm}"

  if [[ -f "$ROOT_DIR/pg-front/.nvmrc" ]]; then
    required_version="$(tr -d '[:space:]' < "$ROOT_DIR/pg-front/.nvmrc")"
  fi

  if [[ -s "$nvm_dir/nvm.sh" ]]; then
    # shellcheck disable=SC1090
    . "$nvm_dir/nvm.sh"
    if ! nvm use --silent "$required_version"; then
      echo "Erro: não foi possível ativar Node.js ${required_version} via nvm." >&2
      echo "Instale com: nvm install ${required_version}" >&2
      exit 1
    fi
  fi

  if ! command -v node >/dev/null 2>&1; then
    echo "Erro: Node.js não encontrado no PATH." >&2
    echo "Instale Node.js ${required_version} (ex.: nvm install ${required_version})." >&2
    exit 1
  fi

  local current
  current="$(node -v | sed 's/^v//')"
  if [[ "$current" != "$required_version" ]]; then
    echo "Erro: pg-front requer Node.js ${required_version}. Detectado: v${current}" >&2
    echo "Com nvm: nvm install ${required_version} && nvm use ${required_version}" >&2
    exit 1
  fi

  echo "==> Node.js $(node -v)"
}

is_database_ready() {
  local count
  if ! docker inspect "$MYSQL_CONTAINER" >/dev/null 2>&1; then
    return 1
  fi

  local status
  status="$(docker inspect --format='{{.State.Health.Status}}' "$MYSQL_CONTAINER" 2>/dev/null || true)"
  if [[ "$status" != "healthy" ]]; then
    return 1
  fi

  count="$(docker exec "$MYSQL_CONTAINER" mysql -uroot -proot -N -e \
    "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='ms_backend' AND table_name='flyway_schema_history';" 2>/dev/null || echo "0")"
  count="$(echo "$count" | tr -d '[:space:]')"
  [[ "${count:-0}" =~ ^[0-9]+$ ]] && (( count > 0 ))
}

is_mysql_running() {
  if ! docker inspect "$MYSQL_CONTAINER" >/dev/null 2>&1; then
    return 1
  fi
  local running
  running="$(docker inspect --format='{{.State.Running}}' "$MYSQL_CONTAINER" 2>/dev/null || true)"
  [[ "$running" == "true" ]]
}

container_exists() {
  docker inspect "$MYSQL_CONTAINER" >/dev/null 2>&1
}

ensure_mysql_up() {
  if is_mysql_running; then
    local status
    status="$(docker inspect --format='{{.State.Health.Status}}' "$MYSQL_CONTAINER" 2>/dev/null || true)"
    if [[ "$status" == "healthy" ]]; then
      echo "==> MySQL já está rodando (healthy). Pulando."
      return 0
    fi
    echo "==> MySQL já está rodando. Aguardando ficar healthy..."
  elif container_exists; then
    echo "==> Container ${MYSQL_CONTAINER} encontrado parado. Iniciando..."
    docker start "$MYSQL_CONTAINER" >/dev/null
  else
    echo "==> Criando e iniciando MySQL..."
    "${COMPOSE_CMD[@]}" -f "$ROOT_DIR/docker-compose.yml" up -d mysql
  fi

  local elapsed=0
  local timeout="${TIMEOUT_SECONDS:-120}"
  while true; do
    local status
    status="$(docker inspect --format='{{.State.Health.Status}}' "$MYSQL_CONTAINER" 2>/dev/null || true)"
    if [[ "$status" == "healthy" ]]; then
      echo "==> MySQL healthy."
      return 0
    fi
    if (( elapsed >= timeout )); then
      echo "Erro: MySQL não ficou healthy em ${timeout}s." >&2
      exit 1
    fi
    sleep 2
    elapsed=$((elapsed + 2))
    echo "    aguardando MySQL... (${elapsed}s / ${timeout}s)"
  done
}

echo "==> Verificando MySQL..."
ensure_mysql_up

echo "==> Verificando se o banco já foi criado..."
if is_database_ready; then
  echo "==> Banco já migrado. Pulando migrate.sh."
else
  echo "==> Banco não encontrado ou incompleto. Executando migrate.sh..."
  bash "$ROOT_DIR/db-flyway/migrate.sh"
fi

echo "==> Iniciando ms-backend (Spring Boot)..."
(
  cd "$ROOT_DIR/ms-backend"
  ./mvnw spring-boot:run
) &
BACKEND_PID=$!

echo "==> Preparando pg-front..."
ensure_node

if [[ ! -d "$ROOT_DIR/pg-front/node_modules" ]]; then
  echo "==> Instalando dependências do frontend (npm install)..."
  (cd "$ROOT_DIR/pg-front" && npm install)
fi

echo "==> Iniciando pg-front (Angular)..."
(
  cd "$ROOT_DIR/pg-front"
  npm start -- --host 0.0.0.0 --port 4200
) &
FRONT_PID=$!

echo ""
echo "==> Ambiente local em execução:"
echo "    MySQL:     localhost:3306 (db: ms_backend)"
echo "    Backend:   http://localhost:8060"
echo "    Frontend:  http://localhost:4200"
echo "    Swagger:   http://localhost:8060/swagger-ui.html"
echo ""
echo "Pressione Ctrl+C para encerrar backend e frontend."

wait
