# Feature 11 Master Plan — Electronic Health Records, Clinical Documents & Interoperability

- **Base `origin/main` SHA**: `8435ad811e2090497cebd9b87bca74ae1f8bb181`
- **Increments**: `001`–`040` (40 sequential branches, all PRs `--base main`)
- **Clinical, Storage & Interoperability Boundaries**:
  - Longitudinal projections link to authoritative modules (no duplicate Patient master).
  - Signed clinical notes are immutable; addenda/retractions are append-only.
  - Private binary storage & malware scanner default to `NOT_CONFIGURED` fail-closed.
  - HL7 FHIR R4 (4.0.1) read-only projections & `Bundle.type=document` (`Composition` first); external exchange `NOT_CONFIGURED`.
  - `PhiRedactionUtil` outbox redaction; PDPA Act No. 9 of 2022 design reference.
