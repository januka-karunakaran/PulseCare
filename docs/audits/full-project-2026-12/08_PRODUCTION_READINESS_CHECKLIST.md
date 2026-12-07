# 08 — Production Readiness Checklist

| Check | Local / Demo | Staging | Production | Notes |
|---|---|---|---|---|
| CI/CD Pipeline (`backend-tests`, `frontend-checks`, `container-validation`) | `PASS` | `PASS` | `PASS` | Verified on `main` run `47819434268` |
| Docker Compose Config (`docker compose config -q`) | `PASS` | `N/A` | `N/A` | Validated locally |
| Secrets & Environment Validation | `PASS` | `UNKNOWN` | `FAIL` | Staging/prod secrets not yet provisioned |
| MongoDB Replica Set & ACID Transactions | `PASS` (Testcontainers) | `UNKNOWN` | `FAIL` | Managed Atlas/replica set required |
| Backup & Restore Drill | `UNKNOWN` | `UNKNOWN` | `FAIL` | Live restore drill not yet executed |
| External PACS / Bedside Device Feeds | `OUT_OF_SCOPE` | `OUT_OF_SCOPE` | `OUT_OF_SCOPE` | `METADATA_ONLY_NO_PACS` / `MANUAL_NOT_LIVE` |
