# Feature 06 Final Report — Intensive Care Unit (ICU) & Critical Care Workflow Management

- **Baseline**: `origin/main` (`f14aff799bc235ba66dcd39fe2928938ae891c52`)
- **Total Increments**: 30 (`001`–`030`), stacked with `phase06/` prefix (PRs #122–#151).
- **Clinical Safety**: Human-operated workflows, `MANUAL_NOT_LIVE` observations & respiratory support, `NOT_VERIFIED` credential default, consent-verified family communications, `PhiRedactionUtil` outbox redaction, and 20-thread ICU bed concurrency test.
- **Manual Merge Order**: Merge PR #122 (`001`) -> ... -> #151 (`030`) sequentially (or open one cumulative PR from `phase06/030-icu-final-verification` -> `main` after verifying all CI checks pass). Never auto-merge.
