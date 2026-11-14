/**
 * @fileoverview End-to-end HTTP API widget creation wizard tests verifying endpoint configuration,
 * live preview execution, and dashboard persistence.
 */

import { BACKEND_ORIGIN, test, expect } from "./fixtures";

test.describe("Widget Wizard - HTTP Flow", () => {
  test.beforeEach(async ({ loggedInPage }) => {
    await loggedInPage.goto("/");
    await loggedInPage.getByTestId("btn-create").click();

    const input = loggedInPage.getByTestId("input-name");
    const dashName = `HTTP Test ${String(Date.now())}`;
    await input.pressSequentially(dashName, { delay: 30 });
    await input.blur();

    const submitBtn = loggedInPage.getByTestId("btn-submit");
    await expect(submitBtn).toBeEnabled();
    await submitBtn.click();

    await expect(loggedInPage).toHaveURL(/\/dashboard\//);
    await expect(loggedInPage.locator("app-toolbar")).toBeVisible();
  });

  test("should create HTTP API widget successfully", async ({
    loggedInPage,
  }) => {
    await loggedInPage.getByTestId("toggle-edit-mode").click();
    await loggedInPage.getByTestId("btn-add-widget").click();
    await loggedInPage.getByText("Custom Query").click();

    const httpOption = loggedInPage
      .locator(".source-option")
      .filter({ hasText: "HTTP API" });
    await expect(httpOption).toBeVisible();
    await httpOption.click();

    await loggedInPage.getByRole("button", { name: "Next: Configure" }).click();

    const editor = loggedInPage.locator("app-widget-builder app-http-config");
    await expect(editor).toBeVisible({ timeout: 10000 });

    await loggedInPage
      .getByLabel("URL Endpoint")
      .fill(`${BACKEND_ORIGIN}/health`);
    await loggedInPage.getByRole("button", { name: "Save & Test" }).click();

    await expect(loggedInPage.locator(".json-code")).toContainText("status", {
      timeout: 15000,
    });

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
  });
});
