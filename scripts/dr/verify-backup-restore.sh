#!/usr/bin/env bash
set -euo pipefail

ARCHIVE_PATH="${1:-}"
MONGO_URI="${MONGO_URI:-mongodb://localhost:27017/pulsecare_dr_test}"

if [ -z "$ARCHIVE_PATH" ] || [ ! -f "$ARCHIVE_PATH" ]; then
  echo "Usage: $0 <path-to-backup-archive.gz>" >&2
  exit 1
fi

echo "Computing SHA-256 checksum for $ARCHIVE_PATH..."
sha256sum "$ARCHIVE_PATH"

START_TS=$(date +%s)
echo "Executing test restore into $MONGO_URI..."
mongorestore --uri="$MONGO_URI" --archive="$ARCHIVE_PATH" --gzip --drop --quiet
END_TS=$(date +%s)

ELAPSED=$((END_TS - START_TS))
echo "DR_VERIFICATION_STATUS=PASS"
echo "MEASURED_RTO_SECONDS=${ELAPSED}"
