# Feature 21 — Hospital Inventory, Procurement & Supply Chain Management: Final Report

## 1. Executive Summary
Feature 21 delivers an integrated hospital inventory, procurement, warehouse operations, and supply-chain reporting module for PulseCare across 40 sequential pull requests (`#746`–`#785`), all targeting `main` with merge-commit ancestry preserved.

## 2. Architecture & Domain Reuse
- **Backend Package**: `com.hospital.backend.{model,repository,service,controller}.supplychain` and `com.hospital.backend.enums.supplychain`.
- **Pharmacy Reuse (No Duplicate Ledger)**: `PharmacySupplyChainBridgeService` links `SupplyChainItem.linkedPharmacyMedicineId` to `PharmacyMedicine`, `PharmacyStockBatch`, and `PharmacyStockMovement` so pharmacy FEFO stock remains authoritative.
- **Facility Isolation**: All supply-chain endpoints accept and scope operations by `X-Facility-Id` header.
- **Frontend Routes**:
  - `/supply-chain` (`frontend/app/supply-chain/page.jsx`)
  - `/supply-chain/procurement` (`frontend/app/supply-chain/procurement/page.jsx`)
  - `/supply-chain/warehouse` (`frontend/app/supply-chain/warehouse/page.jsx`)
  - `/supply-chain/reports` (`frontend/app/supply-chain/reports/page.jsx`)
  - API client: `frontend/services/supplyChainService.js`
  - Navigation: `Sidebar.jsx` entries for `ADMIN` and `PHARMACIST`.

## 3. Security, Governance & Audit Controls
- **Segregation of Duties**: Requisition and Purchase Order approvals reject self-approval (`SecurityException`) when approver matches requester/creator.
- **Immutable Ledger & Idempotency**: `StockLedgerService` prevents duplicate stock mutations via `idempotencyKey` and blocks negative stock balances unless explicitly allowed.
- **Recall & Quarantine Guards**: Recalled batches (`SupplyChainBatchStatus.RECALLED`) cannot be released back into active stock and are excluded from FEFO allocation.
- **CSV Formula-Injection Escaping**: `/supply-chain/reports` prefixes leading `=`, `+`, `-`, `@`, `\t`, `\r` cells with `'` before CSV quoting.

## 4. External Integrations & Known Limitations
- **Supplier EDI / Email Dispatch**: Marked `NOT_CONFIGURED` (`supplierDispatchStatus`); no external supplier transmission is claimed or simulated.
- **Laboratory Analyzer Hardware & Statutory ERP Accounting**: Marked `NOT_CONFIGURED`; valuation snapshots represent operational inventory valuation only, not audited statutory financial statements.
- **Test Scope**: Backend supply-chain unit and end-to-end workflow tests use Mockito/in-memory stores rather than a live MongoDB container during unit execution.

## 5. Verification Commands
- Backend supply-chain suite:
  `.\backend\mvnw.cmd -f backend\pom.xml "-Dtest=com.hospital.backend.supplychain.*Test" test`
- Frontend unit tests:
  `node --test frontend/tests/phase21.supply-chain.test.mjs`
- Frontend lint & production build:
  `npm --prefix frontend run lint`
  `npm --prefix frontend run build`

## 6. Sequential Manual Merge Order
Merge strictly in numerical order using merge commits:
`#746 -> #747 -> #748 -> ... -> #785`
