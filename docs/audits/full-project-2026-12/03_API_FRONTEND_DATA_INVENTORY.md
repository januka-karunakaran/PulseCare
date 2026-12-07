# 03 — API, Frontend & Data Inventory

- **Backend Controllers**: `109` (`*Controller.java` under `backend/src/main`)
- **Backend Services**: `263` (`*Service*.java`)
- **Backend Repositories**: `131` (`*Repository.java`)
- **Backend Models**: `136` (`model/**/*.java`)
- **Frontend Pages**: `69` (`frontend/app/**/page.jsx`)
- **Frontend Services**: `25` (`frontend/services/*.js`)
- **Test Files**: `144` (`backend/src/test/**/*Test.java`)

## Key Verified Patterns
- **Idempotency**: Enforced via `idempotencyKey` on billing, pharmacy/ICU consumables, radiology orders, and STOW ingestion.
- **Concurrency**: 20-thread concurrency tests on ICU bed occupancy (`IcuOccupancyConcurrencyTest`) and Radiology scheduling (`ImagingScheduleBooking`).
- **Immutability**: `FINAL_SIGNED` radiology reports are immutable; amendments are append-only `AMENDED` records.
- **PHI Redaction**: `PhiRedactionUtil.redact` redacts email and phone tokens in outbox notifications.
