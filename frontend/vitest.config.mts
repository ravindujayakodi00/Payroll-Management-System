import { defineConfig } from "vitest/config";

// Unit tests live next to the code in src/; browser (end-to-end) tests in e2e/ are run by Playwright.
export default defineConfig({
  test: {
    include: ["src/**/*.test.{ts,tsx}"],
  },
});
