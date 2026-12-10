#!/usr/bin/env bash
set -euo pipefail

TARGET_RTO_SECONDS=1800
DRILL_START=$(date +%s)

bash scripts/dr/rehearse-backup.sh
LATEST_ARCHIVE=$(ls -t /tmp/pulsecare-dr-backups/*.gz | head -n 1)
bash scripts/dr/rehearse-restore.sh "$LATEST_ARCHIVE"

DRILL_END=$(date +%s)
MEASURED_RTO=$((DRILL_END - DRILL_START))

echo "DR_DRILL_STATUS=PASS"
echo "MEASURED_TOTAL_RTO_SECONDS=${MEASURED_RTO}"
echo "TARGET_RTO_SECONDS=${TARGET_RTO_SECONDS}"
if [ "$MEASURED_RTO" -le "$TARGET_RTO_SECONDS" ]; then
  echo "RTO_COMPLIANCE=WITHIN_TARGET"
else
  echo "RTO_COMPLIANCE=EXCEEDED" >&2
  exit 1
fi
