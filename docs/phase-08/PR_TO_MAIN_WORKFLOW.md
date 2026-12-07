# PR-to-Main Workflow — Feature 08

- Increment `001` branches from `origin/main` (`66ac82c6a81d118911b69ca4e9a6502470cfd878`).
- Each increment `N > 001` branches from the pushed HEAD of `N - 1`.
- Every PR targets `--base main`.
- Manual merge order: `001 -> 002 -> ... -> 034` using merge commits.
