# Baseline & Integration Gate — Feature 07

- **Verified `origin/main` SHA**: `c7cbb58296175ef412f8a8c98cca34201d1b78ad`
- **Feature 06 Gate**: `git diff --stat origin/main origin/phase06/030-icu-final-verification` = 0 differences (all 30 Feature 06 increments present in `main`).
- **CI/CD Architecture**: Artifact-first `backend-tests` -> `backend/Dockerfile.ci-runtime` (zero Maven downloads in Docker).
- **PACS Integration Status**: NOT CONFIGURED (metadata-only mode with feature-flagged DICOMweb adapter contracts).
