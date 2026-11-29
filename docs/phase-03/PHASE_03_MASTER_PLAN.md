# PulseCare 2.0 — Phase 03: Master Implementation Plan

This master plan details the sequential stacked increments covering all workstreams of Phase 03. Every increment produces a focused branch, a clean commit, unit/integration test coverage, and a stacked pull request.

---

## Workstream Overview & Increment Stack

### Foundation & CI Compatibility
- **Increment 001:** `phase03/001-ci-stack-foundation` (Base: `main`)
  - Extend `.github/workflows/ci.yml` `pull_request` branches to `[ main, 'phase03/**' ]`.
  - Establish `docs/phase-03/` foundational documentation, master plan, and live execution manifest.

### Workstream 03.2 — Pharmacy Procurement & Supplier Management
- **Increment 002:** `phase03/002-supplier-domain-api` (Base: `phase03/001-ci-stack-foundation`)
  - Supplier master data model (`Supplier`), repository, validation, DTOs, audit logging, and REST APIs.
  - Role-gated supplier approval workflow (`DRAFT`, `PENDING_APPROVAL`, `APPROVED`, `SUSPENDED`, `ARCHIVED`).
- **Increment 003:** `phase03/003-purchase-requisitions` (Base: `phase03/002-supplier-domain-api`)
  - Purchase requisition model (`PurchaseRequisition`), line items, reorder threshold checks, requestor/approver separation.
- **Increment 004:** `phase03/004-purchase-order-lifecycle` (Base: `phase03/003-purchase-requisitions`)
  - Purchase order (`PurchaseOrder`), PO numbers, multi-line pricing, versioned amendments, approval lifecycle, and cancellation.
- **Increment 005:** `phase03/005-goods-receipt-inventory` (Base: `phase03/004-purchase-order-lifecycle`)
  - Goods Receipt Note (`GoodsReceiptNote` / GRN), quality inspection, lot/batch creation, inventory stock ledger integration.
  - Multi-document MongoDB ACID transaction ensuring zero partial receipt leakage, concurrent over-receipt prevention, and idempotency.
- **Increment 006:** `phase03/006-returns-recalls-disposal` (Base: `phase03/005-goods-receipt-inventory`)
  - Supplier return authorization, batch recall workflow, quarantine status transition, FEFO preservation, and disposal audit logs.
- **Increment 007:** `phase03/007-inventory-valuation-analytics` (Base: `phase03/006-returns-recalls-disposal`)
  - Lot-specific acquisition cost tracking, stock valuation aggregation with `BigDecimal`, near-expiry/low-stock alerts, supplier fulfillment metrics, CSV export with formula injection protection.
- **Increment 008:** `phase03/008-pharmacy-procurement-frontend` (Base: `phase03/007-inventory-valuation-analytics`)
  - Next.js UI: Supplier directory, purchase order management, GRN receiving interface, batch valuation view, returns/recalls screen, role-scoped navigation and API integration.

### Workstream 03.3 — Staff Rostering & Duty Scheduling
- **Increment 009:** `phase03/009-staff-availability-leave` (Base: `phase03/008-pharmacy-procurement-frontend`)
  - Staff profile extensions, availability patterns, leave request domain model, supervisor approval workflow, and audit logging.
- **Increment 010:** `phase03/010-shift-roster-conflict-engine` (Base: `phase03/009-staff-availability-leave`)
  - Shift templates, roster periods, shift assignments with UTC instants and `Asia/Colombo` display, conflict engine (overlap, leave conflicts, rest requirements).
- **Increment 011:** `phase03/011-roster-publish-swaps` (Base: `phase03/010-shift-roster-conflict-engine`)
  - Roster publishing state machine (`DRAFT`, `REVIEW`, `PUBLISHED`), optimistic locking, peer shift swap requests with manager authorization.
- **Increment 012:** `phase03/012-coverage-analytics` (Base: `phase03/011-roster-publish-swaps`)
  - Departmental coverage analysis, on-call vs active duty metrics, automated outbox notifications for shift reminders.
- **Increment 013:** `phase03/013-staff-rostering-frontend` (Base: `phase03/012-coverage-analytics`)
  - Next.js UI: Interactive shift roster calendar grid, employee self-service schedule, shift swap request modal, coverage shortfall warnings.

### Workstream 03.4 — Clinical Workflow & Care Coordination
- **Increment 014:** `phase03/014-clinical-task-domain` (Base: `phase03/013-staff-rostering-frontend`)
  - Clinical task model (`ClinicalTask`), source entity provenance (appointment, encounter, lab, prescription, bed), role-scoped queues.
- **Increment 015:** `phase03/015-clinical-handoffs` (Base: `phase03/014-clinical-task-domain`)
  - SBAR-aligned clinical handoff records, sender/recipient verification, explicit acknowledgment state, and audit trail.
- **Increment 016:** `phase03/016-clinical-checklists` (Base: `phase03/015-clinical-handoffs`)
  - Safety checklists for admission readiness, specimen collection, discharge coordination without bypassing physician sign-off.
- **Increment 017:** `phase03/017-escalation-alerts-outbox` (Base: `phase03/016-clinical-checklists`)
  - Task escalation engine, overdue task alerts, PHI redaction, and durable `NotificationOutbox` dispatch.
- **Increment 018:** `phase03/018-clinical-coordination-frontend` (Base: `phase03/017-escalation-alerts-outbox`)
  - Next.js UI: Role-based clinical work inbox, handoff acknowledgment dashboard, task detail modal, patient context guards.

### Workstream 03.5 — Enterprise Security, Observability & Hardening
- **Increment 019:** `phase03/019-enterprise-security-matrix` (Base: `phase03/018-clinical-coordination-frontend`)
  - Comprehensive negative authorization tests, cross-module IDOR mitigation across procurement, rostering, tasks, and beds.
- **Increment 020:** `phase03/020-audit-redaction-hardening` (Base: `phase03/019-enterprise-security-matrix`)
  - Centralized immutable audit event infrastructure, correlation IDs, and strict PHI redaction in logs and exports.
- **Increment 021:** `phase03/021-backup-restore-continuity` (Base: `phase03/020-audit-redaction-hardening`)
  - Automated encrypted backup and restore verification scripts on disposable synthetic datasets with transactional invariant assertions.
- **Increment 022:** `phase03/022-observability-performance` (Base: `phase03/021-backup-restore-continuity`)
  - Health/metrics probes, compound index verification, query explain evidence, and synthetic load testing.
- **Increment 023:** `phase03/023-final-phase03-verification` (Base: `phase03/022-observability-performance`)
  - Production Docker multi-stage build validation, compose configuration validation, full regression test execution, and master delivery report.
