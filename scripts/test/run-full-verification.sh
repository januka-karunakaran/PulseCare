#!/usr/bin/env bash
set -euo pipefail

echo "1. Validating Docker Compose configs..."
bash scripts/test/validate-compose.sh

echo "2. Validating deployment & rollback scripts..."
bash scripts/deploy/rehearse-deploy.sh
bash scripts/deploy/rehearse-rollback.sh

echo "3. Running backend test suite..."
(cd backend && ./mvnw test)

echo "4. Running frontend production build..."
(cd frontend && npm run build)

echo "Full local regression and operational verification passed."
