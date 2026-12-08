# Feature 10 Master Plan — Insurance, Claims & Revenue Cycle Management

- **Base `origin/main` SHA**: `bc223d45c3264b57b3e10afbc7d3f5abce031a6d`
- **Increments**: `001`–`038` (38 sequential branches, all PRs `--base main`)
- **Financial & Privacy Boundaries**:
  - `BigDecimal` arithmetic (`LKR` default), `idempotencyKey` on all mutating financial/claim operations.
  - Claims are receivable projections, not shadow ledgers.
  - Payer adapters default to `NOT_CONFIGURED`; estimates labeled `PROVISIONAL_NOT_GUARANTEED`.
  - `PhiRedactionUtil` outbox redaction; PDPA No. 9 of 2022 design reference (not legal certification).
