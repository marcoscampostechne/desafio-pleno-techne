#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

COMPOSE_CMD=(docker compose)
if ! docker compose version &>/dev/null; then
  COMPOSE_CMD=(docker-compose)
fi

echo "==> Subindo MySQL com Docker Compose..."
"${COMPOSE_CMD[@]}" up -d

echo "==> Aguardando MySQL ficar healthy..."
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-120}"
ELAPSED=0
while true; do
  STATUS="$("${COMPOSE_CMD[@]}" ps --format json 2>/dev/null \
    | grep -o '"Health":"[^"]*"' \
    | head -n1 \
    | cut -d'"' -f4 || true)"

  if [[ -z "$STATUS" ]]; then
    STATUS="$(docker inspect --format='{{.State.Health.Status}}' db-flyway-mysql 2>/dev/null || true)"
  fi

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
