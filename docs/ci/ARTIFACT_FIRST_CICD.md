# Artifact-First CI/CD Architecture

## Root Cause Eliminated
Previously, `container-validation` and `publish-images` built `backend/Dockerfile`, which ran `mvn -B dependency:go-offline` and `mvn -B package -DskipTests` in a cold Docker container. Concurrent PRs triggered repeated Maven Central downloads, causing **HTTP 429 (Too Many Requests)** failures.

## New Artifact-First Architecture
1. **`backend-tests`**: Runs `mvn -B test` and `mvn -B package -DskipTests` with `actions/setup-java@v4` (`cache: 'maven'`), selects the single executable JAR (excluding `original-*.jar`, `*-sources.jar`, `*-tests.jar`), records its SHA-256, and uploads it as `backend-runtime-jar-${{ github.sha }}`.
2. **`container-validation`**: Downloads `backend-runtime-jar-${{ github.sha }}` (fail-closed if missing/empty) and builds `backend/Dockerfile.ci-runtime` (JRE 17 only, **zero** Maven commands).
3. **`publish-images`**: Restricted to `push` on `main`, downloads the same verified artifact, and builds/pushes `backend/Dockerfile.ci-runtime`.
4. **Local Standalone Docker Build**: `backend/Dockerfile` remains unchanged for local `docker build ./backend` usage.
