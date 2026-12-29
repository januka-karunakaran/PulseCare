# Feature 21 — Supply Chain Security & Inventory Integrity Audit

## 1. Authentication & Role-Based Access Control
- All `/api/supply-chain/**` controllers enforce Spring Security `@PreAuthorize` role checks (`ADMIN`, `PHARMACIST`, `LAB_TECH`, `BILLING_STAFF`, `DOCTOR` scoped to least privilege).
- Supplier directory and procurement endpoints restrict access to `ADMIN` and `PHARMACIST`; material adjustments, write-offs, count reconciliations, requisition/PO approvals, and quarantine release/disposal require `ADMIN`.
- Location-level permissions (`StockLocationService.assertLocationAccess`) restrict store operations by `allowedRoles`.

## 2. Multi-Facility Tenant Isolation
- Every service normalizes `X-Facility-Id` (`DEFAULT` fallback) and explicitly validates `facilityId` equality on single-entity reads/mutations, failing closed on cross-facility access.
- Compound unique indexes scope SKUs, category codes, unit codes, location codes, batch numbers, PO numbers, requisition numbers, and idempotency keys by `facilityId`.

## 3. Segregation of Duties & Approval Controls
- Requisition approval, PO approval, inter-location transfer approval, stock adjustment approval, and cycle count reconciliation reject self-approval (`actorUserId == requester/creator`).
- Write-offs require non-blank `supportingEvidenceRef` and `ADMIN` approval.

## 4. Stock Ledger, Concurrency & Idempotency
- Balances are derived via `StockBalanceService.applyDelta` exclusively through `StockLedgerService.recordMovement`, preventing direct unaudited overwrites and negative stock (`!allowNegativeStock`).
- `@Version` optimistic locking protects `StockBalance`, `SupplyChainBatch`, `StockReservation`, `SupplyChainPurchaseOrder`, and `SupplyChainGoodsReceipt` against concurrent lost updates.
- Unique `idempotencyKey` constraints deduplicate duplicate receipts, reservations, GRN stock postings, transfers, and adjustments.

## 5. Clinical Safety & External Fail-Closed Boundaries
- `SupplyChainBatchService`, `FefoAllocationService`, and `QuarantineService` block expired, quarantined, and recalled lots from FEFO allocation and stock issue.
- `DepartmentStockReturnService` blocks restocking of `DAMAGED`, `CONTAMINATED`, or `EXPIRED` returns.
- CSV export (`/supply-chain/reports`) neutralizes spreadsheet formula prefixes (`=`, `+`, `-`, `@`).
- External supplier EDI/email dispatch, laboratory analyzer hardware, and statutory ERP accounting remain `NOT_CONFIGURED`.
