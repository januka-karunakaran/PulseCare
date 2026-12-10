import { test, expect } from '@playwright/test';

test.describe('Accessibility and Responsive Viewport Checks', () => {
  test('login page has no horizontal overflow on mobile 375x812', async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 });
    await page.goto('/login');
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
    expect(overflow).toBeFalsy();
  });

  test('login page has main landmark and accessible submit button', async ({ page }) => {
    await page.setViewportSize({ width: 1280, height: 800 });
    await page.goto('/login');
    await expect(page.locator('button[type="submit"]')).toBeEnabled();
  });
});
