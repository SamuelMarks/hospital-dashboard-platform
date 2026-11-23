# Maintenance

> **Purpose:** This document outlines the developer workflows for extending, testing, and deploying the Pulse Query platform, and acts as a central guide for maintaining the split-stack architecture and data engineering pipelines.

This document outlines the workflows for extending, testing, and deploying the **Pulse Query** platform. It provides specific instructions for maintaining the split-stack architecture (Angular + FastAPI) and the data engineering pipelines.

---

## 🛠️ Development Workflow

The project strictly adheres to **Contract-First Development**. The Frontend API client is **generated**, not written manually.

### 1. Adding a New Feature

1.  **Backend Implementation:**
    - Define Pydantic schema in `pulse-query-backend/src/app/schemas`.
    - Implement logic in `pulse-query-backend/src/app/api/routers`.
    - Register the router in `pulse-query-backend/src/app/main.py`.
2.  **Synchronize Contract:**
    - From the root directory, run the generation script: (Requires Backend to be running or importable)
      ```bash
      ./generate_client.sh
      ```
    - _Action:_ This updates both `pulse-query-ng-web/src/app/api-client` (TypeScript interfaces and Angular Services) and `PulseQuery/composeApp/src/commonMain/kotlin/io/healthplatform/pulsequery/api` (Kotlin Multiplatform Ktor APIs and `kotlinx.serialization` models), then runs `scripts/normalize_api_client.py` to enforce 100% doc coverage.
3.  **Frontend Implementation:**
    - Inject the generated Service (e.g., `ExecutionService` in Angular or `ExecutionApi` in KMP) into your components, ViewModels, or Stores.

---

## 🧪 Testing Strategy

We employ a pyramid testing strategy covering Unit, Integration, and End-to-End tests.

### 1. Backend Tests (Pytest)

Located in `pulse-query-backend/tests`. Focuses on API logic, SQL Security AST validation, and MPAX solver integration.

- **Command:**
  ```bash
  cd pulse-query-backend
  uv run pytest
  ```
- **Coverage:**
  - Line and branch coverage are enforced at 100% via `pytest-cov` (`--cov-branch --cov-fail-under=100`, configured automatically in `uv run pytest`).
  - Doc coverage: `uv run interrogate -vv --fail-under=100 src/app scripts tests ../scripts` and AST docstring checks (`tests/test_docstring_coverage.py`).
- **Critical Suites:**
  - `test_duckdb_security.py`: Ensures `sqlglot` AST validation effectively blocks destructive queries (`DROP`, `DELETE`, `ATTACH`, etc.).
  - `test_optimization_platform.py`: Verifies the JAX/MPAX solvers (Use Cases 1–3), 1D U-Net + Transformer forecaster, vectorized DES & propensity matching, Federated DP learning, zero-PHI custom census uploads, and LiteRT INT4 scoring.
  - `test_execution_api_caching.py`: Validates that the custom LRU cache prevents redundant OLAP queries.

### 2. Frontend Tests (Vitest)

Located in `pulse-query-ng-web/src/**/*.spec.ts`. Focuses on Signal-based state management and Component rendering.

- **Command:**
  ```bash
  cd pulse-query-ng-web
  npm test
  ```
- **Critical Specs:**
  - `dashboard.store.spec.ts`: Verifies the RxJS `switchMap` pipelines handling race conditions during data refreshing.
  - `global-error.handler.spec.ts`: Ensures the global error bus correctly captures and displays SnackBar notifications.

### 3. Mobile, Desktop & Web KMP Client Tests (Kotlin Multiplatform)

Located in `PulseQuery/composeApp/src/` (`commonTest`, `androidUnitTest`, `iosTest`, `jvmTest`, `jsTest`, and `wasmJsTest`), with mobile UI flows in `PulseQuery/.maestro/`. Focuses on MVI/MVVM state flows, Ktor API integration, CSPRNG AES-256-GCM storage, LiteRT ODML verification, and SQLDelight offline caching.

- **Command:**
  ```bash
  cd PulseQuery
  ./gradlew detekt ktlintCheck dokkaGenerate koverVerify
  ```
- **Coverage:**
  - Enforces 100% line, instruction, and branch coverage via Kover alongside zero Detekt/ktlint findings, strict `kotlin.Result` error handling, trilingual (`en`/`es`/`fr`) resource parity, and 100% Dokka KDoc coverage.

### 4. E2E Tests (Playwright)

Located in `e2e/`. Simulates critical user journeys and WCAG 2.2 AA `AxeBuilder` audits against a running full-stack environment.

- **Command:**
  ```bash
  # Ensure Backend (port 8000) and Frontend (port 4200) are running
  cd e2e
  npx playwright test
  ```

---

## 📦 Data & Schema Management

### Analytical Data (DuckDB)

The OLAP store is a file-based database (`hospital_analytics.duckdb`).

- **Ingestion:** The system automatically ingests CSV files from `pulse-query-backend/data/` on startup.
- **Manual Reset:**
  To force a complete data rebuild:
  ```bash
  cd pulse-query-backend
  rm hospital_analytics.duckdb
  uv run python scripts/ingest.py
  ```
- **Schema Safety:** The `DataIngestionService` sanitizes filenames to create SQL-safe table names. If adding new CSVs, ensure columns do not contain special characters to simplify SQL generation.

### Metadata Schema (PostgreSQL)

Application state (Users, Dashboards) is managed via Alembic.

1.  **Modify Models:** Edit `pulse-query-backend/src/app/models/`.
2.  **Generate Migration:**
    ```bash
    cd pulse-query-backend
    uv run alembic revision --autogenerate -m "Describe change"
    ```
3.  **Apply Migration:**
    ```bash
    uv run alembic upgrade head
    ```

### Template Registry

Standard analytical templates are defined in `pulse-query-backend/data/initial_templates.json`.

- **Updates:** Edit the JSON file directly. The `TemplateSeeder` service runs on startup and performs an **Idempotent Upsert** based on the Template Title. Changes to SQL or Descriptions in JSON will propagate to the DB on the next restart.

---

## 🎨 Frontend Architecture Maintenance

### Adding a New Visualization

The frontend uses a "Dumb Component" strategy for visualizations. To add a new type (e.g., `RadarChart`):

1.  **Create Component:** `pulse-query-ng-web/src/app/shared/visualizations/viz-radar/viz-radar.component.ts` (plus compatibility validator in `pulse-query-ng-web/src/app/shared/visualizations/viz-compatibility.utils.ts`).
2.  **Register in Widget Container:** Import `VizRadarComponent` in `pulse-query-ng-web/src/app/widget/widget.component.ts` and add its `@case` branch in `pulse-query-ng-web/src/app/widget/widget.component.html`:

    ```typescript
    // widget.component.ts
    import { VizRadarComponent } from '../shared/visualizations/viz-radar/viz-radar.component';

    @Component({
      imports: [ ..., VizRadarComponent ],
      // ...
    })
    ```

    ```html
    <!-- widget.component.html -->
    @case ('radar') {
    <viz-radar
      [data]="typedDataAsTable()?.rows || []"
      [config]="vizConfig()"
    ></viz-radar>
    }
    ```

3.  **Update Builder & Editor:** Add the visualization option to `pulse-query-ng-web/src/app/dashboard/widget-builder/widget-builder-visualize-step.component.ts` and `pulse-query-ng-web/src/app/widget/widget-editor.dialog.ts` so users can select and configure it.

### Zoneless Architecture

The application uses **Zoneless Change Detection** (`provideZonelessChangeDetection()` in Angular 22).

- **Do not** rely on `NgZone.run()`.
- **Do** use `signal`, `computed`, and `AsyncPipe` (or `@if` with observables).
- If integrating 3rd party libraries that detach from Angular, manually trigger Change Detection via `ChangeDetectorRef` is usually not needed if Signals are used correctly.

---

## 🚢 Deployment Topology

The system is designed for containerized deployment.

```mermaid
flowchart TD
    %% ---------------------------------------------------------
    %% Design Constraints & Styling
    %% ---------------------------------------------------------
    classDef blue font-family:'Google Sans Medium',fill:#4285f4,color:#ffffff,stroke:#20344b,stroke-width:0px;
    classDef green font-family:'Google Sans Medium',fill:#34a853,color:#ffffff,stroke:#20344b,stroke-width:0px;
    classDef yellow font-family:'Google Sans Medium',fill:#f9ab00,color:#ffffff,stroke:#20344b,stroke-width:0px;
    classDef navy font-family:'Google Sans Medium',fill:#20344b,color:#ffffff,stroke:#57caff,stroke-width:2px;
    classDef white font-family:'Roboto Mono Normal',fill:#ffffff,color:#20344b,stroke:#20344b,stroke-width:1px,stroke-dasharray: 5 5;

    %% ---------------------------------------------------------
    %% Nodes
    %% ---------------------------------------------------------
    Browser[User Browser]

    subgraph Host ["Docker Host / K8s Pod"]
        NGINX[Nginx Reverse Proxy]
        API[FastAPI Backend]

        subgraph Persistence ["Data Volumes"]
            PG[(Postgres DB)]
            Duck[DuckDB File]
        end
    end

    %% ---------------------------------------------------------
    %% Connections
    %% ---------------------------------------------------------
    Browser -- "HTTPS / 443" --> NGINX
    NGINX -- "Static Assets" --> Browser
    NGINX -- "Proxy /api/*" --> API

    API -- "SQLAlchemy (Async)" --> PG
    API -- "DuckDB Native C++" --> Duck

    %% ---------------------------------------------------------
    %% Styling Application
    %% ---------------------------------------------------------
    class Browser yellow;
    class NGINX blue;
    class API green;
    class PG,Duck navy;
    class Host,Persistence white;

    %% Edge Styling
    linkStyle default font-family:'Roboto Mono Normal',stroke:#20344b,stroke-width:2px;
```

### Production Checklist

1.  **Environment Variables:** Ensure `SECRET_KEY` and `POSTGRES_PASSWORD` are set in the production environment (e.g., `.env.secrets`, `.env`, `.env.libscript`, or K8s Secrets), overriding defaults in `config.py`.
2.  **Build:**
    - Frontend (Angular): `npm run build` (Output: `dist/pulse-query-ng-web/browser`) or via `~/repos/libscript/_lib/app-servers/provision_frontend.sh`.
    - Frontend (KMP): `./gradlew :composeApp:wasmJsBrowserDistribution` or Desktop/Android/iOS targets.
    - Backend: Copy `src/` and `alembic/`.
3.  **Reverse Proxy & Daemon Orchestration:** Configure Nginx to serve the Static Frontend files for root requests (`try_files $uri $uri/ /index.html;`), upgrade `/ws` WebSocket connections, and proxy `/api` requests to the Uvicorn worker running the FastAPI app—or run `~/repos/libscript/libscript.sh start libscript.json` to apply `libscript.json` declaratively. See [DEPLOY.md](DEPLOY.md) for full details.
