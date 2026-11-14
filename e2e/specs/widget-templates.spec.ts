/**
 * @fileoverview End-to-end marketplace template widget creation wizard tests.
 */

import { test, expect } from "./fixtures";

test.describe("Widget Wizard - Template Flow", () => {
  test.beforeEach(async ({ loggedInPage }) => {
    await loggedInPage.goto("/");
    await loggedInPage.getByTestId("btn-create").click();

    const input = loggedInPage.getByTestId("input-name");
    const dashName = `Template Test ${String(Date.now())}`;
    await input.pressSequentially(dashName, { delay: 30 });
    await input.blur();

    const btnSubmit = loggedInPage.getByTestId("btn-submit");
    await expect(btnSubmit).toBeEnabled();
    await btnSubmit.click();

    await expect(loggedInPage).toHaveURL(/\/dashboard\//);
    await expect(loggedInPage.locator("app-toolbar")).toBeVisible();
    await expect(
      loggedInPage.locator("mat-dialog-container"),
    ).not.toBeVisible();
  });

  test("should provision a widget from a marketplace template", async ({
    loggedInPage,
  }) => {
    await loggedInPage.getByTestId("toggle-edit-mode").click();
    await loggedInPage.getByTestId("btn-add-widget").click();

    await expect(loggedInPage.locator("mat-spinner")).not.toBeVisible();
    await expect(loggedInPage.locator("app-widget-builder")).toBeVisible();

    const firstTemplate = loggedInPage
      .locator("app-widget-builder .template-card")
      .first();
    await expect(firstTemplate).toBeVisible();

    const templateTitle = await firstTemplate
      .locator(".template-title, .card-title, .font-medium")
      .first()
      .innerText();

    await firstTemplate.click({ force: true });
    await expect(firstTemplate).toHaveClass(/selected/, { timeout: 5000 });

    const nextBtn = loggedInPage.getByRole("button", {
      name: "Next: Configure",
    });
    await expect(nextBtn).toBeEnabled({ timeout: 5000 });
    await nextBtn.click({ force: true });

    const editor = loggedInPage.locator("app-widget-builder app-sql-builder");
    await expect(editor).toBeVisible({ timeout: 10000 });

    const runBtn = loggedInPage.getByRole("button", { name: "Run & Preview" });
    await expect(runBtn).toBeEnabled();
    await runBtn.click();

    const previewWidget = loggedInPage.locator("app-widget-builder app-widget");
    await expect(previewWidget).toBeVisible({ timeout: 20000 });

    const saveBtn = loggedInPage
      .getByRole("button", { name: "Add Widget" })
      .or(loggedInPage.getByRole("button", { name: "Save Widget" }));
    await expect(saveBtn).toBeVisible();
    await saveBtn.click();

    await expect(loggedInPage.locator("app-widget-builder")).not.toBeVisible();

    const dashboardWidget = loggedInPage.locator(
      "app-dashboard-layout .dashboard-grid app-widget",
    );
    await expect(dashboardWidget).toBeVisible();
    await expect(dashboardWidget).toContainText(templateTitle);
  });
});
