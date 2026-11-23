/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { DataAnyOfInner } from './data-any-of-inner';

/**
 * Strongly typed Pydantic model for a SQL widget execution payload.
 */
export interface SqlExecutionPayload {
  /** Discriminator tag identifying a SQL widget execution payload. */
  kind?: string;
  /** Tabular row dictionaries returned by DuckDB. */
  data?: DataAnyOfInner[];
  /** Ordered list of column names. */
  columns?: string[];
  /** Serialized `error` field (`string`) of `SqlExecutionPayload`. */
  error?: string | null;
  /** Serialized `generated_sql` field (`string`) of `SqlExecutionPayload`. */
  generated_sql?: string | null;
  /** Serialized `processor_used` field (`string`) of `SqlExecutionPayload`. */
  processor_used?: string | null;
  /** Serialized `natural_text` field (`string`) of `SqlExecutionPayload`. */
  natural_text?: string | null;
}
