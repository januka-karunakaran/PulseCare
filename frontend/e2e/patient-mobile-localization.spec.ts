import { test, expect } from "@playwright/test";

test.describe("Feature 20 — Patient Mobile & Localization", () => {
  test("mobile login & offline routes render without horizontal overflow", async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 });

    await page.goto("/login");
    await expect(page.locator("#login-email")).toBeVisible();
    await expect(page.locator("#login-password")).toBeVisible();
    const loginOverflow = await page.evaluate(
      () => document.documentElement.scrollWidth > window.innerWidth
    );
    expect(loginOverflow).toBeFalsy();

    await page.goto("/offline");
    await expect(page.locator("#offline-heading")).toBeVisible();
    const offlineOverflow = await page.evaluate(
      () => document.documentElement.scrollWidth > window.innerWidth
    );
    expect(offlineOverflow).toBeFalsy();
  });

  test("portal records switches en -> ta -> si and persists across reload", async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 });
    await page.goto("/portal/records");

    const switcher = page.getByLabel("Select language").first();
    await expect(switcher).toBeVisible();

    await switcher.selectOption("ta");
    await expect(page.locator("html")).toHaveAttribute("lang", "ta");

    await switcher.selectOption("si");
    await expect(page.locator("html")).toHaveAttribute("lang", "si");

    await page.reload();
    await expect(page.locator("html")).toHaveAttribute("lang", "si");
  });

  test("desktop viewport renders records and manifest/service-worker assets", async ({ page, request }) => {
    await page.setViewportSize({ width: 1280, height: 800 });
    await page.goto("/portal/records");
    await expect(page.getByText("METADATA_ONLY_NO_PACS")).toBeVisible();
    await expect(page.getByText("NOT_CONFIGURED")).toBeVisible();

    const manifestRes = await request.get("/manifest.webmanifest");
    expect(manifestRes.status()).toBe(200);
    const swRes = await request.get("/sw.js");
    expect(swRes.status()).toBe(200);
  });
});
