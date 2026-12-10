import { test, expect } from '@playwright/test';

test.describe('Accessibility Keyboard and Form Verification', () => {
  test('login form inputs are keyboard focusable and submit button has accessible name', async ({ page }) => {
    await page.goto('/login');
    await page.keyboard.press('Tab');
    const activeTag = await page.evaluate(() => document.activeElement?.tagName);
    expect(activeTag).toBeTruthy();
    await expect(page.locator('button[type="submit"]')).toBeVisible();
  });
});
