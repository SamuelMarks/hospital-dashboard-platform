/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for DuckDB analytics engine status.
 */
export interface DuckDbHealthSchema {
  /** Storage and query engine status (e.g. ready, error). */
  status: string;
  /** Serialized `path` field (`string`) of `DuckDbHealthSchema`. */
  path?: string | null;
  /** Map of table names to row counts. */
  tables?: Record<string, number>;
  /** Total number of registered analytics tables. */
  total_tables?: number;
  /** Serialized `error` field (`string`) of `DuckDbHealthSchema`. */
  error?: string | null;
  /** Serialized `jaeb_duckdb_path` field (`string`) of `DuckDbHealthSchema`. */
  jaeb_duckdb_path?: string | null;
  /** True if Jaeb T1D DuckDB is attached in read-only mode. */
  jaeb_attached?: boolean;
}
