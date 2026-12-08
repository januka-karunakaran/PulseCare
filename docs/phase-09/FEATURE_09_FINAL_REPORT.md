# Feature 09 — Ambulance, Emergency Transport & Dispatch Management Final Report

## 1. Operational & Clinical Safety Boundaries
- **Human-Governed Dispatch**: No autonomous acuity scoring, no auto-dispatch, no auto-reroute.
- **External 1990 Suwa Seriya**: `NOT_CONNECTED`; institutional fleet coordination only.
- **Location & ETA**: `MANUAL_NOT_LIVE` and `UNAVAILABLE_NOT_CONFIGURED` by default.
- **Fail-Closed Gates**: Unverified crew, defective vehicles, missing consent/approvals, orderless transit meds, and un-decontaminated vehicles are blocked.

## 2. Manual Sequential Merge Order
Merge PRs **#221 -> #222 -> ... -> #252** into `main` using **merge commits** (`--merge`), rechecking each subsequent PR after each merge.
