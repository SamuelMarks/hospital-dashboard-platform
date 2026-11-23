/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Strongly typed runtime database, filesystem, and LLM environment diagnostic checks.
 */
export interface EnvironmentChecksSchema {
  /** Configured PostgreSQL server hostname. */
  postgres_server?: string;
  /** Configured PostgreSQL TCP port. */
  postgres_port?: number;
  /** Configured PostgreSQL database name. */
  postgres_database?: string;
  /** Configured PostgreSQL username. */
  postgres_user?: string;
  /** Resolved filesystem path to the primary DuckDB analytics file. */
  duckdb_path?: string;
  /** Serialized `jaeb_duckdb_path` field (`string`) of `EnvironmentChecksSchema`. */
  jaeb_duckdb_path?: string | null;
  /** True when the Jaeb T1D DuckDB file is attached in read-only mode. */
  jaeb_attached?: boolean;
  /** Resolved filesystem path to the clinical CSV data directory. */
  data_directory?: string;
  /** True when data_directory exists on disk. */
  data_directory_exists?: boolean;
  /** Discovered CSV filenames available for DuckDB ingestion. */
  detected_csv_files?: string[];
  /** True when SECRET_KEY still matches the insecure development placeholder. */
  secret_key_is_default?: boolean;
  /** Active LLM provider identifiers configured in LLM_SWARM. */
  configured_llm_providers?: string[];
}
