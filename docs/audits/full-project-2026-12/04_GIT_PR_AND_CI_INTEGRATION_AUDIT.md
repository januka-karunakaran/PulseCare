# 04 — Git, PR & CI Integration Audit

- **`origin/main` SHA**: `2777be0951adb4eed896f073cdd2ef0173bdaa98`
- **PR Totals**: `185` `MERGED`, `0` `OPEN`, `0` `CLOSED_UNMERGED`
- **Latest `main` CI Run**: [47819434268](https://github.com/januka-karunakaran/PulseCare/actions/runs/47819434268) (`completed` / `success`)
- **Feature 06 (PRs #122–#151)**: 30/30 `MERGED` and verified on `main`.
- **Feature 07 (PRs #155–#184)**: 30/30 `MERGED` into `main` (`--base main`), all latest-head CI checks (`backend-tests`, `frontend-checks`, `container-validation`) passed.
- **Artifact-First CI/CD**: `.github/workflows/ci.yml` builds the backend JAR in `backend-tests` and packages `backend/Dockerfile.ci-runtime` in `container-validation`, avoiding `mvn dependency:go-offline` inside Docker.
