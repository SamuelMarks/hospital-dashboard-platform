/**
 * @fileoverview Canonical Playwright E2E configuration orchestrating both the FastAPI backend
 * and Angular web server for full-stack browser, RBAC, collaboration, and WCAG 2.2 AA accessibility verification.
 */

import { defineConfig, devices } from "@playwright/test";

const frontendPort = process.env["E2E_FRONTEND_PORT"] ?? "4217";
const backendPort = process.env["E2E_BACKEND_PORT"] ?? "8017";
const frontendUrl = `http://localhost:${frontendPort}`;
const backendUrl = `http://127.0.0.1:${backendPort}`;
process.env["E2E_BACKEND_URL"] ??= `${backendUrl}/api/v1`;
process.env["E2E_BACKEND_ORIGIN"] ??= backendUrl;

/**
 * Playwright configuration orchestrating the FastAPI backend (`:8017`) and Angular web client (`:4217`).
 */
export default defineConfig({
  testDir: "./specs",
  fullyParallel: false,
  forbidOnly: !!process.env["CI"],
  retries: process.env["CI"] ? 2 : 0,
  workers: 1,
  reporter: "list",

  use: {
    baseURL: frontendUrl,
    trace: "on-first-retry",
    screenshot: "only-on-failure",
  },

  projects: [
    {
      name: "chromium",
      use: {
        ...devices["Desktop Chrome"],
        ...(process.env["PW_CHANNEL"]
          ? { channel: process.env["PW_CHANNEL"] }
          : {}),
      },
    },
  ],

  webServer: [
    {
      command: `cd ../pulse-query-backend && uv run --active alembic upgrade head && uv run --active uvicorn --app-dir src app.main:app --port ${backendPort}`,
      url: `${backendUrl}/api/v1/openapi.json`,
      reuseExistingServer: !process.env["CI"],
      timeout: 120000,
      env: {
        USE_SQLITE_ALEMBIC:
          process.env["USE_SQLITE_ALEMBIC"] ?? (process.env["CI"] ? "0" : "1"),
        DUCKDB_PATH: "e2e_test.duckdb",
        BACKEND_CORS_ORIGINS: `http://localhost:4200,http://127.0.0.1:4200,${frontendUrl},http://127.0.0.1:${frontendPort}`,
      },
    },
    {
      command: `cd ../pulse-query-ng-web && npm run start:e2e -- --port ${frontendPort}`,
      url: frontendUrl,
      reuseExistingServer: !process.env["CI"],
      timeout: 120000,
      env: { NG_CLI_ANALYTICS: "false" },
    },
  ],
});
