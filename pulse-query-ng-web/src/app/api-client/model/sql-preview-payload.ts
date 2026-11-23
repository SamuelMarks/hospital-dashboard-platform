/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { SqlRowValue } from './sql-row-value';

/**
 * Inline read-only DuckDB execution preview attached to a chat message or arena candidate.
 */
export interface SqlPreviewPayload {
  /** Ordered column names returned by DuckDB. */
  columns?: string[];
  /** Bounded tabular preview rows. */
  data?: Record<string, SqlRowValue>[];
  /** Number of rows included in data. */
  row_count?: number;
  /** DuckDB query execution time in milliseconds. */
  execution_time_ms?: number;
  /** True if the result set reached the preview row limit. */
  truncated?: boolean;
  /** Serialized `error` field (`string`) of `SqlPreviewPayload`. */
  error?: string | null;
}
