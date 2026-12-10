import { test, expect } from '@playwright/test';

const CRITICAL_ROUTES = [
  '/',
  '/login',
  '/admin/readiness',
  '/ed/triage',
  '/icu/operations',
  '/or/admin',
  '/blood-bank/admin',
  '/transport/dispatch',
  '/insurance/claims',
  '/ehr/clinician',
  '/portal',
  '/hr',
  '/finance',
  '/infection-control',
];

test.describe('Frontend Route Runtime Audit', () => {
  for (const route of CRITICAL_ROUTES) {
    test(`route ${route} does not return 5xx`, async ({ page }) => {
      const response = await page.goto(route);
      expect(response?.status() ?? 200).toBeLessThan(500);
    });
  }
});
