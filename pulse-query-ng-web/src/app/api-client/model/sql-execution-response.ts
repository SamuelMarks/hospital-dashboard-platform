/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { SqlRowValue } from './sql-row-value';

/**
 * Response model containing read-only SQL execution preview results.
 */
export interface SQLExecutionResponse {
  /** Tabular preview rows returned by DuckDB. */
  data: Record<string, SqlRowValue>[];
  /** Ordered result column names. */
  columns: string[];
  /** Serialized `error` field (`string`) of `SQLExecutionResponse`. */
  error?: string | null;
}
