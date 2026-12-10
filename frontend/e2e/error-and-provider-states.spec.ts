import { test, expect } from '@playwright/test';

test.describe('Error and Provider-Unavailable States', () => {
  test('unknown route renders 404 not-found cleanly without 500 error', async ({ page }) => {
    const response = await page.goto('/nonexistent-pulsecare-route-xyz');
    expect(response?.status() ?? 404).toBe(404);
  });
});
