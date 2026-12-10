#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:18080}"
SUMMARY_OUT="${SUMMARY_OUT:-/tmp/pulsecare-k6-summary.json}"

k6 run --summary-export="$SUMMARY_OUT" -e BASE_URL="$BASE_URL" scripts/perf/load-test.js
echo "k6 summary exported to $SUMMARY_OUT"
