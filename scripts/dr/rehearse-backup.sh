#!/usr/bin/env bash
set -euo pipefail

BACKUP_DIR="${BACKUP_DIR:-/tmp/pulsecare-dr-backups}"
MONGO_URI="${MONGO_URI:-mongodb://localhost:27018/pulsecare_test}"
mkdir -p "$BACKUP_DIR"

START_TS=$(date +%s)
bash scripts/dr/backup-mongodb.sh "$MONGO_URI" "$BACKUP_DIR"
END_TS=$(date +%s)

LATEST_ARCHIVE=$(ls -t "$BACKUP_DIR"/*.gz | head -n 1)
SIZE_BYTES=$(wc -c < "$LATEST_ARCHIVE")
SHA256=$(sha256sum "$LATEST_ARCHIVE" | awk '{print $1}')

echo "BACKUP_STATUS=PASS"
echo "BACKUP_ARCHIVE=$LATEST_ARCHIVE"
echo "BACKUP_SIZE_BYTES=$SIZE_BYTES"
echo "BACKUP_DURATION_SECONDS=$((END_TS - START_TS))"
echo "BACKUP_SHA256=$SHA256"
