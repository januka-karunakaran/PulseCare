# Architecture Decision Record: Feature 18 — Advanced Laboratory Information System (LIS)

- **Feature**: Feature 18 — Advanced Laboratory Information System (LIS)
- **Baseline `origin/main` SHA**: `8951d8d3998d6ea88c5b8896fe6ef598ee2e0ac8`
- **Status**: Approved for 40-PR Incremental Implementation (`#636`–`#675`)
- **Stack**: Java 17 / Spring Boot / MongoDB (`backend`), Next.js App Router (`frontend`)

## 1. Existing Laboratory & Clinical Assets Audited in `main`

The following existing PulseCare components were inspected and will be **reused and extended** rather than duplicated:

| Component | Existing Path | Role in LIS |
|---|---|---|
| Test Catalogue Model | `com.hospital.backend.model.LabTestDefinition` | Canonical test definition (`testCode`, `testName`, `category`, `specimenType`, `defaultUnit`, `referenceRangeMetadata`, `active`). |
| Lab Order Model | `com.hospital.backend.model.LabOrder` | Canonical order linking `patientId`, `doctorId`, `encounterId`, `appointmentId`, `orderedTests`, `priority`, `LabOrderStatus`. |
| Specimen Model | `com.hospital.backend.model.LabSpecimen` | Canonical specimen (`specimenNumber`, `labOrderId`, `patientId`, `specimenType`, `SpecimenStatus`, collection/receive/reject timestamps). |
| Lab Result Model | `com.hospital.backend.model.LabResult` | Canonical result (`labOrderId`, `specimenId`, `patientId`, `testCode`, `numericValue`, `textValue`, `LabResultInterpretation`, `LabResultWorkflowStatus`, `revision`). |
| Lab Service & API | `LabController` (`/api/lab/**`), `LabService`, `LabServiceImpl`, `LabPdfService` | Existing CRUD, order creation, specimen collect/receive/reject, result enter/verify/release/correct, PDF generation. |
| Authorization | `com.hospital.backend.security.AuthorizationService` (`@authz`) | Object-level patient/doctor/staff access checks and `Role` (`ADMIN`, `DOCTOR`, `LAB_TECH`, `PATIENT`, etc.). |
| Audit & Outbox | `ClinicalAuditService`, `ClinicalAuditAction`, `NotificationOutboxRepository` | Immutable clinical audit logging and durable notification outbox. |
| Cross-Module Bridges | `EhrLabResultLinkService`, `IpcLabSurveillanceBridgeService`, `FhirClinicalResourceProjectionService` | EHR released-only patient result filtering, IPC surveillance bridge (signed & released only), FHIR R4 `Observation`/`DiagnosticReport` projection. |
| Frontend Lab UI | `frontend/app/lab/dashboard/page.jsx`, `frontend/app/lab/orders/page.jsx`, `frontend/services/labService.js` | Existing lab dashboard, work queue, and API client. |

## 2. Integration Boundaries & Architectural Decisions

1. **No Duplicate Core Entities**:
   - Do NOT create parallel `LisOrder`, `LisSpecimen`, or `LisResult` collections.
   - Extend `LabTestDefinition`, `LabOrder`, `LabSpecimen`, and `LabResult` where needed with backward-compatible fields, and introduce dedicated LIS supporting collections (`lis_reference_ranges`, `lis_specimen_barcodes`, `lis_specimen_events`, `lis_recollection_requests`, `lis_worklist_items`, `lis_processing_records`, `lis_critical_rules`, `lis_critical_alerts`, `lis_qc_records`, `lis_analyzer_messages`, `lis_tat_metrics`) under `com.hospital.backend.model.lis`.
2. **Clinical Safety & Data Integrity**:
   - **Patient & Specimen Identity**: Every specimen and barcode is bound to an exact `patientId` and `labOrderId`; mismatched patient/order associations fail closed.
   - **Reference Ranges**: Versioned, contextual (`ageMinDays`, `ageMaxDays`, `sex`, `specimenType`, `method`), and **never** clinically invented in production defaults; unavailable ranges explicitly return `NOT_ASSESSED` / `UNAVAILABLE`.
   - **Critical Results**: Governed by versioned, explicitly approved `CriticalResultRule` definitions (`ACTIVE` status required). Unapproved or missing rules fail explicitly. Notification queuing never implies clinical acknowledgement.
   - **Result Immutability & QC Gate**: Verified/released results cannot be silently overwritten; amendments create traceable revision links. Results cannot be released when required Quality Control (`QC`) is failed, expired, or unavailable.
   - **Analyzer Integration**: Provider-independent abstraction (`LabAnalyzerGateway`) defaulting to `NOT_CONFIGURED` when no real analyzer hardware is configured. Imported messages require idempotency, patient/specimen verification, and human verification before publication.
3. **API & RBAC Strategy**:
   - Expose LIS endpoints under `/api/lis/**` alongside `/api/lab/**`, protected by `@PreAuthorize` (`ADMIN`, `LAB_TECH`, `DOCTOR`, and patient-scoped read-only where permitted by `@authz`).
   - All state-changing and sensitive read actions emit `ClinicalAuditService` events.
4. **Frontend Strategy**:
   - Extend `frontend/services/labService.js` (and add `frontend/services/lisService.js` for new LIS workflows) and build enterprise laboratory pages under `frontend/app/lab/**` integrated with `Sidebar.jsx` and `ProtectedRoute`.
