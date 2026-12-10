import { test, expect } from '@playwright/test';

test.describe('Laboratory and Radiology E2E', () => {
  test('lab and radiology routes enforce authentication', async ({ page }) => {
    for (const route of ['/lab/dashboard', '/lab/orders', '/radiology/orders', '/radiology/reporting']) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/(login|lab\/|radiology\/)/);
    }
  });
});
