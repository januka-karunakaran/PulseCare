# Phase 10 Execution Manifest — Insurance, Claims & Revenue Cycle Management

Starting `origin/main` SHA: `bc223d45c3264b57b3e10afbc7d3f5abce031a6d`
All 38 PRs target `--base main`.

| Inc | Branch | PR | Scope |
|---|---|---|---|
| 001 | `phase10/001-insurance-baseline-contracts` | #253 | Baseline, financial contracts & CI trigger |
| 002 | `phase10/002-payer-tpa-directory` | #254 | `InsurancePayer`, `NOT_CONFIGURED` default |
| 003 | `phase10/003-coverage-plan-catalog` | #255 | `InsuranceBenefitPlan`, frozen guard |
| 004 | `phase10/004-payer-contract-tariffs` | #256 | `PayerContractTariff`, frozen guard |
| 005 | `phase10/005-patient-policy-enrollment` | #257 | `PatientPolicyEnrollment`, IDOR guard |
| 006 | `phase10/006-dependents-coordination` | #258 | `CoverageCoordinationService` |
| 007 | `phase10/007-eligibility-verification` | #259 | `EligibilityVerificationService`, `UNKNOWN` default |
| 008 | `phase10/008-provisional-benefit-estimate` | #260 | `ProvisionalBenefitEstimateService` |
| 009 | `phase10/009-preauth-request` | #261 | `PriorAuthorizationRequest`, `idempotencyKey` |
| 010 | `phase10/010-preauth-lifecycle` | #262 | `PriorAuthLifecycleService` |
| 011 | `phase10/011-billing-charge-snapshot` | #263 | `ClaimInvoiceSnapshotService` |
| 012 | `phase10/012-claim-domain-foundation` | #264 | `InsuranceClaim`, `idempotencyKey`, IDOR |
| 013 | `phase10/013-claim-lines-coding` | #265 | `ClaimCodingService`, coder attestation |
| 014 | `phase10/014-claim-rules-validation` | #266 | `ClaimRulesValidationService` |
| 015 | `phase10/015-claim-review-release` | #267 | `ClaimReviewReleaseService`, maker-checker |
| 016 | `phase10/016-claim-submission-package` | #268 | `ClaimSubmissionPackageService` |
| 017 | `phase10/017-payer-acknowledgment` | #269 | `PayerAcknowledgmentService` |
| 018 | `phase10/018-claim-corrections-resubmission` | #270 | `ClaimRevisionService`, append-only |
| 019 | `phase10/019-adjudication-eob` | #271 | `ClaimAdjudicationEobService` |
| 020 | `phase10/020-denials-appeals` | #272 | `ClaimDenialAppealService` |
| 021 | `phase10/021-remittance-batches` | #273 | `PayerRemittanceBatchService`, `idempotencyKey` |
| 022 | `phase10/022-remittance-allocation` | #274 | `RemittanceAllocationService` |
| 023 | `phase10/023-ar-ledger-integration` | #275 | `ClaimArProjectionService` |
| 024 | `phase10/024-adjustments-writeoffs` | #276 | `ClaimAdjustmentWriteOffService`, maker-checker |
| 025 | `phase10/025-refunds-reversals` | #277 | `ClaimRefundReversalService`, maker-checker |
| 026 | `phase10/026-patient-statements` | #278 | `PatientStatementService` |
| 027 | `phase10/027-ar-aging-followups` | #279 | `ArAgingService` |
| 028 | `phase10/028-claims-followup-workflows` | #280 | `ClaimsFollowupTaskService` |
| 029 | `phase10/029-finance-notification-outbox` | #281 | `FinanceNotificationService`, `PhiRedactionUtil` |
| 030 | `phase10/030-claims-revenue-analytics` | #282 | `ClaimsAnalyticsController`, CSV escaping |
| 031 | `phase10/031-payer-interoperability-contracts` | #283 | `DisabledPayerInteroperabilityAdapter` |
| 032 | `phase10/032-insurance-admin-frontend` | #284 | `insuranceService.js`, `/insurance/admin` |
| 033 | `phase10/033-coverage-eligibility-frontend` | #285 | `/insurance/coverage` |
| 034 | `phase10/034-preauth-workbench-frontend` | #286 | `/insurance/preauth` |
| 035 | `phase10/035-claims-workbench-frontend` | #287 | `/insurance/claims` |
| 036 | `phase10/036-revenue-operations-frontend` | #288 | `/insurance/revenue` |
| 037 | `phase10/037-end-to-end-resilience-tests` | #289 | `Phase10ResilienceSecurityTest` |
| 038 | `phase10/038-final-verification-docs` | #290 | Final manifest & Feature 10 report |
