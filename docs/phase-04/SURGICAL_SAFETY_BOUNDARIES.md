# Surgical Safety Boundaries — Feature 04

1. **Human-Operated Clinical Workflow**: No AI-based clinical decisions, automated anesthetic dosing, consent validity determination, or autonomous discharge.
2. **Explicit Actor Attribution**: Every sign-off, checklist acknowledgment, count, and handoff requires an authenticated actor, role/assignment check, server UTC timestamp, and immutable audit log.
3. **WHO Three-Phase Checklist Principles**: Sign In (before anesthesia), Time Out (before incision), Sign Out (before theatre exit). Incomplete required items block progression at the backend service layer.
4. **Emergency Overrides**: Require distinct privileged authorization, documented reason, policy reference, and audit trail.
5. **PHI Protection**: Minimal identifiers on operational OR boards; `PhiRedactionUtil` applied to logs, outbox notifications, and exports.
