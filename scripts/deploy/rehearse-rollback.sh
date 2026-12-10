#!/usr/bin/env bash
set -euo pipefail

echo "Checking rollback.sh syntax..."
bash -n scripts/deploy/rollback.sh

echo "Verifying missing tag argument fails closed..."
if bash scripts/deploy/rollback.sh >/dev/null 2>&1; then
  echo "ERROR: rollback.sh should have failed when no tag argument is provided" >&2
  exit 1
fi

echo "Rollback rehearsal checks passed."
