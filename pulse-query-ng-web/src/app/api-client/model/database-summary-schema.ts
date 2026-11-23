/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for boolean connectivity summary across PostgreSQL and DuckDB.
 */
export interface DatabaseSummarySchema {
  /** True if PostgreSQL is connected and reachable. */
  postgres?: boolean;
  /** True if DuckDB analytics storage is ready. */
  duckdb?: boolean;
}
