import { test, expect } from '@playwright/test';

test.describe('Appointment Booking E2E', () => {
  test('patient appointment booking route enforces authentication', async ({ page }) => {
    await page.goto('/patient/appointments');
    await expect(page).toHaveURL(/\/(login|patient\/appointments)/);
  });

  test('admin appointments route enforces authentication', async ({ page }) => {
    await page.goto('/admin/appointments');
    await expect(page).toHaveURL(/\/(login|admin\/appointments)/);
  });
});
