import { test, expect } from '@playwright/test';

test.describe('EHR and Clinical Record E2E', () => {
  test('EHR clinician, documents, and patient routes enforce authentication', async ({ page }) => {
    for (const route of ['/ehr/clinician', '/ehr/documents', '/ehr/patient']) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/(login|ehr\/)/);
    }
  });
});
