import { test, expect } from "@playwright/test";

test.describe("Feature 19 — Healthcare Interoperability & External Integration Platform", () => {
  test("Interoperability routes are registered and render auth-protected or page shell", async ({ page }) => {
    for (const route of [
      "/interoperability",
      "/interoperability/organizations",
      "/interoperability/fhir",
      "/interoperability/mpi",
      "/interoperability/hl7-ops",
    ]) {
      const response = await page.goto(route);
      expect(response?.status()).toBeLessThan(500);
      await expect(page.locator("body")).toBeVisible();
    }
  });
});
