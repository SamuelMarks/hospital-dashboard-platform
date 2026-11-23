/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for dataset re-ingestion operation result.
 */
export interface ReingestResponse {
  /** True if re-ingestion completed without fatal errors. */
  success: boolean;
  /** Status message describing the result. */
  message: string;
  /** Updated table row counts. */
  tables?: Record<string, number>;
}
