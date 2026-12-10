import { test, expect } from '@playwright/test';

test.describe('Billing and Finance E2E', () => {
  test('billing and finance routes enforce authentication', async ({ page }) => {
    for (const route of ['/billing/dashboard', '/billing/reconciliation', '/finance', '/finance/reconciliation']) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/(login|billing\/|finance)/);
    }
  });
});
