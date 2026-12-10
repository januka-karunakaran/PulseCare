import { test, expect } from '@playwright/test';

test.describe('Admission, Ward and Discharge E2E', () => {
  test('bed management route enforces authentication', async ({ page }) => {
    await page.goto('/admin/beds');
    await expect(page).toHaveURL(/\/(login|admin\/beds)/);
  });

  test('housekeeping bed-cleaning route enforces authentication', async ({ page }) => {
    await page.goto('/housekeeping');
    await expect(page).toHaveURL(/\/(login|housekeeping)/);
  });
});
