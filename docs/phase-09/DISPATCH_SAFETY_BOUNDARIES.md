# Dispatch & Clinical Safety Boundaries — Feature 09

1. **Human-Governed Dispatch**: No autonomous acuity scoring, no auto-dispatch, no auto-reroute.
2. **External 1990 Suwa Seriya**: External service; no impersonation or unconfigured external API calls.
3. **Location & Telemetry**: `MANUAL_NOT_LIVE` by default; no fake GPS or fabricated ETAs (`UNAVAILABLE_NOT_CONFIGURED`).
4. **Fail-Closed Readiness**: Expired/unverified crew credentials or defective/quarantined vehicles cannot be assigned.
5. **Privacy**: Patient IDOR protection and `PhiRedactionUtil` outbox redaction.
