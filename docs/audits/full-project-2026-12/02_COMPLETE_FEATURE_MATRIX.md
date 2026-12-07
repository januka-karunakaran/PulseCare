# 02 — Complete Feature Matrix

Status definitions: `VERIFIED_COMPLETE`, `IMPLEMENTED_UNVERIFIED`, `PARTIAL`, `MISSING`, `BROKEN`, `BLOCKED`, `OUT_OF_SCOPE`.

| ID | Feature Group | Status | Main Integrated | CI Green | Usable Workflow | Production-Ready | Notes / Boundaries |
|---|---|---|---|---|---|---|---|
| 01–02 | Core Platform, Auth, OPD, Inpatient, Pharmacy, Lab, Billing | `VERIFIED_COMPLETE` | YES | YES | YES | PARTIAL | Requires staging secrets/DR drill |
| 03 | Procurement, Staff Scheduling, Clinical Coordination, Security/Observability | `VERIFIED_COMPLETE` | YES | YES | YES | PARTIAL | Artifact-first CI/CD stabilized |
| 04 | Surgery / Operating Room (27 increments) | `VERIFIED_COMPLETE` | YES | YES | YES | PARTIAL | Cumulative code verified on `main` |
| 05 | Emergency Department & Triage | `VERIFIED_COMPLETE` | YES | YES | YES | PARTIAL | Verified on `main` |
| 06 | ICU & Critical Care (30 increments, PRs #122–#151) | `VERIFIED_COMPLETE` | YES | YES | YES | PARTIAL | `MANUAL_NOT_LIVE` charting |
| 07 | Radiology & Diagnostic Imaging (30 increments, PRs #155–#184) | `VERIFIED_COMPLETE` | YES | YES | YES | PARTIAL | `METADATA_ONLY_NO_PACS` default |
| 08 | Blood Bank & Transfusion Management | `MISSING` | NO | N/A | NO | NO | Recommended next feature |
| 09 | Ambulance & Transport Dispatch | `MISSING` | NO | N/A | NO | NO | Candidate |
| 10 | Insurance Claims / Revenue Cycle | `MISSING` | NO | N/A | NO | NO | Candidate |
| 11 | Clinical Records / Documents & Interoperability (FHIR) | `MISSING` | NO | N/A | NO | NO | Candidate |
| 12 | Patient Portal & Telemedicine Enhancements | `MISSING` | NO | N/A | NO | NO | Candidate |
| 13 | Hospital HR, Payroll & Finance | `MISSING` | NO | N/A | NO | NO | Candidate |
| 14 | Infection Control, Quality & Facility Operations | `MISSING` | NO | N/A | NO | NO | Candidate |
| 15 | Release Readiness, Staging/Prod, Security/DR/E2E Hardening | `PARTIAL` | PARTIAL | YES | N/A | NO | P0/P1 staging & DR drills pending |
