# Feature 10 — Insurance, Claims & Revenue Cycle Management Final Report

## 1. Financial, Clinical & Privacy Boundaries
- **Authoritative Ledger**: Claims are receivable projections; `Invoice` remains the financial source of truth (`BigDecimal`, `LKR` default).
- **External Payer APIs**: `NOT_CONFIGURED` by default; submissions are `EXPORTED_FOR_MANUAL_SUBMISSION`.
- **Estimates**: Labeled `PROVISIONAL_NOT_GUARANTEED`; eligibility defaults to `UNKNOWN`.
- **Segregation of Duties**: Maker-checker enforced on claim release, write-offs/adjustments, and refunds.
- **Privacy**: Patient IDOR guards, `PhiRedactionUtil` outbox redaction, and CSV formula-injection escaping.

## 2. Manual Sequential Merge Order
Merge PRs **#253 -> #254 -> ... -> #290** into `main` using **merge commits** (`--merge`), rechecking each subsequent PR after each merge.
