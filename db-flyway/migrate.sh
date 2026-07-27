#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

COMPOSE_CMD=(docker compose)
if ! docker compose version &>/dev/null; then
  COMPOSE_CMD=(docker-compose)
fi

# Prefer consolidated compose at repo root when available
if [[ -f "$ROOT_DIR/../docker-compose.yml" ]]; then
  COMPOSE_DIR="$(cd "$ROOT_DIR/.." && pwd)"
  COMPOSE_ARGS=(-f "$COMPOSE_DIR/docker-compose.yml")
  MYSQL_SERVICE=mysql
else
  COMPOSE_DIR="$ROOT_DIR"
  COMPOSE_ARGS=()
  MYSQL_SERVICE=mysql
fi

echo "==> Subindo MySQL com Docker Compose..."
(
  cd "$COMPOSE_DIR"
  "${COMPOSE_CMD[@]}" "${COMPOSE_ARGS[@]}" up -d "$MYSQL_SERVICE"
)

echo "==> Aguardando MySQL ficar healthy..."
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-120}"
ELAPSED=0
while true; do
  STATUS="$(docker inspect --format='{{.State.Health.Status}}' db-flyway-mysql 2>/dev/null || true)"

  if [[ "$STATUS" == "healthy" ]]; then
    echo "==> MySQL pronto (${STATUS})."
    break
  fi

  if (( ELAPSED >= TIMEOUT_SECONDS )); then
    echo "Erro: MySQL não ficou healthy em ${TIMEOUT_SECONDS}s (status atual: ${STATUS:-desconhecido})." >&2
    exit 1
  fi

  sleep 2
  ELAPSED=$((ELAPSED + 2))
  echo "    aguardando... (${ELAPSED}s / ${TIMEOUT_SECONDS}s) status=${STATUS:-iniciando}"
done

echo "==> Executando migrações Flyway..."
./mvnw -q flyway:migrate

echo "==> Migração concluída com sucesso."
