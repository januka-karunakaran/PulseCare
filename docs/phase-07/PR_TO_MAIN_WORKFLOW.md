# PR-to-Main Workflow — Feature 07

- Every branch `phase07/<nnn>-<slug>` branches from the pushed remote head of `phase07/<nnn-1>-...` (`001` branches from `origin/main`).
- Every PR targets `main` (`--base main`).
- Owner merges sequentially `001` -> `002` -> ... -> `030` using merge commits to preserve ancestry.
