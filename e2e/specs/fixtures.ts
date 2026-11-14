/**
 * @fileoverview Custom Playwright test fixtures providing pre-authenticated clinician browser sessions
 * against the canonical full-stack E2E environment (`E2E_BACKEND_URL`).
 */

import { test as base, type Page, expect } from "@playwright/test";

/**
 * Canonical FastAPI v1 base URL used for seeding users and clinical test resources.
 */
export const BACKEND_URL: string =
  process.env["E2E_BACKEND_URL"] ?? "http://127.0.0.1:8017/api/v1";

/**
 * Canonical FastAPI server origin (without `/api/v1`) used for health/root endpoint tests.
 */
export const BACKEND_ORIGIN: string =
  process.env["E2E_BACKEND_ORIGIN"] ?? "http://127.0.0.1:8017";

/**
 * Custom Playwright test fixtures extending the base test runner.
 */
export interface PulseFixtures {
  /** Pre-authenticated Playwright browser page navigated past the login screen. */
  loggedInPage: Page;
}

/**
 * Extended Playwright `test` instance providing the `loggedInPage` fixture.
 */
export const test = base.extend<PulseFixtures>({
  /**
   * Provisions a unique clinician account via the FastAPI registration endpoint and signs in via UI.
   *
   * @param context - Playwright fixture context containing `page` and `request`.
   * @param use - Playwright callback exposing the authenticated `Page` to the test body.
   */
  loggedInPage: async ({ page, request }, use) => {
    const uniqueId = Math.random().toString(36).substring(2, 9);
    const email = `user_${uniqueId}@hospital.com`;
    const password = "password123";

    const regRes = await request.post(`${BACKEND_URL}/auth/register`, {
      data: { email, password },
    });

    if (!regRes.ok()) {
      console.warn(
        `Seed registration returned HTTP ${String(regRes.status())}; proceeding with login.`,
      );
    }

    await page.addInitScript(() => {
      try {
        window.localStorage.setItem("pulse_onboarding_complete", "true");
      } catch {
        // Ignore storage errors in restricted browser contexts.
      }
    });

    await page.goto("/login");
    await page
      .getByTestId("input-email")
      .pressSequentially(email, { delay: 30 });
    await page
      .getByTestId("input-password")
      .pressSequentially(password, { delay: 30 });

    await expect(page.getByTestId("submit-btn")).toBeEnabled();
    await page.getByTestId("submit-btn").click();

    await expect(page).not.toHaveURL(/login/, { timeout: 15000 });
    await expect(
      page
        .locator("app-toolbar")
        .or(page.getByRole("heading", { name: "My Dashboards" }))
        .first(),
    ).toBeVisible({ timeout: 20000 });

    await use(page);
  },
});

export { expect } from "@playwright/test";
