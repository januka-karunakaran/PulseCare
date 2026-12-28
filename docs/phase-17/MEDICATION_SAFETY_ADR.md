# Feature 17 — Advanced Medication Safety System Architecture Decision Record

**Baseline `origin/main` SHA:** `85c499357c4cc79697e8f6168c17354294f70c83`
**Latest `main` CI Run:** `52097295205` (`success`)
**PR Sequence:** `#601`–`#635` (35 sequential PRs targeting `main`)

## 1. Existing Reusable Infrastructure
- **Prescriptions & Pharmacy:** `Prescription` (`prescriptions`), `PharmacyMedicine` (`pharmacy_medicines`), `PharmacyDispense`.
- **Allergies:** `EhrAllergyRecord` (`ehr_allergies`) and `EhrAllergyRecordRepository`.
- **Audit & Notifications:** `ClinicalAuditLog` (`clinical_audit_logs`), `NotificationOutbox` (`notification_outbox`).
- **RBAC:** `SecurityConfig` (`ADMIN`, `DOCTOR`, `PHARMACIST`, `PATIENT`) with `@PreAuthorize`.

## 2. Integration Boundaries & Clinical Safety
- **Packages:** `com.hospital.backend.model.medsafety`, `repository.medsafety`, `service.medsafety`, `controller.medsafety`, `enums.medsafety`.
- **External Knowledge Provider:** Abstracted via `MedicationKnowledgeProvider`; defaults to `NOT_CONFIGURED` (fail-closed, never fabricating drug interaction rules or dose limits).
- **Human Oversight:** Strictly decision-support; never auto-prescribes, auto-discontinues, or auto-substitutes medications.
