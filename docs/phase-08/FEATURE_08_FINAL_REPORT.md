# Feature 08 — Blood Bank & Transfusion Workflow Management Final Report

## 1. Clinical Safety & Operational Boundaries
- **Human-Governed Workflow**: No autonomous compatibility inference, no auto-release, no automated donor acceptance.
- **External NBTS/LIS**: `NOT_CONFIGURED_MANUAL_RECEIPT` by default.
- **Storage & Transport**: `MANUAL_NOT_LIVE` provenance enforced.
- **Fail-Closed Gates**: Unscreened units, failed bedside checklists, missing crossmatch attestations, and unapproved emergency releases are blocked.

## 2. Manual Sequential Merge Order
Merge PRs **#187 -> #188 -> ... -> #220** into `main` using **merge commits** (`--merge`), rechecking each subsequent PR after each merge.
