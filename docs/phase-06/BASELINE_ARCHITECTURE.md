# Baseline Architecture — Feature 06 (PulseCare 2.0)

- **Backend**: Java 17, Spring Boot, Spring Security, MongoDB replica-set transactions (`MongoTransactionManager`, fail-closed).
- **Frontend**: Next.js 16 (App Router, Turbopack), React, Tailwind CSS.
- **CI/CD**: Artifact-first `backend-tests` -> `backend/Dockerfile.ci-runtime` (zero Maven downloads in Docker).
- **Reuse**: Canonical `Patient`, `ClinicalEncounter`, `Admission`, `LabOrder`, `Billing`, `NotificationOutbox`, `PhiRedactionUtil`.
- **Time**: UTC `Instant` persisted; `Asia/Colombo` for local presentation.
