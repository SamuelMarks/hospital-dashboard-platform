# Pulse Query: Kotlin Multiplatform Architecture & Recreation Guide

This document details the architecture, feature mapping, technology stack, and UI/UX implementation of the **PulseQuery** Kotlin Multiplatform (`PulseQuery/`) application, targeting Mobile (Android/iOS), Desktop (JVM), Web (Kotlin/Wasm & JS), TV (`tv/dashboard`), and Wearables (`wear/census`).

---

## 1. Architecture & Technology Stack

The `PulseQuery/` application maintains full feature parity with the `pulse-query-ng-web` Angular 22 SPA using the following Kotlin Multiplatform stack:

| Domain                   | Angular (`pulse-query-ng-web`) | Kotlin Multiplatform (`PulseQuery/`)                                                                    |
| :----------------------- | :----------------------------- | :------------------------------------------------------------------------------------------------------ |
| **UI Framework**         | Angular 22 & Material 3        | Compose Multiplatform (Material 3) across Android, iOS, Desktop (JVM), Web (WasmJS/JS), TV, & Wear      |
| **State Management**     | RxJS / Angular Signals         | Kotlin Coroutines & `StateFlow` (MVI/MVVM pattern)                                                      |
| **Networking**           | `@angular/common/http`         | Ktor Client + `kotlinx.serialization` (generated via `./generate_client.sh`)                            |
| **Navigation**           | `@angular/router`              | Official Jetpack Navigation Compose (`androidx.navigation.compose`) via `AppRoute`                      |
| **Dependency Injection** | Angular DI                     | Explicit `AppContainer` composition container (`io.healthplatform.pulsequery.di.AppContainer`)          |
| **Code Editor (SQL)**    | CodeMirror                     | Compose `OutlinedTextField` / SQL editor with parameter binding and live preview (`EditorScreen`)       |
| **Local Storage**        | Browser `localStorage`         | SQLDelight (`AppDatabase.sq`) + OS CSPRNG `AES-256-GCM` `SecureEnvelopeCipher` (Android, iOS, JVM, Web) |
| **On-Device ML (ODML)**  | Web/Cloud API                  | `LiteRtModelManager` with SHA-256 verification and `.litertlm` / `.tflite` hot-loading                  |

### Form Factor Considerations

- **Mobile & Desktop (`composeApp`):** The primary interactive environment supporting `DashboardScreen`, `WizardScreen`, `ChatScreen`, `AnalyticsScreen`, `AlertRulesScreen`, `EditorScreen`, `OptimizationScreen`, `BenchmarksScreen`, `AdminScreen`, and `UserManagementScreen`.
- **TV (`tv/dashboard` — `TvDashboardScreen`):** Passive 10-foot wallboard/kiosk view with high-contrast KPI cards, auto-rotating carousel intervals, and directional focus support.
- **Watch (`wear/census` — `WearCensusScreen`):** Compact smartwatch companion view displaying critical unit occupancy percentages, acuity alerts, and quick refresh controls.

---

## 2. Feature Mapping & Breakdown

The `pulse-query-ng-web/src/app` features map directly to screens in `PulseQuery/composeApp/src/commonMain/kotlin/io/healthplatform/pulsequery/ui/screens`:

### Authentication (`LoginScreen`, `RegisterScreen`)

- **Mobile / Desktop / Web:** Material 3 credential forms backed by `AuthApi`, automatic JWT access/refresh token rotation, and offline session persistence in SQLDelight.

### Home / Dashboard (`DashboardScreen`, `WizardScreen`, `TvDashboardScreen`, `WearCensusScreen`)

- **Mobile / Desktop / Web:** Responsive widget grid with custom `Canvas`-drawn visualizations (`BarChart`, `LineChart`, `PieChart`, `Heatmap`), Markdown cards, global filter chips, dashboard sharing, and the Template Marketplace wizard (`WizardScreen`).
- **TV (`tv/dashboard`):** High-contrast wallboard layout optimized for 10-foot viewing distance.
- **Watch (`wear/census`):** Compact unit census cards and alert badges for clinical wearables.

### Chat Interface (`ChatScreen`)

- **Mobile / Desktop / Web:** Multi-turn conversational AI assistant with SSE streaming, multi-model SQL candidate arena comparison, SQL execution preview, and Query Cart staging.

### Analytics, Alert Rules & Benchmarks (`AnalyticsScreen`, `AlertRulesScreen`, `BenchmarksScreen`)

- **Analytics:** LLM Arena leaderboard, win-rate charts, and latency comparisons.
- **Alert Rules:** Clinical threshold rule management (`AlertRulesScreen`) with one-click evaluation against live DuckDB metrics.
- **Benchmarks:** Text-to-SQL and Hospital Operations Optimization benchmark runner and accuracy scorecards (`BenchmarksScreen`).

### Hospital Operations Optimization, SQL Editor & Admin (`OptimizationScreen`, `EditorScreen`, `AdminScreen`, `UserManagementScreen`)

- **Optimization (`OptimizationScreen`):** Natural-language copilot for **Service-Unit Assignments**, **Surgical Scheduling (BEDS & POINTS)**, and **Physician & Nurse Staffing** powered by JAX + MPAX (`r2HPDHG`) and deterministic JAX harmonic & seasonal operational forecasting (`smooth_harmonic_seasonal_prior`), benchmarked against the JAX Discrete Event Simulation (DES) & propensity-matched expert baseline, with 7-institution Partner Hospital & 7-model selectors, multi-institutional $(\epsilon, \delta)$-Differential Privacy Federated Learning, reproducible Out-of-the-Box vs. JAX/TPU Fine-Tuned model comparison cards, clarifying question chips, solved schedule previews, LiteRT on-device model hot-loading, and clinician UX surveys.
- **SQL Editor (`EditorScreen`):** Ad-hoc read-only DuckDB SQL runner with tabular result inspection.
- **Admin (`AdminScreen`, `UserManagementScreen`):** LLM provider configuration, system diagnostics, and RBAC user directory management.

---

## 3. UI Flow & Navigation State

Navigation in `PulseQuery` uses official **Jetpack Navigation Compose** (`NavHost` + `rememberNavController`) with the strongly typed `AppRoute` enum in `App.kt`:

```kotlin
enum class AppRoute(
    val route: String,
    val showBottomBar: Boolean
) {
    LOGIN("login", false),
    REGISTER("register", false),
    DASHBOARD("dashboard", true),
    WIZARD_WITH_DASHBOARD("wizard/{dashboardId}", false),
    WIZARD("wizard", false),
    CHAT("chat", true),
    ANALYTICS("analytics", true),
    ALERT_RULES("alert_rules", true),
    EDITOR("editor", true),
    OPTIMIZATION("optimization", true),
    OPTIMIZATION_WITH_PROMPT("optimization?prompt={prompt}", true),
    BENCHMARKS("benchmarks", true),
    ADMIN("admin", true),
    ADMIN_USERS("admin/users", true),
    TV_DASHBOARD("tv/dashboard", false),
    WEAR_CENSUS("wear/census", false);
}
```

---

## 4. KMP Module & Source Set Structure

The `PulseQuery/` project structure is organized as follows:

```
PulseQuery/
├── .maestro/                  # Maestro mobile UI end-to-end flows
├── composeApp/
│   ├── src/commonMain/        # Shared Compose UI, ViewModels, Ktor API SDK, SQLDelight, LiteRT manager
│   ├── src/commonTest/        # Shared unit tests (100% coverage enforced via Kover)
│   ├── src/androidMain/       # Android-specific drivers, platform bindings, and MainActivity
│   ├── src/androidUnitTest/   # Android unit tests
│   ├── src/iosMain/           # iOS MainViewController, Keychain vault, and native SQLite driver
│   ├── src/iosTest/           # iOS unit tests
│   ├── src/jvmMain/           # Desktop JVM entrypoint and JDBC SQLite driver
│   ├── src/jvmTest/           # JVM integration, Compose UI, and verification tests
│   ├── src/webMain/           # Shared Web bindings
│   ├── src/wasmJsMain/        # Kotlin/Wasm browser target & WebCrypto IndexedDB vault
│   ├── src/wasmJsTest/        # Kotlin/Wasm unit tests
│   ├── src/jsMain/            # Kotlin/JS browser target & WebCrypto IndexedDB vault
│   └── src/jsTest/            # Kotlin/JS unit tests
└── iosApp/                    # Xcode project wrapper for iOS / Apple targets
```

---

## 5. OpenAPI Specification

Below is the OpenAPI specification extracted from the backend (`pulse-query-backend/openapi.json`). Running `./generate_client.sh` at the repository root extracts this schema and generates both the Angular TypeScript client and the KMP Ktor client (`PulseQuery/composeApp/src/commonMain/kotlin/io/healthplatform/pulsequery/api`).

<details>
<summary>Click to expand OpenAPI JSON</summary>

```json
{
  "openapi": "3.1.0",
  "info": {
    "title": "Hospital Analytics Platform",
    "description": "Backend API for the Hospital Analytics Platform.",
    "version": "0.1.0"
  },
  "paths": {
    "/api/v1/auth/register": {
      "post": {
        "tags": ["auth"],
        "summary": "Register User",
        "description": "Registers a new user in the system and provisions their default dashboard.\n\nArgs:\n    user_in (UserCreate): The payload containing email and password.\n    db (AsyncSession): Database session.\n    accept_language (str | None): Optional HTTP `Accept-Language` header for localized error messages.\n\nReturns:\n    User: The newly created user object.",
        "operationId": "register_user_api_v1_auth_register_post",
        "parameters": [
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/UserCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/UserResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/auth/login": {
      "post": {
        "tags": ["auth"],
        "summary": "Login Access Token",
        "description": "OAuth2 compatible token login issuing an access token and setting an `HttpOnly; Secure; SameSite=Strict` refresh cookie.\n\nArgs:\n    response (Response): Outgoing FastAPI HTTP response for setting the `HttpOnly` refresh cookie.\n    form_data (OAuth2PasswordRequestForm): Login credentials (`username=email`).\n    db (AsyncSession): Database session.\n    accept_language (str | None): Optional HTTP `Accept-Language` header for localized error messages.\n\nReturns:\n    Token: Access and refresh tokens.",
        "operationId": "login_access_token_api_v1_auth_login_post",
        "parameters": [
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/x-www-form-urlencoded": {
              "schema": {
                "$ref": "#/components/schemas/Body_login_access_token_api_v1_auth_login_post"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/Token"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/auth/refresh": {
      "post": {
        "tags": ["auth"],
        "summary": "Refresh Access Token",
        "description": "Rotates an active refresh token supplied via `HttpOnly` cookie (or native client JSON body)\n\nand issues a new access token and rotated `HttpOnly; Secure; SameSite=Strict` refresh cookie.\n\nArgs:\n    response (Response): Outgoing FastAPI HTTP response for rotating the `HttpOnly` refresh cookie.\n    db (AsyncSession): PostgreSQL async database session.\n    payload (RefreshTokenRequest | None): Optional JSON refresh token body for native mobile/desktop clients.\n    refresh_cookie (str | None): `HttpOnly` refresh token cookie sent by browser clients.\n\nReturns:\n    Token: New rotated access and refresh tokens.",
        "operationId": "refresh_access_token_api_v1_auth_refresh_post",
        "parameters": [
          {
            "name": "pulse_refresh_token",
            "in": "cookie",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Pulse Refresh Token"
            }
          }
        ],
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "anyOf": [
                  {
                    "$ref": "#/components/schemas/RefreshTokenRequest"
                  },
                  {
                    "type": "null"
                  }
                ],
                "title": "Payload"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/Token"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/auth/revoke": {
      "post": {
        "tags": ["auth"],
        "summary": "Revoke Session",
        "description": "Revokes an active refresh token session from cookie or JSON body and clears the `HttpOnly` cookie.\n\nArgs:\n    response (Response): Outgoing FastAPI HTTP response for expiring the `HttpOnly` refresh cookie.\n    db (AsyncSession): PostgreSQL async database session.\n    payload (RefreshTokenRequest | None): Optional JSON refresh token body for native clients.\n    refresh_cookie (str | None): `HttpOnly` refresh token cookie sent by browser clients.",
        "operationId": "revoke_session_api_v1_auth_revoke_post",
        "parameters": [
          {
            "name": "pulse_refresh_token",
            "in": "cookie",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Pulse Refresh Token"
            }
          }
        ],
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "anyOf": [
                  {
                    "$ref": "#/components/schemas/RefreshTokenRequest"
                  },
                  {
                    "type": "null"
                  }
                ],
                "title": "Payload"
              }
            }
          }
        },
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/auth/forgot-password": {
      "post": {
        "tags": ["auth"],
        "summary": "Forgot Password",
        "description": "Generates a secure password reset token and dispatches reset instructions.\n\nArgs:\n    payload (ForgotPasswordRequest): Email address of requesting user.\n    db (AsyncSession): PostgreSQL async database session.\n    email_service (EmailNotificationService): Transactional email service dependency.\n\nReturns:\n    PasswordResetResponse: Confirmation message (reset token omitted from response).",
        "operationId": "forgot_password_api_v1_auth_forgot_password_post",
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/ForgotPasswordRequest"
              }
            }
          },
          "required": true
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/PasswordResetResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/auth/reset-password": {
      "post": {
        "tags": ["auth"],
        "summary": "Reset Password",
        "description": "Resets user account password and revokes existing sessions.\n\nArgs:\n    payload (ResetPasswordRequest): Reset token and new password.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    PasswordResetResponse: Success confirmation message.",
        "operationId": "reset_password_api_v1_auth_reset_password_post",
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/ResetPasswordRequest"
              }
            }
          },
          "required": true
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/PasswordResetResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/auth/me": {
      "get": {
        "tags": ["auth"],
        "summary": "Read Users Me",
        "description": "Fetches the current logged in user profile.\n\nArgs:\n    current_user (User): Authenticated user.\n\nReturns:\n    User: Current user model instance.",
        "operationId": "read_users_me_api_v1_auth_me_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/UserResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards": {
      "get": {
        "tags": ["dashboards"],
        "summary": "List Dashboards",
        "description": "Lists all dashboards owned by or shared with the current user.\n\nArgs:\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    list[Dashboard]: List of accessible dashboards.",
        "operationId": "list_dashboards_api_v1_dashboards_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/DashboardResponse"
                  },
                  "title": "Response List Dashboards Api V1 Dashboards Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/": {
      "get": {
        "tags": ["dashboards"],
        "summary": "List Dashboards",
        "description": "Lists all dashboards owned by or shared with the current user.\n\nArgs:\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    list[Dashboard]: List of accessible dashboards.",
        "operationId": "list_dashboards_api_v1_dashboards__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/DashboardResponse"
                  },
                  "title": "Response List Dashboards Api V1 Dashboards  Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["dashboards"],
        "summary": "Create Dashboard",
        "description": "Creates a new empty dashboard.\n\nArgs:\n    dashboard_in (DashboardCreate): Dashboard creation payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Dashboard: Newly created dashboard.",
        "operationId": "create_dashboard_api_v1_dashboards__post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/DashboardCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/DashboardResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/clone": {
      "post": {
        "tags": ["dashboards"],
        "summary": "Clone Dashboard",
        "description": "Creates a deep copy of an existing dashboard and all its widgets.\n\nArgs:\n    dashboard_id (UUID): The ID of the dashboard to clone.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Dashboard: Newly cloned dashboard.",
        "operationId": "clone_dashboard_api_v1_dashboards__dashboard_id__clone_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/DashboardResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/restore-defaults": {
      "post": {
        "tags": ["dashboards"],
        "summary": "Restore Default Dashboard",
        "description": "Re-creates the standard 'Hospital Command Center' dashboard.\n\nArgs:\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Dashboard: Restored default dashboard.",
        "operationId": "restore_default_dashboard_api_v1_dashboards_restore_defaults_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/DashboardResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}": {
      "get": {
        "tags": ["dashboards"],
        "summary": "Get Dashboard",
        "description": "Gets details for a specific dashboard.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Dashboard: Authorized dashboard model.",
        "operationId": "get_dashboard_api_v1_dashboards__dashboard_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/DashboardResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "put": {
        "tags": ["dashboards"],
        "summary": "Update Dashboard",
        "description": "Renames an existing dashboard.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    dashboard_update (DashboardCreate): Updated name payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Dashboard: Updated dashboard model.",
        "operationId": "update_dashboard_api_v1_dashboards__dashboard_id__put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/DashboardCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/DashboardResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "delete": {
        "tags": ["dashboards"],
        "summary": "Delete Dashboard",
        "description": "Deletes a dashboard (cascading to widgets and shares). Only the owner can delete.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    current_user (User): Authenticated owner.\n    db (AsyncSession): Active database session.\n    accept_language (str | None): Language preference header.",
        "operationId": "delete_dashboard_api_v1_dashboards__dashboard_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/widgets": {
      "post": {
        "tags": ["dashboards"],
        "summary": "Create Widget",
        "description": "Adds a widget to the dashboard with dry-run SQL validation.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    widget_in (WidgetCreate): Polymorphic widget creation payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Widget: Created widget model.",
        "operationId": "create_widget_api_v1_dashboards__dashboard_id__widgets_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/WidgetIn"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/WidgetResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/widgets/{widget_id}": {
      "put": {
        "tags": ["dashboards"],
        "summary": "Update Widget",
        "description": "Updates widget configuration (e.g., resize, change query) with dry-run SQL validation.\n\nArgs:\n    widget_id (UUID): Target widget ID.\n    widget_in (WidgetUpdate): Partial widget update payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Widget: Updated widget model.",
        "operationId": "update_widget_api_v1_dashboards_widgets__widget_id__put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "widget_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Widget Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/WidgetUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/WidgetResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "delete": {
        "tags": ["dashboards"],
        "summary": "Delete Widget",
        "description": "Deletes a widget from a dashboard.\n\nArgs:\n    widget_id (UUID): Target widget ID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    accept_language (str | None): Language preference header.",
        "operationId": "delete_widget_api_v1_dashboards_widgets__widget_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "widget_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Widget Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/reorder": {
      "post": {
        "tags": ["dashboards"],
        "summary": "Reorder Widgets",
        "description": "Bulk updates widget positions and groups for drag-and-drop persistence.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    request (WidgetReorderRequest): Bulk reorder items.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    dict[str, int]: Count of updated widgets.",
        "operationId": "reorder_widgets_api_v1_dashboards__dashboard_id__reorder_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/WidgetReorderRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "object",
                  "additionalProperties": {
                    "type": "integer"
                  },
                  "title": "Response Reorder Widgets Api V1 Dashboards  Dashboard Id  Reorder Post"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/export": {
      "get": {
        "tags": ["dashboards"],
        "summary": "Export Dashboard",
        "description": "Exports dashboard layout, configuration, and data snapshot in JSON or CSV format.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    current_user (User): Authenticated user requesting export.\n    db (AsyncSession): Database session.\n    format (str): Export format ('json' or 'csv').\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Response: File download stream with appropriate media type.",
        "operationId": "export_dashboard_api_v1_dashboards__dashboard_id__export_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "format",
            "in": "query",
            "required": false,
            "schema": {
              "type": "string",
              "pattern": "^(json|csv)$",
              "default": "json",
              "title": "Format"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {}
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/widgets/{widget_id}/export": {
      "get": {
        "tags": ["dashboards"],
        "summary": "Export Widget",
        "description": "Exports an individual widget configuration and its analytical data snapshot.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    widget_id (UUID): Target widget ID within the dashboard.\n    current_user (User): Authenticated user requesting export.\n    db (AsyncSession): PostgreSQL async database session.\n    format (str): Export format ('json' or 'csv').\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Response: Streaming file download with appropriate MIME type and Content-Disposition.",
        "operationId": "export_widget_api_v1_dashboards__dashboard_id__widgets__widget_id__export_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "widget_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Widget Id"
            }
          },
          {
            "name": "format",
            "in": "query",
            "required": false,
            "schema": {
              "type": "string",
              "pattern": "^(json|csv)$",
              "default": "json",
              "title": "Format"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {}
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/export/pdf": {
      "get": {
        "tags": ["dashboards"],
        "summary": "Export Dashboard Pdf",
        "description": "Exports dashboard layout, clinical metadata, and data snapshot formatted as a PDF report.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    current_user (User): Authenticated user requesting export.\n    db (AsyncSession): Database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    Response: Binary stream formatted as an application/pdf document.",
        "operationId": "export_dashboard_pdf_api_v1_dashboards__dashboard_id__export_pdf_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {}
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/shares": {
      "post": {
        "tags": ["dashboards"],
        "summary": "Share Dashboard",
        "description": "Shares a dashboard with another user by email. Only the dashboard owner can share.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    share_in (DashboardShareCreate): Email and permission level ('VIEW' or 'EDIT').\n    current_user (User): Authenticated user (must be owner).\n    db (AsyncSession): Database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    DashboardShareResponse: Details of created or updated share.",
        "operationId": "share_dashboard_api_v1_dashboards__dashboard_id__shares_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/DashboardShareCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/DashboardShareResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "get": {
        "tags": ["dashboards"],
        "summary": "List Dashboard Shares",
        "description": "Lists all active shares on a dashboard. Accessible to owners and collaborators.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    current_user (User): Authenticated user with access.\n    db (AsyncSession): Database session.\n    accept_language (str | None): Language preference header.\n\nReturns:\n    list[DashboardShareResponse]: List of active shares.",
        "operationId": "list_dashboard_shares_api_v1_dashboards__dashboard_id__shares_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/DashboardShareResponse"
                  },
                  "title": "Response List Dashboard Shares Api V1 Dashboards  Dashboard Id  Shares Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/shares/{share_id}": {
      "delete": {
        "tags": ["dashboards"],
        "summary": "Delete Dashboard Share",
        "description": "Revokes a dashboard share. Only the dashboard owner can revoke shares.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    share_id (UUID): Share ID to revoke.\n    current_user (User): Authenticated user (must be owner).\n    db (AsyncSession): Database session.\n    accept_language (str | None): Language preference header.",
        "operationId": "delete_dashboard_share_api_v1_dashboards__dashboard_id__shares__share_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "share_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Share Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/refresh": {
      "post": {
        "tags": ["execution"],
        "summary": "Refresh Dashboard",
        "description": "Refreshes data for ALL widgets in a specific dashboard.\n\nInjects `global_params` into SQL queries before execution.\n\nArgs:\n    dashboard_id (UUID): ID of the target dashboard to refresh.\n    current_user (User): Authenticated user requesting the refresh.\n    db (AsyncSession): PostgreSQL async database session.\n    authorization (str | None): Authorization header for token forwarding.\n    accept_language (str | None): Preferred response language header.\n    global_params (GlobalFilterParams): Global filter parameters for queries.\n\nReturns:\n    dict[UUID, WidgetCachePayload]: Map of widget UUID to execution results.",
        "operationId": "refresh_dashboard_api_v1_dashboards__dashboard_id__refresh_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "authorization",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Authorization"
            }
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/GlobalFilterParams"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "object",
                  "additionalProperties": {
                    "$ref": "#/components/schemas/WidgetExecutionPayload"
                  },
                  "propertyNames": {
                    "format": "uuid"
                  },
                  "title": "Response Refresh Dashboard Api V1 Dashboards  Dashboard Id  Refresh Post"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/dashboards/{dashboard_id}/widgets/{widget_id}/refresh": {
      "post": {
        "tags": ["execution"],
        "summary": "Refresh Widget",
        "description": "Refreshes data for a SINGLE widget.\n\nSupports `?force_refresh=true` to bypass cache, optional `natural_text` and `processor`\n(either as query params or inside `WidgetRefreshRequest`), and optional global filter parameters.\n\nArgs:\n    dashboard_id (UUID): Target dashboard ID.\n    widget_id (UUID): Target widget ID within the dashboard.\n    current_user (User): Authenticated user requesting refresh.\n    db (AsyncSession): PostgreSQL async database session.\n    authorization (str | None): Optional authorization header for forwarding.\n    accept_language (str | None): Preferred response language header.\n    force_refresh (bool): Whether to bypass query cache.\n    natural_text (str | None): Optional user-entered natural text or SQL query.\n    processor (str | None): Optional processor override (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`).\n    refresh_request (WidgetRefreshRequest | None): Optional strongly typed widget refresh request body.\n\nReturns:\n    dict[UUID, WidgetCachePayload]: Dictionary mapping widget ID to query execution payload.",
        "operationId": "refresh_widget_api_v1_dashboards__dashboard_id__widgets__widget_id__refresh_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "dashboard_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Dashboard Id"
            }
          },
          {
            "name": "widget_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Widget Id"
            }
          },
          {
            "name": "force_refresh",
            "in": "query",
            "required": false,
            "schema": {
              "type": "boolean",
              "default": false,
              "title": "Force Refresh"
            }
          },
          {
            "name": "natural_text",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Natural Text"
            }
          },
          {
            "name": "processor",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Processor"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "authorization",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Authorization"
            }
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "anyOf": [
                  {
                    "$ref": "#/components/schemas/WidgetRefreshRequest"
                  },
                  {
                    "type": "null"
                  }
                ],
                "title": "Refresh Request"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "object",
                  "additionalProperties": {
                    "$ref": "#/components/schemas/WidgetExecutionPayload"
                  },
                  "propertyNames": {
                    "format": "uuid"
                  },
                  "title": "Response Refresh Widget Api V1 Dashboards  Dashboard Id  Widgets  Widget Id  Refresh Post"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/models": {
      "get": {
        "tags": ["ai"],
        "summary": "List Available Models",
        "description": "Returns the list of currently configured LLMs and processors available for the Arena or Widgets.\n\nArgs:\n    current_user (User | None): Optional authenticated user session.\n    db (AsyncSession): Active database session.\n    show_all (bool): Whether to bypass admin model visibility and availability filtering.\n    include_sql (bool): Whether to include the `'SQL'` (`SQL [no model]`) processor option.\n    discover_ollama (bool): Whether to dynamically query Ollama `/api/tags` for local models.\n\nReturns:\n    list[ModelInfo]: List of configured LLM combatants and/or SQL processor.",
        "operationId": "list_available_models_api_v1_ai_models_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "show_all",
            "in": "query",
            "required": false,
            "schema": {
              "type": "boolean",
              "default": false,
              "title": "Show All"
            }
          },
          {
            "name": "include_sql",
            "in": "query",
            "required": false,
            "schema": {
              "type": "boolean",
              "default": false,
              "title": "Include Sql"
            }
          },
          {
            "name": "discover_ollama",
            "in": "query",
            "required": false,
            "schema": {
              "type": "boolean",
              "default": false,
              "title": "Discover Ollama"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/ModelInfo"
                  },
                  "title": "Response List Available Models Api V1 Ai Models Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/health": {
      "get": {
        "tags": ["ai"],
        "summary": "Get Llm Health",
        "description": "Probes connection validity across all configured LLM models (`any-llm`, Ollama, `gemma-4-sql`, Gemini)\n\nand verifies read-only DuckDB analytical readiness.\n\nArgs:\n    current_user (User): Authenticated user session.\n    db (AsyncSession): Active database session.\n    run_smoke_test (bool): Whether to run a 1-token smoke completion against each model.\n\nReturns:\n    LlmHealthSummaryResponse: Aggregated connection status and per-provider telemetry.",
        "operationId": "get_llm_health_api_v1_ai_health_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "run_smoke_test",
            "in": "query",
            "required": false,
            "schema": {
              "type": "boolean",
              "default": false,
              "title": "Run Smoke Test"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/LlmHealthSummaryResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/models/verify": {
      "post": {
        "tags": ["ai"],
        "summary": "Verify Model Connection",
        "description": "Verifies connection validity and optional 1-token smoke inference for a specific LLM model or provider.\n\nArgs:\n    request (LlmConnectionTestRequest): Provider and model verification parameters.\n    current_user (User): Authenticated user session.\n    db (AsyncSession): Active database session.\n\nReturns:\n    LlmProviderHealthResponse: Detailed connection status, latency, and remediation guidance.",
        "operationId": "verify_model_connection_api_v1_ai_models_verify_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/LlmConnectionTestRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/LlmProviderHealthResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/generate": {
      "post": {
        "tags": ["ai"],
        "summary": "Generate Sql Comparison",
        "description": "Generates SQL using the Multi-LLM Arena.\n\nArgs:\n    request (SQLGenerationRequest): The prompt payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Database session for logging.\n\nReturns:\n    ExperimentResponse: Object containing experiment ID and list of candidate SQLs.",
        "operationId": "generate_sql_comparison_api_v1_ai_generate_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/SQLGenerationRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ExperimentResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/generate/jobs": {
      "post": {
        "tags": ["ai"],
        "summary": "Create Sql Generation Job",
        "description": "Dispatches an asynchronous Multi-LLM Arena SQL generation job persisted in PostgreSQL and\n\nreturns a `'pending'` `ExperimentJobResponse` for polling via `/api/v1/ai/generate/jobs/{job_id}`\nor `/api/v1/ai/experiments/{job_id}`.\n\nArgs:\n    request (SQLGenerationRequest): The prompt payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active PostgreSQL session for persisting the `ExperimentJob` row.\n\nReturns:\n    ExperimentJobResponse: Job record with `job_id` and `status='pending'`.",
        "operationId": "create_sql_generation_job_api_v1_ai_generate_jobs_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/SQLGenerationRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ExperimentJobResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/generate/jobs/{job_id}": {
      "get": {
        "tags": ["ai"],
        "summary": "Get Sql Generation Job",
        "description": "Polls the PostgreSQL-persisted status of an asynchronous Multi-LLM Arena SQL generation job\n\nuntil `status` transitions from `'pending'` to `'complete'` (returning the `experiment` record).\n\nArgs:\n    job_id (UUID): Target Arena generation job UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active PostgreSQL session.\n\nReturns:\n    ExperimentJobResponse: Current job status and completed `ExperimentResponse` when ready.",
        "operationId": "get_sql_generation_job_api_v1_ai_generate_jobs__job_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "job_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Job Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ExperimentJobResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/experiments/{job_id}": {
      "get": {
        "tags": ["ai"],
        "summary": "Get Experiment Job",
        "description": "Polls an asynchronous Multi-LLM Arena experiment job by `job_id` from PostgreSQL across Uvicorn workers.\n\nArgs:\n    job_id (UUID): Target Arena experiment job UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active PostgreSQL session.\n\nReturns:\n    ExperimentJobResponse: Current job status and completed `ExperimentResponse` when ready.",
        "operationId": "get_experiment_job_api_v1_ai_experiments__job_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "job_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Job Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ExperimentJobResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/experiments/{experiment_id}/candidates/{candidate_id}/vote": {
      "post": {
        "tags": ["ai"],
        "summary": "Vote Experiment Candidate",
        "description": "Records a user vote and optional execution telemetry for an Arena `ModelCandidate`.\n\nArgs:\n    experiment_id (UUID): Target experiment UUID.\n    candidate_id (UUID): Winning candidate UUID.\n    payload (FeedbackUpdate): Selection flag and optional execution telemetry.\n    current_user (User): Authenticated user session.\n    db (AsyncSession): Active database session.\n\nReturns:\n    ExperimentResponse: Updated experiment state with selected candidate reflected.",
        "operationId": "vote_experiment_candidate_api_v1_ai_experiments__experiment_id__candidates__candidate_id__vote_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "experiment_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Experiment Id"
            }
          },
          {
            "name": "candidate_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Candidate Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/FeedbackUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ExperimentResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/ai/execute": {
      "post": {
        "tags": ["ai"],
        "summary": "Execute Sql Preview",
        "description": "Executes SQL (read-only) and returns a small preview result.\n\nIntended for Arena candidate comparison in the UI.\n\nArgs:\n    request (SQLExecutionRequest): SQL query and optional global filter parameters.\n    current_user (User): Authenticated user session.\n    olap_conn (duckdb.DuckDBPyConnection | None): Optional pre-opened DuckDB connection.\n\nReturns:\n    SQLExecutionResponse: Tabular rows, column names, or error details.",
        "operationId": "execute_sql_preview_api_v1_ai_execute_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/SQLExecutionRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/SQLExecutionResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/templates/": {
      "get": {
        "tags": ["templates"],
        "summary": "List Templates",
        "description": "Retrieve a list of available widget templates with filtering and pagination.\n\nArgs:\n    db (AsyncSession): Database session dependency.\n    category (str | None): Filter templates by category name.\n    search (str | None): Case-insensitive search term for title or description.\n    limit (int): Maximum number of records to return.\n    current_user (User): Authenticated user dependency.\n\nReturns:\n    list[WidgetTemplate]: Filtered list of templates.",
        "operationId": "list_templates_api_v1_templates__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "category",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "Filter templates by category",
              "title": "Category"
            },
            "description": "Filter templates by category"
          },
          {
            "name": "search",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "Search title or description",
              "title": "Search"
            },
            "description": "Search title or description"
          },
          {
            "name": "limit",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "maximum": 100,
              "minimum": 1,
              "description": "Max records to return",
              "default": 30,
              "title": "Limit"
            },
            "description": "Max records to return"
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/TemplateResponse"
                  },
                  "title": "Response List Templates Api V1 Templates  Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["templates"],
        "summary": "Create Template",
        "description": "Register a new analytics template in the system.\n\nArgs:\n    template_in (TemplateCreate): Validated template payload.\n    db (AsyncSession): Database session.\n    current_user (User): Authenticated user.\n\nReturns:\n    WidgetTemplate: The persisted template object.",
        "operationId": "create_template_api_v1_templates__post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/TemplateCreate"
              }
            }
          }
        },
        "responses": {
          "201": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/TemplateResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/templates/{template_id}": {
      "get": {
        "tags": ["templates"],
        "summary": "Get Template",
        "description": "Retrieve details for a specific template.\n\nArgs:\n    template_id (UUID): The unique ID of the template.\n    db (AsyncSession): Database session.\n    current_user (User): Authenticated user.\n\nReturns:\n    WidgetTemplate: The requested template.\n\nRaises:\n    HTTPException: 404 if not found.",
        "operationId": "get_template_api_v1_templates__template_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "template_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Template Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/TemplateResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "put": {
        "tags": ["templates"],
        "summary": "Update Template",
        "description": "Update an existing template's definition.\n\nArgs:\n    template_id (UUID): The unique ID of the template.\n    template_in (TemplateUpdate): Partial update payload.\n    db (AsyncSession): Database session.\n    current_user (User): Authenticated user.\n\nReturns:\n    WidgetTemplate: The updated template.\n\nRaises:\n    HTTPException: 404 if not found.",
        "operationId": "update_template_api_v1_templates__template_id__put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "template_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Template Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/TemplateUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/TemplateResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "delete": {
        "tags": ["templates"],
        "summary": "Delete Template",
        "description": "Hard delete a template from the registry.\n\nArgs:\n    template_id (UUID): The unique ID of the template.\n    db (AsyncSession): Database session.\n    current_user (User): Authenticated user.\n\nRaises:\n    HTTPException: 404 if not found.",
        "operationId": "delete_template_api_v1_templates__template_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "template_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Template Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/templates/{template_id}/instantiate": {
      "post": {
        "tags": ["templates"],
        "summary": "Instantiate Template",
        "description": "Instantiates a widget template on the backend by substituting schema defaults\n\nand user-supplied parameter values into `sql_template`.\n\nArgs:\n    template_id (UUID): Unique identifier of the template to instantiate.\n    payload (TemplateInstantiateRequest): User-supplied parameter values.\n    db (AsyncSession): Database session.\n    current_user (User): Authenticated user session.\n\nReturns:\n    TemplateInstantiateResponse: Rendered SQL query, title, and recommended visualization.\n\nRaises:\n    HTTPException: 404 if the template does not exist.",
        "operationId": "instantiate_template_api_v1_templates__template_id__instantiate_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "template_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Template Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/TemplateInstantiateRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/TemplateInstantiateResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/institutions": {
      "get": {
        "tags": ["optimization"],
        "summary": "Get Optimization Institutions",
        "description": "Lists all partner hospital institution profiles and their operational baseline parameters.\n\nArgs:\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    list[InstitutionProfileSchema]: Partner hospital profiles.",
        "operationId": "get_optimization_institutions_api_v1_optimization_institutions_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/InstitutionProfileSchema"
                  },
                  "title": "Response Get Optimization Institutions Api V1 Optimization Institutions Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/models": {
      "get": {
        "tags": ["optimization"],
        "summary": "Get Optimization Model Compendium",
        "description": "Lists the compendium of out-of-the-box, JAX/TPU fine-tuned, and LiteRT on-device models.\n\nArgs:\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    list[ModelCompendiumEntrySchema]: Supported LLM and LiteRT models.",
        "operationId": "get_optimization_model_compendium_api_v1_optimization_models_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/ModelCompendiumEntrySchema"
                  },
                  "title": "Response Get Optimization Model Compendium Api V1 Optimization Models Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/quick-actions": {
      "get": {
        "tags": ["optimization"],
        "summary": "Get Optimization Quick Actions",
        "description": "Lists localized Quick Action buttons available in the Hospital Optimization Workspace.\n\nArgs:\n    http_request (Request): Incoming HTTP request carrying optional `Accept-Language`.\n    current_user (User): Authenticated hospital user.\n    use_case (str | None): Optional optimization use case filter.\n\nReturns:\n    list[QuickActionDefinitionSchema]: Localized Quick Action button definitions.",
        "operationId": "get_optimization_quick_actions_api_v1_optimization_quick_actions_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "use_case",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "Optional use case filter",
              "title": "Use Case"
            },
            "description": "Optional use case filter"
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/QuickActionDefinitionSchema"
                  },
                  "title": "Response Get Optimization Quick Actions Api V1 Optimization Quick Actions Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/quick-actions/{action_id}": {
      "post": {
        "tags": ["optimization"],
        "summary": "Execute Optimization Quick Action",
        "description": "Executes a deterministic Quick Action (`patient_days_by_unit`, `patient_days_by_service`,\n\n`combined_analysis`, `summary_statistics`, `optimize_service_units`, `smooth_surgical_schedule`,\nor `optimize_nurse_staffing`).\n\nArgs:\n    action_id (str): Quick Action identifier.\n    request (QuickActionExecutionRequest): Institution and use-case request parameters.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    QuickActionExecutionResponse: Tabular rows and optional solved MPAX payload.",
        "operationId": "execute_optimization_quick_action_api_v1_optimization_quick_actions__action_id__post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "action_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "title": "Action Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/QuickActionExecutionRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/QuickActionExecutionResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/solve": {
      "post": {
        "tags": ["optimization"],
        "summary": "Solve Optimization Stateless",
        "description": "Solves Use Case 1, Use Case 2, or Use Case 3 statelessly in JAX/MPAX and evaluates\n\nagainst the JAX Discrete Event Simulation (DES) expert baseline.\n\nArgs:\n    http_request (Request): Incoming HTTP request carrying optional `Accept-Language`.\n    request (OptimizationSolveRequest): Stateless optimization solve payload.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    OptimizationSolutionPayload: Solved assignments/schedule and DES baseline metrics.",
        "operationId": "solve_optimization_stateless_api_v1_optimization_solve_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/OptimizationSolveRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/OptimizationSolutionPayload"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/sessions": {
      "post": {
        "tags": ["optimization"],
        "summary": "Create Optimization Session",
        "description": "Creates a new iterative Hospital Optimization session for Use Case 1, 2, or 3.\n\nArgs:\n    http_request (Request): Incoming HTTP request carrying optional `Accept-Language`.\n    payload (OptimizationSessionCreate): Session creation parameters.\n    db (AsyncSession): Active PostgreSQL async session.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    OptimizationSessionResponse: Created session state with initial MPAX baseline solution.",
        "operationId": "create_optimization_session_api_v1_optimization_sessions_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/OptimizationSessionCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/OptimizationSessionResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "get": {
        "tags": ["optimization"],
        "summary": "List Optimization Sessions",
        "description": "Lists all iterative Hospital Optimization sessions owned by the authenticated user.\n\nArgs:\n    http_request (Request): Incoming HTTP request carrying optional `Accept-Language`.\n    db (AsyncSession): Active PostgreSQL async session.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    list[OptimizationSessionResponse]: User's optimization sessions.",
        "operationId": "list_optimization_sessions_api_v1_optimization_sessions_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/OptimizationSessionResponse"
                  },
                  "title": "Response List Optimization Sessions Api V1 Optimization Sessions Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/sessions/{session_id}": {
      "get": {
        "tags": ["optimization"],
        "summary": "Get Optimization Session",
        "description": "Retrieves a specific Hospital Optimization session and its iteration history.\n\nArgs:\n    http_request (Request): Incoming HTTP request carrying optional `Accept-Language`.\n    session_id (str): Target session UUID string.\n    db (AsyncSession): Active PostgreSQL async session.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    OptimizationSessionResponse: Session state and chronological iteration history.",
        "operationId": "get_optimization_session_api_v1_optimization_sessions__session_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "session_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "title": "Session Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/OptimizationSessionResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "delete": {
        "tags": ["optimization"],
        "summary": "Delete Optimization Session",
        "description": "Deletes an iterative Hospital Optimization session owned by the authenticated user.\n\nArgs:\n    session_id (str): Target session UUID string.\n    db (AsyncSession): Active PostgreSQL async session.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    dict[str, str]: Deletion confirmation dictionary.",
        "operationId": "delete_optimization_session_api_v1_optimization_sessions__session_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "session_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "title": "Session Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "object",
                  "additionalProperties": {
                    "type": "string"
                  },
                  "title": "Response Delete Optimization Session Api V1 Optimization Sessions  Session Id  Delete"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/sessions/{session_id}/iterate": {
      "post": {
        "tags": ["optimization"],
        "summary": "Iterate Optimization Session",
        "description": "Submits a natural-language prompt or constraint update to an active optimization session,\n\nsolves the updated JAX/MPAX model, and returns the clinical explanation + DES comparison.\n\nArgs:\n    http_request (Request): Incoming HTTP request carrying optional `Accept-Language`.\n    session_id (str): Target optimization session UUID string.\n    request (OptimizationIterationRequest): Conversational turn request.\n    db (AsyncSession): Active PostgreSQL async session.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    OptimizationIterationResponse: Completed turn with updated MPAX solution and explanation.",
        "operationId": "iterate_optimization_session_api_v1_optimization_sessions__session_id__iterate_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "session_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "title": "Session Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/OptimizationIterationRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/OptimizationIterationResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/surveys": {
      "post": {
        "tags": ["optimization"],
        "summary": "Submit Optimization Survey",
        "description": "Submits a qualitative and quantitative UX evaluation survey comparing the self-service\n\nLLM-MPAX workflow against (A) the manual graduate-student email loop and (B) other hospital tech.\n\nArgs:\n    payload (OptimizationSurveyCreate): Survey submission payload.\n    db (AsyncSession): Active PostgreSQL async session.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    OptimizationSurveyResponse: Persisted survey record.",
        "operationId": "submit_optimization_survey_api_v1_optimization_surveys_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/OptimizationSurveyCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/OptimizationSurveyResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/surveys/summary": {
      "get": {
        "tags": ["optimization"],
        "summary": "Get Optimization Evaluation Summary",
        "description": "Returns aggregated quantitative (DES Expert Baseline gap) and qualitative (User Survey)\n\nevaluation metrics across all hospital optimization sessions.\n\nArgs:\n    db (AsyncSession): Active PostgreSQL async session.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    OptimizationEvaluationSummaryResponse: Aggregated quantitative and qualitative metrics.",
        "operationId": "get_optimization_evaluation_summary_api_v1_optimization_surveys_summary_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/OptimizationEvaluationSummaryResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/federated/status": {
      "get": {
        "tags": ["optimization"],
        "summary": "Get Federated Learning Status",
        "description": "Returns the default privacy-preserving Federated Averaging + Differential Privacy status\n\nacross all enabled partner hospital institutions (`stanford_childrens`, `chop`, `mgh`, etc.).\n\nArgs:\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    FederatedAggregationResponse: Consensus non-PHI LOS priors and seasonal multipliers.",
        "operationId": "get_federated_learning_status_api_v1_optimization_federated_status_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/FederatedAggregationResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/federated/aggregate": {
      "post": {
        "tags": ["optimization"],
        "summary": "Run Federated Learning Round",
        "description": "Executes a parameterized privacy-preserving Federated Learning + Differential Privacy round.\n\nArgs:\n    request (FederatedAggregationRequest): Participating institution IDs and DP `(epsilon, delta)` parameters.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    FederatedAggregationResponse: Privacy-preserving consensus priors and node diagnostics.",
        "operationId": "run_federated_learning_round_api_v1_optimization_federated_aggregate_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/FederatedAggregationRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/FederatedAggregationResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/custom-census": {
      "post": {
        "tags": ["optimization"],
        "summary": "Upload And Solve Custom Census",
        "description": "Screens a custom non-PHI hospital census CSV or row upload, calibrates local operational\n\nparameters, estimates annual TPU discrete data points, and solves Use Case 1 in JAX/MPAX.\n\nArgs:\n    request (CustomCensusUploadRequest): Non-PHI CSV text or structured unit-by-service rows.\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    CustomCensusCalibrationResponse: Calibrated profile, TPU footprint, and MPAX solution.",
        "operationId": "upload_and_solve_custom_census_api_v1_optimization_custom_census_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/CustomCensusUploadRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/CustomCensusCalibrationResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/optimization/benchmarks/comparison": {
      "get": {
        "tags": ["optimization"],
        "summary": "Get Optimization Model Comparison",
        "description": "Returns the reproducible model compendium benchmark comparison (Out-of-the-Box vs.\n\nJAX/MaxText/TPU Fine-Tuned LLMs and LiteRT ODML) and TFRC TPU operational footprint.\n\nArgs:\n    current_user (User): Authenticated hospital user.\n\nReturns:\n    ModelComparisonReportResponse: Ranked model benchmark dataset for reproducible charts.",
        "operationId": "get_optimization_model_comparison_api_v1_optimization_benchmarks_comparison_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ModelComparisonReportResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/schema/": {
      "get": {
        "tags": ["schema"],
        "summary": "Get Database Schema",
        "description": "Retrieves the current OLAP database schema (Tables and Columns).\n\nThis endpoint introspects the active DuckDB connection in a background worker\nthread via `asyncio.to_thread`, preventing blocking of the main event loop.\n\nArgs:\n    current_user (User): Authenticated user (required for access).\n\nReturns:\n    list[TableInfo]: A structured list of tables and their column definitions.",
        "operationId": "get_database_schema_api_v1_schema__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/TableInfo"
                  },
                  "title": "Response Get Database Schema Api V1 Schema  Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/conversations/": {
      "get": {
        "tags": ["chat"],
        "summary": "List Conversations",
        "description": "Lists recent conversations for the current user.\n\nArgs:\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    limit (int): Maximum number of conversations to return.\n    offset (int): Pagination offset.\n\nReturns:\n    list[Conversation]: Ordered list of conversations.",
        "operationId": "list_conversations_api_v1_conversations__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "limit",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "default": 50,
              "title": "Limit"
            }
          },
          {
            "name": "offset",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "default": 0,
              "title": "Offset"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/ConversationResponse"
                  },
                  "title": "Response List Conversations Api V1 Conversations  Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["chat"],
        "summary": "Create Conversation",
        "description": "Creates a new conversation and optionally seeds the first message.\n\nArgs:\n    payload (ConversationCreate): Conversation creation payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Conversation: Created conversation with messages and candidates.",
        "operationId": "create_conversation_api_v1_conversations__post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/ConversationCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ConversationDetail"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/conversations/{conversation_id}": {
      "put": {
        "tags": ["chat"],
        "summary": "Update Conversation",
        "description": "Updates the title for an existing conversation.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    payload (ConversationUpdate): Title update payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Conversation: Updated conversation model.",
        "operationId": "update_conversation_api_v1_conversations__conversation_id__put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/ConversationUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ConversationResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "delete": {
        "tags": ["chat"],
        "summary": "Delete Conversation",
        "description": "Deletes a conversation and its messages.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.",
        "operationId": "delete_conversation_api_v1_conversations__conversation_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/conversations/{conversation_id}/messages": {
      "get": {
        "tags": ["chat"],
        "summary": "Get Messages",
        "description": "Returns the ordered message history for a conversation.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    list[Message]: Ordered messages with candidates.",
        "operationId": "get_messages_api_v1_conversations__conversation_id__messages_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/MessageResponse"
                  },
                  "title": "Response Get Messages Api V1 Conversations  Conversation Id  Messages Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["chat"],
        "summary": "Send Message",
        "description": "Appends a user message and generates assistant candidates.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    payload (MessageCreate): User message payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Message: Generated assistant message with candidates.",
        "operationId": "send_message_api_v1_conversations__conversation_id__messages_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/MessageCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/MessageResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/conversations/{conversation_id}/messages/{message_id}": {
      "get": {
        "tags": ["chat"],
        "summary": "Get Message",
        "description": "Polls a single message by ID within a conversation until its `status` transitions\n\nfrom `'pending'` to `'complete'` (or `'failed'`), returning the full `MessageResponse` record.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    message_id (UUID): Target message UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    MessageResponse: Current state of the message including `status`, `candidates`, and `sql_preview`.",
        "operationId": "get_message_api_v1_conversations__conversation_id__messages__message_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "message_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Message Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/MessageResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/conversations/{conversation_id}/messages/{message_id}/vote": {
      "post": {
        "tags": ["chat"],
        "summary": "Vote Candidate",
        "description": "Records a user's vote for a specific generated candidate.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    message_id (UUID): Target assistant message UUID.\n    payload (MessageVoteRequest): Winning candidate UUID payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Message: Updated parent assistant message with selected candidate promoted.",
        "operationId": "vote_candidate_api_v1_conversations__conversation_id__messages__message_id__vote_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "message_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Message Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/MessageVoteRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/MessageResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/conversations/stream/{conversation_id}": {
      "get": {
        "tags": ["chat"],
        "summary": "Stream Conversation Tokens",
        "description": "Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.\n\nArgs:\n    conversation_id (UUID): The conversation ID context.\n    db (AsyncSession): Database session.\n    current_user (User): Authenticated user owning the conversation.\n    model_id (str | None): Targeted model ID.\n\nReturns:\n    StreamingResponse: Text/event-stream containing incremental tokens.",
        "operationId": "stream_conversation_tokens_api_v1_conversations_stream__conversation_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "model_id",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Model Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {}
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/chat/": {
      "get": {
        "tags": ["chat"],
        "summary": "List Conversations",
        "description": "Lists recent conversations for the current user.\n\nArgs:\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n    limit (int): Maximum number of conversations to return.\n    offset (int): Pagination offset.\n\nReturns:\n    list[Conversation]: Ordered list of conversations.",
        "operationId": "list_conversations_api_v1_chat__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "limit",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "default": 50,
              "title": "Limit"
            }
          },
          {
            "name": "offset",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "default": 0,
              "title": "Offset"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/ConversationResponse"
                  },
                  "title": "Response List Conversations Api V1 Chat  Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["chat"],
        "summary": "Create Conversation",
        "description": "Creates a new conversation and optionally seeds the first message.\n\nArgs:\n    payload (ConversationCreate): Conversation creation payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Conversation: Created conversation with messages and candidates.",
        "operationId": "create_conversation_api_v1_chat__post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/ConversationCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ConversationDetail"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/chat/{conversation_id}": {
      "put": {
        "tags": ["chat"],
        "summary": "Update Conversation",
        "description": "Updates the title for an existing conversation.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    payload (ConversationUpdate): Title update payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Conversation: Updated conversation model.",
        "operationId": "update_conversation_api_v1_chat__conversation_id__put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/ConversationUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ConversationResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "delete": {
        "tags": ["chat"],
        "summary": "Delete Conversation",
        "description": "Deletes a conversation and its messages.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.",
        "operationId": "delete_conversation_api_v1_chat__conversation_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/chat/{conversation_id}/messages": {
      "get": {
        "tags": ["chat"],
        "summary": "Get Messages",
        "description": "Returns the ordered message history for a conversation.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    list[Message]: Ordered messages with candidates.",
        "operationId": "get_messages_api_v1_chat__conversation_id__messages_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/MessageResponse"
                  },
                  "title": "Response Get Messages Api V1 Chat  Conversation Id  Messages Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["chat"],
        "summary": "Send Message",
        "description": "Appends a user message and generates assistant candidates.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    payload (MessageCreate): User message payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Message: Generated assistant message with candidates.",
        "operationId": "send_message_api_v1_chat__conversation_id__messages_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/MessageCreate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/MessageResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/chat/{conversation_id}/messages/{message_id}": {
      "get": {
        "tags": ["chat"],
        "summary": "Get Message",
        "description": "Polls a single message by ID within a conversation until its `status` transitions\n\nfrom `'pending'` to `'complete'` (or `'failed'`), returning the full `MessageResponse` record.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    message_id (UUID): Target message UUID.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    MessageResponse: Current state of the message including `status`, `candidates`, and `sql_preview`.",
        "operationId": "get_message_api_v1_chat__conversation_id__messages__message_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "message_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Message Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/MessageResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/chat/{conversation_id}/messages/{message_id}/vote": {
      "post": {
        "tags": ["chat"],
        "summary": "Vote Candidate",
        "description": "Records a user's vote for a specific generated candidate.\n\nArgs:\n    conversation_id (UUID): Target conversation UUID.\n    message_id (UUID): Target assistant message UUID.\n    payload (MessageVoteRequest): Winning candidate UUID payload.\n    current_user (User): Authenticated user.\n    db (AsyncSession): Active database session.\n\nReturns:\n    Message: Updated parent assistant message with selected candidate promoted.",
        "operationId": "vote_candidate_api_v1_chat__conversation_id__messages__message_id__vote_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "message_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Message Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/MessageVoteRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/MessageResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/chat/stream/{conversation_id}": {
      "get": {
        "tags": ["chat"],
        "summary": "Stream Conversation Tokens",
        "description": "Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.\n\nArgs:\n    conversation_id (UUID): The conversation ID context.\n    db (AsyncSession): Database session.\n    current_user (User): Authenticated user owning the conversation.\n    model_id (str | None): Targeted model ID.\n\nReturns:\n    StreamingResponse: Text/event-stream containing incremental tokens.",
        "operationId": "stream_conversation_tokens_api_v1_chat_stream__conversation_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "conversation_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Conversation Id"
            }
          },
          {
            "name": "model_id",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Model Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {}
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/analytics/alerts": {
      "get": {
        "tags": ["analytics"],
        "summary": "Get Capacity Alerts",
        "description": "Evaluates real-time DuckDB hospital census against configured AlertRules.\n\nArgs:\n    current_user (User): Authenticated user requesting alerts.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    list[BedCapacityAlert]: List of active capacity alerts exceeding configured thresholds.",
        "operationId": "get_capacity_alerts_api_v1_analytics_alerts_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/BedCapacityAlert"
                  },
                  "title": "Response Get Capacity Alerts Api V1 Analytics Alerts Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/analytics/llm": {
      "get": {
        "tags": ["analytics"],
        "summary": "List Llm Outputs",
        "description": "Returns a flattened, database-paginated (`UNION ALL`) view of chat, AI, and MPAX Arena candidates.\n\nArgs:\n    current_user (User): Authenticated user requesting LLM telemetry.\n    db (AsyncSession): Active transactional database session.\n    limit (int): Maximum number of combined rows to return.\n    offset (int): Number of rows to skip before returning results.\n\nReturns:\n    list[LlmOutputAnalyticsRow]: Combined and chronologically sorted LLM candidate telemetry rows.",
        "operationId": "list_llm_outputs_api_v1_analytics_llm_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "limit",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "default": 500,
              "title": "Limit"
            }
          },
          {
            "name": "offset",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "default": 0,
              "title": "Offset"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/LlmOutputAnalyticsRow"
                  },
                  "title": "Response List Llm Outputs Api V1 Analytics Llm Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/analytics/alert-rules/": {
      "get": {
        "tags": ["alert-rules"],
        "summary": "List Alert Rules",
        "description": "Lists all configured hospital capacity alert rules.\n\nArgs:\n    current_user (User): Authenticated requesting user.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    list[AlertRule]: List of active and inactive alert rules.",
        "operationId": "list_alert_rules_api_v1_analytics_alert_rules__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/AlertRuleResponse"
                  },
                  "title": "Response List Alert Rules Api V1 Analytics Alert Rules  Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["alert-rules"],
        "summary": "Create Alert Rule",
        "description": "Creates a new clinical alert rule with configured unit and occupancy threshold.\n\nArgs:\n    request (AlertRuleCreate): Creation payload with category, threshold, and severity.\n    current_user (User): Authenticated user.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    AlertRule: The newly created and persisted alert rule.",
        "operationId": "create_alert_rule_api_v1_analytics_alert_rules__post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/AlertRuleCreate"
              }
            }
          }
        },
        "responses": {
          "201": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/AlertRuleResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/analytics/alert-rules": {
      "get": {
        "tags": ["alert-rules"],
        "summary": "List Alert Rules",
        "description": "Lists all configured hospital capacity alert rules.\n\nArgs:\n    current_user (User): Authenticated requesting user.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    list[AlertRule]: List of active and inactive alert rules.",
        "operationId": "list_alert_rules_api_v1_analytics_alert_rules_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/AlertRuleResponse"
                  },
                  "title": "Response List Alert Rules Api V1 Analytics Alert Rules Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "post": {
        "tags": ["alert-rules"],
        "summary": "Create Alert Rule",
        "description": "Creates a new clinical alert rule with configured unit and occupancy threshold.\n\nArgs:\n    request (AlertRuleCreate): Creation payload with category, threshold, and severity.\n    current_user (User): Authenticated user.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    AlertRule: The newly created and persisted alert rule.",
        "operationId": "create_alert_rule_api_v1_analytics_alert_rules_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/AlertRuleCreate"
              }
            }
          }
        },
        "responses": {
          "201": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/AlertRuleResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/analytics/alert-rules/{rule_id}": {
      "get": {
        "tags": ["alert-rules"],
        "summary": "Get Alert Rule",
        "description": "Retrieves a single clinical alert rule by its UUID.\n\nArgs:\n    rule_id (UUID): Unique alert rule identifier.\n    current_user (User): Authenticated user.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    AlertRule: The requested alert rule entity.\n\nRaises:\n    HTTPException: 404 if the rule does not exist.",
        "operationId": "get_alert_rule_api_v1_analytics_alert_rules__rule_id__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "rule_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Rule Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/AlertRuleResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "put": {
        "tags": ["alert-rules"],
        "summary": "Update Alert Rule",
        "description": "Updates an existing clinical alert rule with partial attribute modifications.\n\nArgs:\n    rule_id (UUID): Unique alert rule identifier.\n    request (AlertRuleUpdate): Attributes to update.\n    current_user (User): Authenticated user.\n    db (AsyncSession): PostgreSQL async database session.\n\nReturns:\n    AlertRule: The updated alert rule entity.\n\nRaises:\n    HTTPException: 404 if the rule does not exist.",
        "operationId": "update_alert_rule_api_v1_analytics_alert_rules__rule_id__put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "rule_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Rule Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/AlertRuleUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/AlertRuleResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "delete": {
        "tags": ["alert-rules"],
        "summary": "Delete Alert Rule",
        "description": "Deletes an existing clinical alert rule by UUID.\n\nArgs:\n    rule_id (UUID): Unique alert rule identifier to remove.\n    current_user (User): Authenticated user.\n    db (AsyncSession): PostgreSQL async database session.\n\nRaises:\n    HTTPException: 404 if the rule does not exist.",
        "operationId": "delete_alert_rule_api_v1_analytics_alert_rules__rule_id__delete",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "rule_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "Rule Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "204": {
            "description": "Successful Response"
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/admin/settings": {
      "get": {
        "tags": ["admin"],
        "summary": "Read Admin Settings",
        "description": "Get system-wide admin settings like API keys and visible models.\n\nArgs:\n    db (AsyncSession): Active PostgreSQL session.\n    current_user (User): Authenticated administrator.\n\nReturns:\n    AdminSettingsResponse: Current admin settings state.",
        "operationId": "read_admin_settings_api_v1_admin_settings_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/AdminSettingsResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "put": {
        "tags": ["admin"],
        "summary": "Write Admin Settings",
        "description": "Update system-wide admin settings like API keys and visible models.\n\nArgs:\n    request (AdminSettingsUpdateRequest): Updated admin settings payload.\n    db (AsyncSession): Active PostgreSQL session.\n    current_user (User): Authenticated administrator.\n\nReturns:\n    AdminSettingsResponse: Updated admin settings state.",
        "operationId": "write_admin_settings_api_v1_admin_settings_put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/AdminSettingsUpdateRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/AdminSettingsResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/admin/llm/test-connection": {
      "post": {
        "tags": ["admin"],
        "summary": "Test Llm Connection",
        "description": "Tests connectivity and optional 1-token smoke inference for an LLM provider or model configuration.\n\nArgs:\n    request (LlmConnectionTestRequest): Provider, model, and optional override credentials.\n    db (AsyncSession): Active PostgreSQL session.\n    current_user (User): Authenticated administrator.\n\nReturns:\n    LlmProviderHealthResponse: Connection health status, latency, and remediation steps.",
        "operationId": "test_llm_connection_api_v1_admin_llm_test_connection_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/LlmConnectionTestRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/LlmProviderHealthResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/admin/users/": {
      "get": {
        "tags": ["admin-users"],
        "summary": "List Users",
        "description": "Lists hospital platform users with optional role filtering and email search.\n\nArgs:\n    db (AsyncSession): PostgreSQL async database session.\n    current_user (User): Requesting administrator user.\n    limit (int): Pagination batch size limit (1 - 200). Defaults to 50.\n    offset (int): Pagination record offset. Defaults to 0.\n    role (str | None): Optional clinical role filter. Defaults to None.\n    search (str | None): Optional email search substring. Defaults to None.\n\nReturns:\n    list[User]: Filtered list of registered user profiles.",
        "operationId": "list_users_api_v1_admin_users__get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "limit",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "maximum": 200,
              "minimum": 1,
              "default": 50,
              "title": "Limit"
            }
          },
          {
            "name": "offset",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "minimum": 0,
              "default": 0,
              "title": "Offset"
            }
          },
          {
            "name": "role",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Role"
            }
          },
          {
            "name": "search",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Search"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/UserResponse"
                  },
                  "title": "Response List Users Api V1 Admin Users  Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/admin/users": {
      "get": {
        "tags": ["admin-users"],
        "summary": "List Users",
        "description": "Lists hospital platform users with optional role filtering and email search.\n\nArgs:\n    db (AsyncSession): PostgreSQL async database session.\n    current_user (User): Requesting administrator user.\n    limit (int): Pagination batch size limit (1 - 200). Defaults to 50.\n    offset (int): Pagination record offset. Defaults to 0.\n    role (str | None): Optional clinical role filter. Defaults to None.\n    search (str | None): Optional email search substring. Defaults to None.\n\nReturns:\n    list[User]: Filtered list of registered user profiles.",
        "operationId": "list_users_api_v1_admin_users_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "limit",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "maximum": 200,
              "minimum": 1,
              "default": 50,
              "title": "Limit"
            }
          },
          {
            "name": "offset",
            "in": "query",
            "required": false,
            "schema": {
              "type": "integer",
              "minimum": 0,
              "default": 0,
              "title": "Offset"
            }
          },
          {
            "name": "role",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Role"
            }
          },
          {
            "name": "search",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Search"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "type": "array",
                  "items": {
                    "$ref": "#/components/schemas/UserResponse"
                  },
                  "title": "Response List Users Api V1 Admin Users Get"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/admin/users/{user_id}/role": {
      "put": {
        "tags": ["admin-users"],
        "summary": "Update User Role",
        "description": "Updates the clinical or administrative role assignment for a target user.\n\nArgs:\n    user_id (UUID): Target user identifier.\n    payload (UserRoleUpdate): Desired new clinical role string.\n    db (AsyncSession): PostgreSQL async database session.\n    current_user (User): Requesting administrator user.\n\nReturns:\n    User: The updated user profile entity.\n\nRaises:\n    HTTPException: 400 if the role is invalid, 404 if the user is not found.",
        "operationId": "update_user_role_api_v1_admin_users__user_id__role_put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "user_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "User Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/UserRoleUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/UserResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/admin/users/{user_id}/status": {
      "put": {
        "tags": ["admin-users"],
        "summary": "Update User Status",
        "description": "Activates or suspends a hospital user platform account.\n\nPrevents administrators from suspending their own active account.\n\nArgs:\n    user_id (UUID): Target user identifier.\n    payload (UserStatusUpdate): New active flag state.\n    db (AsyncSession): PostgreSQL async database session.\n    current_user (User): Requesting administrator user.\n\nReturns:\n    User: The updated user profile entity.\n\nRaises:\n    HTTPException: 400 if administrator attempts self-suspension, 404 if not found.",
        "operationId": "update_user_status_api_v1_admin_users__user_id__status_put",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "user_id",
            "in": "path",
            "required": true,
            "schema": {
              "type": "string",
              "format": "uuid",
              "title": "User Id"
            }
          },
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/UserStatusUpdate"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/UserResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/benchmarks/sql": {
      "get": {
        "tags": ["benchmarks"],
        "summary": "Get Sql Benchmarks",
        "description": "Returns the gold standard text-to-SQL benchmarks.\n\nReturns:\n    list[BenchmarkScenarioSchema]: Parsed benchmark list from benchmark_gold.json.",
        "operationId": "get_sql_benchmarks_api_v1_benchmarks_sql_get",
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "items": {
                    "$ref": "#/components/schemas/BenchmarkScenarioSchema"
                  },
                  "type": "array",
                  "title": "Response Get Sql Benchmarks Api V1 Benchmarks Sql Get"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/benchmarks/optimization": {
      "get": {
        "tags": ["benchmarks"],
        "summary": "Get Optimization Benchmarks",
        "description": "Returns the gold-standard Hospital Operations Optimization benchmarks across\n\nUse Case 1 (`service_unit`), Use Case 2 (`surgical_scheduling`), and Use Case 3 (`staffing_optimization`).\n\nReturns:\n    list[BenchmarkScenarioSchema]: Parsed optimization benchmark scenario items.",
        "operationId": "get_optimization_benchmarks_api_v1_benchmarks_optimization_get",
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "items": {
                    "$ref": "#/components/schemas/BenchmarkScenarioSchema"
                  },
                  "type": "array",
                  "title": "Response Get Optimization Benchmarks Api V1 Benchmarks Optimization Get"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/benchmarks/progress": {
      "post": {
        "tags": ["benchmarks"],
        "summary": "Post Benchmark Progress",
        "description": "Updates the benchmark progress telemetry state (Admin only).\n\nArgs:\n    payload (BenchmarkProgressUpdateRequest): Telemetry progress fields.\n    current_user (User): Authenticated administrator.\n\nReturns:\n    BenchmarkTelemetryStateDict: Updated telemetry state snapshot.",
        "operationId": "post_benchmark_progress_api_v1_benchmarks_progress_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "requestBody": {
          "required": true,
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/BenchmarkProgressUpdateRequest"
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/BenchmarkTelemetryStateDict"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      },
      "get": {
        "tags": ["benchmarks"],
        "summary": "Stream Benchmark Progress",
        "description": "Server-Sent Events (SSE) endpoint providing real-time telemetry on active benchmark runs.\n\nArgs:\n    poll_interval_seconds (float): Optional delay after emitting a telemetry frame.\n\nReturns:\n    StreamingResponse: SSE stream emitting live benchmark progress events.",
        "operationId": "stream_benchmark_progress_api_v1_benchmarks_progress_get",
        "parameters": [
          {
            "name": "poll_interval_seconds",
            "in": "query",
            "required": false,
            "schema": {
              "type": "number",
              "default": 0.0,
              "title": "Poll Interval Seconds"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {}
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/system/health": {
      "get": {
        "tags": ["system"],
        "summary": "Check aggregate system health and database readiness",
        "description": "Queries live health states for PostgreSQL, DuckDB, data ingestion, templates, and LLM configuration.\n\nReturns HTTP 503 Service Unavailable with the full SystemHealthResponse payload whenever\n`summary.status != \"healthy\"`.\n\nArgs:\n    response (Response): FastAPI response object for setting status code 503 when unhealthy.\n    strict (bool): Whether to require populated datasets and templates.\n\nReturns:\n    SystemHealthResponse: Consolidated system health model.",
        "operationId": "get_system_health_api_v1_system_health_get",
        "parameters": [
          {
            "name": "strict",
            "in": "query",
            "required": false,
            "schema": {
              "type": "boolean",
              "description": "If true, requires clinical datasets and templates to be populated.",
              "default": true,
              "title": "Strict"
            },
            "description": "If true, requires clinical datasets and templates to be populated."
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/SystemHealthResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/system/diagnostics": {
      "get": {
        "tags": ["system"],
        "summary": "Detailed system diagnostics and troubleshooting guides",
        "description": "Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides.\n\nRequires an authenticated user session.\n\nArgs:\n    response (Response): FastAPI response object for setting no-store cache headers.\n    current_user (User): The authenticated user making the request.\n\nReturns:\n    SystemDiagnosticsResponse: Detailed diagnostic summary with copyable fix commands.",
        "operationId": "get_system_diagnostics_api_v1_system_diagnostics_get",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/SystemDiagnosticsResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/api/v1/system/reingest": {
      "post": {
        "tags": ["system"],
        "summary": "Trigger manual CSV re-ingestion into DuckDB",
        "description": "Forces reload of all CSV datasets from the data folder into DuckDB tables.\n\nRequires administrative privileges.\n\nArgs:\n    current_user (User): The authenticated administrative user.\n\nReturns:\n    ReingestResponse: ReingestResponse with updated table row counts.",
        "operationId": "trigger_reingest_api_v1_system_reingest_post",
        "security": [
          {
            "OAuth2PasswordBearer": []
          }
        ],
        "parameters": [
          {
            "name": "token",
            "in": "query",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "description": "JWT token query parameter for stream/export upgrades",
              "title": "Token"
            },
            "description": "JWT token query parameter for stream/export upgrades"
          },
          {
            "name": "Accept-Language",
            "in": "header",
            "required": false,
            "schema": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "null"
                }
              ],
              "title": "Accept-Language"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/ReingestResponse"
                }
              }
            }
          },
          "422": {
            "description": "Validation Error",
            "content": {
              "application/json": {
                "schema": {
                  "$ref": "#/components/schemas/HTTPValidationError"
                }
              }
            }
          }
        }
      }
    },
    "/": {
      "get": {
        "summary": "Root",
        "description": "Health check endpoint for the API root.\n\nReturns:\n    dict[str, str]: Welcome status message dictionary.",
        "operationId": "root__get",
        "responses": {
          "200": {
            "description": "Successful Response",
            "content": {
              "application/json": {
                "schema": {
                  "additionalProperties": {
                    "type": "string"
                  },
                  "type": "object",
                  "title": "Response Root  Get"
                }
              }
            }
          }
        }
      }
    }
  },
  "components": {
    "schemas": {
      "AdminSettingsResponse": {
        "properties": {
          "api_keys": {
            "additionalProperties": {
              "type": "string"
            },
            "type": "object",
            "title": "Api Keys",
            "description": "Map of LLM provider slugs to masked configured API keys."
          },
          "visible_models": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Visible Models",
            "description": "List of model identifiers visible in the Arena and Widget selectors."
          },
          "configured_models": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Configured Models",
            "description": "Additional provider/model entries registered for any-llm."
          },
          "ollama_api_base": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Ollama Api Base",
            "description": "Optional custom Ollama HTTP base URL override."
          },
          "gemma4_sql_enabled": {
            "type": "boolean",
            "title": "Gemma4 Sql Enabled",
            "description": "Whether the specialized gemma-4-sql text-to-SQL engine is enabled.",
            "default": true
          },
          "gemma4_sql_backend": {
            "type": "string",
            "title": "Gemma4 Sql Backend",
            "description": "Selected gemma-4-sql execution backend ('mlx', 'jax', 'pytorch', 'keras', 'maxtext', 'api').",
            "default": "mlx"
          },
          "gemma4_sql_model_name": {
            "type": "string",
            "title": "Gemma4 Sql Model Name",
            "description": "Target gemma-4-sql model identifier.",
            "default": "google/gemma-4-sql-9b"
          },
          "gemma4_sql_api_base": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Gemma4 Sql Api Base",
            "description": "Optional gemma-4-sql serve HTTP endpoint URL."
          }
        },
        "type": "object",
        "title": "AdminSettingsResponse",
        "description": "Response schema containing the currently configured admin settings.\n\nAttributes:\n    api_keys (dict[str, str]): Map of provider slugs to configured API keys.\n    visible_models (list[str]): List of visible model IDs.\n    configured_models (list[str]): Additional `provider/model` or `provider:model` entries registered for `any-llm`.\n    ollama_api_base (str | None): Optional custom Ollama base URL override.\n    gemma4_sql_enabled (bool): Whether the `gemma-4-sql` text-to-SQL engine is enabled.\n    gemma4_sql_backend (str): Selected `gemma-4-sql` backend (`'mlx'`, `'jax'`, `'pytorch'`, `'keras'`, `'maxtext'`, `'api'`).\n    gemma4_sql_model_name (str): Target `gemma-4-sql` model identifier.\n    gemma4_sql_api_base (str | None): Optional `gemma-4-sql serve` HTTP endpoint URL."
      },
      "AdminSettingsUpdateRequest": {
        "properties": {
          "api_keys": {
            "additionalProperties": {
              "type": "string"
            },
            "type": "object",
            "title": "Api Keys",
            "description": "Map of LLM provider slugs to updated API keys."
          },
          "visible_models": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Visible Models",
            "description": "Updated list of visible model identifiers."
          },
          "configured_models": {
            "anyOf": [
              {
                "items": {
                  "type": "string"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Configured Models",
            "description": "Optional updated list of any-llm provider/model identifiers."
          },
          "ollama_api_base": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Ollama Api Base",
            "description": "Optional custom Ollama base URL override."
          },
          "gemma4_sql_enabled": {
            "anyOf": [
              {
                "type": "boolean"
              },
              {
                "type": "null"
              }
            ],
            "title": "Gemma4 Sql Enabled",
            "description": "Optional toggle enabling or disabling gemma-4-sql."
          },
          "gemma4_sql_backend": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Gemma4 Sql Backend",
            "description": "Optional gemma-4-sql execution backend override."
          },
          "gemma4_sql_model_name": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Gemma4 Sql Model Name",
            "description": "Optional gemma-4-sql model identifier override."
          },
          "gemma4_sql_api_base": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Gemma4 Sql Api Base",
            "description": "Optional gemma-4-sql serve HTTP endpoint override."
          }
        },
        "type": "object",
        "title": "AdminSettingsUpdateRequest",
        "description": "Request schema for updating admin settings.\n\nAttributes:\n    api_keys (dict[str, str]): Map of provider slugs to configured API keys.\n    visible_models (list[str]): List of visible model IDs.\n    configured_models (list[str] | None): Optional list of `any-llm` model identifiers (`provider/model`).\n    ollama_api_base (str | None): Optional custom Ollama base URL override.\n    gemma4_sql_enabled (bool | None): Optional toggle for `gemma-4-sql`.\n    gemma4_sql_backend (str | None): Optional `gemma-4-sql` backend override.\n    gemma4_sql_model_name (str | None): Optional `gemma-4-sql` model identifier override.\n    gemma4_sql_api_base (str | None): Optional `gemma-4-sql serve` endpoint override."
      },
      "AlertRuleCreate": {
        "properties": {
          "unit_category": {
            "type": "string",
            "maxLength": 100,
            "minLength": 1,
            "title": "Unit Category",
            "description": "Target hospital unit or department category."
          },
          "threshold_percentage": {
            "type": "number",
            "maximum": 100.0,
            "minimum": 1.0,
            "title": "Threshold Percentage",
            "description": "Bed occupancy trigger percentage (1.0-100.0)."
          },
          "severity": {
            "$ref": "#/components/schemas/AlertSeverity",
            "description": "Alert severity classification.",
            "default": "WARNING"
          },
          "is_active": {
            "type": "boolean",
            "title": "Is Active",
            "description": "Whether the alert rule is actively evaluated.",
            "default": true
          }
        },
        "type": "object",
        "required": ["unit_category", "threshold_percentage"],
        "title": "AlertRuleCreate",
        "description": "Payload for creating a new clinical alert rule."
      },
      "AlertRuleResponse": {
        "properties": {
          "unit_category": {
            "type": "string",
            "maxLength": 100,
            "minLength": 1,
            "title": "Unit Category",
            "description": "Target hospital unit or department category."
          },
          "threshold_percentage": {
            "type": "number",
            "maximum": 100.0,
            "minimum": 1.0,
            "title": "Threshold Percentage",
            "description": "Bed occupancy trigger percentage (1.0-100.0)."
          },
          "severity": {
            "$ref": "#/components/schemas/AlertSeverity",
            "description": "Alert severity classification.",
            "default": "WARNING"
          },
          "is_active": {
            "type": "boolean",
            "title": "Is Active",
            "description": "Whether the alert rule is actively evaluated.",
            "default": true
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the alert rule."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC timestamp when the alert rule was registered."
          }
        },
        "type": "object",
        "required": [
          "unit_category",
          "threshold_percentage",
          "id",
          "created_at"
        ],
        "title": "AlertRuleResponse",
        "description": "Response model representing a persisted clinical alert rule.\n\nAttributes:\n    id (UUID): Unique rule identifier.\n    created_at (datetime): Rule registration timestamp."
      },
      "AlertRuleUpdate": {
        "properties": {
          "unit_category": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 100,
                "minLength": 1
              },
              {
                "type": "null"
              }
            ],
            "title": "Unit Category",
            "description": "Optional updated hospital unit or department category."
          },
          "threshold_percentage": {
            "anyOf": [
              {
                "type": "number",
                "maximum": 100.0,
                "minimum": 1.0
              },
              {
                "type": "null"
              }
            ],
            "title": "Threshold Percentage",
            "description": "Optional updated occupancy threshold percentage (1.0-100.0)."
          },
          "severity": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/AlertSeverity"
              },
              {
                "type": "null"
              }
            ],
            "description": "Optional updated alert severity classification."
          },
          "is_active": {
            "anyOf": [
              {
                "type": "boolean"
              },
              {
                "type": "null"
              }
            ],
            "title": "Is Active",
            "description": "Optional updated active evaluation flag."
          }
        },
        "type": "object",
        "title": "AlertRuleUpdate",
        "description": "Payload for updating an existing clinical alert rule with partial attributes.\n\nAttributes:\n    unit_category (str | None): Updated unit or department category.\n    threshold_percentage (float | None): Updated trigger percentage.\n    severity (AlertSeverity | None): Updated severity classification.\n    is_active (bool | None): Updated active evaluation flag."
      },
      "AlertSeverity": {
        "type": "string",
        "enum": ["INFO", "WARNING", "CRITICAL"],
        "title": "AlertSeverity",
        "description": "Severity classification for bed occupancy alerts.\n\nAttributes:\n    INFO (str): Informational occupancy threshold notification.\n    WARNING (str): Elevated occupancy warning requiring proactive bed coordination.\n    CRITICAL (str): Critical capacity saturation alert requiring immediate escalation."
      },
      "BedCapacityAlert": {
        "properties": {
          "unit_category": {
            "type": "string",
            "title": "Unit Category",
            "description": "Hospital unit or department category triggering the alert."
          },
          "current_census": {
            "type": "integer",
            "title": "Current Census",
            "description": "Current inpatient headcount in the unit."
          },
          "max_capacity": {
            "type": "integer",
            "title": "Max Capacity",
            "description": "Staffed physical bed capacity of the unit."
          },
          "occupancy_percentage": {
            "type": "number",
            "title": "Occupancy Percentage",
            "description": "Computed bed occupancy percentage."
          },
          "threshold_percentage": {
            "type": "number",
            "title": "Threshold Percentage",
            "description": "Configured rule trigger threshold percentage."
          },
          "severity": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/AlertSeverity"
              },
              {
                "type": "string",
                "enum": ["INFO", "WARNING", "CRITICAL"]
              }
            ],
            "title": "Severity",
            "description": "Triggered alert severity classification."
          },
          "message": {
            "type": "string",
            "title": "Message",
            "description": "Actionable human-readable capacity alert message."
          },
          "timestamp": {
            "type": "string",
            "format": "date-time",
            "title": "Timestamp",
            "description": "UTC timestamp when the alert was evaluated."
          }
        },
        "type": "object",
        "required": [
          "unit_category",
          "current_census",
          "max_capacity",
          "occupancy_percentage",
          "threshold_percentage",
          "severity",
          "message",
          "timestamp"
        ],
        "title": "BedCapacityAlert",
        "description": "Real-time capacity alert triggered when unit occupancy exceeds configured thresholds.\n\nAttributes:\n    unit_category (str): Hospital unit or department category triggering the alert.\n    current_census (int): Current inpatient headcount in the unit.\n    max_capacity (int): Staffed physical bed capacity of the unit.\n    occupancy_percentage (float): Computed occupancy percentage (`0.0`-`200.0`).\n    threshold_percentage (float): Configured rule trigger threshold percentage.\n    severity (AlertSeverity | Literal[\"INFO\", \"WARNING\", \"CRITICAL\"]): Triggered alert severity level.\n    message (str): Localized actionable capacity alert description.\n    timestamp (datetime): UTC timestamp when the alert was evaluated."
      },
      "BenchmarkProgressUpdateRequest": {
        "properties": {
          "active": {
            "type": "boolean",
            "title": "Active",
            "description": "True while a benchmark evaluation run is actively executing."
          },
          "completed": {
            "type": "integer",
            "title": "Completed",
            "description": "Number of benchmark scenarios evaluated so far."
          },
          "total": {
            "type": "integer",
            "title": "Total",
            "description": "Total benchmark scenarios scheduled in the active run."
          },
          "current_model": {
            "type": "string",
            "title": "Current Model",
            "description": "Identifier of the model currently being evaluated."
          },
          "current_status": {
            "type": "string",
            "title": "Current Status",
            "description": "Human-readable step or status message."
          },
          "eta_seconds": {
            "type": "integer",
            "title": "Eta Seconds",
            "description": "Estimated seconds remaining until completion.",
            "default": 0
          }
        },
        "type": "object",
        "required": [
          "active",
          "completed",
          "total",
          "current_model",
          "current_status"
        ],
        "title": "BenchmarkProgressUpdateRequest",
        "description": "Request payload for updating active benchmark execution progress telemetry.\n\nAttributes:\n    active (bool): True while a benchmark evaluation run is actively executing.\n    completed (int): Number of benchmark scenarios evaluated so far.\n    total (int): Total benchmark scenarios scheduled in the active run.\n    current_model (str): Identifier of the model currently being evaluated.\n    current_status (str): Human-readable step or status message.\n    eta_seconds (int): Estimated seconds remaining until completion."
      },
      "BenchmarkScenarioSchema": {
        "properties": {
          "id": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Id",
            "description": "Optional unique benchmark scenario identifier."
          },
          "use_case": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Use Case",
            "description": "Optional optimization use case ('service_unit', 'surgical_scheduling', 'staffing_optimization')."
          },
          "institution_id": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Institution Id",
            "description": "Optional partner hospital institution identifier."
          },
          "theme": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Theme",
            "description": "Clinical operational theme or category label."
          },
          "question": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Question",
            "description": "Natural-language analytical question for SQL benchmarks."
          },
          "gold_sql": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Gold Sql",
            "description": "Reference gold-standard DuckDB SQL query."
          },
          "complexity": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Complexity",
            "description": "Scenario difficulty tier ('Low', 'Medium', 'High')."
          },
          "prompt": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Prompt",
            "description": "Natural-language decision-maker prompt for optimization benchmarks."
          },
          "scenario": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Scenario",
            "description": "Scenario summary label."
          },
          "expected_constraints_json": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/ExpectedConstraintsPayload"
              },
              {
                "type": "null"
              }
            ],
            "description": "Gold-standard extracted optimization constraints across Use Cases 1-3."
          },
          "expert_baseline_metrics": {
            "anyOf": [
              {
                "additionalProperties": {
                  "type": "number"
                },
                "type": "object"
              },
              {
                "type": "null"
              }
            ],
            "title": "Expert Baseline Metrics",
            "description": "Reference expert DES baseline metric values."
          },
          "demand_data": {
            "anyOf": [
              {
                "items": {
                  "$ref": "#/components/schemas/ServiceDemandEntrySchema"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Demand Data",
            "description": "Optional clinical service demand entries."
          },
          "base_capacity": {
            "anyOf": [
              {
                "additionalProperties": {
                  "type": "number"
                },
                "type": "object"
              },
              {
                "type": "null"
              }
            ],
            "title": "Base Capacity",
            "description": "Optional unit capacity dictionary."
          },
          "expected_metrics": {
            "anyOf": [
              {
                "additionalProperties": {
                  "type": "number"
                },
                "type": "object"
              },
              {
                "type": "null"
              }
            ],
            "title": "Expected Metrics",
            "description": "Optional expected metrics dictionary."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "BenchmarkScenarioSchema",
        "description": "Strongly typed Pydantic model for SQL and Optimization benchmark entries.\n\nAttributes:\n    id (str | None): Optional unique scenario identifier.\n    use_case (str | None): Optional optimization use case (`service_unit`, `surgical_scheduling`, `staffing_optimization`).\n    institution_id (str | None): Optional hospital institution identifier.\n    theme (str | None): Clinical theme or category label.\n    question (str | None): Natural-language analytical question (SQL benchmarks).\n    gold_sql (str | None): Reference gold-standard DuckDB SQL query (SQL benchmarks).\n    complexity (str | None): Complexity tier (`Low`, `Medium`, `High`).\n    prompt (str | None): Natural-language optimization prompt (Optimization benchmarks).\n    scenario (str | None): Scenario identifier or summary label.\n    expected_constraints_json (ExpectedConstraintsPayload | None): Gold-standard extracted constraint payload.\n    expert_baseline_metrics (dict[str, float] | None): Reference DES baseline metric values.\n    demand_data (list[ServiceDemandEntrySchema] | None): Optional clinical service demand entries.\n    base_capacity (dict[str, float] | None): Optional unit capacity dictionary.\n    expected_metrics (dict[str, float] | None): Optional expected metrics dictionary."
      },
      "BenchmarkTelemetryStateDict": {
        "properties": {
          "active": {
            "type": "boolean",
            "title": "Active"
          },
          "completed": {
            "type": "integer",
            "title": "Completed"
          },
          "total": {
            "type": "integer",
            "title": "Total"
          },
          "current_model": {
            "type": "string",
            "title": "Current Model"
          },
          "status": {
            "type": "string",
            "title": "Status"
          },
          "eta_seconds": {
            "type": "integer",
            "title": "Eta Seconds"
          }
        },
        "type": "object",
        "required": [
          "active",
          "completed",
          "total",
          "current_model",
          "status",
          "eta_seconds"
        ],
        "title": "BenchmarkTelemetryStateDict",
        "description": "Typed dictionary representing real-time benchmark execution progress state.\n\nAttributes:\n    active (bool): Whether a benchmark run is currently executing.\n    completed (int): Number of benchmark scenarios completed.\n    total (int): Total number of scenarios in the test matrix.\n    current_model (str): Currently evaluated LLM model tag.\n    status (str): Current execution phase description.\n    eta_seconds (int): Estimated remaining seconds to completion."
      },
      "Body_login_access_token_api_v1_auth_login_post": {
        "properties": {
          "grant_type": {
            "anyOf": [
              {
                "type": "string",
                "pattern": "^password$"
              },
              {
                "type": "null"
              }
            ],
            "title": "Grant Type"
          },
          "username": {
            "type": "string",
            "title": "Username"
          },
          "password": {
            "type": "string",
            "format": "password",
            "title": "Password"
          },
          "scope": {
            "type": "string",
            "title": "Scope",
            "default": ""
          },
          "client_id": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Client Id"
          },
          "client_secret": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "format": "password",
            "title": "Client Secret"
          }
        },
        "type": "object",
        "required": ["username", "password"],
        "title": "Body_login_access_token_api_v1_auth_login_post"
      },
      "ColumnInfo": {
        "properties": {
          "name": {
            "type": "string",
            "title": "Name",
            "description": "Column identifier in the DuckDB table."
          },
          "type": {
            "type": "string",
            "title": "Type",
            "description": "DuckDB SQL data type name (e.g., 'VARCHAR', 'BIGINT')."
          }
        },
        "type": "object",
        "required": ["name", "type"],
        "title": "ColumnInfo",
        "description": "Metadata for a single DuckDB analytical column.\n\nAttributes:\n    name (str): Column identifier in the DuckDB table.\n    type (str): DuckDB SQL data type name (e.g., `'VARCHAR'`, `'BIGINT'`, `'TIMESTAMP'`)."
      },
      "ConversationCreate": {
        "properties": {
          "title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Title",
            "description": "Optional human-readable conversation title."
          },
          "message": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Message",
            "description": "Initial message to kickstart the chat."
          },
          "target_models": {
            "anyOf": [
              {
                "items": {
                  "type": "string"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Target Models",
            "description": "Optional list of model IDs to query."
          },
          "auto_execute_sql": {
            "type": "boolean",
            "title": "Auto Execute Sql",
            "description": "Whether to automatically execute generated SQL against read-only DuckDB.",
            "default": true
          },
          "async_poll": {
            "type": "boolean",
            "title": "Async Poll",
            "description": "If true, immediately returns a 'pending' assistant MessageResponse and completes LLM generation asynchronously in the background for polling.",
            "default": false
          }
        },
        "type": "object",
        "title": "ConversationCreate",
        "description": "Payload for starting a new conversation thread.\n\nAttributes:\n    message (str | None): Optional initial user message to seed the first turn.\n    target_models (list[str] | None): Optional list of specific model IDs to query.\n    auto_execute_sql (bool): Whether to automatically execute generated SQL against read-only DuckDB.\n    async_poll (bool): If True, returns a `'pending'` assistant placeholder for background polling."
      },
      "ConversationDetail": {
        "properties": {
          "title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Title",
            "description": "Optional human-readable conversation title."
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the conversation."
          },
          "user_id": {
            "type": "string",
            "format": "uuid",
            "title": "User Id",
            "description": "UUID of the user who owns the conversation."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC timestamp when the conversation started."
          },
          "updated_at": {
            "type": "string",
            "format": "date-time",
            "title": "Updated At",
            "description": "UTC timestamp of the most recent conversation activity."
          },
          "messages": {
            "items": {
              "$ref": "#/components/schemas/MessageResponse"
            },
            "type": "array",
            "title": "Messages",
            "description": "Chronological message history for the conversation."
          }
        },
        "type": "object",
        "required": ["id", "user_id", "created_at", "updated_at"],
        "title": "ConversationDetail",
        "description": "Detailed conversation view including ordered message history.\n\nAttributes:\n    messages (list[MessageResponse]): Chronological message history for the conversation."
      },
      "ConversationResponse": {
        "properties": {
          "title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Title",
            "description": "Optional human-readable conversation title."
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the conversation."
          },
          "user_id": {
            "type": "string",
            "format": "uuid",
            "title": "User Id",
            "description": "UUID of the user who owns the conversation."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC timestamp when the conversation started."
          },
          "updated_at": {
            "type": "string",
            "format": "date-time",
            "title": "Updated At",
            "description": "UTC timestamp of the most recent conversation activity."
          }
        },
        "type": "object",
        "required": ["id", "user_id", "created_at", "updated_at"],
        "title": "ConversationResponse",
        "description": "API Response model for conversation summary metadata.\n\nAttributes:\n    id (UUID): Unique conversation UUID.\n    user_id (UUID): Owner user UUID.\n    created_at (datetime): UTC timestamp when the conversation started.\n    updated_at (datetime): UTC timestamp of the most recent message activity."
      },
      "ConversationUpdate": {
        "properties": {
          "title": {
            "type": "string",
            "maxLength": 100,
            "minLength": 1,
            "title": "Title",
            "description": "Updated human-readable conversation title."
          }
        },
        "type": "object",
        "required": ["title"],
        "title": "ConversationUpdate",
        "description": "Payload for updating conversation metadata (e.g., renaming).\n\nAttributes:\n    title (str): Updated conversation title (`1`-`100` chars)."
      },
      "CustomCensusCalibrationResponse": {
        "properties": {
          "hospital_name": {
            "type": "string",
            "title": "Hospital Name",
            "description": "Calibrated hospital display name."
          },
          "zero_phi_screen_passed": {
            "type": "boolean",
            "title": "Zero Phi Screen Passed",
            "description": "True confirming automated non-PHI column and pattern screening succeeded.",
            "default": true
          },
          "derived_profile": {
            "$ref": "#/components/schemas/InstitutionProfileSchema",
            "description": "Derived non-PHI hospital institution profile."
          },
          "lora_adapter_norm": {
            "type": "number",
            "title": "Lora Adapter Norm",
            "description": "Frobenius norm of the JAX LoRA calibration update computed on local priors."
          },
          "footprint_estimate": {
            "$ref": "#/components/schemas/TpuOperationalCostEstimate",
            "description": "Annual discrete data-point and TPU spot-cost summary."
          },
          "solution": {
            "$ref": "#/components/schemas/OptimizationSolutionPayload",
            "description": "Solved JAX/MPAX service-unit bed allocation on the custom dataset."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "hospital_name",
          "derived_profile",
          "lora_adapter_norm",
          "footprint_estimate",
          "solution"
        ],
        "title": "CustomCensusCalibrationResponse",
        "description": "Response returned after screening, calibrating, and solving a custom non-PHI hospital census upload.\n\nAttributes:\n    hospital_name (str): Calibrated hospital name.\n    zero_phi_screen_passed (bool): Guaranteed True when PHI column/pattern screening succeeds.\n    derived_profile (InstitutionProfileSchema): Derived non-PHI hospital institution profile.\n    lora_adapter_norm (float): Frobenius norm of the JAX LoRA calibration update computed on local priors.\n    footprint_estimate (TpuOperationalCostEstimate): Annual discrete data-point and TPU spot-cost summary.\n    solution (OptimizationSolutionPayload): Solved JAX/MPAX service-unit bed allocation on the custom dataset."
      },
      "CustomCensusRowInput": {
        "properties": {
          "unit": {
            "type": "string",
            "title": "Unit",
            "description": "Hospital unit label (e.g., 'PCU 350')."
          },
          "service": {
            "type": "string",
            "title": "Service",
            "description": "Clinical service name (e.g., 'General Pediatrics')."
          },
          "patient_days": {
            "type": "number",
            "minimum": 0.0,
            "title": "Patient Days",
            "description": "Total patient days over the reporting window (>= 0)."
          },
          "licensed_beds": {
            "type": "integer",
            "minimum": 1.0,
            "title": "Licensed Beds",
            "description": "Physical bed capacity of the unit (>= 1)."
          },
          "is_home_unit": {
            "type": "boolean",
            "title": "Is Home Unit",
            "description": "Whether unit is a designated home unit for service.",
            "default": true
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": ["unit", "service", "patient_days", "licensed_beds"],
        "title": "CustomCensusRowInput",
        "description": "Single non-PHI unit-by-service patient-day record uploaded by hospital/clinic staff.\n\nAttributes:\n    unit (str): Hospital unit label (e.g., `'PCU 350'`).\n    service (str): Clinical service name (e.g., `'General Pediatrics'`).\n    patient_days (float): Total patient days over the reporting window (>= 0).\n    licensed_beds (int): Physical bed capacity of `unit` (>= 1).\n    is_home_unit (bool): Whether `unit` is a designated home unit for `service`."
      },
      "CustomCensusUploadRequest": {
        "properties": {
          "hospital_name": {
            "type": "string",
            "title": "Hospital Name",
            "description": "Display name for the custom hospital or clinic dataset.",
            "default": "Custom Partner Hospital"
          },
          "csv_text": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Csv Text",
            "description": "Optional CSV text with headers unit,service,patient_days,licensed_beds,is_home_unit."
          },
          "rows": {
            "items": {
              "$ref": "#/components/schemas/CustomCensusRowInput"
            },
            "type": "array",
            "title": "Rows",
            "description": "Optional structured census rows used when csv_text is omitted."
          },
          "prompt": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Prompt",
            "description": "Optional natural-language constraint prompt applied to the custom census solve."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "title": "CustomCensusUploadRequest",
        "description": "Request payload allowing non-technical hospital/clinic staff to upload non-PHI census CSV or JSON rows,\n\ncalibrate operational parameters, and immediately solve a Use Case 1 MPAX bed reassignment.\n\nAttributes:\n    hospital_name (str): Display name for the custom hospital/clinic dataset.\n    csv_text (str | None): Optional CSV text with headers `unit,service,patient_days,licensed_beds,is_home_unit`.\n    rows (list[CustomCensusRowInput]): Optional structured census rows (used when `csv_text` is omitted).\n    prompt (str | None): Optional natural-language constraint prompt applied to the custom census solve."
      },
      "DashboardCreate": {
        "properties": {
          "name": {
            "type": "string",
            "title": "Name",
            "description": "Human-readable dashboard display name."
          }
        },
        "type": "object",
        "required": ["name"],
        "title": "DashboardCreate",
        "description": "Payload for creating a new Dashboard."
      },
      "DashboardResponse": {
        "properties": {
          "name": {
            "type": "string",
            "title": "Name",
            "description": "Human-readable dashboard display name."
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the dashboard."
          },
          "owner_id": {
            "type": "string",
            "format": "uuid",
            "title": "Owner Id",
            "description": "UUID of the user who owns the dashboard."
          },
          "permission_level": {
            "type": "string",
            "title": "Permission Level",
            "description": "Effective permission level for the caller ('OWNER', 'EDIT', or 'VIEW').",
            "default": "OWNER"
          },
          "widgets": {
            "items": {
              "$ref": "#/components/schemas/WidgetResponse"
            },
            "type": "array",
            "title": "Widgets",
            "description": "Ordered widgets configured on the dashboard."
          }
        },
        "type": "object",
        "required": ["name", "id", "owner_id"],
        "title": "DashboardResponse",
        "description": "API Response model for a persisted Dashboard including ordered widgets and caller permission level.\n\nAttributes:\n    id (UUID): Unique dashboard UUID.\n    owner_id (UUID): UUID of the owning user.\n    permission_level (str): Effective permission level granted to the authenticated caller (`'OWNER'`, `'EDIT'`, or `'VIEW'`).\n    widgets (list[WidgetResponse]): Ordered widgets configured on the dashboard."
      },
      "DashboardShareCreate": {
        "properties": {
          "user_email": {
            "type": "string",
            "title": "User Email",
            "description": "Email address of the collaborator receiving access."
          },
          "permission_level": {
            "type": "string",
            "title": "Permission Level",
            "description": "Requested access level ('VIEW' or 'EDIT').",
            "default": "VIEW"
          }
        },
        "type": "object",
        "required": ["user_email"],
        "title": "DashboardShareCreate",
        "description": "Payload for sharing a dashboard with another user by email.\n\nAttributes:\n    user_email (str): Email address of the collaborator receiving access.\n    permission_level (str): Requested access level (`'VIEW'` or `'EDIT'`)."
      },
      "DashboardShareResponse": {
        "properties": {
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the share grant."
          },
          "dashboard_id": {
            "type": "string",
            "format": "uuid",
            "title": "Dashboard Id",
            "description": "UUID of the shared dashboard."
          },
          "user_id": {
            "type": "string",
            "format": "uuid",
            "title": "User Id",
            "description": "UUID of the recipient collaborator user."
          },
          "user_email": {
            "type": "string",
            "title": "User Email",
            "description": "Email address of the recipient collaborator."
          },
          "permission_level": {
            "type": "string",
            "title": "Permission Level",
            "description": "Granted access level ('VIEW' or 'EDIT')."
          }
        },
        "type": "object",
        "required": [
          "id",
          "dashboard_id",
          "user_id",
          "user_email",
          "permission_level"
        ],
        "title": "DashboardShareResponse",
        "description": "API Response model for an active dashboard share grant.\n\nAttributes:\n    id (UUID): Unique share grant UUID.\n    dashboard_id (UUID): Shared dashboard UUID.\n    user_id (UUID): Recipient collaborator user UUID.\n    user_email (str): Recipient collaborator email address.\n    permission_level (str): Granted access level (`'VIEW'` or `'EDIT'`)."
      },
      "DataHealthSchema": {
        "properties": {
          "status": {
            "type": "string",
            "title": "Status",
            "description": "Dataset readiness status: ready, empty, or critical.",
            "default": "ready"
          },
          "table_count": {
            "type": "integer",
            "title": "Table Count",
            "description": "Total number of clinical dataset tables.",
            "default": 0
          },
          "tables": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Tables",
            "description": "List of available clinical dataset tables."
          },
          "has_default_data": {
            "type": "boolean",
            "title": "Has Default Data",
            "description": "True if default hospital_data.csv was found."
          },
          "fallback_generated": {
            "type": "boolean",
            "title": "Fallback Generated",
            "description": "True if synthetic fallback sample data was generated."
          },
          "missing_files": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Missing Files",
            "description": "List of expected files not found."
          },
          "row_counts": {
            "additionalProperties": {
              "type": "integer"
            },
            "type": "object",
            "title": "Row Counts",
            "description": "Row count per ingested dataset."
          }
        },
        "type": "object",
        "required": ["has_default_data", "fallback_generated"],
        "title": "DataHealthSchema",
        "description": "Schema for clinical dataset health and availability.\n\nAttributes:\n    status (str): Dataset readiness status (`ready`, `empty`, `critical`).\n    table_count (int): Total number of clinical dataset tables.\n    tables (list[str]): List of available clinical dataset tables.\n    has_default_data (bool): True if default `hospital_data.csv` was found.\n    fallback_generated (bool): True if synthetic fallback sample data was generated.\n    missing_files (list[str]): List of expected CSV files not found.\n    row_counts (dict[str, int]): Row count per ingested dataset."
      },
      "DatabaseSummarySchema": {
        "properties": {
          "postgres": {
            "type": "boolean",
            "title": "Postgres",
            "description": "True if PostgreSQL is connected and reachable.",
            "default": true
          },
          "duckdb": {
            "type": "boolean",
            "title": "Duckdb",
            "description": "True if DuckDB analytics storage is ready.",
            "default": true
          }
        },
        "type": "object",
        "title": "DatabaseSummarySchema",
        "description": "Schema for boolean connectivity summary across PostgreSQL and DuckDB.\n\nAttributes:\n    postgres (bool): True if PostgreSQL is connected and reachable.\n    duckdb (bool): True if DuckDB analytics storage is ready."
      },
      "DecimalScalar": {
        "type": "number",
        "description": "Exact decimal scalar value."
      },
      "DesEvaluationSummary": {
        "properties": {
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Evaluated clinical optimization use case."
          },
          "replications": {
            "type": "integer",
            "title": "Replications",
            "description": "Number of vectorized JAX Monte Carlo DES trajectories.",
            "default": 128
          },
          "horizon_days": {
            "type": "integer",
            "title": "Horizon Days",
            "description": "Simulated operational horizon in days.",
            "default": 180
          },
          "overall_expert_gap_pct": {
            "type": "number",
            "title": "Overall Expert Gap Pct",
            "description": "Relative optimality gap (%) versus the expert baseline."
          },
          "metrics": {
            "items": {
              "$ref": "#/components/schemas/ExpertBaselineMetricItem"
            },
            "type": "array",
            "title": "Metrics",
            "description": "Breakdown of primary clinical and financial evaluation metrics."
          },
          "propensity_los_impact": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/PropensityLosImpactSchema"
              },
              {
                "type": "null"
              }
            ],
            "description": "Propensity-matched length-of-stay impact estimate for Use Case 1."
          },
          "postop_mean_to_median_ratio": {
            "anyOf": [
              {
                "type": "number"
              },
              {
                "type": "null"
              }
            ],
            "title": "Postop Mean To Median Ratio",
            "description": "Post-operative mean-to-median length-of-stay tail ratio for Use Case 2."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": ["use_case", "overall_expert_gap_pct", "metrics"],
        "title": "DesEvaluationSummary",
        "description": "JAX Discrete Event Simulation (DES) evaluation summary comparing the user's MPAX solution\n\nagainst the manual hospital baseline and the expert-attained baseline.\n\nAttributes:\n    use_case (OptimizationUseCase): Evaluated use case.\n    replications (int): Number of vectorized JAX Monte Carlo DES trajectories simulated.\n    horizon_days (int): Simulated operational horizon in days.\n    overall_expert_gap_pct (float): Relative optimality gap (%) vs. the expert baseline (0% = matches expert).\n    metrics (list[ExpertBaselineMetricItem]): Breakdown of primary clinical and financial metrics.\n    propensity_los_impact (PropensityLosImpactSchema | None): Propensity-matched LOS estimate (for Use Case 1).\n    postop_mean_to_median_ratio (float | None): Post-op admission tail ratio (for Use Case 2)."
      },
      "DiagnosticWarningSchema": {
        "properties": {
          "code": {
            "type": "string",
            "title": "Code",
            "description": "Unique code identifying the warning category."
          },
          "message": {
            "type": "string",
            "title": "Message",
            "description": "Human-readable warning message."
          },
          "severity": {
            "type": "string",
            "title": "Severity",
            "description": "Severity classification (e.g., info, warning, critical)."
          },
          "remediation": {
            "type": "string",
            "title": "Remediation",
            "description": "Recommended troubleshooting action."
          },
          "timestamp": {
            "type": "string",
            "title": "Timestamp",
            "description": "ISO timestamp when warning was recorded."
          }
        },
        "type": "object",
        "required": ["code", "message", "severity", "remediation", "timestamp"],
        "title": "DiagnosticWarningSchema",
        "description": "Schema for diagnostic warning items.\n\nAttributes:\n    code (str): Unique code identifying the warning category.\n    message (str): Human-readable warning message.\n    severity (str): Severity classification (`info`, `warning`, `critical`).\n    remediation (str): Recommended troubleshooting action.\n    timestamp (str): ISO-8601 timestamp when the warning was recorded."
      },
      "DuckDbHealthSchema": {
        "properties": {
          "status": {
            "type": "string",
            "title": "Status",
            "description": "Storage and query engine status (e.g. ready, error)."
          },
          "path": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Path",
            "description": "Database file path."
          },
          "tables": {
            "additionalProperties": {
              "type": "integer"
            },
            "type": "object",
            "title": "Tables",
            "description": "Map of table names to row counts."
          },
          "total_tables": {
            "type": "integer",
            "title": "Total Tables",
            "description": "Total number of registered analytics tables.",
            "default": 0
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Error message if storage validation failed."
          },
          "jaeb_duckdb_path": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Jaeb Duckdb Path",
            "description": "Resolved path to read-only Jaeb T1D DuckDB file."
          },
          "jaeb_attached": {
            "type": "boolean",
            "title": "Jaeb Attached",
            "description": "True if Jaeb T1D DuckDB is attached in read-only mode.",
            "default": false
          }
        },
        "type": "object",
        "required": ["status"],
        "title": "DuckDbHealthSchema",
        "description": "Schema for DuckDB analytics engine status.\n\nAttributes:\n    status (str): Storage and query engine status (`ready`, `error`).\n    path (str | None): Database file path.\n    tables (dict[str, int]): Map of table names to row counts.\n    total_tables (int): Total number of registered analytics tables.\n    error (str | None): Error message if storage validation failed.\n    jaeb_duckdb_path (str | None): Resolved path to read-only Jaeb T1D DuckDB file.\n    jaeb_attached (bool): True if Jaeb T1D DuckDB is attached in read-only mode."
      },
      "EnvironmentChecksSchema": {
        "properties": {
          "postgres_server": {
            "type": "string",
            "title": "Postgres Server",
            "description": "Configured PostgreSQL server hostname.",
            "default": ""
          },
          "postgres_port": {
            "type": "integer",
            "title": "Postgres Port",
            "description": "Configured PostgreSQL TCP port.",
            "default": 5432
          },
          "postgres_database": {
            "type": "string",
            "title": "Postgres Database",
            "description": "Configured PostgreSQL database name.",
            "default": ""
          },
          "postgres_user": {
            "type": "string",
            "title": "Postgres User",
            "description": "Configured PostgreSQL username.",
            "default": ""
          },
          "duckdb_path": {
            "type": "string",
            "title": "Duckdb Path",
            "description": "Resolved filesystem path to the primary DuckDB analytics file.",
            "default": ""
          },
          "jaeb_duckdb_path": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Jaeb Duckdb Path",
            "description": "Optional filesystem path to the read-only Jaeb T1D DuckDB file."
          },
          "jaeb_attached": {
            "type": "boolean",
            "title": "Jaeb Attached",
            "description": "True when the Jaeb T1D DuckDB file is attached in read-only mode.",
            "default": false
          },
          "data_directory": {
            "type": "string",
            "title": "Data Directory",
            "description": "Resolved filesystem path to the clinical CSV data directory.",
            "default": ""
          },
          "data_directory_exists": {
            "type": "boolean",
            "title": "Data Directory Exists",
            "description": "True when data_directory exists on disk.",
            "default": false
          },
          "detected_csv_files": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Detected Csv Files",
            "description": "Discovered CSV filenames available for DuckDB ingestion."
          },
          "secret_key_is_default": {
            "type": "boolean",
            "title": "Secret Key Is Default",
            "description": "True when SECRET_KEY still matches the insecure development placeholder.",
            "default": false
          },
          "configured_llm_providers": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Configured Llm Providers",
            "description": "Active LLM provider identifiers configured in LLM_SWARM."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "EnvironmentChecksSchema",
        "description": "Strongly typed runtime database, filesystem, and LLM environment diagnostic checks.\n\nAttributes:\n    postgres_server (str): Configured PostgreSQL server hostname.\n    postgres_port (int): Configured PostgreSQL TCP port.\n    postgres_database (str): Configured PostgreSQL database name.\n    postgres_user (str): Configured PostgreSQL username.\n    duckdb_path (str): Resolved filesystem path to the primary DuckDB analytics file.\n    jaeb_duckdb_path (str | None): Optional filesystem path to the read-only Jaeb T1D DuckDB file.\n    jaeb_attached (bool): True when the Jaeb T1D DuckDB file is attached in read-only mode.\n    data_directory (str): Resolved filesystem path to the clinical CSV data directory.\n    data_directory_exists (bool): True when `data_directory` exists on disk.\n    detected_csv_files (list[str]): Discovered CSV filenames available for DuckDB ingestion.\n    secret_key_is_default (bool): True when `SECRET_KEY` still matches the insecure development placeholder.\n    configured_llm_providers (list[str]): Active LLM provider identifiers configured in `LLM_SWARM`."
      },
      "ErrorExecutionPayload": {
        "properties": {
          "kind": {
            "type": "string",
            "const": "error",
            "title": "Kind",
            "description": "Discriminator tag identifying an execution error payload.",
            "default": "error"
          },
          "error": {
            "type": "string",
            "title": "Error",
            "description": "Human-readable execution error message."
          },
          "data": {
            "anyOf": [
              {
                "items": {
                  "anyOf": [
                    {
                      "$ref": "#/components/schemas/SqlRow"
                    },
                    {
                      "$ref": "#/components/schemas/JsonValue-Output"
                    }
                  ]
                },
                "type": "array"
              },
              {
                "$ref": "#/components/schemas/JsonValue-Output"
              }
            ],
            "title": "Data",
            "description": "Optional empty data array for client compatibility."
          },
          "columns": {
            "anyOf": [
              {
                "items": {
                  "type": "string"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Columns",
            "description": "Optional empty columns array for client compatibility."
          },
          "generated_sql": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Generated Sql",
            "description": "Optional generated SQL snippet if available."
          },
          "processor_used": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Processor Used",
            "description": "Optional processor identifier used."
          },
          "natural_text": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Natural Text",
            "description": "Optional natural-language input processed."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "required": ["error"],
        "title": "ErrorExecutionPayload",
        "description": "Strongly typed Pydantic model for a widget execution error payload.\n\nAttributes:\n    kind (Literal[\"error\"]): Discriminator tag identifying an execution error payload.\n    error (str): Human-readable execution error message.\n    data (list[SqlRow | JsonValue] | JsonValue): Optional empty data array for client compatibility.\n    columns (list[str] | None): Optional empty columns array for client compatibility.\n    generated_sql (str | None): Optional generated SQL snippet if available.\n    processor_used (str | None): Optional processor identifier used.\n    natural_text (str | None): Optional natural language input processed."
      },
      "ExpectedConstraintsPayload": {
        "properties": {
          "service_constraints": {
            "items": {
              "$ref": "#/components/schemas/ServiceUnitConstraint"
            },
            "type": "array",
            "title": "Service Constraints",
            "description": "Expected Use Case 1 service-unit assignment constraints."
          },
          "surgical_constraints": {
            "items": {
              "$ref": "#/components/schemas/SurgicalScheduleConstraint"
            },
            "type": "array",
            "title": "Surgical Constraints",
            "description": "Expected Use Case 2 surgical scheduling constraints."
          },
          "staffing_constraints": {
            "items": {
              "$ref": "#/components/schemas/StaffingConstraint"
            },
            "type": "array",
            "title": "Staffing Constraints",
            "description": "Expected Use Case 3 clinician staffing constraints."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "ExpectedConstraintsPayload",
        "description": "Gold-standard extracted optimization constraint bundle across all three clinical use cases.\n\nAttributes:\n    service_constraints (list[ServiceUnitConstraint]): Expected Use Case 1 service-unit constraints.\n    surgical_constraints (list[SurgicalScheduleConstraint]): Expected Use Case 2 surgical scheduling constraints.\n    staffing_constraints (list[StaffingConstraint]): Expected Use Case 3 clinician staffing constraints."
      },
      "ExperimentJobResponse": {
        "properties": {
          "job_id": {
            "type": "string",
            "format": "uuid",
            "title": "Job Id",
            "description": "Unique identifier for the asynchronous Arena SQL generation job."
          },
          "status": {
            "type": "string",
            "enum": ["pending", "complete", "failed"],
            "title": "Status",
            "description": "Lifecycle status of the Arena SQL generation job ('pending', 'complete', 'failed').",
            "default": "pending"
          },
          "experiment": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/ExperimentResponse"
              },
              {
                "type": "null"
              }
            ],
            "description": "Populated ExperimentResponse once status transitions to 'complete'."
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Error message when status is 'failed'."
          }
        },
        "type": "object",
        "required": ["job_id"],
        "title": "ExperimentJobResponse",
        "description": "Asynchronous Arena SQL generation job status and result schema.\n\nAttributes:\n    job_id (UUID): Unique asynchronous Arena job UUID.\n    status (Literal[\"pending\", \"complete\", \"failed\"]): Job lifecycle status.\n    experiment (ExperimentResponse | None): Populated `ExperimentResponse` once `status == 'complete'`.\n    error (str | None): Error message when `status == 'failed'`."
      },
      "ExperimentResponse": {
        "properties": {
          "prompt_text": {
            "type": "string",
            "title": "Prompt Text",
            "description": "Natural-language analytical question submitted by the user."
          },
          "prompt_strategy": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Prompt Strategy",
            "description": "Prompting strategy identifier.",
            "default": "default"
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the experiment."
          },
          "user_id": {
            "type": "string",
            "format": "uuid",
            "title": "User Id",
            "description": "UUID of the user who initiated the experiment."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC timestamp when the experiment was created."
          },
          "candidates": {
            "items": {
              "$ref": "#/components/schemas/ModelCandidateResponse"
            },
            "type": "array",
            "title": "Candidates",
            "description": "Anonymized competing SQL candidates."
          }
        },
        "type": "object",
        "required": ["prompt_text", "id", "user_id", "created_at"],
        "title": "ExperimentResponse",
        "description": "Response schema containing the experiment UUID and anonymized Arena candidates.\n\nAttributes:\n    id (UUID): Unique experiment UUID.\n    user_id (UUID): UUID of the user who ran the experiment.\n    created_at (datetime): UTC experiment creation timestamp.\n    candidates (list[ModelCandidateResponse]): Anonymized competing SQL candidates."
      },
      "ExpertBaselineMetricItem": {
        "properties": {
          "metric_key": {
            "type": "string",
            "title": "Metric Key",
            "description": "Machine-readable operational KPI key."
          },
          "label": {
            "type": "string",
            "title": "Label",
            "description": "Human-readable metric label."
          },
          "unit_label": {
            "type": "string",
            "title": "Unit Label",
            "description": "Measurement unit (e.g., 'patient-days', '$/patient-day')."
          },
          "lower_is_better": {
            "type": "boolean",
            "title": "Lower Is Better",
            "description": "True if lower values represent better clinical or operational performance.",
            "default": true
          },
          "manual_historical_value": {
            "type": "number",
            "title": "Manual Historical Value",
            "description": "Value under historical unoptimized hospital operations."
          },
          "expert_baseline_value": {
            "type": "number",
            "title": "Expert Baseline Value",
            "description": "Value attained by the expert optimization baseline."
          },
          "llm_mpax_value": {
            "type": "number",
            "title": "Llm Mpax Value",
            "description": "Value attained by the user's LLM + JAX/MPAX policy."
          },
          "improvement_vs_manual_pct": {
            "type": "number",
            "title": "Improvement Vs Manual Pct",
            "description": "Percentage improvement of llm_mpax_value over manual_historical_value."
          },
          "expert_attainment_pct": {
            "type": "number",
            "title": "Expert Attainment Pct",
            "description": "Percentage of the expert baseline improvement captured by the user's policy."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "metric_key",
          "label",
          "unit_label",
          "manual_historical_value",
          "expert_baseline_value",
          "llm_mpax_value",
          "improvement_vs_manual_pct",
          "expert_attainment_pct"
        ],
        "title": "ExpertBaselineMetricItem",
        "description": "Quantitative comparison of a single operational KPI across Manual Historical,\n\nExpert-Attained Baseline (Gurobi/MPAX reference), and User + LLM MPAX Policy.\n\nAttributes:\n    metric_key (str): Machine-readable metric key.\n    label (str): Human-readable metric label.\n    unit_label (str): Measurement unit (e.g., `'patient-days'`, `'cancellations/mo'`, `'$/patient-day'`).\n    lower_is_better (bool): True if lower values represent better clinical/operational performance.\n    manual_historical_value (float): Value under current unoptimized hospital operations.\n    expert_baseline_value (float): Value attained by optimization experts (graduate-student baseline).\n    llm_mpax_value (float): Value attained by the decision maker using the LLM + JAX/MPAX interface.\n    improvement_vs_manual_pct (float): Percentage improvement of `llm_mpax_value` over `manual_historical_value`.\n    expert_attainment_pct (float): Percentage of the expert baseline improvement captured by the user's policy."
      },
      "FederatedAggregationRequest": {
        "properties": {
          "institution_ids": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Institution Ids",
            "description": "Participating partner hospital IDs (defaults to all enabled nodes when empty)."
          },
          "dp_epsilon": {
            "type": "number",
            "maximum": 50.0,
            "exclusiveMinimum": 0.0,
            "title": "Dp Epsilon",
            "description": "Differential privacy budget epsilon (> 0).",
            "default": 2.0
          },
          "dp_delta": {
            "type": "number",
            "exclusiveMaximum": 1.0,
            "exclusiveMinimum": 0.0,
            "title": "Dp Delta",
            "description": "Differential privacy failure probability delta in (0, 1).",
            "default": 1e-5
          },
          "clip_norm": {
            "type": "number",
            "maximum": 100.0,
            "exclusiveMinimum": 0.0,
            "title": "Clip Norm",
            "description": "Maximum L2 sensitivity norm applied to each institution's local prior vector.",
            "default": 8.0
          }
        },
        "additionalProperties": false,
        "type": "object",
        "title": "FederatedAggregationRequest",
        "description": "Request payload for running a privacy-preserving Federated Learning + Differential Privacy round.\n\nAttributes:\n    institution_ids (list[str]): Participating partner hospital IDs (defaults to all enabled nodes when empty).\n    dp_epsilon (float): Differential privacy budget epsilon (> 0).\n    dp_delta (float): Differential privacy failure probability delta in `(0, 1)`.\n    clip_norm (float): Maximum L2 sensitivity norm applied to each institution's local prior vector."
      },
      "FederatedAggregationResponse": {
        "properties": {
          "participating_institutions": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Participating Institutions",
            "description": "Partner hospital IDs included in the aggregation round."
          },
          "total_hospital_beds_covered": {
            "type": "integer",
            "title": "Total Hospital Beds Covered",
            "description": "Sum of licensed inpatient beds across participating institutions."
          },
          "dp_epsilon": {
            "type": "number",
            "title": "Dp Epsilon",
            "description": "Applied Differential Privacy epsilon budget."
          },
          "dp_delta": {
            "type": "number",
            "title": "Dp Delta",
            "description": "Applied Differential Privacy delta bound."
          },
          "noise_sigma": {
            "type": "number",
            "title": "Noise Sigma",
            "description": "Calibrated Gaussian mechanism standard deviation applied to aggregated priors."
          },
          "aggregated_los_priors_days": {
            "items": {
              "type": "number"
            },
            "type": "array",
            "title": "Aggregated Los Priors Days",
            "description": "Privacy-preserving consensus post-op/inpatient LOS priors in days."
          },
          "aggregated_seasonal_multipliers": {
            "items": {
              "type": "number"
            },
            "type": "array",
            "title": "Aggregated Seasonal Multipliers",
            "description": "Consensus Winter/Spring-Fall/Summer seasonal demand multipliers."
          },
          "zero_phi_verified": {
            "type": "boolean",
            "title": "Zero Phi Verified",
            "description": "True verifying that only non-PHI aggregate operational priors were exchanged.",
            "default": true
          },
          "node_contributions": {
            "items": {
              "$ref": "#/components/schemas/FederatedNodeContributionSchema"
            },
            "type": "array",
            "title": "Node Contributions",
            "description": "Per-institution aggregation weights and clipped L2 norm diagnostics."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "participating_institutions",
          "total_hospital_beds_covered",
          "dp_epsilon",
          "dp_delta",
          "noise_sigma",
          "aggregated_los_priors_days",
          "aggregated_seasonal_multipliers",
          "node_contributions"
        ],
        "title": "FederatedAggregationResponse",
        "description": "Result of privacy-preserving multi-institutional Federated Averaging (`FedAvg` + Gaussian DP).\n\nAttributes:\n    participating_institutions (list[str]): Partner hospital IDs included in the aggregation round.\n    total_hospital_beds_covered (int): Sum of licensed inpatient beds across participating institutions.\n    dp_epsilon (float): Applied Differential Privacy epsilon budget.\n    dp_delta (float): Applied Differential Privacy delta bound.\n    noise_sigma (float): Calibrated Gaussian mechanism standard deviation applied to aggregated priors.\n    aggregated_los_priors_days (list[float]): Privacy-preserving consensus post-op/inpatient LOS priors (days).\n    aggregated_seasonal_multipliers (list[float]): Consensus Winter/Spring-Fall/Summer seasonal multipliers.\n    zero_phi_verified (bool): Guaranteed True because only aggregate operational priors are exchanged.\n    node_contributions (list[FederatedNodeContributionSchema]): Per-institution weight and norm diagnostics."
      },
      "FederatedNodeContributionSchema": {
        "properties": {
          "institution_id": {
            "type": "string",
            "title": "Institution Id",
            "description": "Partner hospital identifier."
          },
          "short_name": {
            "type": "string",
            "title": "Short Name",
            "description": "Concise hospital display name."
          },
          "licensed_beds": {
            "type": "integer",
            "title": "Licensed Beds",
            "description": "Total licensed inpatient beds weighting the federated average."
          },
          "sample_weight": {
            "type": "number",
            "title": "Sample Weight",
            "description": "Normalized aggregation weight in (0, 1]."
          },
          "clipped_l2_norm": {
            "type": "number",
            "title": "Clipped L2 Norm",
            "description": "L2 norm of local LOS/seasonal prior vector after DP clipping."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "institution_id",
          "short_name",
          "licensed_beds",
          "sample_weight",
          "clipped_l2_norm"
        ],
        "title": "FederatedNodeContributionSchema",
        "description": "Non-PHI parameter contribution summary from a single partner hospital federated node.\n\nAttributes:\n    institution_id (str): Partner hospital identifier.\n    short_name (str): Concise hospital display name.\n    licensed_beds (int): Total licensed inpatient beds weighting the federated average.\n    sample_weight (float): Normalized aggregation weight in `(0, 1]`.\n    clipped_l2_norm (float): L2 norm of local LOS/seasonal prior vector after DP clipping."
      },
      "FeedbackUpdate": {
        "properties": {
          "is_selected": {
            "type": "boolean",
            "title": "Is Selected",
            "description": "True when marking this candidate as selected.",
            "default": true
          },
          "execution_success": {
            "anyOf": [
              {
                "type": "boolean"
              },
              {
                "type": "null"
              }
            ],
            "title": "Execution Success",
            "description": "Optional SQL execution success flag."
          },
          "error_message": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error Message",
            "description": "Optional SQL execution error message."
          }
        },
        "type": "object",
        "title": "FeedbackUpdate",
        "description": "Payload reporting a user's candidate vote and optional execution telemetry.\n\nAttributes:\n    is_selected (bool): Selection flag indicating the winning candidate.\n    execution_success (bool | None): Optional client-observed execution success telemetry.\n    error_message (str | None): Optional client-observed execution error message."
      },
      "ForgotPasswordRequest": {
        "properties": {
          "email": {
            "type": "string",
            "title": "Email",
            "description": "Account email address requesting password recovery."
          }
        },
        "type": "object",
        "required": ["email"],
        "title": "ForgotPasswordRequest",
        "description": "Payload requesting a time-bound password reset token.\n\nAttributes:\n    email (str): Account email address requesting password recovery."
      },
      "GlobalFilterParams": {
        "properties": {
          "dept": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Dept",
            "description": "Optional clinical department filter shorthand."
          },
          "department": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Department",
            "description": "Optional clinical department filter label."
          },
          "service": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Service",
            "description": "Optional clinical service filter value."
          },
          "unit": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Unit",
            "description": "Optional hospital care unit filter value."
          },
          "start_date": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Start Date",
            "description": "Optional ISO-8601 start date (YYYY-MM-DD)."
          },
          "end_date": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "End Date",
            "description": "Optional ISO-8601 end date (YYYY-MM-DD)."
          },
          "time_range": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Time Range",
            "description": "Optional preset relative time range (e.g., '7d', '30d')."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "GlobalFilterParams",
        "description": "Strongly typed global dashboard filter parameters injected into `{{global_*}}` SQL placeholders.\n\nAttributes:\n    dept (str | None): Optional clinical department filter shorthand.\n    department (str | None): Optional clinical department filter label.\n    service (str | None): Optional clinical service filter value.\n    unit (str | None): Optional hospital care unit filter value.\n    start_date (str | None): Optional ISO-8601 start date (`YYYY-MM-DD`).\n    end_date (str | None): Optional ISO-8601 end date (`YYYY-MM-DD`).\n    time_range (str | None): Optional preset relative time range (e.g., `'7d'`, `'30d'`)."
      },
      "HTTPValidationError": {
        "properties": {
          "detail": {
            "items": {
              "$ref": "#/components/schemas/ValidationError"
            },
            "type": "array",
            "title": "Detail"
          }
        },
        "type": "object",
        "title": "HTTPValidationError"
      },
      "HttpConfig": {
        "properties": {
          "x": {
            "type": "integer",
            "minimum": 0.0,
            "title": "X",
            "description": "Horizontal grid X position (0-12).",
            "default": 0
          },
          "y": {
            "type": "integer",
            "minimum": 0.0,
            "title": "Y",
            "description": "Vertical grid Y position.",
            "default": 0
          },
          "w": {
            "type": "integer",
            "maximum": 12.0,
            "minimum": 1.0,
            "title": "W",
            "description": "Widget width in 12-column grid units.",
            "default": 6
          },
          "h": {
            "type": "integer",
            "minimum": 1.0,
            "title": "H",
            "description": "Widget height in grid row units.",
            "default": 4
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Optional description or clinical guidance for the widget."
          },
          "url": {
            "type": "string",
            "maxLength": 2083,
            "minLength": 1,
            "format": "uri",
            "title": "Url",
            "description": "Target HTTP/HTTPS endpoint URL."
          },
          "method": {
            "type": "string",
            "enum": ["GET", "POST", "PUT", "DELETE"],
            "title": "Method",
            "description": "HTTP request verb.",
            "default": "GET"
          },
          "headers": {
            "additionalProperties": {
              "type": "string"
            },
            "type": "object",
            "title": "Headers",
            "description": "HTTP request headers dictionary."
          },
          "params": {
            "additionalProperties": {
              "type": "string"
            },
            "type": "object",
            "title": "Params",
            "description": "URL query string parameters dictionary."
          },
          "body": {
            "$ref": "#/components/schemas/JsonValue-Input",
            "description": "Optional JSON request body payload."
          },
          "meta_forward_auth": {
            "type": "boolean",
            "title": "Meta Forward Auth",
            "description": "If true, forwards the caller's JWT Authorization header to the target endpoint.",
            "default": false
          },
          "xKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Xkey",
            "description": "JSON field key mapped to X-axis labels."
          },
          "yKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Ykey",
            "description": "JSON field key mapped to Y-axis values."
          }
        },
        "type": "object",
        "required": ["url"],
        "title": "HttpConfig",
        "description": "Strict creation configuration schema for HTTP-type widgets.\n\nAttributes:\n    url (HttpUrl): Target endpoint URL.\n    method (Literal[\"GET\", \"POST\", \"PUT\", \"DELETE\"]): HTTP request verb.\n    headers (dict[str, str]): Request headers.\n    params (dict[str, str]): URL query parameters.\n    body (JsonValue): JSON body for mutation requests.\n    meta_forward_auth (bool): If True, forwards the caller's Bearer token to the target URL.\n    xKey (str | None): JSON path for X-Axis/Labels.\n    yKey (str | None): JSON path for Y-Axis/Values."
      },
      "HttpExecutionPayload": {
        "properties": {
          "kind": {
            "type": "string",
            "const": "http",
            "title": "Kind",
            "description": "Discriminator tag identifying an HTTP widget execution payload.",
            "default": "http"
          },
          "data": {
            "$ref": "#/components/schemas/JsonValue-Output",
            "description": "Parsed JSON or text payload returned by the target HTTP endpoint."
          },
          "status": {
            "anyOf": [
              {
                "type": "integer"
              },
              {
                "type": "string"
              }
            ],
            "title": "Status",
            "description": "HTTP response status code or status label.",
            "default": 200
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Error message if the HTTP request failed, else null."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "HttpExecutionPayload",
        "description": "Strongly typed Pydantic model for an HTTP widget execution payload.\n\nAttributes:\n    kind (Literal[\"http\"]): Discriminator tag identifying an HTTP widget execution payload.\n    data (JsonValue): Parsed JSON or raw text payload returned by the target HTTP endpoint.\n    status (int | str): HTTP status code (or status label).\n    error (str | None): Error message if the HTTP request failed, else None."
      },
      "HttpWidgetConfig": {
        "properties": {
          "x": {
            "type": "integer",
            "minimum": 0.0,
            "title": "X",
            "description": "Horizontal grid X position (0-12).",
            "default": 0
          },
          "y": {
            "type": "integer",
            "minimum": 0.0,
            "title": "Y",
            "description": "Vertical grid Y position.",
            "default": 0
          },
          "w": {
            "type": "integer",
            "maximum": 12.0,
            "minimum": 1.0,
            "title": "W",
            "description": "Widget width in 12-column grid units.",
            "default": 6
          },
          "h": {
            "type": "integer",
            "minimum": 1.0,
            "title": "H",
            "description": "Widget height in grid row units.",
            "default": 4
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Optional description or clinical guidance for the widget."
          },
          "order": {
            "anyOf": [
              {
                "type": "integer"
              },
              {
                "type": "null"
              }
            ],
            "title": "Order",
            "description": "Zero-based display order index within the dashboard grid."
          },
          "group": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Group",
            "description": "Optional logical widget section or group label."
          },
          "widget_type": {
            "type": "string",
            "const": "HTTP",
            "title": "Widget Type",
            "description": "Discriminator tag identifying an HTTP widget configuration.",
            "default": "HTTP"
          },
          "url": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Url",
            "description": "Target HTTP/HTTPS endpoint URL queried by the widget."
          },
          "method": {
            "type": "string",
            "enum": ["GET", "POST", "PUT", "DELETE"],
            "title": "Method",
            "description": "HTTP request verb.",
            "default": "GET"
          },
          "headers": {
            "additionalProperties": {
              "type": "string"
            },
            "type": "object",
            "title": "Headers",
            "description": "HTTP request headers dictionary."
          },
          "params": {
            "additionalProperties": {
              "type": "string"
            },
            "type": "object",
            "title": "Params",
            "description": "URL query string parameters dictionary."
          },
          "body": {
            "anyOf": [
              {
                "additionalProperties": {
                  "type": "string"
                },
                "type": "object"
              },
              {
                "type": "null"
              }
            ],
            "title": "Body",
            "description": "Optional JSON request body dictionary."
          },
          "meta_forward_auth": {
            "type": "boolean",
            "title": "Meta Forward Auth",
            "description": "Whether to forward the caller's Authorization Bearer header.",
            "default": false
          },
          "xKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Xkey",
            "description": "JSON field key mapped to X-axis labels."
          },
          "yKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Ykey",
            "description": "JSON field key mapped to Y-axis values."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "HttpWidgetConfig",
        "description": "Discriminated OpenAPI model for persisted or partially updated HTTP widget configurations.\n\nAttributes:\n    widget_type (Literal[\"HTTP\"]): Discriminator tag identifying an HTTP widget configuration.\n    url (str | None): Target HTTP/HTTPS endpoint URL queried by the widget.\n    method (Literal[\"GET\", \"POST\", \"PUT\", \"DELETE\"]): HTTP request verb.\n    headers (dict[str, str]): HTTP request headers dictionary.\n    params (dict[str, str]): URL query string parameters dictionary.\n    body (dict[str, str] | None): Optional JSON request body dictionary.\n    meta_forward_auth (bool): Whether to forward the caller's Authorization Bearer header.\n    xKey (str | None): JSON field key mapped to X-axis labels.\n    yKey (str | None): JSON field key mapped to Y-axis values."
      },
      "InstitutionProfileSchema": {
        "properties": {
          "institution_id": {
            "type": "string",
            "title": "Institution Id",
            "description": "Canonical partner hospital identifier (e.g., 'stanford_childrens')."
          },
          "name": {
            "type": "string",
            "title": "Name",
            "description": "Full official hospital name."
          },
          "short_name": {
            "type": "string",
            "title": "Short Name",
            "description": "Concise UI display name for the hospital."
          },
          "hospital_type": {
            "type": "string",
            "enum": ["pediatric", "adult"],
            "title": "Hospital Type",
            "description": "Pediatric or adult academic medical center classification."
          },
          "total_licensed_beds": {
            "type": "integer",
            "title": "Total Licensed Beds",
            "description": "Total licensed inpatient beds across modeled units."
          },
          "unit_capacities": {
            "additionalProperties": {
              "type": "integer"
            },
            "type": "object",
            "title": "Unit Capacities",
            "description": "Default physical bed capacity per clinical unit."
          },
          "clinical_services": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Clinical Services",
            "description": "Modeled inpatient clinical services."
          },
          "home_unit_map": {
            "additionalProperties": {
              "items": {
                "type": "string"
              },
              "type": "array"
            },
            "type": "object",
            "title": "Home Unit Map",
            "description": "Designated specialized home units for each clinical service."
          },
          "surgical_programs": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Surgical Programs",
            "description": "Supported surgical scheduling programs (e.g., ['BEDS', 'POINTS'])."
          },
          "federated_node_enabled": {
            "type": "boolean",
            "title": "Federated Node Enabled",
            "description": "Whether privacy-preserving federated parameter sharing is active.",
            "default": true
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "institution_id",
          "name",
          "short_name",
          "hospital_type",
          "total_licensed_beds",
          "unit_capacities",
          "clinical_services",
          "home_unit_map",
          "surgical_programs"
        ],
        "title": "InstitutionProfileSchema",
        "description": "Describes a partner hospital institution profile and its non-PHI operational baseline parameters.\n\nAttributes:\n    institution_id (str): Canonical identifier (e.g., `'stanford_childrens'`).\n    name (str): Full hospital name.\n    short_name (str): Concise display name.\n    hospital_type (Literal[\"pediatric\", \"adult\"]): Pediatric or adult academic medical center.\n    total_licensed_beds (int): Total licensed inpatient beds across modeled units.\n    unit_capacities (dict[str, int]): Default bed capacity per clinical unit.\n    clinical_services (list[str]): Modeled clinical services.\n    home_unit_map (dict[str, list[str]]): Specialized home units for each clinical service.\n    surgical_programs (list[str]): Supported surgical scheduling algorithms (e.g., `['BEDS', 'POINTS']`).\n    federated_node_enabled (bool): Whether privacy-preserving federated parameter sharing is active."
      },
      "JsonPrimitive": {
        "anyOf": [
          {
            "type": "string"
          },
          {
            "type": "integer"
          },
          {
            "type": "number"
          },
          {
            "type": "boolean"
          },
          {
            "type": "null"
          }
        ]
      },
      "JsonSchemaDefinition-Input": {
        "properties": {
          "type": {
            "type": "string",
            "title": "Type",
            "description": "JSON Schema root container type, defaulting to 'object'.",
            "default": "object"
          },
          "properties": {
            "anyOf": [
              {
                "additionalProperties": {
                  "$ref": "#/components/schemas/JsonSchemaProperty"
                },
                "type": "object"
              },
              {
                "type": "null"
              }
            ],
            "title": "Properties",
            "description": "Map of Handlebars parameter names to typed JSON Schema property definitions."
          },
          "required": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Required",
            "description": "List of required parameter names."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "JsonSchemaDefinition",
        "description": "Strongly typed JSON Schema Draft-7 object definition for template parameters.\n\nAttributes:\n    type (str): Schema root type, defaulting to `'object'`.\n    properties (dict[str, JsonSchemaProperty] | None): Map of parameter names to property schemas.\n    required (list[str]): List of required parameter names."
      },
      "JsonSchemaDefinition-Output": {
        "properties": {
          "type": {
            "type": "string",
            "title": "Type",
            "description": "JSON Schema root container type, defaulting to 'object'.",
            "default": "object"
          },
          "properties": {
            "anyOf": [
              {
                "additionalProperties": {
                  "$ref": "#/components/schemas/JsonSchemaProperty"
                },
                "type": "object"
              },
              {
                "type": "null"
              }
            ],
            "title": "Properties",
            "description": "Map of Handlebars parameter names to typed JSON Schema property definitions."
          },
          "required": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Required",
            "description": "List of required parameter names."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "JsonSchemaDefinition",
        "description": "Strongly typed JSON Schema Draft-7 object definition for template parameters.\n\nAttributes:\n    type (str): Schema root type, defaulting to `'object'`.\n    properties (dict[str, JsonSchemaProperty] | None): Map of parameter names to property schemas.\n    required (list[str]): List of required parameter names."
      },
      "JsonSchemaProperty": {
        "properties": {
          "type": {
            "type": "string",
            "title": "Type",
            "description": "JSON Schema primitive type ('string', 'number', 'integer', 'boolean').",
            "default": "string"
          },
          "title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Title",
            "description": "Human-readable field label."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Field helper text explaining the parameter."
          },
          "default": {
            "$ref": "#/components/schemas/JsonPrimitive",
            "description": "Default parameter value when omitted."
          },
          "enum": {
            "anyOf": [
              {
                "items": {
                  "$ref": "#/components/schemas/JsonPrimitive"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Enum",
            "description": "Optional enumerated allowed values."
          },
          "minimum": {
            "anyOf": [
              {
                "type": "number"
              },
              {
                "type": "null"
              }
            ],
            "title": "Minimum",
            "description": "Optional inclusive numeric lower bound."
          },
          "maximum": {
            "anyOf": [
              {
                "type": "number"
              },
              {
                "type": "null"
              }
            ],
            "title": "Maximum",
            "description": "Optional inclusive numeric upper bound."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "JsonSchemaProperty",
        "description": "Typed JSON Schema Draft-7 property definition for dynamic template form parameters.\n\nAttributes:\n    type (str): JSON Schema primitive type (`'string'`, `'number'`, `'integer'`, `'boolean'`).\n    title (str | None): Human-readable field label.\n    description (str | None): Field helper text.\n    default (JsonPrimitive): Default parameter value.\n    enum (list[JsonPrimitive] | None): Optional enumerated allowed values.\n    minimum (float | None): Optional inclusive numeric lower bound.\n    maximum (float | None): Optional inclusive numeric upper bound."
      },
      "JsonValue-Input": {
        "anyOf": [
          {
            "$ref": "#/components/schemas/JsonPrimitive"
          },
          {
            "items": {
              "$ref": "#/components/schemas/JsonValue-Input"
            },
            "type": "array"
          },
          {
            "additionalProperties": {
              "$ref": "#/components/schemas/JsonValue-Input"
            },
            "type": "object"
          }
        ]
      },
      "JsonValue-Output": {
        "anyOf": [
          {
            "$ref": "#/components/schemas/JsonPrimitive"
          },
          {
            "items": {
              "$ref": "#/components/schemas/JsonValue-Output"
            },
            "type": "array"
          },
          {
            "additionalProperties": {
              "$ref": "#/components/schemas/JsonValue-Output"
            },
            "type": "object"
          }
        ]
      },
      "LlmConnectionStatus": {
        "type": "string",
        "enum": [
          "connected",
          "degraded",
          "offline",
          "unconfigured",
          "auth_error",
          "crashed",
          "error"
        ]
      },
      "LlmConnectionTestRequest": {
        "properties": {
          "provider": {
            "type": "string",
            "title": "Provider",
            "description": "Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai')."
          },
          "model_id": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Model Id",
            "description": "Optional target model identifier to verify."
          },
          "api_key": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Api Key",
            "description": "Optional API key override to test prior to saving."
          },
          "api_base": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Api Base",
            "description": "Optional custom API base URL override to test."
          },
          "gemma4_sql_backend": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Gemma4 Sql Backend",
            "description": "Optional gemma-4-sql backend engine ('mlx', 'jax', 'pytorch', 'api')."
          },
          "run_inference_smoke_test": {
            "type": "boolean",
            "title": "Run Inference Smoke Test",
            "description": "True to execute a minimal 1-token inference smoke test.",
            "default": false
          }
        },
        "type": "object",
        "required": ["provider"],
        "title": "LlmConnectionTestRequest",
        "description": "Request payload to verify connectivity and optional 1-token inference for an LLM provider/model.\n\nAttributes:\n    provider (str): Provider slug (`'ollama'`, `'gemini'`, `'gemma4sql'`, `'openai'`, etc.).\n    model_id (str | None): Target model identifier to verify.\n    api_key (str | None): Optional API key override to test before saving.\n    api_base (str | None): Optional custom API base URL override to test.\n    gemma4_sql_backend (str | None): Optional `gemma-4-sql` backend engine (`'mlx'`, `'jax'`, `'pytorch'`, `'api'`).\n    run_inference_smoke_test (bool): If True, executes a minimal 1-token/SQL smoke generation to detect crashes."
      },
      "LlmHealthSchema": {
        "properties": {
          "providers_count": {
            "type": "integer",
            "title": "Providers Count",
            "description": "Number of configured LLM providers."
          },
          "mock_mode": {
            "type": "boolean",
            "title": "Mock Mode",
            "description": "True if running in mock/fallback AI mode."
          },
          "models": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Models",
            "description": "List of active model display names."
          },
          "provider_statuses": {
            "items": {
              "$ref": "#/components/schemas/LlmProviderHealthResponse"
            },
            "type": "array",
            "title": "Provider Statuses",
            "description": "Live connection statuses for configured LLM providers."
          }
        },
        "type": "object",
        "required": ["providers_count", "mock_mode"],
        "title": "LlmHealthSchema",
        "description": "Schema for LLM swarm configuration and readiness.\n\nAttributes:\n    providers_count (int): Number of configured LLM providers.\n    mock_mode (bool): True if running in mock/fallback AI mode.\n    models (list[str]): List of active model display names.\n    provider_statuses (list[LlmProviderHealthResponse]): Live connection statuses for configured LLM providers."
      },
      "LlmHealthSummaryResponse": {
        "properties": {
          "overall_status": {
            "$ref": "#/components/schemas/LlmConnectionStatus",
            "description": "Aggregate connection status across configured models.",
            "default": "connected"
          },
          "active_count": {
            "type": "integer",
            "title": "Active Count",
            "description": "Total number of configured or discovered models evaluated.",
            "default": 0
          },
          "healthy_count": {
            "type": "integer",
            "title": "Healthy Count",
            "description": "Number of models reporting 'connected' status.",
            "default": 0
          },
          "unhealthy_count": {
            "type": "integer",
            "title": "Unhealthy Count",
            "description": "Number of models with offline, auth, or crash errors.",
            "default": 0
          },
          "mock_mode": {
            "type": "boolean",
            "title": "Mock Mode",
            "description": "True if no live LLM providers are configured and synthetic fallback mode is active.",
            "default": false
          },
          "duckdb_readonly_ready": {
            "type": "boolean",
            "title": "Duckdb Readonly Ready",
            "description": "True if the read-only DuckDB analytics connection is healthy.",
            "default": true
          },
          "providers": {
            "items": {
              "$ref": "#/components/schemas/LlmProviderHealthResponse"
            },
            "type": "array",
            "title": "Providers",
            "description": "Per-model connection probe results."
          }
        },
        "type": "object",
        "title": "LlmHealthSummaryResponse",
        "description": "Aggregated connection health summary across all configured LLM models and read-only DuckDB.\n\nAttributes:\n    overall_status (LlmConnectionStatus): Aggregate status across configured models.\n    active_count (int): Total number of configured/discovered models evaluated.\n    healthy_count (int): Number of models with `'connected'` status.\n    unhealthy_count (int): Number of models with offline, auth, or crash errors.\n    mock_mode (bool): True if no real LLM providers are configured and fallback mock is active.\n    duckdb_readonly_ready (bool): True if the read-only DuckDB analytics connection is healthy.\n    providers (list[LlmProviderHealthResponse]): Per-model connection probe results."
      },
      "LlmOutputAnalyticsRow": {
        "properties": {
          "source": {
            "type": "string",
            "enum": ["chat", "ai", "optimization"],
            "title": "Source",
            "description": "Originating subsystem ('chat', 'ai', or 'optimization')."
          },
          "candidate_id": {
            "type": "string",
            "format": "uuid",
            "title": "Candidate Id",
            "description": "Unique candidate or optimization iteration UUID."
          },
          "assistant_message_id": {
            "anyOf": [
              {
                "type": "string",
                "format": "uuid"
              },
              {
                "type": "null"
              }
            ],
            "title": "Assistant Message Id",
            "description": "Optional parent chat assistant message UUID."
          },
          "conversation_id": {
            "anyOf": [
              {
                "type": "string",
                "format": "uuid"
              },
              {
                "type": "null"
              }
            ],
            "title": "Conversation Id",
            "description": "Optional parent conversation or optimization session UUID."
          },
          "conversation_title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Conversation Title",
            "description": "Optional parent conversation or session title."
          },
          "user_id": {
            "type": "string",
            "format": "uuid",
            "title": "User Id",
            "description": "UUID of the user who initiated the prompt."
          },
          "user_email": {
            "type": "string",
            "title": "User Email",
            "description": "Email address of the user who initiated the prompt."
          },
          "query_text": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Query Text",
            "description": "Submitted user prompt or clinical question text."
          },
          "prompt_strategy": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Prompt Strategy",
            "description": "Prompting or solver strategy identifier."
          },
          "llm": {
            "type": "string",
            "title": "Llm",
            "description": "Generating LLM or processor identifier."
          },
          "sql_snippet": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Sql Snippet",
            "description": "Extracted SQL query or constraint summary."
          },
          "sql_hash": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Sql Hash",
            "description": "Normalized SQL equivalence hash."
          },
          "is_selected": {
            "type": "boolean",
            "title": "Is Selected",
            "description": "True if the user voted for or selected this candidate."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC timestamp when the candidate was recorded."
          }
        },
        "type": "object",
        "required": [
          "source",
          "candidate_id",
          "user_id",
          "user_email",
          "llm",
          "is_selected",
          "created_at"
        ],
        "title": "LlmOutputAnalyticsRow",
        "description": "Flattened analytics row representing a single LLM candidate response or optimization iteration.\n\nAttributes:\n    source (Literal[\"chat\", \"ai\", \"optimization\"]): Originating subsystem (`'chat'`, `'ai'`, or `'optimization'`).\n    candidate_id (UUID): Unique candidate or iteration UUID.\n    assistant_message_id (UUID | None): Optional parent chat assistant message UUID.\n    conversation_id (UUID | None): Optional parent chat conversation or optimization session UUID.\n    conversation_title (str | None): Optional parent conversation or session title.\n    user_id (UUID): UUID of the user who initiated the request.\n    user_email (str): Email address of the requesting user.\n    query_text (str | None): User prompt or clinical question text.\n    prompt_strategy (str | None): Prompting or solver strategy label.\n    llm (str): Generating LLM or processor identifier.\n    sql_snippet (str | None): Extracted SQL snippet or serialized constraint summary.\n    sql_hash (str | None): Normalized SQL equivalence hash.\n    is_selected (bool): True when selected as the winning response.\n    created_at (datetime): UTC creation timestamp."
      },
      "LlmProviderHealthResponse": {
        "properties": {
          "provider": {
            "type": "string",
            "title": "Provider",
            "description": "Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai')."
          },
          "model_id": {
            "type": "string",
            "title": "Model Id",
            "description": "Probed model identifier."
          },
          "display_name": {
            "type": "string",
            "title": "Display Name",
            "description": "Friendly UI display label for the model."
          },
          "processor_type": {
            "$ref": "#/components/schemas/ProcessorType",
            "description": "Processor classification category.",
            "default": "ANY_LLM"
          },
          "is_local": {
            "type": "boolean",
            "title": "Is Local",
            "description": "True if hosted on a local runtime.",
            "default": false
          },
          "status": {
            "$ref": "#/components/schemas/LlmConnectionStatus",
            "description": "Connection health status.",
            "default": "connected"
          },
          "latency_ms": {
            "anyOf": [
              {
                "type": "number"
              },
              {
                "type": "null"
              }
            ],
            "title": "Latency Ms",
            "description": "Round-trip probe latency in milliseconds."
          },
          "message": {
            "type": "string",
            "title": "Message",
            "description": "Human-readable connection status summary.",
            "default": "Connection healthy"
          },
          "error_code": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error Code",
            "description": "Canonical ErrorCode string when probe failed."
          },
          "remediation": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Remediation",
            "description": "Recommended remediation command or configuration guidance."
          },
          "checked_at": {
            "type": "string",
            "format": "date-time",
            "title": "Checked At",
            "description": "UTC timestamp when the health probe completed."
          }
        },
        "type": "object",
        "required": ["provider", "model_id", "display_name"],
        "title": "LlmProviderHealthResponse",
        "description": "Live connection probe result for a single LLM provider/model.\n\nAttributes:\n    provider (str): Provider slug (`'ollama'`, `'gemini'`, `'gemma4sql'`, `'openai'`, etc.).\n    model_id (str): Probed model identifier.\n    display_name (str): Friendly UI display label.\n    processor_type (ProcessorType): Processor classification category.\n    is_local (bool): True if hosted locally.\n    status (LlmConnectionStatus): Connection validity status (`'connected'`, `'offline'`, `'auth_error'`, `'crashed'`, etc.).\n    latency_ms (float | None): Round-trip probe latency in milliseconds.\n    message (str): Human-readable status summary.\n    error_code (str | None): Canonical `ErrorCode` string if probe failed.\n    remediation (str | None): Recommended fix command or configuration guidance.\n    checked_at (datetime): UTC timestamp when the health probe completed."
      },
      "MessageCandidateResponse": {
        "properties": {
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the Arena candidate."
          },
          "model_name": {
            "type": "string",
            "title": "Model Name",
            "description": "Display name or identifier of the generating LLM."
          },
          "content": {
            "type": "string",
            "title": "Content",
            "description": "Markdown response content generated by the candidate model."
          },
          "sql_snippet": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Sql Snippet",
            "description": "Optional SQL query extracted from the candidate content."
          },
          "sql_hash": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Sql Hash",
            "description": "Normalized SQL fingerprint for equivalence grouping."
          },
          "is_selected": {
            "type": "boolean",
            "title": "Is Selected",
            "description": "True when selected as the winning Arena candidate."
          },
          "sql_preview": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/SqlPreviewPayload"
              },
              {
                "type": "null"
              }
            ],
            "description": "Optional inline read-only DuckDB execution preview."
          }
        },
        "type": "object",
        "required": ["id", "model_name", "content", "is_selected"],
        "title": "MessageCandidateResponse",
        "description": "DTO for a single Arena candidate response attached to an assistant message.\n\nAttributes:\n    id (UUID): Unique candidate UUID.\n    model_name (str): Display name or identifier of the generating LLM.\n    content (str): Markdown/text response content generated by the model.\n    sql_snippet (str | None): Optional SQL snippet extracted from `content`.\n    sql_hash (str | None): Normalized SQL fingerprint used for equivalence grouping.\n    is_selected (bool): True when voted as the winning Arena candidate.\n    sql_preview (SqlPreviewPayload | None): Optional inline read-only DuckDB preview payload."
      },
      "MessageCreate": {
        "properties": {
          "content": {
            "type": "string",
            "title": "Content",
            "description": "Natural-language message text content."
          },
          "target_models": {
            "anyOf": [
              {
                "items": {
                  "type": "string"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Target Models",
            "description": "Optional list of model IDs to query."
          },
          "auto_execute_sql": {
            "type": "boolean",
            "title": "Auto Execute Sql",
            "description": "Whether to automatically execute extracted SQL against read-only DuckDB and attach a preview.",
            "default": true
          },
          "async_poll": {
            "type": "boolean",
            "title": "Async Poll",
            "description": "If true, immediately returns a 'pending' assistant MessageResponse and completes LLM generation asynchronously in the background for polling.",
            "default": false
          }
        },
        "type": "object",
        "required": ["content"],
        "title": "MessageCreate",
        "description": "Payload for sending a user message in an active conversation.\n\nAttributes:\n    target_models (list[str] | None): Optional list of specific model identifiers to query.\n    auto_execute_sql (bool): Whether to automatically execute extracted SQL against read-only DuckDB.\n    async_poll (bool): If True, returns a `'pending'` placeholder message immediately for background polling."
      },
      "MessageResponse": {
        "properties": {
          "content": {
            "type": "string",
            "title": "Content",
            "description": "Natural-language message text content."
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the message."
          },
          "conversation_id": {
            "type": "string",
            "format": "uuid",
            "title": "Conversation Id",
            "description": "UUID of the parent conversation."
          },
          "role": {
            "type": "string",
            "title": "Role",
            "description": "Speaker role ('user' or 'assistant')."
          },
          "status": {
            "type": "string",
            "enum": ["pending", "complete", "failed"],
            "title": "Status",
            "description": "Lifecycle status of assistant message generation ('pending', 'complete', 'failed').",
            "default": "complete"
          },
          "sql_snippet": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Sql Snippet",
            "description": "Selected or single-model SQL query snippet."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC timestamp when the message was created."
          },
          "candidates": {
            "items": {
              "$ref": "#/components/schemas/MessageCandidateResponse"
            },
            "type": "array",
            "title": "Candidates",
            "description": "Competing Arena candidate responses for voting."
          },
          "sql_preview": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/SqlPreviewPayload"
              },
              {
                "type": "null"
              }
            ],
            "description": "Optional inline read-only DuckDB execution preview."
          }
        },
        "type": "object",
        "required": ["content", "id", "conversation_id", "role", "created_at"],
        "title": "MessageResponse",
        "description": "API Response model for a persisted conversation message.\n\nAttributes:\n    id (UUID): Unique message UUID.\n    conversation_id (UUID): Parent conversation UUID.\n    role (str): Speaker role (`'user'` or `'assistant'`).\n    status (Literal[\"pending\", \"complete\", \"failed\"]): Lifecycle status of assistant message generation.\n    sql_snippet (str | None): Selected or single-model SQL snippet.\n    created_at (datetime): UTC message creation timestamp.\n    candidates (list[MessageCandidateResponse]): Competing Arena candidate responses.\n    sql_preview (SqlPreviewPayload | None): Optional inline read-only DuckDB preview payload."
      },
      "MessageVoteRequest": {
        "properties": {
          "candidate_id": {
            "type": "string",
            "format": "uuid",
            "title": "Candidate Id",
            "description": "UUID of the chosen winning MessageCandidate."
          }
        },
        "type": "object",
        "required": ["candidate_id"],
        "title": "MessageVoteRequest",
        "description": "Payload for voting on a winning Arena candidate.\n\nAttributes:\n    candidate_id (UUID): UUID of the chosen `MessageCandidate`."
      },
      "ModelBenchmarkSummaryItem": {
        "properties": {
          "model_id": {
            "type": "string",
            "title": "Model Id",
            "description": "Canonical model identifier."
          },
          "display_name": {
            "type": "string",
            "title": "Display Name",
            "description": "Human-readable model name."
          },
          "family": {
            "type": "string",
            "title": "Family",
            "description": "Foundation model family."
          },
          "is_fine_tuned": {
            "type": "boolean",
            "title": "Is Fine Tuned",
            "description": "True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks."
          },
          "supports_differential_privacy": {
            "type": "boolean",
            "title": "Supports Differential Privacy",
            "description": "True if trained or inferred with Differential Privacy guarantees."
          },
          "supports_hot_loading": {
            "type": "boolean",
            "title": "Supports Hot Loading",
            "description": "True if hot-loadable via LiteRT on Android and Chrome."
          },
          "mean_constraint_f1_score": {
            "type": "number",
            "title": "Mean Constraint F1 Score",
            "description": "Mean constraint translation F1 accuracy (%) across benchmark scenarios."
          },
          "mean_expert_attainment_pct": {
            "type": "number",
            "title": "Mean Expert Attainment Pct",
            "description": "Mean attainment (%) of the JAX DES Expert Baseline improvement."
          },
          "mean_explanation_faithfulness_score": {
            "type": "number",
            "title": "Mean Explanation Faithfulness Score",
            "description": "Mean clinical metric citation faithfulness (%)."
          },
          "mean_composite_score": {
            "type": "number",
            "title": "Mean Composite Score",
            "description": "Weighted composite benchmark score (%)."
          },
          "mean_latency_ms": {
            "type": "number",
            "title": "Mean Latency Ms",
            "description": "Measured wall-clock plus published reference latency in milliseconds."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "model_id",
          "display_name",
          "family",
          "is_fine_tuned",
          "supports_differential_privacy",
          "supports_hot_loading",
          "mean_constraint_f1_score",
          "mean_expert_attainment_pct",
          "mean_explanation_faithfulness_score",
          "mean_composite_score",
          "mean_latency_ms"
        ],
        "title": "ModelBenchmarkSummaryItem",
        "description": "Aggregated reproducible benchmark score for a single LLM or LiteRT model across all 3 hospital use cases.\n\nAttributes:\n    model_id (str): Canonical model identifier.\n    display_name (str): Human-readable model name.\n    family (str): Model family (`gemini`, `gemma`, `medgemma`, `vaultgemma`, `deepseek`, `llama`, `litert_odml`).\n    is_fine_tuned (bool): True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks; False if out-of-the-box.\n    supports_differential_privacy (bool): True if trained/inferred with Differential Privacy guarantees.\n    supports_hot_loading (bool): True if hot-loadable via LiteRT on Android and Chrome.\n    mean_constraint_f1_score (float): Mean constraint translation F1 accuracy (%) across benchmark scenarios.\n    mean_expert_attainment_pct (float): Mean attainment (%) of the JAX DES Expert Baseline improvement.\n    mean_explanation_faithfulness_score (float): Mean clinical metric citation faithfulness (%).\n    mean_composite_score (float): Weighted composite benchmark score (%).\n    mean_latency_ms (float): Representative inference + MPAX solve latency in milliseconds."
      },
      "ModelCandidateResponse": {
        "properties": {
          "model_tag": {
            "type": "string",
            "title": "Model Tag",
            "description": "Anonymized Arena label displayed to the user (e.g., 'Option A')."
          },
          "generated_sql": {
            "type": "string",
            "title": "Generated Sql",
            "description": "DuckDB SQL query generated by the candidate model."
          },
          "sql_hash": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Sql Hash",
            "description": "Normalized SQL fingerprint for equivalence grouping."
          },
          "latency_ms": {
            "anyOf": [
              {
                "type": "integer"
              },
              {
                "type": "null"
              }
            ],
            "title": "Latency Ms",
            "description": "Model inference duration in milliseconds."
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the candidate."
          },
          "experiment_id": {
            "type": "string",
            "format": "uuid",
            "title": "Experiment Id",
            "description": "UUID of the parent Arena experiment."
          },
          "is_selected": {
            "type": "boolean",
            "title": "Is Selected",
            "description": "True if the user selected this candidate as the winner."
          },
          "execution_success": {
            "anyOf": [
              {
                "type": "boolean"
              },
              {
                "type": "null"
              }
            ],
            "title": "Execution Success",
            "description": "True if DuckDB executed the SQL without error."
          },
          "error_message": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error Message",
            "description": "Error message if SQL execution failed."
          }
        },
        "type": "object",
        "required": [
          "model_tag",
          "generated_sql",
          "id",
          "experiment_id",
          "is_selected"
        ],
        "title": "ModelCandidateResponse",
        "description": "Public double-blind Arena candidate response schema.\n\nAttributes:\n    id (UUID): Unique candidate UUID.\n    experiment_id (UUID): Parent experiment UUID.\n    is_selected (bool): True when voted as the winning candidate.\n    execution_success (bool | None): Optional DuckDB execution telemetry flag.\n    error_message (str | None): Optional SQL execution error message."
      },
      "ModelComparisonReportResponse": {
        "properties": {
          "scenario_count": {
            "type": "integer",
            "title": "Scenario Count",
            "description": "Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3."
          },
          "models": {
            "items": {
              "$ref": "#/components/schemas/ModelBenchmarkSummaryItem"
            },
            "type": "array",
            "title": "Models",
            "description": "Ranked model comparison entries for reproducible graphing."
          },
          "fine_tuned_mean_composite_pct": {
            "type": "number",
            "title": "Fine Tuned Mean Composite Pct",
            "description": "Mean composite score across JAX/TPU fine-tuned healthcare models."
          },
          "out_of_box_mean_composite_pct": {
            "type": "number",
            "title": "Out Of Box Mean Composite Pct",
            "description": "Mean composite score across out-of-the-box comparator models."
          },
          "fine_tuned_gain_pct": {
            "type": "number",
            "title": "Fine Tuned Gain Pct",
            "description": "Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines."
          },
          "maxtext_tpu_summary": {
            "type": "string",
            "title": "Maxtext Tpu Summary",
            "description": "Summary of the JAX MaxText TPU training and Keras compendium configuration."
          },
          "reference_hospital_footprint": {
            "$ref": "#/components/schemas/TpuOperationalCostEstimate",
            "description": "Reference ~700-bed hospital operational footprint and TPU cost estimate."
          },
          "kaggle_export_ready": {
            "type": "boolean",
            "title": "Kaggle Export Ready",
            "description": "True indicating non-PHI benchmark and adapter artifacts are ready for open release.",
            "default": true
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "scenario_count",
          "models",
          "fine_tuned_mean_composite_pct",
          "out_of_box_mean_composite_pct",
          "fine_tuned_gain_pct",
          "maxtext_tpu_summary",
          "reference_hospital_footprint"
        ],
        "title": "ModelComparisonReportResponse",
        "description": "Reproducible comparative model evaluation report and chart dataset (`MPAX_PROJECT_PLAN_ADDENDUM.md`).\n\nAttributes:\n    scenario_count (int): Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3.\n    models (list[ModelBenchmarkSummaryItem]): Ranked model comparison entries for reproducible graphing.\n    fine_tuned_mean_composite_pct (float): Mean composite score across JAX/TPU fine-tuned healthcare models.\n    out_of_box_mean_composite_pct (float): Mean composite score across out-of-the-box comparator models.\n    fine_tuned_gain_pct (float): Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines.\n    maxtext_tpu_summary (str): Summary of the JAX MaxText TPU v5e/v5p training & Keras compendium configuration.\n    reference_hospital_footprint (TpuOperationalCostEstimate): Reference ~700-bed Stanford Health Care footprint.\n    kaggle_export_ready (bool): True indicating non-PHI benchmark & adapter artifacts are ready for open release."
      },
      "ModelCompendiumEntrySchema": {
        "properties": {
          "model_id": {
            "type": "string",
            "title": "Model Id",
            "description": "Canonical model identifier (e.g., 'gemini-2.5-pro')."
          },
          "display_name": {
            "type": "string",
            "title": "Display Name",
            "description": "Human-readable model name."
          },
          "family": {
            "type": "string",
            "enum": [
              "gemini",
              "gemma",
              "medgemma",
              "vaultgemma",
              "deepseek",
              "llama",
              "litert_odml"
            ],
            "title": "Family",
            "description": "Foundation model family classification."
          },
          "deployment_target": {
            "type": "string",
            "enum": [
              "gcp_cloud",
              "tpu_fine_tuned",
              "local_ollama",
              "litert_on_device"
            ],
            "title": "Deployment Target",
            "description": "Execution runtime target."
          },
          "is_fine_tuned": {
            "type": "boolean",
            "title": "Is Fine Tuned",
            "description": "True when fine-tuned or calibrated in JAX/MaxText on hospital optimization corpora.",
            "default": false
          },
          "supports_differential_privacy": {
            "type": "boolean",
            "title": "Supports Differential Privacy",
            "description": "True for differentially private models such as VaultGemma.",
            "default": false
          },
          "supports_hot_loading": {
            "type": "boolean",
            "title": "Supports Hot Loading",
            "description": "True if hot-loadable via LiteRT on Android and Chrome.",
            "default": false
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": ["model_id", "display_name", "family", "deployment_target"],
        "title": "ModelCompendiumEntrySchema",
        "description": "Metadata for an LLM or On-Device ML (LiteRT) model in the optimization compendium.\n\nAttributes:\n    model_id (str): Canonical model identifier (e.g., `'gemini-2.5-pro'`, `'medgemma-27b-text-it'`).\n    display_name (str): Human-readable model name.\n    family (Literal[\"gemini\", \"gemma\", \"medgemma\", \"vaultgemma\", \"deepseek\", \"llama\", \"litert_odml\"]): Model family.\n    deployment_target (Literal[\"gcp_cloud\", \"tpu_fine_tuned\", \"local_ollama\", \"litert_on_device\"]): Execution runtime.\n    is_fine_tuned (bool): True when fine-tuned or calibrated in JAX/MaxText on hospital optimization corpora.\n    supports_differential_privacy (bool): True for privacy-hardened models such as VaultGemma.\n    supports_hot_loading (bool): True if hot-loadable via LiteRT on Android/Chrome."
      },
      "ModelInfo": {
        "properties": {
          "id": {
            "type": "string",
            "title": "Id",
            "description": "Unique processor identifier (e.g. 'SQL', 'ollama/llama3', 'openai/gpt-4o')."
          },
          "name": {
            "type": "string",
            "title": "Name",
            "description": "Human-readable display label (e.g. 'SQL [no model]', 'GPT-4o')."
          },
          "provider": {
            "type": "string",
            "title": "Provider",
            "description": "Provider slug ('sql', 'ollama', 'openai', 'gemini', 'gemma4sql')."
          },
          "is_local": {
            "type": "boolean",
            "title": "Is Local",
            "description": "True if the processor executes locally without external cloud calls."
          },
          "processor_type": {
            "$ref": "#/components/schemas/ProcessorType",
            "description": "High-level processor category ('SQL', 'OLLAMA', 'ANY_LLM', 'GEMMA_4_SQL', or 'GEMINI').",
            "default": "ANY_LLM"
          },
          "status": {
            "$ref": "#/components/schemas/LlmConnectionStatus",
            "description": "Current connection health status of the model or provider.",
            "default": "connected"
          },
          "latency_ms": {
            "anyOf": [
              {
                "type": "number"
              },
              {
                "type": "null"
              }
            ],
            "title": "Latency Ms",
            "description": "Last measured probe or generation latency in milliseconds."
          },
          "error_message": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error Message",
            "description": "Diagnostic error message when connection status is unhealthy."
          },
          "remediation": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Remediation",
            "description": "Actionable remediation guidance when connection status is unhealthy."
          },
          "supports_sql_generation": {
            "type": "boolean",
            "title": "Supports Sql Generation",
            "description": "True if the processor translates natural-language prompts into SQL.",
            "default": true
          },
          "supports_streaming": {
            "type": "boolean",
            "title": "Supports Streaming",
            "description": "True if the processor supports incremental SSE token streaming.",
            "default": true
          },
          "backend_engine": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Backend Engine",
            "description": "Underlying execution runtime ('duckdb', 'mlx', 'jax', 'any-llm')."
          }
        },
        "type": "object",
        "required": ["id", "name", "provider", "is_local"],
        "title": "ModelInfo",
        "description": "Information about a configured LLM or SQL processor in the platform.\n\nAttributes:\n    id (str): Unique processor identifier (e.g. `'SQL'`, `'ollama/llama3'`, `'openai/gpt-4o'`).\n    name (str): Human-readable display label (e.g. `'SQL [no model]'`, `'GPT-4o'`).\n    provider (str): Provider slug (`'sql'`, `'ollama'`, `'openai'`, `'gemini'`, `'gemma4sql'`, etc.).\n    is_local (bool): True if the processor executes locally (DuckDB SQL, `gemma-4-sql`, or local Ollama).\n    processor_type (ProcessorType): High-level processor category (`'SQL'`, `'OLLAMA'`, `'ANY_LLM'`, `'GEMMA_4_SQL'`, or `'GEMINI'`).\n    status (LlmConnectionStatus): Current connection health status of the model/provider.\n    latency_ms (float | None): Last measured probe or generation latency in milliseconds.\n    error_message (str | None): Diagnostic error message when status is unhealthy.\n    remediation (str | None): Actionable remediation advice when status is unhealthy.\n    supports_sql_generation (bool): True if the processor converts natural language into SQL.\n    supports_streaming (bool): True if the processor supports token streaming.\n    backend_engine (str | None): Underlying execution engine (e.g. `'duckdb'`, `'mlx'`, `'jax'`, `'any-llm'`)."
      },
      "OptimizationEvaluationSummaryResponse": {
        "properties": {
          "total_sessions": {
            "type": "integer",
            "title": "Total Sessions",
            "description": "Total optimization sessions created."
          },
          "total_iterations": {
            "type": "integer",
            "title": "Total Iterations",
            "description": "Total conversational MPAX iterations executed."
          },
          "mean_expert_baseline_gap_pct": {
            "type": "number",
            "title": "Mean Expert Baseline Gap Pct",
            "description": "Average optimality gap (%) relative to the expert baseline."
          },
          "survey_count": {
            "type": "integer",
            "title": "Survey Count",
            "description": "Total qualitative user experience surveys submitted."
          },
          "mean_score_vs_manual_process": {
            "type": "number",
            "title": "Mean Score Vs Manual Process",
            "description": "Mean 1-5 rating comparing against the manual graduate-student loop."
          },
          "mean_score_vs_other_workflow_tech": {
            "type": "number",
            "title": "Mean Score Vs Other Workflow Tech",
            "description": "Mean 1-5 rating comparing against other hospital workflow technology."
          },
          "mean_interpretability_score": {
            "type": "number",
            "title": "Mean Interpretability Score",
            "description": "Mean 1-5 rating of result transparency and interpretability."
          },
          "recent_surveys": {
            "items": {
              "$ref": "#/components/schemas/OptimizationSurveyResponse"
            },
            "type": "array",
            "title": "Recent Surveys",
            "description": "Most recent survey submissions."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "total_sessions",
          "total_iterations",
          "mean_expert_baseline_gap_pct",
          "survey_count",
          "mean_score_vs_manual_process",
          "mean_score_vs_other_workflow_tech",
          "mean_interpretability_score"
        ],
        "title": "OptimizationEvaluationSummaryResponse",
        "description": "Aggregated quantitative (DES Expert Baseline) and qualitative (User Survey) evaluation metrics.\n\nAttributes:\n    total_sessions (int): Total optimization sessions created.\n    total_iterations (int): Total conversational MPAX iterations executed.\n    mean_expert_baseline_gap_pct (float): Average optimality gap (%) relative to expert baseline.\n    survey_count (int): Total qualitative user experience surveys submitted.\n    mean_score_vs_manual_process (float): Mean 1-5 rating comparing against the manual graduate-student loop.\n    mean_score_vs_other_workflow_tech (float): Mean 1-5 rating comparing against other hospital workflow tech.\n    mean_interpretability_score (float): Mean 1-5 rating of result transparency and interpretability.\n    recent_surveys (list[OptimizationSurveyResponse]): Most recent survey submissions."
      },
      "OptimizationIterationRequest": {
        "properties": {
          "prompt": {
            "type": "string",
            "title": "Prompt",
            "description": "Natural-language instruction from the hospital decision maker."
          },
          "quick_action_id": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/QuickActionType"
              },
              {
                "type": "null"
              }
            ],
            "description": "Optional Quick Action triggered alongside the turn."
          },
          "model_id": {
            "type": "string",
            "title": "Model Id",
            "description": "Selected LLM or LiteRT model identifier.",
            "default": "gemini-2.5-pro"
          },
          "service_constraints": {
            "anyOf": [
              {
                "items": {
                  "$ref": "#/components/schemas/ServiceUnitConstraint"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Service Constraints",
            "description": "Optional explicit Use Case 1 constraint overrides."
          },
          "surgical_constraints": {
            "anyOf": [
              {
                "items": {
                  "$ref": "#/components/schemas/SurgicalScheduleConstraint"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Surgical Constraints",
            "description": "Optional explicit Use Case 2 constraint overrides."
          },
          "staffing_constraints": {
            "anyOf": [
              {
                "items": {
                  "$ref": "#/components/schemas/StaffingConstraint"
                },
                "type": "array"
              },
              {
                "type": "null"
              }
            ],
            "title": "Staffing Constraints",
            "description": "Optional explicit Use Case 3 constraint overrides."
          },
          "reset_constraints": {
            "type": "boolean",
            "title": "Reset Constraints",
            "description": "If true, clears prior session constraints before applying the new turn.",
            "default": false
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": ["prompt"],
        "title": "OptimizationIterationRequest",
        "description": "Request payload for submitting a conversational prompt or constraint update in an active session.\n\nAttributes:\n    prompt (str): Natural language instruction from the hospital decision maker.\n    quick_action_id (QuickActionType | None): Optional Quick Action triggered alongside the turn.\n    model_id (str): Selected LLM or LiteRT model ID (`'gemini-2.5-pro'`, `'medgemma-27b-text-it'`, `'vaultgemma-9b'`, etc.).\n    service_constraints (list[ServiceUnitConstraint] | None): Optional explicit Use Case 1 constraint overrides.\n    surgical_constraints (list[SurgicalScheduleConstraint] | None): Optional explicit Use Case 2 constraint overrides.\n    staffing_constraints (list[StaffingConstraint] | None): Optional explicit Use Case 3 constraint overrides.\n    reset_constraints (bool): If True, clears prior session constraints before applying the new turn."
      },
      "OptimizationIterationResponse": {
        "properties": {
          "id": {
            "type": "string",
            "title": "Id",
            "description": "Unique iteration UUID string."
          },
          "session_id": {
            "type": "string",
            "title": "Session Id",
            "description": "Parent optimization session UUID string."
          },
          "turn_index": {
            "type": "integer",
            "title": "Turn Index",
            "description": "1-based sequential turn index."
          },
          "user_prompt": {
            "type": "string",
            "title": "User Prompt",
            "description": "Submitted user prompt."
          },
          "quick_action_id": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Quick Action Id",
            "description": "Optional Quick Action identifier."
          },
          "model_id": {
            "type": "string",
            "title": "Model Id",
            "description": "Model identifier that translated constraints and explained the solution."
          },
          "assistant_explanation": {
            "type": "string",
            "title": "Assistant Explanation",
            "description": "Transparent, clinician-friendly explanation of the MPAX optimization result."
          },
          "follow_up_suggestions": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Follow Up Suggestions",
            "description": "Suggested next-step prompts for iterative refinement."
          },
          "clarifying_questions": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Clarifying Questions",
            "description": "Clarifying questions surfaced when user specifications are ambiguous."
          },
          "solution": {
            "$ref": "#/components/schemas/OptimizationSolutionPayload",
            "description": "Deterministic JAX/MPAX solution and DES baseline evaluation."
          },
          "latency_ms": {
            "type": "integer",
            "title": "Latency Ms",
            "description": "End-to-end turn execution time in milliseconds."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC turn completion timestamp."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "id",
          "session_id",
          "turn_index",
          "user_prompt",
          "model_id",
          "assistant_explanation",
          "solution",
          "latency_ms",
          "created_at"
        ],
        "title": "OptimizationIterationResponse",
        "description": "Response representing a completed conversational optimization iteration.\n\nAttributes:\n    id (str): Iteration UUID string.\n    session_id (str): Parent session UUID string.\n    turn_index (int): 1-based sequential turn index.\n    user_prompt (str): Submitted user prompt.\n    quick_action_id (str | None): Optional Quick Action identifier.\n    model_id (str): Model identifier that translated constraints and explained the solution.\n    assistant_explanation (str): Transparent, clinician-friendly explanation of the MPAX optimization result.\n    follow_up_suggestions (list[str]): Suggested next-step prompts for iterative refinement.\n    clarifying_questions (list[str]): Clarifying questions when user specifications are ambiguous.\n    solution (OptimizationSolutionPayload): Deterministic JAX/MPAX solution and DES baseline evaluation.\n    latency_ms (int): End-to-end turn execution time in milliseconds.\n    created_at (datetime): Turn completion timestamp."
      },
      "OptimizationSessionCreate": {
        "properties": {
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Clinical optimization use case ('service_unit', 'surgical_scheduling', or 'staffing_optimization').",
            "default": "service_unit"
          },
          "institution_id": {
            "type": "string",
            "title": "Institution Id",
            "description": "Partner hospital institution profile identifier.",
            "default": "stanford_childrens"
          },
          "title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Title",
            "description": "Optional custom session title."
          },
          "initial_prompt": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Initial Prompt",
            "description": "Optional initial natural-language instruction to execute immediately."
          },
          "model_id": {
            "type": "string",
            "title": "Model Id",
            "description": "Default LLM or LiteRT model identifier for the session.",
            "default": "gemini-2.5-pro"
          }
        },
        "additionalProperties": false,
        "type": "object",
        "title": "OptimizationSessionCreate",
        "description": "Request payload to create a new iterative Hospital Optimization session.\n\nAttributes:\n    use_case (OptimizationUseCase): Clinical use case (`'service_unit'`, `'surgical_scheduling'`, or `'staffing_optimization'`).\n    institution_id (str): Partner hospital institution profile ID.\n    title (str | None): Optional custom session title.\n    initial_prompt (str | None): Optional initial natural-language instruction to execute immediately.\n    model_id (str): Default LLM or LiteRT model identifier for the session."
      },
      "OptimizationSessionResponse": {
        "properties": {
          "id": {
            "type": "string",
            "title": "Id",
            "description": "Session UUID string."
          },
          "user_id": {
            "type": "string",
            "title": "User Id",
            "description": "Owner user UUID string."
          },
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Session optimization use case."
          },
          "institution_id": {
            "type": "string",
            "title": "Institution Id",
            "description": "Partner hospital institution identifier."
          },
          "title": {
            "type": "string",
            "title": "Title",
            "description": "Session display title."
          },
          "latest_solution": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/OptimizationSolutionPayload"
              },
              {
                "type": "null"
              }
            ],
            "description": "Most recent JAX/MPAX solution payload."
          },
          "iterations": {
            "items": {
              "$ref": "#/components/schemas/OptimizationIterationResponse"
            },
            "type": "array",
            "title": "Iterations",
            "description": "Chronological list of conversational optimization turns."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC session creation timestamp."
          },
          "updated_at": {
            "type": "string",
            "format": "date-time",
            "title": "Updated At",
            "description": "UTC session last update timestamp."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "id",
          "user_id",
          "use_case",
          "institution_id",
          "title",
          "created_at",
          "updated_at"
        ],
        "title": "OptimizationSessionResponse",
        "description": "Full state of an iterative Hospital Optimization session including its history of turns.\n\nAttributes:\n    id (str): Session UUID string.\n    user_id (str): Owner user UUID string.\n    use_case (OptimizationUseCase): Session optimization use case.\n    institution_id (str): Partner hospital institution ID.\n    title (str): Session title.\n    latest_solution (OptimizationSolutionPayload | None): Most recent JAX/MPAX solution payload.\n    iterations (list[OptimizationIterationResponse]): Chronological list of conversational turns.\n    created_at (datetime): Session creation timestamp.\n    updated_at (datetime): Session last update timestamp."
      },
      "OptimizationSolutionPayload": {
        "properties": {
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Clinical optimization use case that was solved."
          },
          "institution_id": {
            "type": "string",
            "title": "Institution Id",
            "description": "Target hospital institution identifier.",
            "default": "stanford_childrens"
          },
          "solver_status": {
            "type": "string",
            "enum": ["OPTIMAL", "FEASIBLE", "INFEASIBLE"],
            "title": "Solver Status",
            "description": "MPAX primal-dual solver convergence status.",
            "default": "OPTIMAL"
          },
          "solver_mode": {
            "type": "string",
            "enum": [
              "llm_structured_json",
              "litert_on_device",
              "explicit_constraints",
              "deterministic_regex_fallback"
            ],
            "title": "Solver Mode",
            "description": "Constraint translation and solver dispatch mode ('llm_structured_json', 'litert_on_device', 'explicit_constraints', or 'deterministic_regex_fallback').",
            "default": "explicit_constraints"
          },
          "objective_value": {
            "type": "number",
            "title": "Objective Value",
            "description": "Optimal linear-program objective value from MPAX."
          },
          "solve_time_ms": {
            "type": "number",
            "title": "Solve Time Ms",
            "description": "JAX/MPAX solver execution duration in milliseconds."
          },
          "service_unit_assignments": {
            "items": {
              "$ref": "#/components/schemas/ServiceUnitAssignmentRow"
            },
            "type": "array",
            "title": "Service Unit Assignments",
            "description": "Service-unit assignments for Use Case 1."
          },
          "surgical_schedule_assignments": {
            "items": {
              "$ref": "#/components/schemas/SurgicalBlockAssignmentRow"
            },
            "type": "array",
            "title": "Surgical Schedule Assignments",
            "description": "Surgical block assignments for Use Case 2."
          },
          "staffing_assignments": {
            "items": {
              "$ref": "#/components/schemas/StaffingShiftAssignmentRow"
            },
            "type": "array",
            "title": "Staffing Assignments",
            "description": "Clinician staffing shift assignments for Use Case 3."
          },
          "des_evaluation": {
            "$ref": "#/components/schemas/DesEvaluationSummary",
            "description": "Quantitative JAX DES comparison against the expert baseline."
          },
          "applied_service_constraints": {
            "items": {
              "$ref": "#/components/schemas/ServiceUnitConstraint"
            },
            "type": "array",
            "title": "Applied Service Constraints",
            "description": "Active Use Case 1 linear constraints applied during the solve."
          },
          "applied_surgical_constraints": {
            "items": {
              "$ref": "#/components/schemas/SurgicalScheduleConstraint"
            },
            "type": "array",
            "title": "Applied Surgical Constraints",
            "description": "Active Use Case 2 linear constraints applied during the solve."
          },
          "applied_staffing_constraints": {
            "items": {
              "$ref": "#/components/schemas/StaffingConstraint"
            },
            "type": "array",
            "title": "Applied Staffing Constraints",
            "description": "Active Use Case 3 linear constraints applied during the solve."
          },
          "clarifying_questions": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Clarifying Questions",
            "description": "Clarifying prompts surfaced when a user's request is underspecified."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "use_case",
          "objective_value",
          "solve_time_ms",
          "des_evaluation"
        ],
        "title": "OptimizationSolutionPayload",
        "description": "Unified JAX/MPAX optimization result payload across all three clinical use cases.\n\nAttributes:\n    use_case (OptimizationUseCase): Use case that was solved.\n    institution_id (str): Target hospital institution identifier.\n    solver_status (Literal[\"OPTIMAL\", \"FEASIBLE\", \"INFEASIBLE\"]): MPAX solver convergence status.\n    solver_mode (OptimizationSolverMode): Constraint translation mode ('llm_structured_json',\n        'litert_on_device', 'explicit_constraints', or 'deterministic_regex_fallback').\n    objective_value (float): Optimal objective value from MPAX `r2HPDHG` / `raPDHG`.\n    solve_time_ms (float): JAX/MPAX solver execution duration in milliseconds.\n    service_unit_assignments (list[ServiceUnitAssignmentRow]): Assignments for Use Case 1.\n    surgical_schedule_assignments (list[SurgicalBlockAssignmentRow]): Assignments for Use Case 2.\n    staffing_assignments (list[StaffingShiftAssignmentRow]): Assignments for Use Case 3.\n    des_evaluation (DesEvaluationSummary): Quantitative JAX DES comparison against the expert baseline.\n    applied_service_constraints (list[ServiceUnitConstraint]): Active Use Case 1 constraints.\n    applied_surgical_constraints (list[SurgicalScheduleConstraint]): Active Use Case 2 constraints.\n    applied_staffing_constraints (list[StaffingConstraint]): Active Use Case 3 constraints.\n    clarifying_questions (list[str]): Clarifying prompts surfaced when a user's request is underspecified."
      },
      "OptimizationSolveRequest": {
        "properties": {
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Clinical optimization use case to solve.",
            "default": "service_unit"
          },
          "institution_id": {
            "type": "string",
            "title": "Institution Id",
            "description": "Partner hospital institution profile identifier.",
            "default": "stanford_childrens"
          },
          "prompt": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Prompt",
            "description": "Optional natural-language constraint instruction to parse and apply."
          },
          "model_id": {
            "type": "string",
            "title": "Model Id",
            "description": "LLM or LiteRT model identifier used when translating prompt.",
            "default": "gemini-2.5-pro"
          },
          "service_constraints": {
            "items": {
              "$ref": "#/components/schemas/ServiceUnitConstraint"
            },
            "type": "array",
            "title": "Service Constraints",
            "description": "Explicit Use Case 1 linear constraints."
          },
          "surgical_constraints": {
            "items": {
              "$ref": "#/components/schemas/SurgicalScheduleConstraint"
            },
            "type": "array",
            "title": "Surgical Constraints",
            "description": "Explicit Use Case 2 linear constraints."
          },
          "staffing_constraints": {
            "items": {
              "$ref": "#/components/schemas/StaffingConstraint"
            },
            "type": "array",
            "title": "Staffing Constraints",
            "description": "Explicit Use Case 3 linear constraints."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "title": "OptimizationSolveRequest",
        "description": "Stateless request payload for solving any of the three JAX/MPAX clinical optimization models directly.\n\nAttributes:\n    use_case (OptimizationUseCase): Clinical use case to solve.\n    institution_id (str): Partner hospital institution profile identifier.\n    prompt (str | None): Optional natural-language constraint instruction to parse and apply.\n    model_id (str): LLM or LiteRT model ID used when translating `prompt`.\n    service_constraints (list[ServiceUnitConstraint]): Explicit Use Case 1 constraints.\n    surgical_constraints (list[SurgicalScheduleConstraint]): Explicit Use Case 2 constraints.\n    staffing_constraints (list[StaffingConstraint]): Explicit Use Case 3 constraints."
      },
      "OptimizationSurveyCreate": {
        "properties": {
          "session_id": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Session Id",
            "description": "Optional optimization session UUID being evaluated."
          },
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Evaluated optimization use case.",
            "default": "service_unit"
          },
          "role_category": {
            "type": "string",
            "title": "Role Category",
            "description": "Clinical or operational role of the respondent.",
            "default": "Physician"
          },
          "score_vs_manual_process": {
            "type": "integer",
            "maximum": 5.0,
            "minimum": 1.0,
            "title": "Score Vs Manual Process",
            "description": "1-5 rating comparing against the manual graduate-student email loop."
          },
          "score_vs_other_workflow_tech": {
            "type": "integer",
            "maximum": 5.0,
            "minimum": 1.0,
            "title": "Score Vs Other Workflow Tech",
            "description": "1-5 rating comparing against other hospital workflow technology."
          },
          "interpretability_score": {
            "type": "integer",
            "maximum": 5.0,
            "minimum": 1.0,
            "title": "Interpretability Score",
            "description": "1-5 rating of result transparency and clinical interpretability."
          },
          "qualitative_feedback": {
            "type": "string",
            "title": "Qualitative Feedback",
            "description": "Free-text feedback on workflow impact and suggested improvements.",
            "default": ""
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "score_vs_manual_process",
          "score_vs_other_workflow_tech",
          "interpretability_score"
        ],
        "title": "OptimizationSurveyCreate",
        "description": "Payload for submitting the structured qualitative & quantitative UX evaluation survey\n\nmandated in `[Technical_addendum]_MPAX_PROJECT_PLAN.md`.\n\nAttributes:\n    session_id (str | None): Optional optimization session UUID being evaluated.\n    use_case (OptimizationUseCase): Evaluated optimization use case.\n    role_category (str): Clinical/operational role of the respondent.\n    score_vs_manual_process (int): 1-5 rating vs. the current manual graduate-student email loop.\n    score_vs_other_workflow_tech (int): 1-5 rating vs. other hospital workflow technology (EHR/spreadsheets).\n    interpretability_score (int): 1-5 rating of result transparency and clinical interpretability.\n    qualitative_feedback (str): Free-text feedback on workflow impact and suggested improvements."
      },
      "OptimizationSurveyResponse": {
        "properties": {
          "id": {
            "type": "string",
            "title": "Id",
            "description": "Survey UUID string."
          },
          "user_id": {
            "type": "string",
            "title": "User Id",
            "description": "Respondent user UUID string."
          },
          "session_id": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Session Id",
            "description": "Optional linked session UUID string."
          },
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Evaluated optimization use case."
          },
          "role_category": {
            "type": "string",
            "title": "Role Category",
            "description": "Respondent role category."
          },
          "score_vs_manual_process": {
            "type": "integer",
            "title": "Score Vs Manual Process",
            "description": "1-5 rating comparing against the manual graduate-student email loop."
          },
          "score_vs_other_workflow_tech": {
            "type": "integer",
            "title": "Score Vs Other Workflow Tech",
            "description": "1-5 rating comparing against other hospital workflow technology."
          },
          "interpretability_score": {
            "type": "integer",
            "title": "Interpretability Score",
            "description": "1-5 rating of clinical interpretability."
          },
          "qualitative_feedback": {
            "type": "string",
            "title": "Qualitative Feedback",
            "description": "Respondent's qualitative comments."
          },
          "created_at": {
            "type": "string",
            "format": "date-time",
            "title": "Created At",
            "description": "UTC survey submission timestamp."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "id",
          "user_id",
          "use_case",
          "role_category",
          "score_vs_manual_process",
          "score_vs_other_workflow_tech",
          "interpretability_score",
          "qualitative_feedback",
          "created_at"
        ],
        "title": "OptimizationSurveyResponse",
        "description": "Persisted user survey record returned by the API.\n\nAttributes:\n    id (str): Survey UUID string.\n    user_id (str): Respondent user UUID string.\n    session_id (str | None): Linked session UUID string if provided.\n    use_case (OptimizationUseCase): Evaluated use case.\n    role_category (str): Respondent role category.\n    score_vs_manual_process (int): 1-5 rating vs. manual graduate-student email loop.\n    score_vs_other_workflow_tech (int): 1-5 rating vs. other hospital workflow technology.\n    interpretability_score (int): 1-5 rating of clinical interpretability.\n    qualitative_feedback (str): Respondent's qualitative comments.\n    created_at (datetime): Survey submission timestamp."
      },
      "OptimizationUseCase": {
        "type": "string",
        "enum": ["service_unit", "surgical_scheduling", "staffing_optimization"]
      },
      "PasswordResetResponse": {
        "properties": {
          "message": {
            "type": "string",
            "title": "Message",
            "description": "Localized status confirmation message."
          },
          "reset_token": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Reset Token",
            "description": "Optional development/test reset token when SMTP is unconfigured."
          }
        },
        "type": "object",
        "required": ["message"],
        "title": "PasswordResetResponse",
        "description": "Status confirmation after password reset or recovery email dispatch.\n\nAttributes:\n    message (str): Localized status confirmation message.\n    reset_token (str | None): Optional development/test reset token when SMTP is unconfigured."
      },
      "PostgresHealthSchema": {
        "properties": {
          "status": {
            "type": "string",
            "title": "Status",
            "description": "Connection status (e.g. connected, error, unknown)."
          },
          "latency_ms": {
            "anyOf": [
              {
                "type": "number"
              },
              {
                "type": "null"
              }
            ],
            "title": "Latency Ms",
            "description": "Response latency in milliseconds."
          },
          "details": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Details",
            "description": "Diagnostic details or host information."
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Error message if connection failed."
          }
        },
        "type": "object",
        "required": ["status"],
        "title": "PostgresHealthSchema",
        "description": "Schema for PostgreSQL connectivity status.\n\nAttributes:\n    status (str): Connection status (`connected`, `error`, `unknown`).\n    latency_ms (float | None): Round-trip response latency in milliseconds.\n    details (str | None): Diagnostic details or host information.\n    error (str | None): Error message if connection failed."
      },
      "ProcessorType": {
        "type": "string",
        "enum": ["SQL", "OLLAMA", "ANY_LLM", "GEMMA_4_SQL", "GEMINI"]
      },
      "PropensityLosImpactSchema": {
        "properties": {
          "baseline_mean_los_days": {
            "type": "number",
            "title": "Baseline Mean Los Days",
            "description": "Historical mean length of stay in days."
          },
          "optimized_mean_los_days": {
            "type": "number",
            "title": "Optimized Mean Los Days",
            "description": "Propensity-matched estimated mean LOS after reducing off-service placements."
          },
          "estimated_patient_days_saved": {
            "type": "number",
            "title": "Estimated Patient Days Saved",
            "description": "Annualized inpatient bed-days saved from on-service care specialization."
          },
          "off_service_los_penalty_days": {
            "type": "number",
            "title": "Off Service Los Penalty Days",
            "description": "Estimated additional LOS per off-service admission from propensity matching."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "baseline_mean_los_days",
          "optimized_mean_los_days",
          "estimated_patient_days_saved",
          "off_service_los_penalty_days"
        ],
        "title": "PropensityLosImpactSchema",
        "description": "Propensity-matched Length of Stay (LOS) impact estimate for Use Case 1.\n\nAttributes:\n    baseline_mean_los_days (float): Historical mean length of stay in days.\n    optimized_mean_los_days (float): Propensity-matched estimated mean LOS after reducing off-service placements.\n    estimated_patient_days_saved (float): Annualized inpatient bed-days saved from on-service care specialization.\n    off_service_los_penalty_days (float): Estimated additional LOS per off-service admission from propensity matching."
      },
      "QuickActionDefinitionSchema": {
        "properties": {
          "action_id": {
            "$ref": "#/components/schemas/QuickActionType",
            "description": "Canonical Quick Action identifier."
          },
          "label": {
            "type": "string",
            "title": "Label",
            "description": "Localized display label shown on the Quick Action button."
          },
          "icon": {
            "type": "string",
            "title": "Icon",
            "description": "Material icon identifier associated with the Quick Action."
          },
          "description": {
            "type": "string",
            "title": "Description",
            "description": "Localized explanation of the analysis or optimization performed."
          },
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Associated clinical optimization use case."
          },
          "default_prompt": {
            "type": "string",
            "title": "Default Prompt",
            "description": "Default natural-language prompt executed by this action."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "action_id",
          "label",
          "icon",
          "description",
          "use_case",
          "default_prompt"
        ],
        "title": "QuickActionDefinitionSchema",
        "description": "Metadata describing a one-click Quick Action button in the Hospital Optimization Workspace.\n\nAttributes:\n    action_id (QuickActionType): Canonical Quick Action identifier.\n    label (str): Display label shown on the Quick Action chip.\n    icon (str): Icon identifier or emoji badge matching the alpha bed-use tool.\n    description (str): Explanation of the analysis or optimization performed.\n    use_case (OptimizationUseCase): Associated clinical optimization use case.\n    default_prompt (str): Default natural-language prompt associated with this action."
      },
      "QuickActionExecutionRequest": {
        "properties": {
          "institution_id": {
            "type": "string",
            "title": "Institution Id",
            "description": "Target hospital institution profile ID.",
            "default": "stanford_childrens"
          },
          "use_case": {
            "$ref": "#/components/schemas/OptimizationUseCase",
            "description": "Active optimization use case.",
            "default": "service_unit"
          },
          "unit_filter": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Unit Filter",
            "description": "Optional specific hospital unit filter for targeted census queries."
          },
          "service_filter": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Service Filter",
            "description": "Optional specific clinical service filter for targeted census queries."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "title": "QuickActionExecutionRequest",
        "description": "Request payload for executing a deterministic Quick Action (`patient_days_by_unit`, etc.).\n\nAttributes:\n    institution_id (str): Target hospital institution profile ID.\n    use_case (OptimizationUseCase): Active optimization use case.\n    unit_filter (str | None): Optional specific hospital unit filter for targeted census queries.\n    service_filter (str | None): Optional specific clinical service filter for targeted census queries."
      },
      "QuickActionExecutionResponse": {
        "properties": {
          "action_id": {
            "$ref": "#/components/schemas/QuickActionType",
            "description": "Executed Quick Action identifier."
          },
          "title": {
            "type": "string",
            "title": "Title",
            "description": "Localized human-readable report title."
          },
          "summary_markdown": {
            "type": "string",
            "title": "Summary Markdown",
            "description": "Clinical narrative explaining the table or MPAX output."
          },
          "columns": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Columns",
            "description": "Ordered column headers for tabular display."
          },
          "rows": {
            "items": {
              "additionalProperties": {
                "$ref": "#/components/schemas/SqlScalar"
              },
              "type": "object"
            },
            "type": "array",
            "title": "Rows",
            "description": "Tabular rows computed from DuckDB census data or MPAX."
          },
          "optimization_solution": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/OptimizationSolutionPayload"
              },
              {
                "type": "null"
              }
            ],
            "description": "Populated OptimizationSolutionPayload when the Quick Action runs an MPAX solve."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "action_id",
          "title",
          "summary_markdown",
          "columns",
          "rows"
        ],
        "title": "QuickActionExecutionResponse",
        "description": "Response returned when a user clicks one of the Quick Action buttons in the workspace.\n\nAttributes:\n    action_id (QuickActionType): Executed Quick Action identifier.\n    title (str): Human-readable report title.\n    summary_markdown (str): Concise clinical narrative explaining the table/optimization output.\n    columns (list[str]): Ordered column headers for tabular display.\n    rows (list[dict[str, SqlScalar]]): Tabular rows computed from DuckDB census data or MPAX.\n    optimization_solution (OptimizationSolutionPayload | None): Populated when the Quick Action runs an MPAX solve."
      },
      "QuickActionType": {
        "type": "string",
        "enum": [
          "patient_days_by_unit",
          "patient_days_by_service",
          "combined_analysis",
          "summary_statistics",
          "optimize_service_units",
          "smooth_surgical_schedule",
          "optimize_nurse_staffing"
        ]
      },
      "RefreshTokenRequest": {
        "properties": {
          "refresh_token": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Refresh Token",
            "description": "Optional refresh token string when not supplied via HttpOnly cookie."
          }
        },
        "type": "object",
        "title": "RefreshTokenRequest",
        "description": "Payload requesting rotation or revocation of an active refresh token.\n\nAttributes:\n    refresh_token (str | None): Optional refresh token string (omitted when sent via HttpOnly cookie)."
      },
      "ReingestResponse": {
        "properties": {
          "success": {
            "type": "boolean",
            "title": "Success",
            "description": "True if re-ingestion completed without fatal errors."
          },
          "message": {
            "type": "string",
            "title": "Message",
            "description": "Status message describing the result."
          },
          "tables": {
            "additionalProperties": {
              "type": "integer"
            },
            "type": "object",
            "title": "Tables",
            "description": "Updated table row counts."
          }
        },
        "type": "object",
        "required": ["success", "message"],
        "title": "ReingestResponse",
        "description": "Schema for dataset re-ingestion operation result.\n\nAttributes:\n    success (bool): True if re-ingestion completed without fatal errors.\n    message (str): Status message describing the result.\n    tables (dict[str, int]): Updated table row counts."
      },
      "ResetPasswordRequest": {
        "properties": {
          "token": {
            "type": "string",
            "title": "Token",
            "description": "Signed time-bound password reset token."
          },
          "new_password": {
            "type": "string",
            "maxLength": 128,
            "minLength": 1,
            "title": "New Password",
            "description": "Replacement password (1-128 characters)."
          }
        },
        "type": "object",
        "required": ["token", "new_password"],
        "title": "ResetPasswordRequest",
        "description": "Payload supplying a password reset token and replacement password.\n\nAttributes:\n    token (str): Signed time-bound password reset token.\n    new_password (str): Replacement plaintext password (`1`-`128` chars) to hash and store."
      },
      "SQLExecutionRequest": {
        "properties": {
          "sql": {
            "type": "string",
            "title": "Sql",
            "description": "Read-only DuckDB SQL query string to execute."
          },
          "max_rows": {
            "anyOf": [
              {
                "type": "integer",
                "maximum": 1000.0,
                "minimum": 1.0
              },
              {
                "type": "null"
              }
            ],
            "title": "Max Rows",
            "description": "Maximum number of preview rows to return (1-1000).",
            "default": 100
          },
          "global_params": {
            "$ref": "#/components/schemas/GlobalFilterParams",
            "description": "Strongly typed global dashboard filter parameters injected into {{global_*}} placeholders."
          }
        },
        "type": "object",
        "required": ["sql"],
        "title": "SQLExecutionRequest",
        "description": "Request model for executing read-only SQL and returning a tabular preview result.\n\nAttributes:\n    sql (str): Read-only DuckDB SQL query string to execute.\n    max_rows (int | None): Maximum number of preview rows to return (`1`-`1000`).\n    global_params (GlobalFilterParams): Strongly typed global dashboard filter parameters."
      },
      "SQLExecutionResponse": {
        "properties": {
          "data": {
            "items": {
              "$ref": "#/components/schemas/SqlRow"
            },
            "type": "array",
            "title": "Data",
            "description": "Tabular preview rows returned by DuckDB."
          },
          "columns": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Columns",
            "description": "Ordered result column names."
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Validation or execution error message if execution failed."
          }
        },
        "type": "object",
        "required": ["data", "columns"],
        "title": "SQLExecutionResponse",
        "description": "Response model containing read-only SQL execution preview results.\n\nAttributes:\n    data (list[SqlRow]): Tabular preview rows returned by DuckDB.\n    columns (list[str]): Ordered result column names.\n    error (str | None): Validation or execution error message if execution failed."
      },
      "SQLGenerationRequest": {
        "properties": {
          "prompt": {
            "type": "string",
            "title": "Prompt",
            "description": "Natural-language clinical question to translate into DuckDB SQL."
          }
        },
        "type": "object",
        "required": ["prompt"],
        "title": "SQLGenerationRequest",
        "description": "Request model for generating SQL from natural language.\n\nAttributes:\n    prompt (str): Natural-language clinical question to translate into DuckDB SQL."
      },
      "ServiceDemandEntrySchema": {
        "properties": {
          "service": {
            "type": "string",
            "title": "Service",
            "description": "Clinical service name."
          },
          "patient_days": {
            "type": "number",
            "title": "Patient Days",
            "description": "Expected patient days demanded over the planning window.",
            "default": 0.0
          },
          "home_unit": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Home Unit",
            "description": "Optional primary home unit designated for the service."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "required": ["service"],
        "title": "ServiceDemandEntrySchema",
        "description": "Typed inpatient clinical service demand entry used in optimization benchmark scenarios.\n\nAttributes:\n    service (str): Clinical service name.\n    patient_days (float): Expected patient days demanded over the planning window.\n    home_unit (str | None): Optional primary home unit designated for `service`."
      },
      "ServiceUnitAssignmentRow": {
        "properties": {
          "service": {
            "type": "string",
            "title": "Service",
            "description": "Clinical service name."
          },
          "unit": {
            "type": "string",
            "title": "Unit",
            "description": "Hospital unit name."
          },
          "is_home_unit": {
            "type": "boolean",
            "title": "Is Home Unit",
            "description": "True if unit is a designated specialized home unit for service."
          },
          "baseline_patient_days": {
            "type": "number",
            "title": "Baseline Patient Days",
            "description": "Historical manual patient days assigned to this (service, unit) pair."
          },
          "expert_baseline_patient_days": {
            "type": "number",
            "title": "Expert Baseline Patient Days",
            "description": "Expert Gurobi/MPAX reference patient days."
          },
          "optimized_patient_days": {
            "type": "number",
            "title": "Optimized Patient Days",
            "description": "User + LLM iterative MPAX optimized patient days."
          },
          "allocated_beds": {
            "type": "integer",
            "title": "Allocated Beds",
            "description": "Integer beds dedicated to service on unit."
          },
          "delta_patient_days": {
            "type": "number",
            "title": "Delta Patient Days",
            "description": "Change in patient days (optimized_patient_days - baseline_patient_days)."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "service",
          "unit",
          "is_home_unit",
          "baseline_patient_days",
          "expert_baseline_patient_days",
          "optimized_patient_days",
          "allocated_beds",
          "delta_patient_days"
        ],
        "title": "ServiceUnitAssignmentRow",
        "description": "Single row in the Use Case 1 Service-Unit Assignment MPAX optimization output.\n\nAttributes:\n    service (str): Clinical service name.\n    unit (str): Hospital unit name.\n    is_home_unit (bool): True if `unit` is a designated specialized home unit for `service`.\n    baseline_patient_days (float): Historical/manual patient days assigned to this `(service, unit)` pair.\n    expert_baseline_patient_days (float): Expert Gurobi/MPAX reference patient days.\n    optimized_patient_days (float): User + LLM iterative MPAX optimized patient days.\n    allocated_beds (int): Integer beds dedicated to `service` on `unit`.\n    delta_patient_days (float): Change in patient days (`optimized_patient_days - baseline_patient_days`)."
      },
      "ServiceUnitConstraint": {
        "properties": {
          "constraint_type": {
            "type": "string",
            "enum": [
              "lock_service_to_unit",
              "prohibit_service_on_unit",
              "unit_capacity_delta",
              "unit_capacity_override",
              "min_service_beds",
              "max_service_beds"
            ],
            "title": "Constraint Type",
            "description": "Use Case 1 service-unit linear constraint type."
          },
          "service": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Service",
            "description": "Target clinical service name."
          },
          "unit": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Unit",
            "description": "Target hospital care unit name."
          },
          "value": {
            "type": "number",
            "title": "Value",
            "description": "Numeric bed count, delta, or capacity bound.",
            "default": 0.0
          },
          "rationale": {
            "type": "string",
            "title": "Rationale",
            "description": "Clinical rationale extracted from the leader's prompt.",
            "default": ""
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": ["constraint_type"],
        "title": "ServiceUnitConstraint",
        "description": "Mathematical constraint for Use Case 1 (Service-Unit Assignments & Bed-Use Optimization).\n\nAttributes:\n    constraint_type (Literal[\"lock_service_to_unit\", \"prohibit_service_on_unit\", \"unit_capacity_delta\", \"unit_capacity_override\", \"min_service_beds\", \"max_service_beds\"]): Type of rule.\n    service (str | None): Target clinical service (e.g., `'General Pediatrics'`, `'Neurosurgery'`).\n    unit (str | None): Target hospital unit (e.g., `'PCU 350'`, `'PCU 360'`, `'PICU'`).\n    value (float): Numeric bed count, delta, or bound.\n    rationale (str): Human-readable clinical rationale extracted from the leader's prompt."
      },
      "SqlConfig": {
        "properties": {
          "x": {
            "type": "integer",
            "minimum": 0.0,
            "title": "X",
            "description": "Horizontal grid X position (0-12).",
            "default": 0
          },
          "y": {
            "type": "integer",
            "minimum": 0.0,
            "title": "Y",
            "description": "Vertical grid Y position.",
            "default": 0
          },
          "w": {
            "type": "integer",
            "maximum": 12.0,
            "minimum": 1.0,
            "title": "W",
            "description": "Widget width in 12-column grid units.",
            "default": 6
          },
          "h": {
            "type": "integer",
            "minimum": 1.0,
            "title": "H",
            "description": "Widget height in grid row units.",
            "default": 4
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Optional description or clinical guidance for the widget."
          },
          "query": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Query",
            "description": "Raw DuckDB SQL query string to execute."
          },
          "xKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Xkey",
            "description": "Column name mapped to X-axis labels."
          },
          "yKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Ykey",
            "description": "Column name mapped to numeric Y-axis values."
          },
          "allow_natural_text": {
            "type": "boolean",
            "title": "Allow Natural Text",
            "description": "Whether the widget allows the user to enter natural text on the dashboard.",
            "default": false
          },
          "processor": {
            "type": "string",
            "title": "Processor",
            "description": "Processor identifier: 'SQL' [no model], 'ollama:<model>', or '<any-llm-provider>:<model>'.",
            "default": "SQL"
          },
          "natural_text_prompt": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Natural Text Prompt",
            "description": "Default or saved natural text prompt for this widget."
          },
          "placeholder_text": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Placeholder Text",
            "description": "Optional custom placeholder text for the widget's natural text input."
          }
        },
        "type": "object",
        "title": "SqlConfig",
        "description": "Strict creation configuration schema for SQL-type widgets.\n\nAttributes:\n    query (str | None): Raw SQL query to execute (optional when `allow_natural_text=True`).\n    xKey (str | None): Column name mapping for X-Axis/Labels.\n    yKey (str | None): Column name mapping for Y-Axis/Values.\n    allow_natural_text (bool): Whether the widget renders a natural text input on the dashboard.\n    processor (str): Processor identifier (`'SQL'` [no model], `'ollama:<model>'`, or `'<provider>:<model>'`).\n    natural_text_prompt (str | None): Default or saved natural text prompt for this widget.\n    placeholder_text (str | None): Optional placeholder shown in the widget's natural text input."
      },
      "SqlExecutionPayload": {
        "properties": {
          "kind": {
            "type": "string",
            "const": "sql",
            "title": "Kind",
            "description": "Discriminator tag identifying a SQL widget execution payload.",
            "default": "sql"
          },
          "data": {
            "items": {
              "anyOf": [
                {
                  "$ref": "#/components/schemas/SqlRow"
                },
                {
                  "$ref": "#/components/schemas/JsonValue-Output"
                }
              ]
            },
            "type": "array",
            "title": "Data",
            "description": "Tabular row dictionaries returned by DuckDB."
          },
          "columns": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Columns",
            "description": "Ordered list of column names."
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Error message if SQL execution failed, else null."
          },
          "generated_sql": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Generated Sql",
            "description": "Optional generated or executed SQL string."
          },
          "processor_used": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Processor Used",
            "description": "Optional processor identifier used."
          },
          "natural_text": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Natural Text",
            "description": "Optional natural-language input processed."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "SqlExecutionPayload",
        "description": "Strongly typed Pydantic model for a SQL widget execution payload.\n\nAttributes:\n    kind (Literal[\"sql\"]): Discriminator tag identifying a SQL widget execution payload.\n    data (list[SqlRow | JsonValue]): List of row dictionaries returned by DuckDB.\n    columns (list[str]): Ordered list of column names.\n    error (str | None): Error message if SQL execution failed, else None.\n    generated_sql (str | None): Optional generated or executed SQL string.\n    processor_used (str | None): Optional processor identifier used.\n    natural_text (str | None): Optional natural language input processed."
      },
      "SqlPreviewPayload": {
        "properties": {
          "columns": {
            "items": {
              "type": "string"
            },
            "type": "array",
            "title": "Columns",
            "description": "Ordered column names returned by DuckDB."
          },
          "data": {
            "items": {
              "$ref": "#/components/schemas/SqlRow"
            },
            "type": "array",
            "title": "Data",
            "description": "Bounded tabular preview rows."
          },
          "row_count": {
            "type": "integer",
            "title": "Row Count",
            "description": "Number of rows included in data.",
            "default": 0
          },
          "execution_time_ms": {
            "type": "number",
            "title": "Execution Time Ms",
            "description": "DuckDB query execution time in milliseconds.",
            "default": 0.0
          },
          "truncated": {
            "type": "boolean",
            "title": "Truncated",
            "description": "True if the result set reached the preview row limit.",
            "default": false
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Validation or DuckDB execution error message when preview failed."
          }
        },
        "type": "object",
        "title": "SqlPreviewPayload",
        "description": "Inline read-only DuckDB execution preview attached to a chat message or arena candidate.\n\nAttributes:\n    columns (list[str]): Ordered column names returned by the read-only DuckDB query.\n    data (list[SqlRow]): Bounded preview rows (up to `max_rows`).\n    row_count (int): Number of rows returned in `data`.\n    execution_time_ms (float): Query execution duration in milliseconds.\n    truncated (bool): True if the result set reached the preview row cap.\n    error (str | None): Validation or DuckDB execution error message if execution failed."
      },
      "SqlRow": {
        "additionalProperties": {
          "anyOf": [
            {
              "$ref": "#/components/schemas/SqlScalar"
            },
            {
              "$ref": "#/components/schemas/JsonValue-Output"
            }
          ]
        },
        "type": "object"
      },
      "SqlScalar": {
        "anyOf": [
          {
            "type": "string"
          },
          {
            "type": "integer"
          },
          {
            "type": "number"
          },
          {
            "type": "boolean"
          },
          {
            "type": "string",
            "format": "date-time"
          },
          {
            "type": "string",
            "format": "date"
          },
          {
            "type": "string",
            "format": "time"
          },
          {
            "$ref": "#/components/schemas/DecimalScalar"
          },
          {
            "type": "string",
            "format": "uuid"
          },
          {
            "type": "null"
          }
        ]
      },
      "SqlWidgetConfig": {
        "properties": {
          "x": {
            "type": "integer",
            "minimum": 0.0,
            "title": "X",
            "description": "Horizontal grid X position (0-12).",
            "default": 0
          },
          "y": {
            "type": "integer",
            "minimum": 0.0,
            "title": "Y",
            "description": "Vertical grid Y position.",
            "default": 0
          },
          "w": {
            "type": "integer",
            "maximum": 12.0,
            "minimum": 1.0,
            "title": "W",
            "description": "Widget width in 12-column grid units.",
            "default": 6
          },
          "h": {
            "type": "integer",
            "minimum": 1.0,
            "title": "H",
            "description": "Widget height in grid row units.",
            "default": 4
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Optional description or clinical guidance for the widget."
          },
          "order": {
            "anyOf": [
              {
                "type": "integer"
              },
              {
                "type": "null"
              }
            ],
            "title": "Order",
            "description": "Zero-based display order index within the dashboard grid."
          },
          "group": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Group",
            "description": "Optional logical widget section or group label."
          },
          "widget_type": {
            "type": "string",
            "const": "SQL",
            "title": "Widget Type",
            "description": "Discriminator tag identifying a SQL widget configuration.",
            "default": "SQL"
          },
          "query": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Query",
            "description": "Raw DuckDB SQL query string executed by the widget."
          },
          "xKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Xkey",
            "description": "Column name mapped to X-axis labels."
          },
          "yKey": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Ykey",
            "description": "Column name mapped to numeric Y-axis values."
          },
          "allow_natural_text": {
            "type": "boolean",
            "title": "Allow Natural Text",
            "description": "Whether interactive natural-language query entry is enabled on the card.",
            "default": false
          },
          "processor": {
            "type": "string",
            "title": "Processor",
            "description": "Processor identifier ('SQL', 'ollama:<model>', or '<provider>:<model>').",
            "default": "SQL"
          },
          "natural_text_prompt": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Natural Text Prompt",
            "description": "Default or saved natural-language prompt for this widget."
          },
          "placeholder_text": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Placeholder Text",
            "description": "Optional custom placeholder text shown in the natural-text input bar."
          },
          "placeholder": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Placeholder",
            "description": "Optional shorthand placeholder text for the natural-text input bar."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "SqlWidgetConfig",
        "description": "Discriminated OpenAPI model for persisted or partially updated SQL widget configurations.\n\nAttributes:\n    widget_type (Literal[\"SQL\"]): Discriminator tag identifying a SQL widget configuration.\n    query (str | None): Raw DuckDB SQL query string executed by the widget.\n    xKey (str | None): Column name mapped to X-axis labels.\n    yKey (str | None): Column name mapped to numeric Y-axis values.\n    allow_natural_text (bool): Whether interactive natural-language query entry is enabled on the card.\n    processor (str): Processor identifier (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`).\n    natural_text_prompt (str | None): Default or saved natural-language prompt for this widget.\n    placeholder_text (str | None): Optional placeholder text shown in the natural-text input bar.\n    placeholder (str | None): Optional alias placeholder text for the natural-text input bar."
      },
      "StaffingConstraint": {
        "properties": {
          "constraint_type": {
            "type": "string",
            "enum": [
              "max_overtime_shifts",
              "max_a_days",
              "min_nurse_to_patient_ratio",
              "float_pool_cap",
              "seasonality_surge_multiplier"
            ],
            "title": "Constraint Type",
            "description": "Use Case 3 clinician staffing linear constraint type."
          },
          "unit": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Unit",
            "description": "Target hospital unit or 'ALL' for cross-unit rules."
          },
          "provider_role": {
            "type": "string",
            "enum": ["RN", "MD", "NP_PA", "FLOAT_RN"],
            "title": "Provider Role",
            "description": "Clinical provider category ('RN', 'MD', 'NP_PA', 'FLOAT_RN').",
            "default": "RN"
          },
          "value": {
            "type": "number",
            "title": "Value",
            "description": "Numeric ratio, shift cap, or seasonal multiplier.",
            "default": 0.0
          },
          "rationale": {
            "type": "string",
            "title": "Rationale",
            "description": "Clinical burnout or productivity rationale.",
            "default": ""
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": ["constraint_type"],
        "title": "StaffingConstraint",
        "description": "Mathematical constraint for Use Case 3 (Physician & Nurse Scheduling Optimization).\n\nAttributes:\n    constraint_type (Literal[\"max_overtime_shifts\", \"max_a_days\", \"min_nurse_to_patient_ratio\", \"float_pool_cap\", \"seasonality_surge_multiplier\"]): Type of staffing rule.\n    unit (str | None): Target unit or `'ALL'` for cross-unit rules.\n    provider_role (Literal[\"RN\", \"MD\", \"NP_PA\", \"FLOAT_RN\"]): Clinical provider category.\n    value (float): Numeric ratio, shift cap, or seasonal multiplier.\n    rationale (str): Clinical burnout or productivity rationale."
      },
      "StaffingShiftAssignmentRow": {
        "properties": {
          "unit": {
            "type": "string",
            "title": "Unit",
            "description": "Hospital unit name."
          },
          "season_window": {
            "type": "string",
            "title": "Season Window",
            "description": "Seasonal and weekday demand window label."
          },
          "scheduled_core_rns": {
            "type": "number",
            "title": "Scheduled Core Rns",
            "description": "Scheduled core unit RN FTE shifts per day."
          },
          "scheduled_float_rns": {
            "type": "number",
            "title": "Scheduled Float Rns",
            "description": "Cross-unit float pool RN FTE shifts allocated."
          },
          "scheduled_physicians": {
            "type": "number",
            "title": "Scheduled Physicians",
            "description": "Scheduled attending or fellow physician shifts."
          },
          "unexpected_overtime_shifts": {
            "type": "number",
            "title": "Unexpected Overtime Shifts",
            "description": "Expected non-voluntary overtime shifts per week."
          },
          "administrative_a_days": {
            "type": "number",
            "title": "Administrative A Days",
            "description": "Expected low-census administrative A-days per week."
          },
          "staffing_cost_per_patient_day": {
            "type": "number",
            "title": "Staffing Cost Per Patient Day",
            "description": "Total RN staffing cost per patient day in USD."
          },
          "net_margin_contribution": {
            "type": "number",
            "title": "Net Margin Contribution",
            "description": "Estimated net revenue minus staffing cost per patient day in USD."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "unit",
          "season_window",
          "scheduled_core_rns",
          "scheduled_float_rns",
          "scheduled_physicians",
          "unexpected_overtime_shifts",
          "administrative_a_days",
          "staffing_cost_per_patient_day",
          "net_margin_contribution"
        ],
        "title": "StaffingShiftAssignmentRow",
        "description": "Single row in the Use Case 3 (Physician & Nurse Scheduling) MPAX optimization output.\n\nAttributes:\n    unit (str): Hospital unit name.\n    season_window (str): Weekday / month-of-year seasonal demand window (e.g., `'Winter Mon-Wed Surge'`).\n    scheduled_core_rns (float): Scheduled core unit RN FTE shifts per day.\n    scheduled_float_rns (float): Cross-unit float pool RN FTE shifts allocated.\n    scheduled_physicians (float): Scheduled attending/fellow physician shifts.\n    unexpected_overtime_shifts (float): Expected non-voluntary overtime shifts per week.\n    administrative_a_days (float): Expected A-days (shifts sent home due to low volume) per week.\n    staffing_cost_per_patient_day (float): Total RN staffing cost per patient day ($ USD).\n    net_margin_contribution (float): Estimated net revenue minus staffing cost per patient day ($ USD)."
      },
      "SurgicalBlockAssignmentRow": {
        "properties": {
          "program": {
            "type": "string",
            "enum": ["BEDS", "POINTS"],
            "title": "Program",
            "description": "Non-cardiovascular ('BEDS') or cardiovascular ('POINTS') surgical program."
          },
          "procedure_group": {
            "type": "string",
            "title": "Procedure Group",
            "description": "Elective surgical procedure cohort name."
          },
          "recovery_unit": {
            "type": "string",
            "title": "Recovery Unit",
            "description": "Primary post-operative recovery unit."
          },
          "day_of_week": {
            "type": "string",
            "enum": ["Mon", "Tue", "Wed", "Thu", "Fri"],
            "title": "Day Of Week",
            "description": "Assigned weekday of surgery."
          },
          "baseline_cases": {
            "type": "number",
            "title": "Baseline Cases",
            "description": "Historical number of cases scheduled on this day."
          },
          "optimized_cases": {
            "type": "number",
            "title": "Optimized Cases",
            "description": "MPAX-smoothed number of cases scheduled on this day."
          },
          "expected_postop_los_days": {
            "type": "number",
            "title": "Expected Postop Los Days",
            "description": "JAX forecast mean post-operative length of stay in days."
          },
          "expected_unit_occupancy": {
            "type": "number",
            "title": "Expected Unit Occupancy",
            "description": "Expected recovery unit bed demand on this day."
          },
          "unit_capacity": {
            "type": "integer",
            "title": "Unit Capacity",
            "description": "Total recovery unit physical bed capacity."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "program",
          "procedure_group",
          "recovery_unit",
          "day_of_week",
          "baseline_cases",
          "optimized_cases",
          "expected_postop_los_days",
          "expected_unit_occupancy",
          "unit_capacity"
        ],
        "title": "SurgicalBlockAssignmentRow",
        "description": "Single row in the Use Case 2 (BEDS & POINTS) Surgical Scheduling MPAX optimization output.\n\nAttributes:\n    program (Literal[\"BEDS\", \"POINTS\"]): Non-cardiovascular (`BEDS`) or cardiovascular (`POINTS`) program.\n    procedure_group (str): Elective surgical procedure cohort name.\n    recovery_unit (str): Primary post-operative recovery unit (`PICU`, `CVICU`, `PCU 380`, etc.).\n    day_of_week (Literal[\"Mon\", \"Tue\", \"Wed\", \"Thu\", \"Fri\"]): Assigned day of surgery.\n    baseline_cases (float): Historical number of cases scheduled on this day.\n    optimized_cases (float): MPAX-smoothed number of cases scheduled on this day.\n    expected_postop_los_days (float): JAX ML estimated mean post-operative LOS (accounting for long tail).\n    expected_unit_occupancy (float): Resulting expected recovery unit bed demand on this day.\n    unit_capacity (int): Total recovery unit bed capacity."
      },
      "SurgicalScheduleConstraint": {
        "properties": {
          "constraint_type": {
            "type": "string",
            "enum": [
              "max_daily_postop_admits",
              "lock_procedure_day",
              "prohibit_procedure_day",
              "reserve_emergency_beds",
              "surgeon_block_cap"
            ],
            "title": "Constraint Type",
            "description": "Use Case 2 surgical scheduling linear constraint type."
          },
          "program": {
            "type": "string",
            "enum": ["BEDS", "POINTS", "ALL"],
            "title": "Program",
            "description": "Target surgical scheduling program ('BEDS', 'POINTS', or 'ALL').",
            "default": "ALL"
          },
          "procedure_group": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Procedure Group",
            "description": "Target surgical procedure cohort label."
          },
          "recovery_unit": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Recovery Unit",
            "description": "Target post-operative recovery unit."
          },
          "day_of_week": {
            "anyOf": [
              {
                "type": "string",
                "enum": ["Mon", "Tue", "Wed", "Thu", "Fri"]
              },
              {
                "type": "null"
              }
            ],
            "title": "Day Of Week",
            "description": "Target weekday of surgery ('Mon'-'Fri')."
          },
          "value": {
            "type": "number",
            "title": "Value",
            "description": "Numeric cap or bed reservation count.",
            "default": 0.0
          },
          "rationale": {
            "type": "string",
            "title": "Rationale",
            "description": "Clinical rationale for the surgical scheduling constraint.",
            "default": ""
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": ["constraint_type"],
        "title": "SurgicalScheduleConstraint",
        "description": "Mathematical constraint for Use Case 2 (Surgical Scheduling \u2014 BEDS & POINTS).\n\nAttributes:\n    constraint_type (Literal[\"max_daily_postop_admits\", \"lock_procedure_day\", \"prohibit_procedure_day\", \"reserve_emergency_beds\", \"surgeon_block_cap\"]): Type of surgical rule.\n    program (Literal[\"BEDS\", \"POINTS\", \"ALL\"]): Target surgical scheduling program.\n    procedure_group (str | None): Surgical procedure cohort (e.g., `'Spine Fusion'`, `'VSD Repair'`).\n    recovery_unit (str | None): Target post-operative recovery unit (e.g., `'PICU'`, `'CVICU'`, `'PCU 380'`).\n    day_of_week (Literal[\"Mon\", \"Tue\", \"Wed\", \"Thu\", \"Fri\"] | None): Target operating day.\n    value (float): Numeric cap or reservation count.\n    rationale (str): Clinical rationale for the scheduling constraint."
      },
      "SystemDiagnosticsResponse": {
        "properties": {
          "health": {
            "$ref": "#/components/schemas/SystemHealthResponse",
            "description": "Current system health summary."
          },
          "environment_checks": {
            "$ref": "#/components/schemas/EnvironmentChecksSchema",
            "description": "Strongly typed runtime environment diagnostic checks."
          },
          "troubleshooting_guides": {
            "items": {
              "$ref": "#/components/schemas/TroubleshootingStep"
            },
            "type": "array",
            "title": "Troubleshooting Guides",
            "description": "Curated troubleshooting steps."
          }
        },
        "type": "object",
        "required": ["health"],
        "title": "SystemDiagnosticsResponse",
        "description": "Schema for comprehensive system diagnostics and troubleshooting guides.\n\nAttributes:\n    health (SystemHealthResponse): Current system health summary.\n    environment_checks (EnvironmentChecksSchema): Strongly typed runtime environment diagnostic checks.\n    troubleshooting_guides (list[TroubleshootingStep]): Curated troubleshooting steps."
      },
      "SystemHealthResponse": {
        "properties": {
          "status": {
            "type": "string",
            "title": "Status",
            "description": "Overall health status: healthy, degraded, unhealthy, or critical.",
            "default": "healthy"
          },
          "overall_status": {
            "type": "string",
            "title": "Overall Status",
            "description": "Overall health status: healthy, degraded, unhealthy, or critical."
          },
          "timestamp": {
            "type": "string",
            "title": "Timestamp",
            "description": "ISO timestamp of health assessment."
          },
          "database": {
            "$ref": "#/components/schemas/DatabaseSummarySchema",
            "description": "Boolean connectivity summary for PostgreSQL and DuckDB."
          },
          "postgres": {
            "$ref": "#/components/schemas/PostgresHealthSchema",
            "description": "Relational database health."
          },
          "duckdb": {
            "$ref": "#/components/schemas/DuckDbHealthSchema",
            "description": "OLAP analytics database health."
          },
          "data": {
            "$ref": "#/components/schemas/DataHealthSchema",
            "description": "Data readiness and ingestion health."
          },
          "datasets": {
            "$ref": "#/components/schemas/DataHealthSchema",
            "description": "Clinical datasets readiness and row count health."
          },
          "templates": {
            "$ref": "#/components/schemas/TemplateHealthSchema",
            "description": "Template registry health."
          },
          "llm": {
            "$ref": "#/components/schemas/LlmHealthSchema",
            "description": "LLM provider configuration health."
          },
          "warnings": {
            "items": {
              "$ref": "#/components/schemas/DiagnosticWarningSchema"
            },
            "type": "array",
            "title": "Warnings",
            "description": "Active diagnostic warnings."
          }
        },
        "type": "object",
        "required": [
          "overall_status",
          "timestamp",
          "postgres",
          "duckdb",
          "data",
          "datasets",
          "templates",
          "llm"
        ],
        "title": "SystemHealthResponse",
        "description": "Schema for aggregated system health response.\n\nAttributes:\n    status (str): Overall health status (`healthy`, `degraded`, `unhealthy`, `critical`).\n    overall_status (str): Overall health status (`healthy`, `degraded`, `unhealthy`, `critical`).\n    timestamp (str): ISO-8601 timestamp of health assessment.\n    database (DatabaseSummarySchema): Boolean connectivity summary for PostgreSQL and DuckDB.\n    postgres (PostgresHealthSchema): Relational database health.\n    duckdb (DuckDbHealthSchema): OLAP analytics database health.\n    data (DataHealthSchema): Data readiness and ingestion health.\n    datasets (DataHealthSchema): Clinical datasets readiness and row count health.\n    templates (TemplateHealthSchema): Template registry health.\n    llm (LlmHealthSchema): LLM provider configuration health.\n    warnings (list[DiagnosticWarningSchema]): Active diagnostic warnings."
      },
      "TableInfo": {
        "properties": {
          "table_name": {
            "type": "string",
            "title": "Table Name",
            "description": "Unqualified or catalog-qualified DuckDB table name."
          },
          "columns": {
            "items": {
              "$ref": "#/components/schemas/ColumnInfo"
            },
            "type": "array",
            "title": "Columns",
            "description": "Ordered column metadata definitions."
          }
        },
        "type": "object",
        "required": ["table_name", "columns"],
        "title": "TableInfo",
        "description": "Metadata for an analytical DuckDB table and its columns.\n\nAttributes:\n    table_name (str): Unqualified or catalog-qualified DuckDB table name.\n    columns (list[ColumnInfo]): Ordered column metadata definitions."
      },
      "TemplateCreate": {
        "properties": {
          "title": {
            "type": "string",
            "maxLength": 100,
            "minLength": 3,
            "title": "Title",
            "description": "Display name of the clinical analytics template."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Helper text explaining what the template measures."
          },
          "sql_template": {
            "type": "string",
            "title": "Sql Template",
            "description": "Raw DuckDB SQL query with {{handlebars}} placeholders."
          },
          "category": {
            "type": "string",
            "minLength": 2,
            "title": "Category",
            "description": "Thematic grouping tag for marketplace filtering."
          },
          "parameters_schema": {
            "$ref": "#/components/schemas/JsonSchemaDefinition-Input",
            "description": "JSON Schema Draft-7 object definition driving dynamic parameter forms."
          }
        },
        "type": "object",
        "required": ["title", "sql_template", "category"],
        "title": "TemplateCreate",
        "description": "Payload for creating a new template.\n\nInherits all attributes and Handlebars validation from `TemplateBase`."
      },
      "TemplateHealthSchema": {
        "properties": {
          "status": {
            "type": "string",
            "title": "Status",
            "description": "Template registry readiness status: ready, empty, or critical.",
            "default": "ready"
          },
          "template_count": {
            "type": "integer",
            "title": "Template Count",
            "description": "Total number of templates present in the database.",
            "default": 0
          },
          "templates_loaded": {
            "type": "integer",
            "title": "Templates Loaded",
            "description": "Number of widget templates seeded into database."
          },
          "has_templates": {
            "type": "boolean",
            "title": "Has Templates",
            "description": "True if one or more templates are available."
          },
          "missing_file": {
            "type": "boolean",
            "title": "Missing File",
            "description": "True if initial_templates.json was missing."
          }
        },
        "type": "object",
        "required": ["templates_loaded", "has_templates", "missing_file"],
        "title": "TemplateHealthSchema",
        "description": "Schema for template seeder pack health.\n\nAttributes:\n    status (str): Template registry readiness status (`ready`, `empty`, `critical`).\n    template_count (int): Total number of templates present in the database.\n    templates_loaded (int): Number of widget templates seeded into database.\n    has_templates (bool): True if one or more templates are available.\n    missing_file (bool): True if `initial_templates.json` was missing."
      },
      "TemplateInstantiateRequest": {
        "properties": {
          "parameters": {
            "additionalProperties": {
              "$ref": "#/components/schemas/JsonValue-Input"
            },
            "type": "object",
            "title": "Parameters",
            "description": "Key-value parameter overrides to substitute into {{placeholders}}."
          }
        },
        "type": "object",
        "title": "TemplateInstantiateRequest",
        "description": "Request payload for instantiating a SQL template with user-supplied parameters.\n\nAttributes:\n    parameters (dict[str, JsonValue]): Key-value parameter overrides to inject into `{{placeholders}}`."
      },
      "TemplateInstantiateResponse": {
        "properties": {
          "template_id": {
            "type": "string",
            "format": "uuid",
            "title": "Template Id",
            "description": "Unique identifier of the source widget template."
          },
          "title": {
            "type": "string",
            "title": "Title",
            "description": "Display title of the instantiated template."
          },
          "visualization": {
            "type": "string",
            "title": "Visualization",
            "description": "Recommended visualization renderer type."
          },
          "query": {
            "type": "string",
            "title": "Query",
            "description": "Interpolated SQL query string ready for execution."
          }
        },
        "type": "object",
        "required": ["template_id", "title", "visualization", "query"],
        "title": "TemplateInstantiateResponse",
        "description": "Response payload containing the instantiated SQL query and metadata for widget creation.\n\nAttributes:\n    template_id (UUID): Source template ID.\n    title (str): Template title.\n    visualization (str): Recommended visualization type (`'metric'`, `'bar_chart'`, `'line_chart'`, `'table'`).\n    query (str): Interpolated SQL query string ready for execution or widget configuration."
      },
      "TemplateResponse": {
        "properties": {
          "title": {
            "type": "string",
            "maxLength": 100,
            "minLength": 3,
            "title": "Title",
            "description": "Display name of the clinical analytics template."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Helper text explaining what the template measures."
          },
          "sql_template": {
            "type": "string",
            "title": "Sql Template",
            "description": "Raw DuckDB SQL query with {{handlebars}} placeholders."
          },
          "category": {
            "type": "string",
            "minLength": 2,
            "title": "Category",
            "description": "Thematic grouping tag for marketplace filtering."
          },
          "parameters_schema": {
            "$ref": "#/components/schemas/JsonSchemaDefinition-Output",
            "description": "JSON Schema Draft-7 object definition driving dynamic parameter forms."
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the persisted widget template."
          }
        },
        "type": "object",
        "required": ["title", "sql_template", "category", "id"],
        "title": "TemplateResponse",
        "description": "API Response model for a persisted Widget Template.\n\nAttributes:\n    id (UUID): Unique database identifier of the template."
      },
      "TemplateUpdate": {
        "properties": {
          "title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Title",
            "description": "Optional updated template display title."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Optional updated template description."
          },
          "sql_template": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Sql Template",
            "description": "Optional updated DuckDB SQL query template."
          },
          "category": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Category",
            "description": "Optional updated marketplace category tag."
          },
          "parameters_schema": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/JsonSchemaDefinition-Input"
              },
              {
                "type": "null"
              }
            ],
            "description": "Optional updated JSON Schema Draft-7 parameter definition."
          }
        },
        "type": "object",
        "title": "TemplateUpdate",
        "description": "Payload for updating an existing template with partial fields.\n\nAttributes:\n    title (str | None): Optional updated template display title.\n    description (str | None): Optional updated template description.\n    sql_template (str | None): Optional updated DuckDB SQL query template.\n    category (str | None): Optional updated marketplace category tag.\n    parameters_schema (JsonSchemaDefinition | None): Optional updated JSON Schema parameter definition."
      },
      "TextConfig": {
        "properties": {
          "x": {
            "type": "integer",
            "minimum": 0.0,
            "title": "X",
            "description": "Horizontal grid X position (0-12).",
            "default": 0
          },
          "y": {
            "type": "integer",
            "minimum": 0.0,
            "title": "Y",
            "description": "Vertical grid Y position.",
            "default": 0
          },
          "w": {
            "type": "integer",
            "maximum": 12.0,
            "minimum": 1.0,
            "title": "W",
            "description": "Widget width in 12-column grid units.",
            "default": 6
          },
          "h": {
            "type": "integer",
            "minimum": 1.0,
            "title": "H",
            "description": "Widget height in grid row units.",
            "default": 4
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Optional description or clinical guidance for the widget."
          },
          "content": {
            "type": "string",
            "title": "Content",
            "description": "Markdown text content rendered inside the widget."
          }
        },
        "type": "object",
        "required": ["content"],
        "title": "TextConfig",
        "description": "Strict creation configuration schema for Static Text/Markdown widgets.\n\nAttributes:\n    content (str): Static Markdown text content."
      },
      "TextExecutionPayload": {
        "properties": {
          "kind": {
            "type": "string",
            "const": "text",
            "title": "Kind",
            "description": "Discriminator tag identifying a static text widget payload.",
            "default": "text"
          },
          "status": {
            "type": "string",
            "const": "success",
            "title": "Status",
            "description": "Fixed success status literal.",
            "default": "success"
          },
          "data": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Data",
            "description": "Always null for static text widgets."
          },
          "error": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Error",
            "description": "Always null for static text widgets."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "TextExecutionPayload",
        "description": "Strongly typed Pydantic model for a static TEXT/Markdown widget execution payload.\n\nAttributes:\n    kind (Literal[\"text\"]): Discriminator tag identifying a static text widget payload.\n    status (Literal[\"success\"]): Fixed success status string.\n    data (str | None): Always None for static text widgets.\n    error (str | None): Always None for static text widgets."
      },
      "TextWidgetConfig": {
        "properties": {
          "x": {
            "type": "integer",
            "minimum": 0.0,
            "title": "X",
            "description": "Horizontal grid X position (0-12).",
            "default": 0
          },
          "y": {
            "type": "integer",
            "minimum": 0.0,
            "title": "Y",
            "description": "Vertical grid Y position.",
            "default": 0
          },
          "w": {
            "type": "integer",
            "maximum": 12.0,
            "minimum": 1.0,
            "title": "W",
            "description": "Widget width in 12-column grid units.",
            "default": 6
          },
          "h": {
            "type": "integer",
            "minimum": 1.0,
            "title": "H",
            "description": "Widget height in grid row units.",
            "default": 4
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "description": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Description",
            "description": "Optional description or clinical guidance for the widget."
          },
          "order": {
            "anyOf": [
              {
                "type": "integer"
              },
              {
                "type": "null"
              }
            ],
            "title": "Order",
            "description": "Zero-based display order index within the dashboard grid."
          },
          "group": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Group",
            "description": "Optional logical widget section or group label."
          },
          "widget_type": {
            "type": "string",
            "const": "TEXT",
            "title": "Widget Type",
            "description": "Discriminator tag identifying a static Markdown text widget configuration.",
            "default": "TEXT"
          },
          "content": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Content",
            "description": "Markdown text content rendered inside the widget."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "TextWidgetConfig",
        "description": "Discriminated OpenAPI model for persisted or partially updated static Markdown text widget configurations.\n\nAttributes:\n    widget_type (Literal[\"TEXT\"]): Discriminator tag identifying a static Markdown text widget configuration.\n    content (str | None): Markdown text content rendered inside the widget."
      },
      "Token": {
        "properties": {
          "access_token": {
            "type": "string",
            "title": "Access Token",
            "description": "Signed JWT bearer access token."
          },
          "token_type": {
            "type": "string",
            "title": "Token Type",
            "description": "OAuth2 token scheme ('bearer').",
            "default": "bearer"
          },
          "refresh_token": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Refresh Token",
            "description": "Optional rotating refresh token."
          },
          "expires_in": {
            "type": "integer",
            "title": "Expires In",
            "description": "Access token lifetime in seconds.",
            "default": 3600
          }
        },
        "type": "object",
        "required": ["access_token"],
        "title": "Token",
        "description": "OAuth2 access and refresh token response payload.\n\nAttributes:\n    access_token (str): Signed JWT bearer access token.\n    token_type (str): OAuth2 token scheme (`'bearer'`).\n    refresh_token (str | None): Optional rotating refresh token.\n    expires_in (int): Access token lifetime in seconds."
      },
      "TpuOperationalCostEstimate": {
        "properties": {
          "licensed_beds": {
            "type": "integer",
            "title": "Licensed Beds",
            "description": "Total licensed inpatient beds."
          },
          "annual_discrete_data_points": {
            "type": "integer",
            "title": "Annual Discrete Data Points",
            "description": "Annual discrete operational data points (licensed_beds * 365 * 10)."
          },
          "under_three_million_points_target": {
            "type": "boolean",
            "title": "Under Three Million Points Target",
            "description": "True when annual discrete points remain under 3,000,000."
          },
          "estimated_tfrc_spot_hours_per_year": {
            "type": "number",
            "title": "Estimated Tfrc Spot Hours Per Year",
            "description": "Estimated annual TPU spot compute hours for MPAX and LoRA refreshes."
          },
          "estimated_annual_gcp_storage_compute_usd": {
            "type": "number",
            "title": "Estimated Annual Gcp Storage Compute Usd",
            "description": "Estimated annual GCP storage and TPU compute cost in USD."
          }
        },
        "additionalProperties": false,
        "type": "object",
        "required": [
          "licensed_beds",
          "annual_discrete_data_points",
          "under_three_million_points_target",
          "estimated_tfrc_spot_hours_per_year",
          "estimated_annual_gcp_storage_compute_usd"
        ],
        "title": "TpuOperationalCostEstimate",
        "description": "Annual operational data footprint and Google Cloud TFRC TPU spot-cost estimate\n\nimplementing the Cost formula in `MPAX_PROJECT_PLAN_ADDENDUM.md`.\n\nAttributes:\n    licensed_beds (int): Total licensed inpatient beds.\n    annual_discrete_data_points (int): `licensed_beds * 365 * 10` discrete operational data points per year.\n    under_three_million_points_target (bool): True when `< 3,000,000` discrete points/yr (e.g., ~700-bed SHC = 2.555M).\n    estimated_tfrc_spot_hours_per_year (float): Estimated annual TPU spot compute hours for MPAX + LoRA refreshes.\n    estimated_annual_gcp_storage_compute_usd (float): Estimated annual cloud compute/storage cost in USD."
      },
      "TroubleshootingStep": {
        "properties": {
          "title": {
            "type": "string",
            "title": "Title",
            "description": "Step title or action description."
          },
          "command": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Command",
            "description": "Copyable terminal command."
          },
          "description": {
            "type": "string",
            "title": "Description",
            "description": "Contextual explanation for why this step resolves the issue."
          }
        },
        "type": "object",
        "required": ["title", "description"],
        "title": "TroubleshootingStep",
        "description": "Schema for a copyable troubleshooting remediation step.\n\nAttributes:\n    title (str): Step title or action description.\n    command (str | None): Copyable terminal command.\n    description (str): Contextual explanation for why this step resolves the issue."
      },
      "UserCreate": {
        "properties": {
          "email": {
            "type": "string",
            "format": "email",
            "title": "Email",
            "description": "Unique email address for login and notifications."
          },
          "password": {
            "type": "string",
            "maxLength": 128,
            "minLength": 1,
            "title": "Password",
            "description": "Account password (1-128 characters)."
          },
          "language_preference": {
            "type": "string",
            "title": "Language Preference",
            "description": "Preferred UI and API locale ('en', 'es', or 'fr').",
            "default": "en"
          }
        },
        "type": "object",
        "required": ["email", "password"],
        "title": "UserCreate",
        "description": "Payload for registering a new user account.\n\nAttributes:\n    email (EmailStr): Unique email address for login and notifications.\n    password (str): Plaintext account password (`1`-`128` chars) hashed prior to storage.\n    language_preference (str): Preferred ISO language code (`'en'`, `'es'`, or `'fr'`)."
      },
      "UserResponse": {
        "properties": {
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the user."
          },
          "email": {
            "type": "string",
            "format": "email",
            "title": "Email",
            "description": "Registered email address of the user."
          },
          "is_active": {
            "type": "boolean",
            "title": "Is Active",
            "description": "True when the user account is active."
          },
          "is_admin": {
            "type": "boolean",
            "title": "Is Admin",
            "description": "True when the user holds administrative privileges."
          },
          "role": {
            "type": "string",
            "title": "Role",
            "description": "Assigned clinical or administrative RBAC role.",
            "default": "DATA_ANALYST"
          },
          "language_preference": {
            "type": "string",
            "title": "Language Preference",
            "description": "Preferred UI and API locale ('en', 'es', or 'fr').",
            "default": "en"
          }
        },
        "type": "object",
        "required": ["id", "email", "is_active", "is_admin"],
        "title": "UserResponse",
        "description": "Public representation of a registered user returned by the API.\n\nAttributes:\n    id (UUID): Unique user UUID.\n    email (EmailStr): Registered user email address.\n    is_active (bool): True when the account is active and permitted to authenticate.\n    is_admin (bool): True when the user holds administrative privileges.\n    role (str): Assigned clinical/administrative RBAC role identifier.\n    language_preference (str): Preferred ISO language code (`'en'`, `'es'`, or `'fr'`)."
      },
      "UserRoleUpdate": {
        "properties": {
          "role": {
            "type": "string",
            "title": "Role",
            "description": "Target clinical or administrative RBAC role identifier."
          }
        },
        "type": "object",
        "required": ["role"],
        "title": "UserRoleUpdate",
        "description": "Payload for updating a user's clinical/administrative RBAC role.\n\nAttributes:\n    role (str): Target RBAC `Role` identifier (e.g., `'ATTENDING_PHYSICIAN'`, `'SUPER_ADMIN'`)."
      },
      "UserStatusUpdate": {
        "properties": {
          "is_active": {
            "type": "boolean",
            "title": "Is Active",
            "description": "Target active account status flag."
          }
        },
        "type": "object",
        "required": ["is_active"],
        "title": "UserStatusUpdate",
        "description": "Payload for activating or deactivating a user account.\n\nAttributes:\n    is_active (bool): Target active account status flag."
      },
      "ValidationError": {
        "properties": {
          "loc": {
            "items": {
              "anyOf": [
                {
                  "type": "string"
                },
                {
                  "type": "integer"
                }
              ]
            },
            "type": "array",
            "title": "Location"
          },
          "msg": {
            "type": "string",
            "title": "Message"
          },
          "type": {
            "type": "string",
            "title": "Error Type"
          }
        },
        "type": "object",
        "required": ["loc", "msg", "type"],
        "title": "ValidationError"
      },
      "WidgetConfig": {
        "oneOf": [
          {
            "$ref": "#/components/schemas/SqlWidgetConfig"
          },
          {
            "$ref": "#/components/schemas/HttpWidgetConfig"
          },
          {
            "$ref": "#/components/schemas/TextWidgetConfig"
          }
        ],
        "discriminator": {
          "propertyName": "widget_type",
          "mapping": {
            "HTTP": "#/components/schemas/HttpWidgetConfig",
            "SQL": "#/components/schemas/SqlWidgetConfig",
            "TEXT": "#/components/schemas/TextWidgetConfig"
          }
        }
      },
      "WidgetCreateHttp": {
        "properties": {
          "title": {
            "type": "string",
            "maxLength": 100,
            "minLength": 1,
            "title": "Title",
            "description": "Display title of the widget."
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "type": {
            "type": "string",
            "const": "HTTP",
            "title": "Type",
            "description": "Discriminator literal identifying an HTTP widget."
          },
          "visualization": {
            "type": "string",
            "title": "Visualization",
            "description": "Visualization ID (e.g. 'table', 'metric')."
          },
          "config": {
            "$ref": "#/components/schemas/HttpConfig",
            "description": "HTTP-specific widget configuration."
          }
        },
        "type": "object",
        "required": ["title", "type", "visualization", "config"],
        "title": "WidgetCreateHttp",
        "description": "Payload for creating an HTTP Widget (`type=\"HTTP\"`).\n\nAttributes:\n    title (str): Display title of the widget (`1`-`100` chars).\n    subtitle (str | None): Optional subtitle or caption explaining what the widget measures.\n    type (Literal[\"HTTP\"]): Discriminator literal identifying an HTTP widget.\n    visualization (str): Visualization renderer identifier (`'table'`, `'metric'`, etc.).\n    config (HttpConfig): HTTP-specific widget configuration."
      },
      "WidgetCreateSql": {
        "properties": {
          "title": {
            "type": "string",
            "maxLength": 100,
            "minLength": 1,
            "title": "Title",
            "description": "Display title of the widget."
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "type": {
            "type": "string",
            "const": "SQL",
            "title": "Type",
            "description": "Discriminator literal identifying a SQL widget."
          },
          "visualization": {
            "type": "string",
            "title": "Visualization",
            "description": "Visualization ID (e.g. 'table', 'bar_chart')."
          },
          "config": {
            "$ref": "#/components/schemas/SqlConfig",
            "description": "SQL-specific widget configuration."
          }
        },
        "type": "object",
        "required": ["title", "type", "visualization", "config"],
        "title": "WidgetCreateSql",
        "description": "Payload for creating a SQL Widget (`type=\"SQL\"`).\n\nAttributes:\n    title (str): Display title of the widget (`1`-`100` chars).\n    subtitle (str | None): Optional subtitle or caption explaining what the widget measures.\n    type (Literal[\"SQL\"]): Discriminator literal identifying a SQL widget.\n    visualization (str): Visualization renderer identifier (`'table'`, `'bar_chart'`, etc.).\n    config (SqlConfig): SQL-specific widget configuration."
      },
      "WidgetCreateText": {
        "properties": {
          "title": {
            "type": "string",
            "maxLength": 100,
            "minLength": 1,
            "title": "Title",
            "description": "Display title of the widget."
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "type": {
            "type": "string",
            "const": "TEXT",
            "title": "Type",
            "description": "Discriminator literal identifying a static Markdown text widget."
          },
          "visualization": {
            "type": "string",
            "const": "markdown",
            "title": "Visualization",
            "description": "Fixed visualization ID for text widgets.",
            "default": "markdown"
          },
          "config": {
            "$ref": "#/components/schemas/TextConfig",
            "description": "Text-specific widget configuration."
          }
        },
        "type": "object",
        "required": ["title", "type", "config"],
        "title": "WidgetCreateText",
        "description": "Payload for creating a static Markdown Text Widget (`type=\"TEXT\"`).\n\nAttributes:\n    title (str): Display title of the widget (`1`-`100` chars).\n    subtitle (str | None): Optional subtitle or caption explaining what the widget displays.\n    type (Literal[\"TEXT\"]): Discriminator literal identifying a static Markdown text widget.\n    visualization (Literal[\"markdown\"]): Fixed `'markdown'` visualization identifier.\n    config (TextConfig): Static Markdown text widget configuration."
      },
      "WidgetExecutionPayload": {
        "oneOf": [
          {
            "$ref": "#/components/schemas/SqlExecutionPayload"
          },
          {
            "$ref": "#/components/schemas/HttpExecutionPayload"
          },
          {
            "$ref": "#/components/schemas/TextExecutionPayload"
          },
          {
            "$ref": "#/components/schemas/ErrorExecutionPayload"
          }
        ],
        "discriminator": {
          "propertyName": "kind",
          "mapping": {
            "error": "#/components/schemas/ErrorExecutionPayload",
            "http": "#/components/schemas/HttpExecutionPayload",
            "sql": "#/components/schemas/SqlExecutionPayload",
            "text": "#/components/schemas/TextExecutionPayload"
          }
        }
      },
      "WidgetIn": {
        "oneOf": [
          {
            "$ref": "#/components/schemas/WidgetCreateSql"
          },
          {
            "$ref": "#/components/schemas/WidgetCreateHttp"
          },
          {
            "$ref": "#/components/schemas/WidgetCreateText"
          }
        ],
        "discriminator": {
          "propertyName": "type",
          "mapping": {
            "HTTP": "#/components/schemas/WidgetCreateHttp",
            "SQL": "#/components/schemas/WidgetCreateSql",
            "TEXT": "#/components/schemas/WidgetCreateText"
          }
        }
      },
      "WidgetRefreshRequest": {
        "properties": {
          "global_params": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/GlobalFilterParams"
              },
              {
                "type": "null"
              }
            ],
            "description": "Optional global dashboard filter parameters."
          },
          "natural_text": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Natural Text",
            "description": "Optional user-entered natural language prompt or raw SQL query."
          },
          "processor": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Processor",
            "description": "Optional processor override ('SQL', 'ollama:<model>', or '<provider>:<model>')."
          },
          "dept": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Dept",
            "description": "Optional clinical department filter."
          },
          "department": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Department",
            "description": "Optional department filter."
          },
          "service": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Service",
            "description": "Optional clinical service filter."
          },
          "start_date": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Start Date",
            "description": "Optional start date filter (YYYY-MM-DD)."
          },
          "end_date": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "End Date",
            "description": "Optional end date filter (YYYY-MM-DD)."
          },
          "unit": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Unit",
            "description": "Optional hospital unit filter."
          }
        },
        "additionalProperties": true,
        "type": "object",
        "title": "WidgetRefreshRequest",
        "description": "Strongly typed request payload for refreshing a single widget (`POST /dashboards/{id}/widgets/{wid}/refresh`).\n\nAttributes:\n    global_params (GlobalFilterParams | None): Optional nested global filter parameters model.\n    natural_text (str | None): Optional user-entered natural language prompt or raw SQL query.\n    processor (str | None): Optional processor override (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`).\n    dept (str | None): Optional clinical department filter shorthand.\n    department (str | None): Optional department filter shorthand.\n    service (str | None): Optional clinical service filter shorthand.\n    start_date (str | None): Optional start date filter shorthand (`YYYY-MM-DD`).\n    end_date (str | None): Optional end date filter shorthand (`YYYY-MM-DD`).\n    unit (str | None): Optional hospital unit filter shorthand."
      },
      "WidgetReorderItem": {
        "properties": {
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "UUID of the widget being reordered."
          },
          "order": {
            "type": "integer",
            "title": "Order",
            "description": "Updated zero-based grid display index."
          },
          "group": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Group",
            "description": "Optional logical section or group label."
          }
        },
        "type": "object",
        "required": ["id", "order"],
        "title": "WidgetReorderItem",
        "description": "Represents a single widget's updated order and optional group during drag-and-drop reordering.\n\nAttributes:\n    id (UUID): Target widget UUID.\n    order (int): Zero-based grid display index.\n    group (str | None): Optional logical section or group label."
      },
      "WidgetReorderRequest": {
        "properties": {
          "items": {
            "items": {
              "$ref": "#/components/schemas/WidgetReorderItem"
            },
            "type": "array",
            "title": "Items",
            "description": "Ordered widget position updates."
          }
        },
        "type": "object",
        "required": ["items"],
        "title": "WidgetReorderRequest",
        "description": "Bulk update payload for persisting drag-and-drop widget ordering.\n\nAttributes:\n    items (list[WidgetReorderItem]): Ordered widget position updates."
      },
      "WidgetResponse": {
        "properties": {
          "title": {
            "type": "string",
            "title": "Title",
            "description": "Display header title of the widget card."
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures."
          },
          "type": {
            "type": "string",
            "title": "Type",
            "description": "Widget data-source discriminator ('SQL', 'HTTP', or 'TEXT')."
          },
          "visualization": {
            "type": "string",
            "title": "Visualization",
            "description": "Visualization renderer identifier ('table', 'bar_chart', 'line_chart', 'pie_chart', 'metric', 'heatmap', 'markdown')."
          },
          "config": {
            "$ref": "#/components/schemas/WidgetConfig",
            "description": "Discriminated SQL, HTTP, or TEXT widget configuration and grid layout."
          },
          "id": {
            "type": "string",
            "format": "uuid",
            "title": "Id",
            "description": "Unique database UUID of the widget."
          },
          "dashboard_id": {
            "type": "string",
            "format": "uuid",
            "title": "Dashboard Id",
            "description": "UUID of the parent dashboard owning this widget."
          }
        },
        "type": "object",
        "required": [
          "title",
          "type",
          "visualization",
          "config",
          "id",
          "dashboard_id"
        ],
        "title": "WidgetResponse",
        "description": "API Response model for a persisted Dashboard Widget.\n\nAttributes:\n    id (UUID): Unique widget UUID.\n    dashboard_id (UUID): Parent dashboard UUID."
      },
      "WidgetUpdate": {
        "properties": {
          "title": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Title",
            "description": "Optional updated widget display title."
          },
          "subtitle": {
            "anyOf": [
              {
                "type": "string",
                "maxLength": 300
              },
              {
                "type": "null"
              }
            ],
            "title": "Subtitle",
            "description": "Optional subtitle or caption explaining what the widget measures or displays."
          },
          "visualization": {
            "anyOf": [
              {
                "type": "string"
              },
              {
                "type": "null"
              }
            ],
            "title": "Visualization",
            "description": "Optional updated visualization renderer identifier."
          },
          "config": {
            "anyOf": [
              {
                "$ref": "#/components/schemas/WidgetConfig"
              },
              {
                "type": "null"
              }
            ],
            "description": "Discriminated SQL, HTTP, or TEXT widget configuration update."
          }
        },
        "type": "object",
        "title": "WidgetUpdate",
        "description": "Payload for partially updating an existing widget's metadata, visualization, or configuration.\n\nAttributes:\n    title (str | None): Optional updated widget display title.\n    subtitle (str | None): Optional updated subtitle or caption.\n    visualization (str | None): Optional updated visualization renderer identifier.\n    config (WidgetConfig | None): Discriminated SQL, HTTP, or TEXT widget configuration update."
      }
    },
    "securitySchemes": {
      "OAuth2PasswordBearer": {
        "type": "oauth2",
        "flows": {
          "password": {
            "scopes": {},
            "tokenUrl": "/api/v1/auth/login"
          }
        }
      }
    }
  }
}
```

</details>
