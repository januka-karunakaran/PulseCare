# Critical Care Safety Boundaries — Feature 06

1. **Human-Operated Clinical Workflow**: No autonomous medical decisions, ventilator control, automated dosing, or auto-discharge.
2. **No Fabricated Telemetry**: Observations and respiratory/device entries without a verified gateway are labeled `MANUAL_NOT_LIVE`.
3. **Explicit Actor Attribution**: Every referral acceptance, observation, checklist attestation, rapid response, and transfer requires authenticated actor identity, role check, and server UTC timestamp.
4. **PHI Protection**: `PhiRedactionUtil` applied to outbox notifications, logs, and exports; consent-aware family updates.
