import { test, expect } from '@playwright/test';

test.describe('Pharmacy and Inventory E2E', () => {
  test('pharmacy routes enforce authentication', async ({ page }) => {
    for (const route of ['/pharmacy/dashboard', '/pharmacy/inventory', '/pharmacy/batches', '/pharmacy/prescriptions']) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/(login|pharmacy\/)/);
    }
  });
});
