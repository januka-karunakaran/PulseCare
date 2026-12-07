# Baseline Architecture — Feature 08

- **Backend**: Java 17, Spring Boot, MongoDB (`com.hospital.backend.*`), `BigDecimal` for billing, `idempotencyKey` for write-once operations.
- **Frontend**: Next.js (`frontend/app/blood-bank/*`, `frontend/services/bloodBankService.js`).
- **Existing Reused Contracts**: `BloodGroupValidator`, `PhiRedactionUtil`, `AuditLog`, `Billing`/`Outbox` patterns.
