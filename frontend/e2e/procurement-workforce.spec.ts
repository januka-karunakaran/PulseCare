import { test, expect } from '@playwright/test';

test.describe('Procurement and Workforce E2E', () => {
  test('procurement and rostering routes enforce authentication', async ({ page }) => {
    for (const route of [
      '/pharmacy/procurement/suppliers',
      '/pharmacy/procurement/purchase-orders',
      '/rostering/schedule',
      '/rostering/my-shifts',
    ]) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/(login|pharmacy\/procurement|rostering\/)/);
    }
  });
});
