# Baseline Architecture — PulseCare 2.0 (Feature 04)

## Verified Stack
- **Backend**: Java 17, Spring Boot, Spring Security, MongoDB (replica-set transactions via `MongoTransactionManager`, fail-closed).
- **Frontend**: Next.js 16 (App Router, Turbopack), React, Tailwind CSS.
- **CI/CD**: GitHub Actions (`.github/workflows/ci.yml`) with `backend-tests`, `frontend-checks`, `container-validation`, and `main`-only `publish-images`.

## Existing Domain Ownership & Reuse Boundaries
- **Patient & Encounter**: Reuse existing `Patient`, `ClinicalEncounter`, and `Admission` models/services. No shadow patient catalogs.
- **Staff & Rostering**: Reuse Phase 03 `StaffProfile`, `ShiftRosterService`, `StaffSchedulingService`.
- **Pharmacy & Procurement**: Reuse Phase 02.6 / 03.2 stock batches, ledger, and `BatchRecall` / `SupplierReturn` workflows.
- **Billing**: Reuse existing transactional billing/invoice services with `BigDecimal` / `Decimal128` and fail-closed `MongoTransactionManager`.
- **Care Coordination & Outbox**: Reuse `ClinicalTask`, `ClinicalHandoff`, `NotificationOutbox`, and `PhiRedactionUtil`.
- **Time & Timezone**: Persist authoritative instants in UTC (`Instant`), render/schedule business dates in `Asia/Colombo`.
