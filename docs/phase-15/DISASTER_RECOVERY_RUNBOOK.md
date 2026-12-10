# Disaster Recovery Runbook
- Backup: `scripts/dr/backup-mongodb.sh` (requires `MONGODB_URI`, records `SHA256SUMS`).
- Restore: `CONFIRM_RESTORE=YES scripts/dr/restore-mongodb.sh <backup-dir>`.
- Remote offsite backup storage & PITR: `NOT_CONFIGURED` until cloud object storage / replica-set oplog retention is provisioned.
