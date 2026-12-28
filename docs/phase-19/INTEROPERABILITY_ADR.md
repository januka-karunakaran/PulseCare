# Architecture Decision Record: Feature 19 — Healthcare Interoperability & External Hospital Integration Platform

- **Feature**: Feature 19 — Healthcare Interoperability & External Hospital Integration Platform
- **Baseline `origin/main` SHA**: `d26fa924675fb3815eb9c43e1b9a87dfb3f85d2a`
- **Status**: Approved for 40-PR Incremental Implementation (`#676`–`#715`)

## 1. Existing Feature 11 EHR/FHIR & Consent Assets Audited in `main`

| Component | Existing Path | Current Capability & Gap |
|---|---|---|
| FHIR Capability | `FhirR4CapabilityController` (`/api/ehr/fhir/r4/metadata`) | Returns static `CapabilityStatement` (`4.0.1`, `externalExchange: NOT_CONFIGURED`). Needs extension for `Practitioner`, `Organization`, `Observation`, `Medication`, `MedicationRequest`, `ServiceRequest`, `Specimen`, `DiagnosticReport`, `Procedure`, `Bundle` without duplicating `/api/ehr/fhir/r4`. |
| Patient/Encounter Projection | `FhirPatientEncounterProjectionService` | Minimal `Patient`/`Encounter` map projection with cross-patient guard. Needs full identifier, demographics, and encounter class/period mapping. |
| Clinical Resource Projection | `FhirClinicalResourceProjectionService` | Stub projection for `Condition`, `AllergyIntolerance`, `Observation`, `DiagnosticReport`, `Procedure`, `CarePlan`. Needs real mapping from PulseCare `Patient`, `Doctor`, `ClinicalEncounter`, `ClinicalObservation`, `Prescription`, `EhrAllergyRecord`, `LabOrder`, `LabSpecimen`, `LabResult`. |
| Document Bundle | `FhirDocumentBundleService` | Minimal document `Bundle` (`Composition` + `Patient`). Needs full `Bundle` validation & processing order. |
| Consent Directives | `EhrConsentDirective`, `EhrConsentDirectiveService` | `isSharingPermitted(patientId)` checks latest `SHARING` directive (`ACTIVE`). Will be reused and extended with explicit consent decision audit records (`interop_consent_decisions`). |
| Auth & Audit | `AuthorizationService`, `ClinicalAuditService` | Reused for RBAC, patient isolation, and immutable audit events. |

## 2. Gap Analysis & Non-Duplication Rules

1. **Extend, Never Duplicate**:
   - Reuse `FhirR4CapabilityController` and `Fhir*ProjectionService` classes by delegating/extending from `com.hospital.backend.service.interop.*` and exposing `/api/interop/**` for organization/endpoint/MPI/HL7/exchange/retry operations.
   - Reuse `EhrConsentDirectiveService` for sharing consent checks and `PatientRepository` / `DoctorRepository` / `LabOrderRepository` / `LabSpecimenRepository` / `LabResultRepository` / `PrescriptionRepository` / `EhrAllergyRecordRepository` as canonical clinical sources.
2. **Safety & Conformance Boundaries**:
   - **FHIR Validation**: Explicitly distinguish `STRUCTURALLY_VALID`, `PROFILE_VALIDATED`, `TERMINOLOGY_VALIDATED`, `PARTIALLY_VALIDATED`, `INVALID`, and `UNSUPPORTED`. Never claim full FHIR conformance from JSON validation alone.
   - **Terminology Providers**: Default `UnconfiguredTerminologyProvider` returns `UNAVAILABLE` without inventing coding-system mappings.
   - **MPI & Identity**: Never auto-merge patients based solely on name or age/DOB; sensitive identity merges require human review and governance approval.
   - **External Systems**: Endpoint credentials are never returned in API responses or logs; unconfigured external endpoints fail closed.
