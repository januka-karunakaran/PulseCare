# Feature 20 — Patient Mobile & Localization: Execution Manifest

- **Starting `origin/main` SHA**: `6aa8765081afccf93926c1bc48dfca13b4f547f6`
- **Main CI Run at Baseline**: `52285349759` (`success`)
- **Total Sequential Increments**: 30 (`#716`–`#745`), all targeting `main`
- **Auto-merge**: Never enabled; manual sequential merge order `#716 -> #717 -> ... -> #745`

## Increment Index

| # | Branch | PR | Scope |
|---|---|---|---|
| 01 | `feature/20-01-mobile-architecture-audit` | #716 | Architecture ADR & Execution Manifest |
| 02 | `feature/20-02-mobile-design-foundation` | #717 | Mobile touch/safe-area CSS tokens & `MobilePrimitives.jsx` |
| 03 | `feature/20-03-responsive-patient-shell` | #718 | `PatientAppShell.jsx` responsive header, drawer & skip link |
| 04 | `feature/20-04-mobile-navigation` | #719 | `PatientMobileNav.jsx` bottom nav + `Sidebar.jsx` patient links |
| 05 | `feature/20-05-mobile-authentication` | #720 | Mobile-responsive `login`, `register`, `forgot-password` + session-expired notice |
| 06 | `feature/20-06-mobile-patient-dashboard` | #721 | `/patient/dashboard` upgraded to `PatientAppShell` & quick actions |
| 07 | `feature/20-07-appointment-mobile-view` | #722 | `/patient/my-appointments` upgraded for mobile & accessible filters |
| 08 | `feature/20-08-medical-records-mobile-view` | #723 | `/portal/records` upgraded with category filters & fail-closed notices |
| 09 | `feature/20-09-medication-mobile-view` | #724 | `/patient/my-prescriptions` upgraded with Current vs Historical tabs |
| 10 | `feature/20-10-mobile-profile-preferences` | #725 | `/profile` upgraded with non-PHI language/reminder/motion prefs |
| 11 | `feature/20-11-i18n-architecture` | #726 | `frontend/i18n/index.js`, `LocaleContext.jsx`, wired in `layout.jsx` |
| 12 | `feature/20-12-english-locale` | #727 | Complete `frontend/i18n/en.json` dictionary |
| 13 | `feature/20-13-tamil-locale` | #728 | Complete `frontend/i18n/ta.json` Tamil Unicode dictionary |
| 14 | `feature/20-14-sinhala-locale` | #729 | Complete `frontend/i18n/si.json` Sinhala Unicode dictionary |
| 15 | `feature/20-15-language-switcher` | #730 | `LanguageSwitcher.jsx` wired into `PatientAppShell` & `PatientMobileNav` |
| 16 | `feature/20-16-locale-formatting` | #731 | `frontend/i18n/formatters.js` (`Intl` date/time/number/LKR & unit preservation) |
| 17 | `feature/20-17-pwa-manifest-icons` | #732 | `manifest.webmanifest`, SVG icons (`192`, `512`), `viewport` metadata |
| 18 | `feature/20-18-service-worker-static-cache` | #733 | Static-only `sw.js` (excludes `/api/**`, `/auth/**`, `/fhir/**`) & register |
| 19 | `feature/20-19-offline-fallback-status` | #734 | `ConnectionStatusBanner.jsx` & `/offline` fallback page |
| 20 | `feature/20-20-safe-offline-preferences` | #735 | `safeOfflinePrefs.js` + `clearAllSessionDrafts()` on logout |
| 21 | `feature/20-21-mobile-notification-center` | #736 | Mobile-bounded `NotificationCenter.jsx` in `PatientAppShell` |
| 22 | `feature/20-22-reminder-preferences-fail-closed` | #737 | `/patient/reminders` mobile upgrade + `NOT_CONFIGURED` SMS/Email banner |
| 23 | `feature/20-23-push-notification-foundation` | #738 | `pushNotifications.js` & `PushOptInCard.jsx` (`NOT_CONFIGURED` VAPID) |
| 24 | `feature/20-24-wcag-accessibility-audit` | #739 | WCAG 2.2 AA `:focus-visible`, `[aria-invalid]`, drawer `Escape` close |
| 25 | `feature/20-25-tamil-sinhala-typography` | #740 | `html[lang=ta]` / `html[lang=si]` font stacks, line-height & wrapping |
| 26 | `feature/20-26-mobile-form-resilience` | #741 | `FormValidationSummary.jsx`, `useUnsavedChangesWarning`, `useSingleSubmit` |
| 27 | `feature/20-27-mobile-security-privacy-audit` | #742 | `docs/phase-20/MOBILE_SECURITY_PRIVACY_AUDIT.md` |
| 28 | `feature/20-28-localization-mobile-unit-tests` | #743 | `frontend/tests/phase20.mobile-i18n.test.mjs` (5/5 passing) |
| 29 | `feature/20-29-mobile-e2e-tests` | #744 | `frontend/e2e/patient-mobile-localization.spec.ts` |
| 30 | `feature/20-30-final-verification-docs` | #745 | Final verification report & updated manifest |
