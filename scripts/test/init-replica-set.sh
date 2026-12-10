#!/usr/bin/env bash
set -euo pipefail

MONGO_CONTAINER="${1:-mongodb-test}"
docker exec "$MONGO_CONTAINER" mongosh --quiet --eval "
try {
  rs.status();
  print('Replica set already initialized');
} catch (e) {
  rs.initiate({ _id: 'rs0', members: [{ _id: 0, host: 'localhost:27017' }] });
  print('Replica set rs0 initialized');
}
"
