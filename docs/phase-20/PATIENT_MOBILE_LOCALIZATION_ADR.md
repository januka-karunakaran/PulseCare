# Architecture Decision Record: Feature 20 — Patient Mobile & Localization

- **Feature**: Feature 20 — Patient Mobile & Localization
- **Baseline `origin/main` SHA**: `6aa8765081afccf93926c1bc48dfca13b4f547f6`
- **Status**: Approved for 30-PR Sequential Implementation (`#716`–`#745`)

## 1. Existing Patient & Frontend Architecture Audited in `main`

| Component | Existing Path | Assessment & Extension Plan |
|---|---|---|
| Patient Routes | `frontend/app/patient/**`, `frontend/app/portal/**` | Existing pages use desktop-oriented `Sidebar` + `Topbar` + `app-container`. Need mobile-first responsive shell, drawer + bottom navigation, and touch-friendly (`>=44px`) targets without breaking desktop staff portals. |
| Auth & Session | `frontend/utils/auth.js`, `frontend/services/api.js`, `frontend/app/login/page.jsx`, `register/page.jsx`, `forgot-password/page.jsx` | Existing JWT + refresh flow in `api.js` and `auth.js`. Must preserve existing security model and never store clinical records in public/shared offline caches. |
| Appointments, Records, Meds | `appointmentService.js`, `prescriptionService.js`, `portalService.js`, `ehrService.js` | Reused directly as canonical APIs; no duplicate backend clinical models. |
| Notifications | `NotificationCenter.jsx`, `notificationService.js`, `reminderService.js` | Reused for patient notification center and reminder preferences; external push/SMS/email must clearly report `NOT_CONFIGURED` when unconfigured. |
| Localization | None in `frontend/package.json` | Introduce lightweight, zero-bloat centralized i18n architecture (`en`, `ta`, `si`) with React Context (`LocaleProvider`), fallback to `en`, missing-key detection, and `Intl.DateTimeFormat` / `Intl.NumberFormat` formatting. |
| PWA & Offline | None in `frontend/public/` or `frontend/app/layout.jsx` | Add `manifest.webmanifest`, versioned static-asset-only `sw.js` (explicitly bypassing `/api/**` and authenticated responses), and safe non-PHI offline preference/draft isolation. |
