# Baseline Architecture — Feature 05 (PulseCare 2.0)

- **Backend**: Java 17, Spring Boot, Spring Security, MongoDB replica-set transactions (`MongoTransactionManager`, fail-closed).
- **Frontend**: Next.js 16 (App Router, Turbopack), React, Tailwind CSS.
- **Reuse**: Canonical `Patient`, `ClinicalEncounter`, `Admission`, `LabOrder`, `Medication`, `Billing`, `NotificationOutbox`, `PhiRedactionUtil`.
- **Time**: UTC `Instant` persisted; `Asia/Colombo` for local presentation.
- **Integrations**: External ambulance dispatch, live telemetry gateways, and national e-health reporting are NOT connected; manual entries are explicitly labeled `MANUAL_NOT_LIVE`.
