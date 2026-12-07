# 06 — End-to-End Workflow Gap Analysis

| Workflow | Status | Evidence / Gap |
|---|---|---|
| Registration -> Appointment -> Encounter -> Lab/Radiology -> Pharmacy -> Billing -> Discharge | `WORKING / TESTED` | Covered across Features 01–07; staging E2E load test pending. |
| ED -> ICU Admission & Bed Allocation | `WORKING / TESTED` | Covered by Feature 05 & 06 (`IcuOccupancyConcurrencyTest`). |
| Surgery -> PACU -> ICU | `WORKING / TESTED` | Covered by Feature 04 & 06. |
| Procurement -> Stock -> Dispense/Consume -> Billing | `WORKING / TESTED` | Covered by Phase 03 & Features 06/07 (`idempotencyKey` + `BigDecimal`). |
| Radiology Order -> Schedule -> Technologist -> Report -> Billing/Outbox | `WORKING / TESTED` | Covered by Feature 07; viewer is `METADATA_ONLY_NO_PACS`. |
