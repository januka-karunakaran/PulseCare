import { test, expect } from '@playwright/test';

const CDSS_ROUTES = [
  '/cdss',
  '/cdss/observations',
  '/cdss/news2',
  '/cdss/alerts',
  '/cdss/escalations',
  '/cdss/governance',
];

test.describe('CDSS Frontend Routes', () => {
  for (const route of CDSS_ROUTES) {
    test(`CDSS route ${route} renders cleanly without 5xx`, async ({ page }) => {
      const response = await page.goto(route);
      expect(response?.status() ?? 200).toBeLessThan(500);
    });
  }
});
