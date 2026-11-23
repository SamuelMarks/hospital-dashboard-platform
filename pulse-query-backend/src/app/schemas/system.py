"""
System Health and Diagnostics Pydantic Schemas.

Defines schemas for reporting system health, database connectivity,
storage diagnostics, typed environment checks, and configuration warnings.
"""

from pydantic import BaseModel, ConfigDict, Field

from app.schemas.ai import LlmProviderHealthResponse


class DiagnosticWarningSchema(BaseModel):
  """
  Schema for diagnostic warning items.

  Attributes:
      code (str): Unique code identifying the warning category.
      message (str): Human-readable warning message.
      severity (str): Severity classification (`info`, `warning`, `critical`).
      remediation (str): Recommended troubleshooting action.
      timestamp (str): ISO-8601 timestamp when the warning was recorded.
  """

  code: str = Field(description="Unique code identifying the warning category.")
  message: str = Field(description="Human-readable warning message.")
  severity: str = Field(description="Severity classification (e.g., info, warning, critical).")
  remediation: str = Field(description="Recommended troubleshooting action.")
  timestamp: str = Field(description="ISO timestamp when warning was recorded.")


class PostgresHealthSchema(BaseModel):
  """
  Schema for PostgreSQL connectivity status.

  Attributes:
      status (str): Connection status (`connected`, `error`, `unknown`).
      latency_ms (float | None): Round-trip response latency in milliseconds.
      details (str | None): Diagnostic details or host information.
      error (str | None): Error message if connection failed.
  """

  status: str = Field(description="Connection status (e.g. connected, error, unknown).")
  latency_ms: float | None = Field(default=None, description="Response latency in milliseconds.")
  details: str | None = Field(default=None, description="Diagnostic details or host information.")
  error: str | None = Field(default=None, description="Error message if connection failed.")


class DuckDbHealthSchema(BaseModel):
  """
  Schema for DuckDB analytics engine status.

  Attributes:
      status (str): Storage and query engine status (`ready`, `error`).
      path (str | None): Database file path.
      tables (dict[str, int]): Map of table names to row counts.
      total_tables (int): Total number of registered analytics tables.
      error (str | None): Error message if storage validation failed.
      jaeb_duckdb_path (str | None): Resolved path to read-only Jaeb T1D DuckDB file.
      jaeb_attached (bool): True if Jaeb T1D DuckDB is attached in read-only mode.
  """

  status: str = Field(description="Storage and query engine status (e.g. ready, error).")
  path: str | None = Field(default=None, description="Database file path.")
  tables: dict[str, int] = Field(default_factory=dict, description="Map of table names to row counts.")
  total_tables: int = Field(default=0, description="Total number of registered analytics tables.")
  error: str | None = Field(default=None, description="Error message if storage validation failed.")
  jaeb_duckdb_path: str | None = Field(default=None, description="Resolved path to read-only Jaeb T1D DuckDB file.")
  jaeb_attached: bool = Field(default=False, description="True if Jaeb T1D DuckDB is attached in read-only mode.")


class DataHealthSchema(BaseModel):
  """
  Schema for clinical dataset health and availability.

  Attributes:
      status (str): Dataset readiness status (`ready`, `empty`, `critical`).
      table_count (int): Total number of clinical dataset tables.
      tables (list[str]): List of available clinical dataset tables.
      has_default_data (bool): True if default `hospital_data.csv` was found.
      fallback_generated (bool): True if synthetic fallback sample data was generated.
      missing_files (list[str]): List of expected CSV files not found.
      row_counts (dict[str, int]): Row count per ingested dataset.
  """

  status: str = Field(default="ready", description="Dataset readiness status: ready, empty, or critical.")
  table_count: int = Field(default=0, description="Total number of clinical dataset tables.")
  tables: list[str] = Field(default_factory=list, description="List of available clinical dataset tables.")
  has_default_data: bool = Field(description="True if default hospital_data.csv was found.")
  fallback_generated: bool = Field(description="True if synthetic fallback sample data was generated.")
  missing_files: list[str] = Field(default_factory=list, description="List of expected files not found.")
  row_counts: dict[str, int] = Field(default_factory=dict, description="Row count per ingested dataset.")


class TemplateHealthSchema(BaseModel):
  """
  Schema for template seeder pack health.

  Attributes:
      status (str): Template registry readiness status (`ready`, `empty`, `critical`).
      template_count (int): Total number of templates present in the database.
      templates_loaded (int): Number of widget templates seeded into database.
      has_templates (bool): True if one or more templates are available.
      missing_file (bool): True if `initial_templates.json` was missing.
  """

  status: str = Field(default="ready", description="Template registry readiness status: ready, empty, or critical.")
  template_count: int = Field(default=0, description="Total number of templates present in the database.")
  templates_loaded: int = Field(description="Number of widget templates seeded into database.")
  has_templates: bool = Field(description="True if one or more templates are available.")
  missing_file: bool = Field(description="True if initial_templates.json was missing.")


class LlmHealthSchema(BaseModel):
  """
  Schema for LLM swarm configuration and readiness.

  Attributes:
      providers_count (int): Number of configured LLM providers.
      mock_mode (bool): True if running in mock/fallback AI mode.
      models (list[str]): List of active model display names.
      provider_statuses (list[LlmProviderHealthResponse]): Live connection statuses for configured LLM providers.
  """

  providers_count: int = Field(description="Number of configured LLM providers.")
  mock_mode: bool = Field(description="True if running in mock/fallback AI mode.")
  models: list[str] = Field(default_factory=list, description="List of active model display names.")
  provider_statuses: list[LlmProviderHealthResponse] = Field(
    default_factory=list,
    description="Live connection statuses for configured LLM providers.",
  )


class DatabaseSummarySchema(BaseModel):
  """
  Schema for boolean connectivity summary across PostgreSQL and DuckDB.

  Attributes:
      postgres (bool): True if PostgreSQL is connected and reachable.
      duckdb (bool): True if DuckDB analytics storage is ready.
  """

  postgres: bool = Field(default=True, description="True if PostgreSQL is connected and reachable.")
  duckdb: bool = Field(default=True, description="True if DuckDB analytics storage is ready.")


class SystemHealthResponse(BaseModel):
  """
  Schema for aggregated system health response.

  Attributes:
      status (str): Overall health status (`healthy`, `degraded`, `unhealthy`, `critical`).
      overall_status (str): Overall health status (`healthy`, `degraded`, `unhealthy`, `critical`).
      timestamp (str): ISO-8601 timestamp of health assessment.
      database (DatabaseSummarySchema): Boolean connectivity summary for PostgreSQL and DuckDB.
      postgres (PostgresHealthSchema): Relational database health.
      duckdb (DuckDbHealthSchema): OLAP analytics database health.
      data (DataHealthSchema): Data readiness and ingestion health.
      datasets (DataHealthSchema): Clinical datasets readiness and row count health.
      templates (TemplateHealthSchema): Template registry health.
      llm (LlmHealthSchema): LLM provider configuration health.
      warnings (list[DiagnosticWarningSchema]): Active diagnostic warnings.
  """

  status: str = Field(default="healthy", description="Overall health status: healthy, degraded, unhealthy, or critical.")
  overall_status: str = Field(description="Overall health status: healthy, degraded, unhealthy, or critical.")
  timestamp: str = Field(description="ISO timestamp of health assessment.")
  database: DatabaseSummarySchema = Field(
    default_factory=DatabaseSummarySchema,
    description="Boolean connectivity summary for PostgreSQL and DuckDB.",
  )
  postgres: PostgresHealthSchema = Field(description="Relational database health.")
  duckdb: DuckDbHealthSchema = Field(description="OLAP analytics database health.")
  data: DataHealthSchema = Field(description="Data readiness and ingestion health.")
  datasets: DataHealthSchema = Field(description="Clinical datasets readiness and row count health.")
  templates: TemplateHealthSchema = Field(description="Template registry health.")
  llm: LlmHealthSchema = Field(description="LLM provider configuration health.")
  warnings: list[DiagnosticWarningSchema] = Field(default_factory=list, description="Active diagnostic warnings.")


class TroubleshootingStep(BaseModel):
  """
  Schema for a copyable troubleshooting remediation step.

  Attributes:
      title (str): Step title or action description.
      command (str | None): Copyable terminal command.
      description (str): Contextual explanation for why this step resolves the issue.
  """

  title: str = Field(description="Step title or action description.")
  command: str | None = Field(default=None, description="Copyable terminal command.")
  description: str = Field(description="Contextual explanation for why this step resolves the issue.")


class EnvironmentChecksSchema(BaseModel):
  """
  Strongly typed runtime database, filesystem, and LLM environment diagnostic checks.

  Attributes:
      postgres_server (str): Configured PostgreSQL server hostname.
      postgres_port (int): Configured PostgreSQL TCP port.
      postgres_database (str): Configured PostgreSQL database name.
      postgres_user (str): Configured PostgreSQL username.
      duckdb_path (str): Resolved filesystem path to the primary DuckDB analytics file.
      jaeb_duckdb_path (str | None): Optional filesystem path to the read-only Jaeb T1D DuckDB file.
      jaeb_attached (bool): True when the Jaeb T1D DuckDB file is attached in read-only mode.
      data_directory (str): Resolved filesystem path to the clinical CSV data directory.
      data_directory_exists (bool): True when `data_directory` exists on disk.
      detected_csv_files (list[str]): Discovered CSV filenames available for DuckDB ingestion.
      secret_key_is_default (bool): True when `SECRET_KEY` still matches the insecure development placeholder.
      configured_llm_providers (list[str]): Active LLM provider identifiers configured in `LLM_SWARM`.
  """

  model_config = ConfigDict(extra="allow")

  postgres_server: str = Field(default="", description="Configured PostgreSQL server hostname.")
  postgres_port: int = Field(default=5432, description="Configured PostgreSQL TCP port.")
  postgres_database: str = Field(default="", description="Configured PostgreSQL database name.")
  postgres_user: str = Field(default="", description="Configured PostgreSQL username.")
  duckdb_path: str = Field(default="", description="Resolved filesystem path to the primary DuckDB analytics file.")
  jaeb_duckdb_path: str | None = Field(
    default=None,
    description="Optional filesystem path to the read-only Jaeb T1D DuckDB file.",
  )
  jaeb_attached: bool = Field(
    default=False,
    description="True when the Jaeb T1D DuckDB file is attached in read-only mode.",
  )
  data_directory: str = Field(default="", description="Resolved filesystem path to the clinical CSV data directory.")
  data_directory_exists: bool = Field(default=False, description="True when data_directory exists on disk.")
  detected_csv_files: list[str] = Field(
    default_factory=list,
    description="Discovered CSV filenames available for DuckDB ingestion.",
  )
  secret_key_is_default: bool = Field(
    default=False,
    description="True when SECRET_KEY still matches the insecure development placeholder.",
  )
  configured_llm_providers: list[str] = Field(
    default_factory=list,
    description="Active LLM provider identifiers configured in LLM_SWARM.",
  )


class SystemDiagnosticsResponse(BaseModel):
  """
  Schema for comprehensive system diagnostics and troubleshooting guides.

  Attributes:
      health (SystemHealthResponse): Current system health summary.
      environment_checks (EnvironmentChecksSchema): Strongly typed runtime environment diagnostic checks.
      troubleshooting_guides (list[TroubleshootingStep]): Curated troubleshooting steps.
  """

  health: SystemHealthResponse = Field(description="Current system health summary.")
  environment_checks: EnvironmentChecksSchema = Field(
    default_factory=EnvironmentChecksSchema,
    description="Strongly typed runtime environment diagnostic checks.",
  )
  troubleshooting_guides: list[TroubleshootingStep] = Field(
    default_factory=list, description="Curated troubleshooting steps."
  )


class ReingestResponse(BaseModel):
  """
  Schema for dataset re-ingestion operation result.

  Attributes:
      success (bool): True if re-ingestion completed without fatal errors.
      message (str): Status message describing the result.
      tables (dict[str, int]): Updated table row counts.
  """

  success: bool = Field(description="True if re-ingestion completed without fatal errors.")
  message: str = Field(description="Status message describing the result.")
  tables: dict[str, int] = Field(default_factory=dict, description="Updated table row counts.")
