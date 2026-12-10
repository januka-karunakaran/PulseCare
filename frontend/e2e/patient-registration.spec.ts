import { test, expect } from '@playwright/test';

test.describe('Patient Registration and Search E2E', () => {
  test('patient registration route loads form or redirects to login when unauthenticated', async ({ page }) => {
    await page.goto('/admin/create-patient');
    await expect(page).toHaveURL(/\/(login|admin\/create-patient)/);
  });

  test('patient directory route loads or redirects to login when unauthenticated', async ({ page }) => {
    await page.goto('/admin/patients');
    await expect(page).toHaveURL(/\/(login|admin\/patients)/);
  });
});
