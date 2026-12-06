# PulseCare 2.0 — Backup, Restore & Business Continuity Runbook

## 1. Recovery Objectives
- **RPO (Recovery Point Objective):** 15 minutes (oplog tailing / continuous incremental snapshots)
- **RTO (Recovery Time Objective):** 30 minutes

## 2. Encrypted Backup Procedure (MongoDB Replica Set)
```bash
mongodump --uri="$MONGODB_URI" --oplog --gzip --archive=/backups/pulsecare_$(date +%Y%m%d_%H%M%S).archive.gz
openssl enc -aes-256-cbc -salt -pbkdf2 -in /backups/pulsecare_*.archive.gz -out /backups/pulsecare_encrypted.enc -pass env:BACKUP_ENCRYPTION_KEY
```

## 3. Restore & Transactional Invariant Verification
1. Decrypt archive and restore with `--oplogReplay`:
```bash
openssl enc -d -aes-256-cbc -pbkdf2 -in /backups/pulsecare_encrypted.enc -out /tmp/restore.archive.gz -pass env:BACKUP_ENCRYPTION_KEY
mongorestore --uri="$MONGODB_URI" --oplogReplay --gzip --archive=/tmp/restore.archive.gz --drop
```
2. Verify post-restore invariants:
   - **Billing:** Every `PAID` invoice has matching `CONFIRMED` `BillingPayment` and `BillingLedgerEntry` records.
   - **Pharmacy:** No `AVAILABLE` `PharmacyStockBatch` has `quantityAvailable < 0`.
   - **Bed Occupancy:** Every `OCCUPIED` bed has an active `Admission` record.
