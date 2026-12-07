# Phase 08 Execution Manifest — Blood Bank & Transfusion Management

Starting `origin/main` SHA: `66ac82c6a81d118911b69ca4e9a6502470cfd878`
All 34 PRs target `--base main`.

| Inc | Branch | PR | Scope |
|---|---|---|---|
| 001 | `phase08/001-blood-bank-baseline-contracts` | #187 | Baseline, safety boundaries & CI trigger |
| 002 | `phase08/002-blood-bank-sites-access` | #188 | `BloodBankSite`, facility-scoped RBAC |
| 003 | `phase08/003-blood-component-catalog` | #189 | `BloodComponentCatalog`, fail-closed policy gate |
| 004 | `phase08/004-nbts-supplier-intake` | #190 | `BloodSupplierIntake`, `NOT_CONFIGURED_MANUAL_RECEIPT` |
| 005 | `phase08/005-restricted-donor-references` | #191 | `RestrictedDonorReference`, token-only privacy |
| 006 | `phase08/006-donation-collection-events` | #192 | `BloodCollectionEvent`, consent & signature |
| 007 | `phase08/007-unit-provenance-registry` | #193 | `BloodUnit`, unique barcode, `QUARANTINED` default |
| 008 | `phase08/008-infectious-screening-quarantine` | #194 | `BloodScreeningEvidence`, fail-closed release |
| 009 | `phase08/009-component-preparation-lineage` | #195 | `BloodComponentLineage`, parent-child traceability |
| 010 | `phase08/010-blood-group-rh-evidence` | #196 | `BloodGroupEvidence`, human sign-off |
| 011 | `phase08/011-inventory-unit-state-machine` | #197 | `BloodUnitStateMachineService`, terminal-state lock |
| 012 | `phase08/012-atomic-inventory-concurrency` | #198 | `BloodUnitAtomicService`, 20-thread concurrency test |
| 013 | `phase08/013-storage-manual-temperature-logging` | #199 | `BloodStorageTempLog`, `MANUAL_NOT_LIVE` |
| 014 | `phase08/014-recall-expiry-disposal` | #200 | `BloodRecallDisposalService`, return-to-stock guard |
| 015 | `phase08/015-clinician-transfusion-requests` | #201 | `TransfusionRequest`, `idempotencyKey`, IDOR guard |
| 016 | `phase08/016-patient-specimen-custody` | #202 | `TransfusionSpecimenCustody`, bedside identity check |
| 017 | `phase08/017-pretransfusion-immunohematology` | #203 | `PretransfusionImmunohematology`, fail-closed crossmatch |
| 018 | `phase08/018-manual-crossmatch-signoff` | #204 | `CrossmatchAttestation`, human attestation |
| 019 | `phase08/019-component-reservations` | #205 | `BloodUnitReservation`, atomic reservation |
| 020 | `phase08/020-special-component-requirements` | #206 | `SpecialComponentRequirementService` |
| 021 | `phase08/021-verified-issue-release` | #207 | `BloodIssueReleaseService`, two-stage attestation |
| 022 | `phase08/022-transport-chain-of-custody` | #208 | `BloodTransportCustody`, `MANUAL_NOT_LIVE` |
| 023 | `phase08/023-bedside-pretransfusion-checklist` | #209 | `BedsideTransfusionChecklist`, two-person check |
| 024 | `phase08/024-transfusion-administration` | #210 | `TransfusionAdministration`, `idempotencyKey` |
| 025 | `phase08/025-reactions-haemovigilance` | #211 | `TransfusionReactionIncident`, `OPEN_ESCALATED` |
| 026 | `phase08/026-emergency-exception-release` | #212 | `EmergencyReleaseExceptionService`, dual signatures |
| 027 | `phase08/027-cross-module-clinical-integrations` | #213 | `BloodBankCrossModuleService` (ED/ICU/OR) |
| 028 | `phase08/028-billing-reconciliation` | #214 | `BloodBankChargeRecord`, `BigDecimal`, `idempotencyKey` |
| 029 | `phase08/029-notification-outbox-redaction` | #215 | `BloodBankNotificationService`, `PhiRedactionUtil` |
| 030 | `phase08/030-blood-bank-analytics` | #216 | `BloodBankAnalyticsController`, zero-denominator guard |
| 031 | `phase08/031-admin-inventory-frontend` | #217 | `bloodBankService.js`, `/blood-bank/admin` |
| 032 | `phase08/032-technician-lab-frontend` | #218 | `/blood-bank/technician` |
| 033 | `phase08/033-clinician-nurse-transfusion-frontend` | #219 | `/blood-bank/transfusion` |
| 034 | `phase08/034-final-integration-security-report` | #220 | Final manifest & Feature 08 report |
