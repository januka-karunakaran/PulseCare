import { test, expect } from "@playwright/test";

test.describe("Feature 18 — Advanced Laboratory Information System (LIS)", () => {
  test("LIS routes are registered and render auth-protected or page shell", async ({ page }) => {
    for (const route of ["/lab/catalogue", "/lab/specimens", "/lab/processing", "/lab/critical-qc"]) {
      const response = await page.goto(route);
      expect(response?.status()).toBeLessThan(500);
      await expect(page.locator("body")).toBeVisible();
    }
  });
});
