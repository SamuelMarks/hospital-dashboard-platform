/**
 * @fileoverview Canonical Playwright E2E configuration orchestrating both the FastAPI backend
 * and Angular web server for full-stack browser, RBAC, collaboration, and WCAG 2.2 AA accessibility verification.
 */

import * as fs from "fs";
import * as path from "path";
import { defineConfig, devices } from "@playwright/test";

/**
 * Resolves a writable DuckDB file path for the E2E FastAPI server, falling back
 * to `e2e_test.duckdb` when an inherited `DUCKDB_PATH` points to an inaccessible
 * production mount (such as `/mnt/data/...`).
 *
 * @param explicitE2ePath - Optional `E2E_DUCKDB_PATH` override.
 * @param inheritedPath - Optional `DUCKDB_PATH` inherited from the caller shell or `.env`.
 * @returns Relative or writable filesystem path for the E2E DuckDB database.
 */
function resolveE2eDuckDbPath(
  explicitE2ePath: string | undefined,
  inheritedPath: string | undefined,
): string {
  if (explicitE2ePath?.trim()) {
    return explicitE2ePath.trim();
  }
  const candidate = inheritedPath?.trim();
  if (candidate) {
    const backendRoot = path.resolve(__dirname, "../pulse-query-backend");
    const resolvedParent = path.dirname(path.resolve(backendRoot, candidate));
    try {
      fs.accessSync(resolvedParent, fs.constants.W_OK);
      return candidate;
    } catch {
      return "e2e_test.duckdb";
    }
  }
  return "e2e_test.duckdb";
}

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
      command: `cd ../pulse-query-backend && uv run --active --no-sync alembic upgrade head && uv run --active --no-sync uvicorn --app-dir src app.main:app --port ${backendPort}`,
      url: `${backendUrl}/api/v1/openapi.json`,
      reuseExistingServer: !process.env["CI"],
      timeout: 120000,
      env: {
        USE_SQLITE_ALEMBIC:
          process.env["USE_SQLITE_ALEMBIC"] ?? (process.env["CI"] ? "0" : "1"),
        ALLOW_SYNTHETIC_LLM_FALLBACK:
          process.env["ALLOW_SYNTHETIC_LLM_FALLBACK"] ?? "true",
        DUCKDB_PATH: resolveE2eDuckDbPath(
          process.env["E2E_DUCKDB_PATH"],
          process.env["DUCKDB_PATH"],
        ),
        OPENAI_API_KEY: process.env["E2E_OPENAI_API_KEY"] ?? "",
        ANTHROPIC_API_KEY: process.env["E2E_ANTHROPIC_API_KEY"] ?? "",
        GEMINI_API_KEY: process.env["E2E_GEMINI_API_KEY"] ?? "",
        GOOGLE_API_KEY: process.env["E2E_GOOGLE_API_KEY"] ?? "",
        MISTRAL_API_KEY: process.env["E2E_MISTRAL_API_KEY"] ?? "",
        OLLAMA_MODELS: process.env["E2E_OLLAMA_MODELS"] ?? "",
        OLLAMA_MODEL_LIST: process.env["E2E_OLLAMA_MODEL_LIST"] ?? "",
        LLM_LOCAL_MODELS: process.env["E2E_LLM_LOCAL_MODELS"] ?? "",
        GEMMA4_SQL_ENABLED: process.env["E2E_GEMMA4_SQL_ENABLED"] ?? "false",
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
