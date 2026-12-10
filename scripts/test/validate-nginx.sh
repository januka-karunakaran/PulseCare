#!/usr/bin/env bash
set -euo pipefail

TMP_CERTS=$(mktemp -d)
trap 'rm -rf "$TMP_CERTS"' EXIT

openssl req -x509 -nodes -days 1 -newkey rsa:2048 \
  -keyout "$TMP_CERTS/privkey.pem" \
  -out "$TMP_CERTS/fullchain.pem" \
  -subj "/CN=localhost" >/dev/null 2>&1

docker run --rm \
  -v "$(pwd)/deploy/nginx/nginx.conf:/etc/nginx/nginx.conf:ro" \
  -v "$(pwd)/deploy/nginx/tls-params.conf:/etc/nginx/tls-params.conf:ro" \
  -v "$TMP_CERTS:/etc/nginx/certs:ro" \
  nginx:alpine nginx -t

echo "Nginx configuration and local test TLS syntax verified."
