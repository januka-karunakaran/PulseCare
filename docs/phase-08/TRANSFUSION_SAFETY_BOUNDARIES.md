# Transfusion Safety Boundaries — Feature 08

1. **Human-Governed Clinical Decisions**: No autonomous compatibility calculation, no auto-release, no automated donor acceptance.
2. **Fail-Closed Policy Gates**: Missing or unapproved institutional policies block safety-critical transitions.
3. **Storage & Transport**: `MANUAL_NOT_LIVE` unless a validated integration is configured.
4. **External NBTS/LIS**: `NOT_CONFIGURED` by default; no fabricated live NBTS API.
5. **Donor & Infection Confidentiality**: Elevated RBAC; no sensitive donor/TTI details in notifications, logs, or analytics.
