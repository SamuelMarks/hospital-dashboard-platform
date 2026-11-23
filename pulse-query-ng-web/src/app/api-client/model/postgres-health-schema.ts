/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for PostgreSQL connectivity status.
 */
export interface PostgresHealthSchema {
  /** Connection status (e.g. connected, error, unknown). */
  status: string;
  /** Serialized `latency_ms` field (`number`) of `PostgresHealthSchema`. */
  latency_ms?: number | null;
  /** Serialized `details` field (`string`) of `PostgresHealthSchema`. */
  details?: string | null;
  /** Serialized `error` field (`string`) of `PostgresHealthSchema`. */
  error?: string | null;
}
