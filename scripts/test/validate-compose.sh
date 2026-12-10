#!/usr/bin/env bash
set -euo pipefail

echo "Validating docker-compose.test.yml..."
docker compose -f docker-compose.test.yml config -q

echo "Validating docker-compose.prod.yml..."
SPRING_DATA_MONGODB_URI="mongodb://mongodb:27017/pulsecare_prod" \
JWT_SECRET="synthetic-validation-secret" \
CORS_ALLOWED_ORIGINS="https://pulsecare.example.com" \
NEXT_PUBLIC_API_BASE="https://pulsecare.example.com/api" \
NEXT_PUBLIC_WS_URL="wss://pulsecare.example.com/ws" \
docker compose -f docker-compose.prod.yml config -q

echo "Compose validation passed."
