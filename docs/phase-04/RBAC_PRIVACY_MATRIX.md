# Feature 04 RBAC & Privacy Matrix

- `/api/or/rooms` (writes): `ADMIN` only; (reads): `ADMIN`, `DOCTOR`, `NURSE`, `STAFF`.
- `/api/or/cases`: `ADMIN`, `DOCTOR`, `NURSE`; `PATIENT` restricted to own `patientId` (IDOR-enforced in `SurgicalCaseServiceImpl.getCaseForActor`).
- `/api/or/team/{id}/verify-credential`: `ADMIN` only, self-verification blocked.
- `/api/or/anesthesia`: `ADMIN`, `DOCTOR` for writes; `MANUAL_NOT_LIVE` enforced.
- `/api/or/billing`: `ADMIN`, `FINANCE` for charge capture; `BigDecimal` + idempotent `sourceEventKey`.
- Outbox notifications: `PhiRedactionUtil.redact(...)` applied before persistence.
