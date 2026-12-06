# Stacked PR Workflow — Feature 04

- Each increment `001`–`027` has its own branch (`phase04/<nnn>-<slug>`), one focused commit, and one PR targeting its immediate predecessor (`001` targets `main`).
- Never auto-merge. Never push directly to `main`.
- Merge order after review: `001` -> `002` -> ... -> `027`.
