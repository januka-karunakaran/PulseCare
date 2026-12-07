# 05 — Security, Clinical Safety & Risk Register

| Risk ID | Severity | Area | Status / Mitigation |
|---|---|---|---|
| R-01 | P0 | Production Secrets & MongoDB Replica Set | Enforced by `ProductionEnvironmentValidator`; staging/prod deployment still pending. |
| R-02 | P1 | PACS / DICOMweb Pixel Streaming | Currently `NOT_CONFIGURED_METADATA_ONLY` / `METADATA_ONLY_NO_PACS` by design. |
| R-03 | P1 | ICU Bedside Device Feeds | Currently `MANUAL_NOT_LIVE` by design. |
| R-04 | P1 | PHI in Outbox Notifications | Mitigated by `PhiRedactionUtil.redact` (email/phone); extend if additional identifiers are added. |
| R-05 | P2 | Backup & Restore Drill | Scripts exist; live staging restore drill not yet executed (`UNVERIFIED`). |
