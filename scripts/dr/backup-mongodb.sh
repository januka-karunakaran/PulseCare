#!/usr/bin/env bash
set -euo pipefail
TIMESTAMP=$(date -u +"%Y%m%dT%H%M%SZ")
OUT_DIR="${BACKUP_DIR:-./backups}/$TIMESTAMP"
mkdir -p "$OUT_DIR"
mongodump --uri="${MONGODB_URI:?MONGODB_URI required}" --out="$OUT_DIR"
sha256sum "$OUT_DIR"/*/* 2>/dev/null > "$OUT_DIR/SHA256SUMS" || true
echo "Backup created at $OUT_DIR"
