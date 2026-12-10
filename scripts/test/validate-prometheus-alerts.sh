#!/usr/bin/env bash
set -euo pipefail

docker run --rm --entrypoint promtool \
  -v "$(pwd)/deploy/monitoring/prometheus.yml:/etc/prometheus/prometheus.yml:ro" \
  -v "$(pwd)/deploy/monitoring/alerts.yml:/etc/prometheus/alerts.yml:ro" \
  prom/prometheus:latest check config /etc/prometheus/prometheus.yml

echo "Prometheus config and alert rules syntax verified."
