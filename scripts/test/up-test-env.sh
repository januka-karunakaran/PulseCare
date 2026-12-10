#!/usr/bin/env bash
set -euo pipefail

docker compose -f docker-compose.test.yml up -d --build
for i in $(seq 1 30); do
  if curl -fsS http://localhost:18080/api/health >/dev/null 2>&1; then
    echo "Isolated test environment is healthy."
    exit 0
  fi
  sleep 5
done
echo "ERROR: Isolated test environment failed healthcheck." >&2
exit 1
