/**
 * @fileoverview End-to-end custom SQL widget creation wizard tests verifying CodeMirror query authoring,
 * DuckDB preview execution, and Metric Card visualization persistence.
 */

import { test, expect } from "./fixtures";

test.describe("Widget Wizard - Custom SQL Flow", () => {
  test.beforeEach(async ({ loggedInPage }) => {
    await loggedInPage.goto("/");
    await loggedInPage.getByTestId("btn-create").click();

    const input = loggedInPage.getByTestId("input-name");
    const dashName = `Auto Test ${String(Date.now())}`;
    await input.click();
    await input.clear();
    await input.pressSequentially(dashName, { delay: 10 });
    await expect(input).toHaveValue(dashName);

    const submitBtn = loggedInPage.getByTestId("btn-submit");
    await expect(submitBtn).toBeEnabled();
    await submitBtn.click();

    await expect(loggedInPage).toHaveURL(/\/dashboard\//);
    await expect(loggedInPage.locator("app-toolbar")).toBeVisible();
  });

  test("should create Custom SQL widget without getting stuck on configuration step", async ({
    loggedInPage,
  }) => {
    await loggedInPage.getByTestId("toggle-edit-mode").click();
    await loggedInPage.getByTestId("btn-add-widget").click();
    await loggedInPage.getByText("Custom Query").click();

    const sqlOption = loggedInPage
      .locator(".source-option")
      .filter({ hasText: "SQL Database" });
    await expect(sqlOption).toBeVisible();
    await sqlOption.click();

    await loggedInPage.getByRole("button", { name: "Next: Configure" }).click();

    const editor = loggedInPage.locator("app-widget-builder app-sql-builder");
    await expect(editor).toBeVisible({ timeout: 10000 });

    await editor.locator(".cm-content").fill("SELECT 100 as Value");
    await loggedInPage.getByRole("button", { name: "Run Query" }).click();

    await expect(
      loggedInPage.locator("app-sql-builder .result-container viz-table"),
    ).toBeVisible({ timeout: 15000 });

    await loggedInPage.getByRole("button", { name: "Next: Visualize" }).click();

    const metricCardOption = loggedInPage
      .locator(".viz-option")
      .filter({ hasText: "Metric Card" });
    await expect(metricCardOption).toBeVisible();
    await metricCardOption.click();

    await loggedInPage.getByRole("button", { name: "Save Widget" }).click();
    await expect(loggedInPage.locator("app-widget-builder")).not.toBeVisible();

    const widget = loggedInPage.locator("app-widget");
    await expect(widget).toBeVisible();
    await expect(widget).toContainText("Value");
  });
});
