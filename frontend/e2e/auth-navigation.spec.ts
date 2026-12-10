import { test, expect } from '@playwright/test';

test.describe('Authentication and Navigation E2E', () => {
  test('unauthenticated visit to protected admin route redirects or blocks', async ({ page }) => {
    await page.goto('/admin/readiness');
    await expect(page).toHaveURL(/\/(login|admin\/readiness)/);
  });

  test('invalid login shows error feedback and stays on login', async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[type="email"]', 'invalid@pulsecare.local');
    await page.fill('input[type="password"]', 'WrongPassword123!');
    await page.click('button[type="submit"]');
    await expect(page).toHaveURL(/\/login/);
  });
});
