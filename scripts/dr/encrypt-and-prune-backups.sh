#!/usr/bin/env bash
set -euo pipefail

BACKUP_DIR="${1:-/tmp/pulsecare-dr-backups}"
RETENTION_DAYS="${RETENTION_DAYS:-30}"
PASSPHRASE="${BACKUP_ENCRYPTION_PASSPHRASE:-}"

if [ -z "$PASSPHRASE" ]; then
  echo "ERROR: BACKUP_ENCRYPTION_PASSPHRASE is required (fail-closed)." >&2
  exit 1
fi

for file in "$BACKUP_DIR"/*.gz; do
  [ -e "$file" ] || continue
  openssl enc -aes-256-cbc -salt -pbkdf2 -in "$file" -out "${file}.enc" -pass env:BACKUP_ENCRYPTION_PASSPHRASE
  chmod 600 "${file}.enc"
  rm -f "$file"
done

find "$BACKUP_DIR" -name "*.gz.enc" -type f -mtime +"$RETENTION_DAYS" -delete
echo "REMOTE_BACKUP_STORAGE=NOT_CONFIGURED"
echo "BACKUP_ENCRYPTION_AND_RETENTION=PASS"
