# Phase 05 Execution Manifest

- **Baseline `origin/main` SHA**: `fe366a17b7e3174e144f0de773e7c2a92e909d4e`

| Inc | Branch | Base | PR |
|---|---|---|---|
| 001 | `phase05/001-baseline-contracts-ci` | `main` | #91 |
| 002 | `phase05/002-ed-visit-domain` | `phase05/001-baseline-contracts-ci` | #92 |
| 003 | `phase05/003-ed-intake-registration` | `phase05/002-ed-visit-domain` | #93 |
| 004 | `phase05/004-clinician-triage` | `phase05/003-ed-intake-registration` | #94 |
| 005 | `phase05/005-retriage-audit` | `phase05/004-clinician-triage` | #95 |
| 006 | `phase05/006-ed-zones-bays` | `phase05/005-retriage-audit` | #96 |
| 007 | `phase05/007-bay-occupancy-transfers` | `phase05/006-ed-zones-bays` | #97 |
| 008 | `phase05/008-ed-queues-priority-display` | `phase05/007-bay-occupancy-transfers` | #98 |
| 009 | `phase05/009-ed-assessment-notes` | `phase05/008-ed-queues-priority-display` | #99 |
| 010 | `phase05/010-observations-vitals` | `phase05/009-ed-assessment-notes` | #100 |
| 011 | `phase05/011-ed-diagnostics-orders` | `phase05/010-observations-vitals` | #101 |
| 012 | `phase05/012-results-acknowledgment` | `phase05/011-ed-diagnostics-orders` | #102 |
| 013 | `phase05/013-ed-medication-orders` | `phase05/012-results-acknowledgment` | #103 |
| 014 | `phase05/014-medication-administration` | `phase05/013-ed-medication-orders` | #104 |
| 015 | `phase05/015-consults-referrals` | `phase05/014-medication-administration` | #105 |
| 016 | `phase05/016-ambulance-handoffs` | `phase05/015-consults-referrals` | #106 |
| 017 | `phase05/017-escalation-alerts` | `phase05/016-ambulance-handoffs` | #107 |
| 018 | `phase05/018-disposition-admission-transfer` | `phase05/017-escalation-alerts` | #108 |
| 019 | `phase05/019-departure-exceptions` | `phase05/018-disposition-admission-transfer` | #109 |
| 020 | `phase05/020-ed-billing` | `phase05/019-departure-exceptions` | #110 |
| 021 | `phase05/021-outbox-notifications` | `phase05/020-ed-billing` | #111 |
| 022 | `phase05/022-ed-analytics-reports` | `phase05/021-outbox-notifications` | #112 |
| 023 | `phase05/023-ed-admin-frontend` | `phase05/022-ed-analytics-reports` | #113 |
| 024 | `phase05/024-ed-triage-frontend` | `phase05/023-ed-admin-frontend` | #114 |
| 025 | `phase05/025-ed-clinician-frontend` | `phase05/024-ed-triage-frontend` | #115 |
| 026 | `phase05/026-ed-flow-disposition-frontend` | `phase05/025-ed-clinician-frontend` | #116 |
| 027 | `phase05/027-security-resilience` | `phase05/026-ed-flow-disposition-frontend` | #117 |
| 028 | `phase05/028-final-regression-release-review` | `phase05/027-security-resilience` | #118 |
