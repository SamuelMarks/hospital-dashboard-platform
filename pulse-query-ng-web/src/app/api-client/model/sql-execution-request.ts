/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { GlobalFilterParams } from './global-filter-params';

/**
 * Request model for executing read-only SQL and returning a tabular preview result.
 */
export interface SQLExecutionRequest {
  /** Read-only DuckDB SQL query string to execute. */
  sql: string;
  /** Serialized `max_rows` field (`number`) of `SQLExecutionRequest`. */
  max_rows?: number | null;
  /** Strongly typed global dashboard filter parameters injected into {{global_*}} placeholders. */
  global_params?: GlobalFilterParams;
}
