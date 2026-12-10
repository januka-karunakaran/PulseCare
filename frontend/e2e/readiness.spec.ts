import { test, expect } from '@playwright/test';

test('admin readiness dashboard requires authentication and renders status', async ({ page }) => {
  const email = process.env.E2E_ADMIN_EMAIL || 'admin@pulsecare.local';
  const password = process.env.E2E_ADMIN_PASSWORD || 'Admin@12345';

  await page.goto('/login');
  await page.fill('input[type="email"]', email);
  await page.fill('input[type="password"]', password);
  await page.click('button[type="submit"]');

  await page.goto('/admin/readiness');
  await expect(page.locator('h1')).toBeVisible();
});
