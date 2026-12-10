#!/usr/bin/env bash
set -euo pipefail

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.prod.yml}"
ENV_FILE="${ENV_FILE:-.env.production}"
HEALTH_URL="${HEALTH_URL:-http://localhost:8080/api/health}"

if [ ! -f "$ENV_FILE" ]; then
  echo "ERROR: Missing environment file: $ENV_FILE" >&2
  exit 1
fi

echo "Pulling verified images..."
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" pull

echo "Starting updated stack..."
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" up -d --remove-orphans

echo "Waiting for backend healthcheck at $HEALTH_URL..."
for i in $(seq 1 30); do
  if curl -fsS "$HEALTH_URL" >/dev/null 2>&1; then
    echo "Deployment healthy after ${i} attempts."
    exit 0
  fi
  sleep 5
done

echo "ERROR: Healthcheck failed after deployment." >&2
exit 1
