/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { Data } from './data';

/**
 * Strongly typed Pydantic model for a widget execution error payload.
 */
export interface ErrorExecutionPayload {
  /** Discriminator tag identifying an execution error payload. */
  kind?: string;
  /** Human-readable execution error message. */
  error: string;
  /** Serialized `data` field (`Data`) of `ErrorExecutionPayload`. */
  data?: Data;
  /** Serialized `columns` field (`string[]`) of `ErrorExecutionPayload`. */
  columns?: string[] | null;
  /** Serialized `generated_sql` field (`string`) of `ErrorExecutionPayload`. */
  generated_sql?: string | null;
  /** Serialized `processor_used` field (`string`) of `ErrorExecutionPayload`. */
  processor_used?: string | null;
  /** Serialized `natural_text` field (`string`) of `ErrorExecutionPayload`. */
  natural_text?: string | null;
}
