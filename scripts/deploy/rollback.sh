#!/usr/bin/env bash
set -euo pipefail

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.prod.yml}"
ENV_FILE="${ENV_FILE:-.env.production}"
PREVIOUS_TAG="${1:-}"
HEALTH_URL="${HEALTH_URL:-http://localhost:8080/api/health}"

if [ -z "$PREVIOUS_TAG" ]; then
  echo "Usage: $0 <previous-image-tag>" >&2
  exit 1
fi

echo "Rolling back backend and frontend to tag: $PREVIOUS_TAG"
export BACKEND_IMAGE="ghcr.io/januka-karunakaran/hospital-management-backend:${PREVIOUS_TAG}"
export FRONTEND_IMAGE="ghcr.io/januka-karunakaran/hospital-management-frontend:${PREVIOUS_TAG}"

docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" up -d --no-build

for i in $(seq 1 30); do
  if curl -fsS "$HEALTH_URL" >/dev/null 2>&1; then
    echo "Rollback healthy on tag $PREVIOUS_TAG."
    exit 0
  fi
  sleep 5
done

echo "ERROR: Rollback healthcheck failed." >&2
exit 1
