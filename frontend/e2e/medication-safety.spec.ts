import { test, expect } from '@playwright/test';

const MED_SAFETY_ROUTES = ['/medication-safety', '/medication-safety/review'];

test.describe('Medication Safety Frontend Routes', () => {
  for (const route of MED_SAFETY_ROUTES) {
    test(`route ${route} renders cleanly without 5xx`, async ({ page }) => {
      const response = await page.goto(route);
      expect(response?.status() ?? 200).toBeLessThan(500);
    });
  }
});
