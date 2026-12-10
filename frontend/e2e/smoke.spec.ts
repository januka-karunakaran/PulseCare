import { test, expect } from '@playwright/test';

test('login page renders sign-in form', async ({ page }) => {
  await page.goto('/login');
  await expect(page.locator('form')).toBeVisible();
});
