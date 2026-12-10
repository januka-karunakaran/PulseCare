#!/usr/bin/env bash
set -euo pipefail
TARGET_DIR="${1:?Usage: restore-mongodb.sh <backup-dir>}"
if [[ "${CONFIRM_RESTORE:-}" != "YES" ]]; then
  echo "Refusing restore without CONFIRM_RESTORE=YES"
  exit 1
fi
mongorestore --uri="${MONGODB_URI:?MONGODB_URI required}" --drop "$TARGET_DIR"
echo "Restore completed from $TARGET_DIR"
