import { expect, test } from "@playwright/test";

test("home page loads and shows the app name", async ({ page }) => {
  await page.goto("/");

  await expect(page.getByRole("heading", { level: 1, name: "Payroll" })).toBeVisible();
});

test("security headers are present", async ({ request }) => {
  const response = await request.get("/");

  expect(response.status()).toBe(200);
  // Baseline only for now; CSP/HSTS/frame-ancestors are added with the BFF in Sprint 0 (B3).
  expect(response.headers()["x-powered-by"]).toBeUndefined();
});
