#!/usr/bin/env bash
set -euo pipefail

ARCHIVE_PATH="${1:-}"
RESTORE_URI="${RESTORE_URI:-mongodb://localhost:27018/pulsecare_dr_restore}"

if [ -z "$ARCHIVE_PATH" ] || [ ! -f "$ARCHIVE_PATH" ]; then
  echo "Usage: $0 <backup-archive.gz>" >&2
  exit 1
fi

bash scripts/dr/verify-backup-restore.sh "$ARCHIVE_PATH"

USER_COUNT=$(mongosh "$RESTORE_URI" --quiet --eval "db.users.countDocuments()")
echo "RESTORE_VERIFICATION_STATUS=PASS"
echo "RESTORED_USERS_COUNT=${USER_COUNT}"
