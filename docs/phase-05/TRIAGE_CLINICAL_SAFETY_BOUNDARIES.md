# Triage & Acute Care Clinical Safety Boundaries — Feature 05

1. **Human-Led Triage**: Triage categories are assigned and signed only by authorized clinicians; no automated AI triage scoring or auto-downgrade.
2. **Explicit Actor Attribution**: Every triage, re-triage, vital entry, critical result acknowledgment, MAR administration, and disposition requires authenticated actor identity, role check, and server UTC timestamp.
3. **No Fabricated Telemetry**: Vitals without a verified device gateway are labeled `MANUAL_NOT_LIVE`.
4. **PHI Protection**: Operational ED queue boards expose minimal identifiers; `PhiRedactionUtil` applied to outbox notifications, logs, and exports.
