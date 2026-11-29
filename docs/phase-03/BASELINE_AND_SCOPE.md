# PulseCare 2.0 — Phase 03: Baseline and Scope Document

## 1. Executive Summary & Objective
Phase 03 upgrades PulseCare 2.0 into an advanced, auditable, enterprise hospital operations platform. Building directly on the verified Phase 01 (security/RBAC/infrastructure) and Phase 02 (appointments, clinical records, laboratory integration, pharmacy dispensing, fail-closed transactional billing, and analytics) foundations, Phase 03 introduces four comprehensive operational pillars:
1. **Pharmacy Procurement & Supplier Management (03.2)**
2. **Staff Shift Scheduling & Rostering (03.3)**
3. **Clinical Task Coordination & Care Handoffs (03.4)**
4. **Enterprise Security, Audit, Backup & Deployment Hardening (03.5)**

Phase 03.1 (Hospital Bed Admission, Transfer, Discharge & Historical Occupancy Tracking) is already merged and verified on `main` as of PR #23 / #24 and hotfix PR #28. Phase 03.1 serves as an immutable, audited baseline and will remain untouched unless an isolated critical regression requires remediation.

---

## 2. Baseline Architecture (Starting from `origin/main` at `ae03252`)
- **Backend:** Java 17, Spring Boot 3.4.x, Spring Security with stateless JWT, Spring Data MongoDB.
- **Transactions:** Replica-set backed `MongoTransactionManager` configured with constructor injection and fail-closed guarantees across billing, bed occupancy, and pharmacy operations.
- **Test Infrastructure:** Testcontainers with disposable MongoDB replica sets (`mongo:7.0`).
- **Frontend:** Next.js 16 (App Router), React 19, Tailwind CSS, role-based route protections, and centralized API fetch helpers.
- **CI/CD:** Unified single-file workflow `.github/workflows/ci.yml` enforcing `backend-tests`, `frontend-checks`, and `container-validation`.

### Existing Role Matrix (`Role.java`)
- `ADMIN`: Full administrative and system configuration privileges.
- `DOCTOR`: Clinical encounters, diagnosis, order placement, and clinical signoff.
- `PATIENT`: Self-service appointments, records access, and payment views.
- `LAB_TECH`: Specimen receipt, test execution, and result entry.
- `PHARMACIST`: Medication inventory, batch tracking, and prescription dispensing.
- `BILLING_STAFF`: Service catalog, charge management, and payment reconciliation.
- `BED_MANAGER`: Ward configuration, bed allocation, transfers, and discharge tracking.

---

## 3. Scope & Capabilities by Workstream

### 03.1 — Existing Bed Lifecycle (Read-Only Audit Checkpoint)
- **Status:** Merged and verified on `main`.
- **Capabilities:** Ward and bed management, patient admission, authorized bed assignment, atomic bed occupancy with MongoDB transactions, patient transfer between beds/wards, discharge preparation and completion, controlled bed release, immutable occupancy event history, and historical occupancy reconstruction.
- **Contract:** Additive changes only; contracts preserved.

### 03.2 — Pharmacy Procurement & Supplier Management
- **Supplier Master Data:** Supplier profile, unique supplier code, categories, contact channels, lead times, and approval lifecycle (`DRAFT`, `PENDING_APPROVAL`, `APPROVED`, `SUSPENDED`, `ARCHIVED`).
- **Purchase Requisitions:** Threshold-driven and stock-depletion requisitions, requestor-approver separation, and audit logging.
- **Purchase Order (PO) Lifecycle:** Multi-line purchase orders with agreed unit costs, tax/discount rules, versioned amendments, and states (`DRAFT` -> `SUBMITTED` -> `APPROVED` -> `PARTIALLY_RECEIVED` -> `RECEIVED`/`CLOSED`, `CANCELLED`).
- **Goods Receipt Notes (GRN):** Partial and full receipts, quality inspection, lot/batch creation, inventory stock ledger integration, and PO remaining quantity updates executed in atomic MongoDB transactions.
- **Cost Tracing & Valuation:** Lot-specific acquisition cost tracking, stock valuation reports, near-expiry alerts, and supplier fulfillment metrics.
- **Returns, Recalls & Disposal:** Supplier return authorizations, batch recall quarantine, and immutable disposal audit trails.

### 03.3 — Staff Rostering & Duty Scheduling
- **Staff Availability:** Staff profiles, working preferences, availability windows, and formal leave requests with approval workflows.
- **Shift Templates & Roster Periods:** Departmental shift templates, shift assignments using UTC instants with `Asia/Colombo` display, and automated conflict detection (overlapping shifts, leave conflicts, max consecutive hours).
- **Roster Publishing & Versioning:** Roster state lifecycle (`DRAFT`, `REVIEW`, `PUBLISHED`, `ARCHIVED`) with optimistic versioning to prevent stale concurrent edits.
- **Shift Swaps & Coverage:** Peer-to-peer swap requests with supervisor sign-off, departmental coverage monitoring, and on-call tracking.

### 03.4 — Clinical Workflow & Care Coordination
- **Care Work Items / Tasks:** Role-scoped clinical tasks with provenance links to appointments, encounters, lab orders, prescriptions, and bed bookings.
- **Clinical Inboxes & Queues:** Doctor task inbox, lab follow-up queue, pharmacy preparation queue, and bed-turnover queue.
- **Care Handoffs & Checklists:** Standardized SBAR-aligned handoffs with acknowledgment tracking and operational safety checklists. Human sign-off remains mandatory.
- **Escalation & Alerts:** Durable notifications via `NotificationOutbox` for overdue tasks and pending handoffs with PHI redaction.

### 03.5 — Enterprise Security, Observability & Hardening
- **Authorization & RBAC Hardening:** Comprehensive negative authorization matrix and cross-module IDOR protection.
- **Centralized Audit Trails:** Append-only operational audit records with correlation IDs, trace context, and sensitive data redaction.
- **Disaster Recovery & Backup Automation:** Encrypted synthetic backup/restore automation with transactional invariant validation.
- **Observability & Deployment:** Health probes, query index optimization, performance benchmarking, and production container validation.

---

## 4. Architectural Non-Goals & Invariants
1. **No Autonomous Medical Decisions:** System organizes tasks and alerts; treating clinicians retain absolute sign-off for diagnosis, prescribing, and discharge.
2. **No Unaudited Financial or Stock Mutations:** Every monetary and inventory mutation requires append-only ledger entries and transaction safety.
3. **No Float/Double for Currency:** Authoritative money is strictly `BigDecimal` / `Decimal128`.
4. **No Direct Production Database Alteration:** Automated scripts run strictly against isolated disposable synthetic environments.
5. **No Auto-Merge:** All stacked PRs require sequential manual review and manual merge.
