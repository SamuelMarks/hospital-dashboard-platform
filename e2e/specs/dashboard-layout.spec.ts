/**
 * @fileoverview End-to-end dashboard grid layout, CDK drag-and-drop reordering, and widget resizing persistence tests.
 */

import { test, expect } from "./fixtures";

test.describe("Dashboard Layout Management", () => {
  test.beforeEach(async ({ loggedInPage }) => {
    test.setTimeout(60000);

    if (!loggedInPage.url().endsWith("/")) {
      await loggedInPage.goto("/");
    }

    const btnCreate = loggedInPage.getByTestId("btn-create");
    await expect(btnCreate).toBeVisible({ timeout: 30000 });
    await btnCreate.click();

    await loggedInPage
      .getByTestId("input-name")
      .pressSequentially(`Layout Test ${String(Date.now())}`, { delay: 30 });
    await loggedInPage.getByTestId("btn-submit").click();

    await expect(loggedInPage).toHaveURL(/\/dashboard\//, { timeout: 20000 });
    await expect(loggedInPage.locator("app-empty-state")).toBeVisible({
      timeout: 15000,
    });

    const loadBtn = loggedInPage.getByRole("button", {
      name: /Load Sample Data|Auto-Fill/i,
    });
    await expect(loadBtn).toBeEnabled();
    await loadBtn.click();

    await expect(loggedInPage.locator("app-empty-state")).not.toBeVisible({
      timeout: 40000,
    });
    await expect(loggedInPage.getByTestId("dashboard-grid")).toBeVisible({
      timeout: 20000,
    });

    const widgets = loggedInPage.locator(".grid-item");
    await expect(widgets.first()).toBeVisible({ timeout: 15000 });
    const initialCount = await widgets.count();
    expect(initialCount).toBeGreaterThanOrEqual(2);
    await expect(widgets).toHaveCount(initialCount, {
      timeout: 15000,
    });
    await expect(loggedInPage.locator("app-toolbar")).toBeVisible();
  });

  test("should reorder and resize widgets persistently", async ({
    loggedInPage,
  }) => {
    const editToggle = loggedInPage.getByTestId("toggle-edit-mode");
    await expect(editToggle).toBeVisible();
    await editToggle.click();

    const widgets = loggedInPage.locator(".grid-item");
    const firstWidget = widgets.first();
    const secondWidget = widgets.nth(1);

    const titleA = await firstWidget.locator(".title-area").innerText();
    const titleB = await secondWidget.locator(".title-area").innerText();

    expect(titleA).toBeTruthy();
    expect(titleB).toBeTruthy();
    expect(titleA).not.toBe(titleB);

    await test.step("Drag Widget A to Widget B position", async () => {
      const saveReq = loggedInPage.waitForResponse(
        (r) =>
          r.url().includes("/reorder") &&
          r.request().method() === "POST" &&
          (r.status() === 200 || r.status() === 204),
      );

      await firstWidget.scrollIntoViewIfNeeded();
      await secondWidget.scrollIntoViewIfNeeded();

      const boxA = await firstWidget.boundingBox();
      const boxB = await secondWidget.boundingBox();
      if (!boxA || !boxB) {
        throw new Error("Widget bounding boxes not found");
      }

      const startX = boxA.x + boxA.width / 2;
      const startY = boxA.y + 25;
      const endX = boxB.x + boxB.width / 2;
      const endY = boxB.y + boxB.height / 2;

      await loggedInPage.mouse.move(startX, startY);
      await loggedInPage.mouse.down();
      await loggedInPage.mouse.move(startX + 10, startY + 10, { steps: 5 });
      await loggedInPage.mouse.move(endX, endY, { steps: 50 });
      await expect(
        loggedInPage.locator(".cdk-drag-placeholder"),
      ).toBeAttached();
      await loggedInPage.mouse.up();

      await saveReq;
    });

    await test.step("Resize Widget", async () => {
      const target = loggedInPage.locator(".grid-item").first();
      const initialStyle = (await target.getAttribute("style")) ?? "";

      await target.hover();
      const handle = target.locator(".resize-handle");
      await expect(handle).toBeVisible();

      const box = await handle.boundingBox();
      if (!box) {
        throw new Error("Resize handle not found");
      }

      const putPromise = loggedInPage.waitForResponse(
        (resp) =>
          resp.url().includes("/widgets/") && resp.request().method() === "PUT",
      );

      await loggedInPage.mouse.move(
        box.x + box.width / 2,
        box.y + box.height / 2,
      );
      await loggedInPage.mouse.down();
      await loggedInPage.mouse.move(box.x + 300, box.y);
      await loggedInPage.mouse.up();

      await putPromise;
      await expect(target).not.toHaveAttribute("style", initialStyle, {
        timeout: 15000,
      });
    });

    await test.step("Persist checks after Reload", async () => {
      await loggedInPage.reload();
      await expect(loggedInPage.getByTestId("dashboard-grid")).toBeVisible({
        timeout: 20000,
      });

      const reloadedTarget = loggedInPage.locator(".grid-item").first();
      const style = await reloadedTarget.getAttribute("style");
      expect(style).toMatch(/grid-column|grid-area/);
    });
  });
});
