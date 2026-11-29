# PulseCare 2.0 — Stacked Pull Request Workflow Guide

## 1. Overview & Strategy
Phase 03 is developed and published as a chain of small, focused, sequential stacked pull requests. Rather than submitting a monolithic pull request or waiting for manual merges between increments, work proceeds continuously:
- **Increment 001** branches from `origin/main` and targets `main`.
- **Increment N (where N > 1)** branches from the pushed HEAD of **Increment N-1** and targets `phase03/...` (the branch of Increment N-1).
- **No Pull Request is Auto-Merged.** All PRs remain open in sequence until the user reviews and merges them in order.

```mermaid
gitGraph
   commit id: "origin/main (ae03252)"
   branch phase03/001-ci-stack-foundation
   checkout phase03/001-ci-stack-foundation
   commit id: "001: CI Stack Foundation"
   branch phase03/002-supplier-domain-api
   checkout phase03/002-supplier-domain-api
   commit id: "002: Supplier Domain & API"
   branch phase03/003-purchase-requisitions
   checkout phase03/003-purchase-requisitions
   commit id: "003: Purchase Requisitions"
```

---

## 2. CI/CD Integration for Stacked Branches
The unified GitHub Actions workflow `.github/workflows/ci.yml` evaluates all pull requests targeting `main` and any branch matching `phase03/**`:
```yaml
on:
  pull_request:
    branches: [ main, 'phase03/**' ]
```
This guarantees that:
1. Every child PR executes the full quality pipeline (`backend-tests`, `frontend-checks`, `container-validation`) against its parent branch.
2. Incomplete or breaking changes are detected before proceeding down the stack.
3. Production image publishing (`publish-images`) remains restricted strictly to pushes on `main`.

---

## 3. Rules for Stack Execution
1. **Never Branch from `main` for Dependent Work:** Always branch from the pushed HEAD of the immediate predecessor branch.
2. **Never Auto-Merge:** Automated agents must never call merge or squash-merge endpoints.
3. **Additive History:** If CI or review requires a correction on branch N, apply a focused follow-up commit on branch N. Never rebase or rewrite pushed history of branches that have child branches.
4. **Execution Manifest:** Keep `docs/phase-03/PHASE_03_EXECUTION_MANIFEST.md` continuously updated with branch names, commit SHAs, PR links, and CI status.

---

## 4. Manual Merge & Retargeting Sequence for the User
When all Phase 03 stacked PRs are delivered and verified green, the user/maintainer executes the final manual merge in strict ascending order:

1. **Review & Merge PR 1 (`phase03/001-...` -> `main`):**
   - Verify all checks pass.
   - Merge PR 1 into `main` via GitHub UI.
2. **Retarget & Merge PR 2 (`phase03/002-...` -> `main`):**
   - If GitHub does not automatically retarget PR 2's base to `main`, change PR 2's base branch to `main` via the GitHub PR settings.
   - Inspect the diff to confirm it contains only PR 2's changes.
   - Merge PR 2 into `main`.
3. **Repeat for PR 3 through PR N:**
   - Retarget base to `main` -> Inspect diff -> Confirm CI green -> Merge.
4. **Clean up Feature Branches:** Delete remote `phase03/*` branches only after all PRs have been safely merged into `main`.
