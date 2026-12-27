# Feature 16 — Clinical Decision Support System (CDSS) Architecture Decision Record

**Baseline `origin/main` SHA:** `b093e5d34efef6d159f7e5647d78b7ac598d3c0f`
**Latest `main` CI Run:** `49202151195` (`success`)
**Next Available PR Sequence:** `#561`–`#600`

## 1. Existing Reusable Infrastructure Identified
- **Observations & Encounters:** `ClinicalObservation` (`clinical_observations`), `ClinicalEncounter` (`clinical_encounters`), `Patient` (`patients`), `Doctor` (`doctors`).
- **Audit Logging:** `ClinicalAuditLog` (`clinical_audit_logs`) and `ClinicalAuditServiceImpl`.
- **Notifications:** `NotificationOutbox` (`notification_outbox`) with deduplication keys, leasing, and bounded exponential retries.
- **Security & RBAC:** `SecurityConfig` (`ADMIN`, `DOCTOR`, `PATIENT`, `LAB_TECH`, `PHARMACIST`, `BILLING_STAFF`, `BED_MANAGER`) with `JwtAuthFilter` and `@PreAuthorize`.

## 2. CDSS Integration Boundaries
- **Package Structure:** `com.hospital.backend.model.cdss`, `com.hospital.backend.repository.cdss`, `com.hospital.backend.service.cdss`, `com.hospital.backend.controller.cdss`, `com.hospital.backend.dto.cdss`.
- **Non-Duplication:** CDSS references existing `patientId` and `encounterId` identifiers rather than duplicating patient or encounter master records, and dispatches alerts through `NotificationOutbox` and `ClinicalAuditLog`.
- **Clinical Safety Boundary:** CDSS is strictly decision-support software; no autonomous diagnosis, prescribing, or treatment. NEWS2 rules are versioned, governance-approved, and traceable to exact observation values.
