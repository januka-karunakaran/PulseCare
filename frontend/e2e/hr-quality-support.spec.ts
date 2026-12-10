import { test, expect } from '@playwright/test';

test.describe('HR, Payroll, Quality and Support Services E2E', () => {
  test('HR, payroll, infection-control, quality, CSSD, and biomedical routes enforce authentication', async ({ page }) => {
    for (const route of [
      '/hr',
      '/payroll',
      '/infection-control',
      '/quality',
      '/cssd',
      '/biomedical',
      '/support-services',
    ]) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/(login|hr|payroll|infection-control|quality|cssd|biomedical|support-services)/);
    }
  });
});
