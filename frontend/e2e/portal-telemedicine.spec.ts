import { test, expect } from '@playwright/test';

test.describe('Patient Portal and Telemedicine E2E', () => {
  test('portal and telemedicine routes enforce authentication', async ({ page }) => {
    for (const route of [
      '/portal',
      '/portal/records',
      '/portal/appointments',
      '/portal/telemedicine',
      '/portal/messages',
      '/portal/staff-telehealth',
    ]) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/(login|portal)/);
    }
  });
});
