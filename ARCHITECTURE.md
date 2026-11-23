# Architecture

> **Purpose:** This document details the technical design, system overview, component diagrams, and interactions that define the Pulse Query platform. It serves as the primary technical reference for understanding the split-stack architecture and data flow.

**Pulse Query** is an enterprise-grade hospital analytics platform designed to bridge the gap between operational data (EHR logs) and strategic decision-making (Capacity Planning). It employs a **Split-Stack Architecture** optimized for strict typing, rapid analytical queries, and complex optimization modeling.

---

## 1. System Overview

The platform uses a decoupled interaction model where client applications communicate via REST, Server-Sent Events (SSE) for real-time chat streaming, and WebSockets (`/api/v1/ws`) for live multi-user presence and collaboration. The Backend acts as an orchestration layer, routing requests to either a transactional metadata store (PostgreSQL), an analytical engine (DuckDB), or a mathematical solver (MPAX).

### High-Level Components

```mermaid
flowchart TD
    %% Node Definitions
    User([End User])

    subgraph Client ["Multi-Platform Clients"]
        UI["UI Layer<br>(Angular Signals & Compose KMP)"]
        SDK["Generated SDKs<br>(OpenAPI)"]
    end

    subgraph Server ["Backend (FastAPI)"]
        API["API Gateway"]
        Orchestrator["Execution Orchestrator"]
        SimEngine["Simulation Service"]
    end

    subgraph Data ["Persistence Layer"]
        PG[("PostgreSQL<br>(Metadata)")]
        Duck[("DuckDB<br>(OLAP Analytics)")]
        MPAX["MPAX Solver<br>(Optimization)"]
    end

    %% Relationships
    User --> UI
    UI --> SDK
    SDK -- "JSON / HTTPS" --> API
    API --> PG
    API --> Orchestrator

    Orchestrator --> Duck
    Orchestrator -- "External APIs" --> HTTP_WIDGETS[External Endpoints]

    API --> SimEngine
    SimEngine -- "Demand Data" --> Duck
    SimEngine -- "JAX / Numpy" --> MPAX

    %% ---------------------------------------------------------
    %% Design Constraints & Styling
    %% ---------------------------------------------------------

    %% Fonts
    %% Headlines: Google Sans Medium
    %% Subheads: Roboto Mono Normal
    %% Body: Google Sans Normal

    classDef default font-family:'Google Sans Normal',sans-serif,fill:#ffffff,stroke:#20344b,stroke-width:2px,color:#20344b;

    %% Colors
    classDef blue fill:#4285f4,color:#ffffff,stroke:#20344b;
    classDef green fill:#34a853,color:#ffffff,stroke:#20344b;
    classDef navy fill:#20344b,color:#ffffff,stroke:#57caff;
    classDef yellow fill:#f9ab00,color:#ffffff,stroke:#20344b;
    classDef red fill:#ea4335,color:#ffffff,stroke:#20344b;

    %% Application
    class UI,SDK blue;
    class API,Orchestrator green;
    class PG,Duck navy;
    class SimEngine,MPAX red;
    class User yellow;

    %% Subgraph Styling
    style Client fill:#ffffff,stroke:#4285f4,stroke-width:2px,stroke-dasharray: 5 5,font-family:'Google Sans Medium',font-size:16px,color:#20344b
    style Server fill:#ffffff,stroke:#34a853,stroke-width:2px,stroke-dasharray: 5 5,font-family:'Google Sans Medium',font-size:16px,color:#20344b
    style Data fill:#ffffff,stroke:#20344b,stroke-width:2px,stroke-dasharray: 5 5,font-family:'Google Sans Medium',font-size:16px,color:#20344b

    %% Edge Styling (Roboto Mono)
    linkStyle 0,1,2,3,4,5,6,7,8,9 stroke:#20344b,stroke-width:1px,fill:none,font-family:'Roboto Mono Normal',font-size:11px;
```

### Client Ecosystem & Target Matrix

Pulse Query supports multiple target client form factors with clear separation of concerns:

| Subsystem            | Tech Stack                                      | Supported Targets                                       | Primary Focus                                                                              |
| -------------------- | ----------------------------------------------- | ------------------------------------------------------- | ------------------------------------------------------------------------------------------ |
| `pulse-query-ng-web` | Angular 22, Material 3, RxJS, Signals           | Desktop & Mobile Web Browsers                           | Primary web enterprise SPA; live collaboration, SSE streaming, full admin & builder suites |
| `PulseQuery`         | Kotlin Multiplatform, Compose, Ktor, SQLDelight | Android, iOS, Desktop (JVM), Kotlin/Wasm & JS, TV, Wear | Native mobile, desktop, TV & wearable dashboards; offline SQLite + AES-256-GCM caching     |

---

## 2. Backend Architecture (`/pulse-query-backend`)

The backend is built on **FastAPI** using Python 3.12+. It is designed around the **Service Repository Pattern** with `AppResult` railway-oriented error handling adapted for Analytics and Optimization use cases.

### Core Modules

1.  **Dual-Database Strategy:**
    - **PostgreSQL (`app.database.postgres`, `app.models`):** Stores transactional application state: Users, Refresh Tokens, Dashboards, Widgets, Templates, Chat Conversations/Messages & Arena SQL Candidates, AI Experiment Jobs, Alert Rules, Optimization Sessions/Iterations & UX Surveys, Admin Settings, and Feedback. Accessed via `SQLAlchemy (Async)`.
    - **DuckDB (`app.database.duckdb`, `app.database.duckdb_init`):** Stores ingested hospital CSV datasets (`hospital_data`, `Synthetic_hospital_data_transfers`), enriched clinical views (`patients`, `visits`), 18 analytical SQL/table macros (`PROBABILITY`, `Z_SCORE`, `BED_TURNOVER_EVENTS`, `CENSUS_*`, etc.), and the `OPTIMIZE_SERVICE_UNIT_BEDS` scalar UDF. Accessed via read-only proxied connections for analytical aggregation queries.

2.  **Execution Engine:**
    The `Orchestrator` determines how to fulfill a widget's data request:
    - **SQL Widgets:** Validated via `sqlglot` -> Executed against DuckDB.
    - **HTTP Widgets:** Executed locally via `httpx` (proxy behavior).

3.  **Hospital Operations Optimization Copilot (`app.services.optimization`, `app.schemas.optimization`):**
    The system includes a full **LLM + JAX + MPAX** mathematical optimization, deterministic **JAX harmonic & seasonal operational forecasting**, **Federated Differential Privacy**, and **Discrete Event Simulation (DES)** engine supporting three clinical use cases:
    - **Use Case 1 (`service_unit_solver.py`, `service_unit_lp_builder.py`, `census_quick_actions.py`):** Service-Unit Assignments & Bed-Use Optimization with vectorized JAX Propensity-Matched LOS estimation, integer coordinate polishing (`mpax_lp_runner.py`), DuckDB `OPTIMIZE_SERVICE_UNIT_BEDS` UDF, and one-click census Quick Actions + Specific Queries.
    - **Use Case 2 (`surgical_scheduling_solver.py`):** Surgical Scheduling (`BEDS` non-cardiovascular & `POINTS` cardiovascular) post-operative bed demand smoothing powered by the deterministic JAX multi-scale harmonic & sinusoidal-attention long-tail LOS forecaster (`jax_healthcare_forecaster.py`, `smooth_harmonic_seasonal_prior`).
    - **Use Case 3 (`staffing_scheduling_solver.py`):** Cross-unit Physician & Nurse shift optimization across weekday and monthly seasonality balancing staffing costs and clinical revenues.
    - **Expert Baseline Engine (`des_baseline_engine.py`):** Vectorized JAX Discrete Event Simulation comparing manual rules, expert baselines, and LLM+MPAX policies across 7 partner institutions.
    - **Federated Learning, Custom Non-PHI Census & Compendium Benchmarks (`federated_learning_service.py`, `custom_census_service.py`, `model_benchmark_service.py`):** Multi-institutional $(\epsilon, \delta)$-Differential Privacy `FedAvg` prior aggregation, zero-PHI custom CSV census calibration, and reproducible Out-of-the-Box vs. JAX/MaxText/TPU Fine-Tuned LLM + LiteRT INT4 benchmarks.

### Data Ingestion Pipeline

On startup, `app.services.data_ingestion` scans the `data/` directory. It sanitizes filenames and loads CSVs directly into the DuckDB persistent file (`hospital_analytics.duckdb`), creating indices on commonly filtered columns (e.g., `Clinical_Service`).

---

## 3. Frontend Architecture (`/pulse-query-ng-web`)

The frontend is a modern **Angular 22** application utilizing **Standalone Components**, **Zoneless Change Detection**, and **Signals** for state management. It is designed with a **Contract-First** methodology.

### Architecture Highlights

1.  **Strictly Typed Client:**
    The API layer (`src/app/api-client`) is **not** written manually. It is generated via `generate_client.sh` from the Backend's OpenAPI JSON. This ensures that any change in Python schemas immediately flags compilation errors in TypeScript.

2.  **Signal-Based State Management:**
    Instead of heavy libraries like NgRx, the app uses localized `@Service()` singleton stores (`DashboardStore`, `OptimizationStore`) leveraging Angular `signal`, `computed`, `linkedSignal`, and Signal Forms (`@angular/forms/signals`).
    - **Optimistic UI:** Actions like "Move Widget" or "Delete Dashboard" update the UI signal immediately, reverting only if the API call fails.

3.  **Visualization Layer:**
    Widgets are rendered via "Dumb Components" (`viz-table`, `viz-chart`, `viz-heatmap`, `viz-markdown`, `viz-metric`, `viz-pie`, `viz-scalar`) that accept raw data and configuration inputs. The logic for transforming API responses into visual structures resides in these components involving computed signals.

### Dashboard Layout Flow

```mermaid
sequenceDiagram
    participant User
    participant Component as DashboardLayout (TS)
    participant Store as DashboardStore
    participant API as ExecutionService
    participant Backend

    User->>Component: Loads Dashboard Route
    Component->>Store: loadDashboard(id)

    rect rgb(240, 248, 255)
        Note over Store: Pipeline Initialization
        Store->>API: getDashboard(id)
        API->>Backend: GET /dashboards/{id}
        Backend-->>Store: { widgets: [SQL, HTTP...] }
        Store->>Store: Update Dashboard Signal
    end

    rect rgb(255, 250, 240)
        Note over Store: Execution Phase
        Store->>API: refresh(id, global_filters)
        API->>Backend: POST /dashboards/{id}/refresh

        Backend->>Backend: Run DucksDB SQL
        Backend->>Backend: Run External HTTP

        Backend-->>Store: { widget_id: { data: [...] } }
        Store->>Store: Update DataMap Signal
    end

    Store-->>Component: Signal Updates
    Component-->>User: Renders Visualizations
```

---

## 4. Key Design Patterns

### A. The "Ghost Grid" (Skeleton Loading)

To prevent layout shift (CLS), the dashboard renders a skeleton structure (`app-skeleton-loader`) matching the grid layout while data is fetching. This is managed by the `isLoading` signal in the `DashboardStore`.

### B. Analytical Security via AST

The SQL Runner (`pulse-query-backend/src/app/services/runners/sql.py`) does not rely on Regex for security. It parses user queries into an **Abstract Syntax Tree (AST)** using `sqlglot`. It recursively walks the tree to ensure **only** `SELECT` and `CTE` statements are present, rejecting `DROP`, `DELETE`, or hidden modification commands before they touch the database.

### C. The "Marketplace" Seeder

Standard analytical questions are stored as Templates.

1.  **JSON Definition:** `pulse-query-backend/data/initial_templates.json`.
2.  **Seeding:** On startup, `template_seeder.py` upserts these definitions into Postgres.
3.  **Usage:** Users select templates in the frontend wizard; the backend instantiates a Widget copy with specific parameters injected into the SQL via Handlebars syntax (e.g., `{{unit_name}}`).

### D. MPAX Optimization Copilot, DES & Federated DP Loop

The Hospital Operations Optimization workspace (`/optimization`, `/api/v1/optimization`) orchestrates an interpretable human-in-the-loop mathematical programming workflow:

1.  Clinicians or hospital leaders submit natural-language constraints, click alpha census Quick Actions, or attach non-PHI unit-by-service CSV census tables (`POST /api/v1/optimization/custom-census`).
2.  `constraint_parser.py` and `llm_optimization_copilot.py` extract typed constraints across cloud/local/JAX-LoRA/LiteRT INT4 models and surface clarifying questions when requests are underspecified.
3.  Backend blends empirical DuckDB midnight census proportions or consensus priors from 7 partner hospitals (`federated_learning_service.py`), forecasts seasonal/post-op curves via `jax_healthcare_forecaster.py`, and solves the float64 linear program in **JAX/MPAX (`r2HPDHG`)** with discrete integer coordinate polishing.
4.  `des_baseline_engine.py` evaluates the policy via vectorized **JAX Discrete Event Simulation (DES)** and propensity-score matching against both manual historical rules and expert baselines, returning transparent schedules ready for CSV export and qualitative Likert UX evaluation.

---

## 5. Deployment Topology

In a production environment, the services communicate over a private Docker network.

```mermaid
flowchart LR
    %% Nodes
    Browser[User Browser]
    NGINX[Nginx Reverse Proxy]
    AppSvc[FastAPI App Service]
    PG[(Postgres Container)]
    Vol[DuckDB Volume]

    %% Edges
    Browser -- "HTTPS" --> NGINX
    NGINX -- "Static Assets" --> Browser
    NGINX -- "/api/*" --> AppSvc
    AppSvc -- "SQLAlchemy" --> PG
    AppSvc -- "File I/O" --> Vol

    %% Styling
    classDef browserNode fill:#f9ab00,stroke:#20344b,color:#ffffff,font-family:'Google Sans Normal';
    classDef proxyNode fill:#4285f4,stroke:#20344b,color:#ffffff,font-family:'Google Sans Normal';
    classDef appNode fill:#34a853,stroke:#20344b,color:#ffffff,font-family:'Google Sans Normal';
    classDef dbNode fill:#20344b,stroke:#20344b,color:#ffffff,font-family:'Google Sans Normal';

    class Browser browserNode;
    class NGINX proxyNode;
    class AppSvc appNode;
    class PG,Vol dbNode;

    linkStyle default font-family:'Roboto Mono Normal',stroke:#20344b,stroke-width:1px;
```

---

## 6. System Diagnostics & Error Feedback Architecture

The platform incorporates comprehensive diagnostics across both backend and client tiers:

### A. Backend Startup Validation

- **PostgreSQL Connectivity Check:** Executed during the FastAPI lifespan hook before initializing database tables. Verifies server reachability and credentials. Prints an actionable ANSI error banner with troubleshooting commands if PostgreSQL is unreachable.
- **DuckDB Storage Validation:** Verifies database file paths, directory permissions, and locks.
- **Data Ingestion & Content Pack Audits:** Automatically verifies `hospital_data.csv` and `initial_templates.json`. Warns prominently if default datasets are missing and creates synthetic fallback data.
- **Configuration Hygiene:** Detects default insecure `SECRET_KEY` values and evaluates LLM swarm availability.

### B. Health & Diagnostic API Endpoints

- `GET /api/v1/system/health`: Public probe reporting consolidated subsystem health (`overall_status`: healthy, degraded, or critical; HTTP 200 when healthy, HTTP 503 otherwise), PostgreSQL latency, DuckDB registered tables and counts, clinical dataset status, and active warnings.
- `GET /api/v1/system/diagnostics`: Authenticated endpoint returning detailed environment parameters and actionable remediation commands.
- `POST /api/v1/system/reingest`: Administrator-only endpoint triggering manual CSV re-ingestion into DuckDB.

### C. Frontend User Experience Layer

- **System Health Banner (`SystemHealthBannerComponent`):** Global top-level alert bar displaying connection status (Offline, Backend Inaccessible with auto-reconnect countdown, or Database Misconfiguration) with one-click "Retry" and "Troubleshoot" actions.
- **System Diagnostics Dialog (`SystemDiagnosticsDialogComponent`):** Modal window displaying live subsystem status cards, connection testing, and copyable shell commands for rapid troubleshooting.
- **Categorized Widget Error States:** Distinguishes missing dataset tables (`TABLE_NOT_FOUND`) from database storage errors and user SQL syntax errors, providing direct remediation links.
