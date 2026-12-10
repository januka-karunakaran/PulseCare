#!/usr/bin/env bash
set -euo pipefail

echo "Checking deploy.sh syntax..."
bash -n scripts/deploy/deploy.sh

echo "Verifying missing env-file guard fails closed..."
if ENV_FILE="/tmp/nonexistent-pulsecare-env" bash scripts/deploy/deploy.sh >/dev/null 2>&1; then
  echo "ERROR: deploy.sh should have failed when ENV_FILE is missing" >&2
  exit 1
fi

echo "Deployment script rehearsal checks passed."
