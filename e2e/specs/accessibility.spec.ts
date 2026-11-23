/**
 * @fileoverview Automated WCAG 2.0 / 2.1 / 2.2 Level A and AA accessibility verification suite
 * powered by Playwright and `@axe-core/playwright` across all live routes, themes, TV Kiosk mode, and modals.
 */

import { type Page } from "@playwright/test";
import AxeBuilder from "@axe-core/playwright";
import { test, expect } from "./fixtures";

/**
 * Executes an `@axe-core/playwright` WCAG 2.2 AA scan against `page` and asserts zero violations.
 *
 * @param page - Active Playwright page instance to audit.
 * @param contextName - Human-readable label identifying the route, theme, or modal under test.
 */
async function checkA11y(page: Page, contextName: string): Promise<void> {
  await page.waitForLoadState("domcontentloaded");
  await page.evaluate(() =>
    Promise.all(
      document
        .getAnimations()
        .filter((a) => a.effect?.getComputedTiming().iterations !== Infinity)
        .map((a) => a.finished.catch(() => undefined)),
    ),
  );

  const accessibilityScanResults = await new AxeBuilder({ page })
    .withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"])
    .analyze();

  if (accessibilityScanResults.violations.length > 0) {
    console.error(`
[${contextName}] Accessibility Violations:`);
    accessibilityScanResults.violations.forEach((violation) => {
      console.error(`- [${violation.id}] ${violation.help}`);
      console.error(`  Impact: ${String(violation.impact)}`);
      console.error(`  Nodes: ${String(violation.nodes.length)}`);
    });
  }

  expect(accessibilityScanResults.violations).toEqual([]);
}

test.describe("Accessibility Standards (WCAG 2.2 AA)", () => {
  test("Login Page should be accessible", async ({ page }) => {
    await page.goto("/login");
    await expect(page.locator("mat-card-title")).toBeVisible({
      timeout: 15000,
    });
    await checkA11y(page, "Login Page");
  });

  test("Register Page should be accessible", async ({ page }) => {
    await page.goto("/register");
    await expect(page.locator("mat-card-title")).toBeVisible({
      timeout: 15000,
    });
    await checkA11y(page, "Register Page");
  });

  test("Protected Views, Light/Dark/TV Modes, and Modal Dialogs should be accessible", async ({
    loggedInPage,
  }) => {
    test.setTimeout(150000);

    await test.step("Home Page (Light & Dark Mode)", async () => {
      await loggedInPage.goto("/");
      await expect(loggedInPage.locator("app-home")).toBeVisible({
        timeout: 30000,
      });
      await expect(loggedInPage.getByText("My Dashboards")).toBeVisible({
        timeout: 15000,
      });

      await checkA11y(loggedInPage, "Home Page (Light Mode)");

      const themeToggle = loggedInPage.getByTestId("theme-toggle");
      if (await themeToggle.isVisible()) {
        await themeToggle.click();
        await checkA11y(loggedInPage, "Home Page (Dark Mode)");
        await themeToggle.click();
      }
    });

    await test.step("Analytics & Alert Rules Pages", async () => {
      await loggedInPage.goto("/analytics");
      await expect(loggedInPage.locator("app-analytics")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(loggedInPage, "Analytics Page");

      await loggedInPage.goto("/analytics/alert-rules");
      await expect(loggedInPage.locator("app-alert-rules")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(loggedInPage, "Alert Rules Page");
    });

    await test.step("Benchmarks, Optimization & Chat Pages", async () => {
      await loggedInPage.goto("/benchmarks");
      await expect(loggedInPage.locator("app-benchmarks")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(loggedInPage, "Benchmarks Page");

      await loggedInPage.goto("/optimization");
      await expect(loggedInPage.locator("app-optimization")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(
        loggedInPage,
        "Hospital Operations Optimization Page (Use Case 1)",
      );

      await loggedInPage.getByTestId("tab-use-case-surgical").click();
      await checkA11y(
        loggedInPage,
        "Hospital Operations Optimization Page (Use Case 2)",
      );

      await loggedInPage.getByTestId("tab-use-case-staffing").click();
      await checkA11y(
        loggedInPage,
        "Hospital Operations Optimization Page (Use Case 3)",
      );

      await loggedInPage.getByTestId("btn-toggle-compendium").click();
      await expect(
        loggedInPage.locator("app-optimization-model-comparison"),
      ).toBeVisible({ timeout: 15000 });
      await checkA11y(
        loggedInPage,
        "Optimization Compendium & Federated ODML Panel",
      );

      await loggedInPage.getByTestId("btn-toggle-survey").click();
      await expect(
        loggedInPage.locator("app-optimization-survey-form"),
      ).toBeVisible({ timeout: 10000 });
      await checkA11y(loggedInPage, "Optimization Workflow UX Survey Panel");

      await loggedInPage.goto("/chat");
      await expect(loggedInPage.locator("app-chat-layout")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(loggedInPage, "Chat Page");
    });

    await test.step("Admin & User Management Pages", async () => {
      await loggedInPage.route("**/api/v1/auth/me", async (route) => {
        await route.fulfill({
          status: 200,
          contentType: "application/json",
          body: JSON.stringify({
            id: "00000000-0000-0000-0000-000000000001",
            email: "admin_a11y@hospital.org",
            is_active: true,
            is_admin: true,
            role: "SUPER_ADMIN",
          }),
        });
      });
      await loggedInPage.route("**/api/v1/admin/settings", async (route) => {
        await route.fulfill({
          status: 200,
          contentType: "application/json",
          body: JSON.stringify({
            api_keys: { openai: "sk-***" },
            visible_models: ["gpt-4o"],
            ollama_api_base: "http://localhost:11434",
          }),
        });
      });
      await loggedInPage.route("**/api/v1/admin/users**", async (route) => {
        await route.fulfill({
          status: 200,
          contentType: "application/json",
          body: JSON.stringify([
            {
              id: "00000000-0000-0000-0000-000000000001",
              email: "admin_a11y@hospital.org",
              full_name: "Dr. Admin",
              is_active: true,
              is_admin: true,
              role: "SUPER_ADMIN",
            },
            {
              id: "00000000-0000-0000-0000-000000000002",
              email: "nurse_a11y@hospital.org",
              full_name: "Charge Nurse",
              is_active: true,
              is_admin: false,
              role: "CLINICIAN",
            },
          ]),
        });
      });

      await loggedInPage.goto("/admin");
      await expect(loggedInPage.locator("app-admin")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(loggedInPage, "Admin Page");

      const diagBtn = loggedInPage.getByRole("button", {
        name: "Open Diagnostics",
      });
      if (await diagBtn.isVisible()) {
        await diagBtn.click();
        await expect(
          loggedInPage.locator("app-system-diagnostics-dialog"),
        ).toBeVisible({ timeout: 10000 });
        await checkA11y(loggedInPage, "System Diagnostics Dialog");
        await loggedInPage.keyboard.press("Escape");
      }

      await loggedInPage.goto("/admin/users");
      await expect(loggedInPage.locator("app-user-management")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(loggedInPage, "User Management Page");

      await loggedInPage.unroute("**/api/v1/auth/me");
      await loggedInPage.unroute("**/api/v1/admin/settings");
      await loggedInPage.unroute("**/api/v1/admin/users**");
    });

    await test.step("Dashboard Detail View, TV Kiosk Mode & Dialogs", async () => {
      await loggedInPage.goto("/");
      await expect(loggedInPage.locator("app-home")).toBeVisible();
      await expect(
        loggedInPage.locator("app-home").getByTestId("loading-state"),
      ).not.toBeVisible();

      const createBtn = loggedInPage.getByTestId("btn-create");
      await expect(createBtn).toBeVisible({ timeout: 15000 });
      await createBtn.click();

      await expect(
        loggedInPage.getByRole("heading", { name: "Create New Dashboard" }),
      ).toBeVisible({ timeout: 20000 });
      await checkA11y(loggedInPage, "Create New Dashboard Dialog");

      const inputName = loggedInPage.getByTestId("input-name");
      await inputName.click();
      await inputName.clear();
      await inputName.pressSequentially(`A11y Test ${String(Date.now())}`, {
        delay: 10,
      });
      await loggedInPage.getByTestId("btn-submit").click();

      await expect(loggedInPage).toHaveURL(/\/dashboard\//, { timeout: 15000 });
      await expect(loggedInPage.locator("app-toolbar")).toBeVisible({
        timeout: 15000,
      });
      await checkA11y(loggedInPage, "Dashboard Detail View");

      const tvToggle = loggedInPage.getByTestId("btn-tv-mode");
      if (await tvToggle.isVisible()) {
        await tvToggle.click();
        await checkA11y(loggedInPage, "Dashboard TV Kiosk Mode");
        await loggedInPage.keyboard.press("Escape");
      }

      const shareBtn = loggedInPage.getByTestId("btn-share-dashboard");
      if (await shareBtn.isVisible()) {
        await shareBtn.click();
        await expect(
          loggedInPage.locator("app-share-dashboard-dialog"),
        ).toBeVisible({ timeout: 10000 });
        await checkA11y(loggedInPage, "Share Dashboard Dialog");
        await loggedInPage.keyboard.press("Escape");
        await expect(
          loggedInPage.locator("app-share-dashboard-dialog"),
        ).toBeHidden({ timeout: 10000 });
      }

      const themeMenuBtn = loggedInPage.getByTestId("btn-theme-menu");
      if (await themeMenuBtn.isVisible()) {
        await themeMenuBtn.click();
        const openThemeDialogBtn = loggedInPage.getByTestId(
          "btn-open-theme-dialog",
        );
        if (await openThemeDialogBtn.isVisible()) {
          await openThemeDialogBtn.click();
          await expect(
            loggedInPage.locator("app-theme-color-picker-dialog"),
          ).toBeVisible({ timeout: 10000 });
          await checkA11y(loggedInPage, "Theme Color Picker Dialog");
          await loggedInPage.keyboard.press("Escape");
          await expect(
            loggedInPage.locator("app-theme-color-picker-dialog"),
          ).toBeHidden({ timeout: 10000 });
        }
      }
    });

    await test.step("Dashboard Edit Mode & Widget Builder Wizard", async () => {
      await loggedInPage.getByTestId("toggle-edit-mode").click();
      await checkA11y(loggedInPage, "Dashboard Edit Mode & Query Cart");

      await loggedInPage.getByTestId("btn-add-widget").click();
      await checkA11y(loggedInPage, "Widget Builder Template Marketplace");

      await loggedInPage.getByText("Custom Query").click();
      const sqlOption = loggedInPage
        .locator(".source-option")
        .filter({ hasText: "SQL Database" });
      await expect(sqlOption).toBeVisible();
      await sqlOption.click();

      await loggedInPage
        .getByRole("button", { name: "Next: Configure" })
        .click();

      const editor = loggedInPage.locator("app-widget-builder app-sql-builder");
      await expect(editor).toBeVisible({ timeout: 10000 });
      await expect(loggedInPage.locator(".cm-editor")).toBeVisible({
        timeout: 15000,
      });

      await checkA11y(loggedInPage, "Widget Builder SQL Editor Step");
    });
  });
});
