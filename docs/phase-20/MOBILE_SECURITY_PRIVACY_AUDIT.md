# Feature 20 — Patient Mobile & Localization Security & Privacy Audit

## 1. Service Worker & Offline Cache Isolation (`frontend/public/sw.js`)
- **Static-only caching**: `CACHE_NAME = "pulsecare-static-v1"` pre-caches only `/offline`, `/manifest.webmanifest`, `/icons/icon-192.svg`, and `/icons/icon-512.svg`.
- **Network-only API/PHI exclusion**: Requests matching `/api/`, `/auth/`, `/fhir/`, non-GET methods, or cross-origin URLs are strictly excluded from CacheStorage.
- **Offline Navigation**: Failed navigation requests serve `/offline` cleanly without exposing stale clinical views.

## 2. Client Storage & Draft Hygiene (`frontend/utils/safeOfflinePrefs.js`, `frontend/utils/auth.js`)
- **Non-PHI Preferences**: `pulsecare.preferences` and `pulsecare.locale` store only language (`en`, `ta`, `si`), reminder opt-in flag, and reduced-motion preference.
- **Session-Scoped Drafts**: `saveSessionDraft` uses `sessionStorage` (cleared on tab/browser close), binds keys to `userId`, enforces a 15-minute TTL, strips forbidden keys (`password`, `token`, `accessToken`, `refreshToken`, `otp`, `ssn`, `nic`, `diagnosis`, `prescription`, `labResult`, `clinicalNotes`, `medicalRecord`), and is purged on `clearSession()`.

## 3. Fail-Closed External Integrations
- **External SMS / Email Reminders** (`/patient/reminders`): Explicitly marked `NOT_CONFIGURED` unless provider credentials exist.
- **Web Push** (`frontend/utils/pushNotifications.js`): Requires explicit user gesture, remembers declined opt-in (`pulsecare.push.declined`), and fails closed as `NOT_CONFIGURED` when `NEXT_PUBLIC_VAPID_PUBLIC_KEY` is absent.
- **Radiology & Billing Portal** (`/portal/records`): Preserves `METADATA_ONLY_NO_PACS` and `Online Payment Gateway: NOT_CONFIGURED`.

## 4. Role & Access Boundaries
- Patient mobile routes (`/patient/dashboard`, `/patient/my-appointments`, `/patient/my-prescriptions`, `/patient/reminders`) remain wrapped in `ProtectedRoute allowedRoles={["PATIENT"]}`.
- `PatientMobileNav` checks `getRole()` and suppresses rendering for non-`PATIENT` roles.
