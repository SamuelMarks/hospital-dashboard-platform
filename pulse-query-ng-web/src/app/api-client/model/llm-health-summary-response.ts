/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { LlmProviderHealthResponse } from './llm-provider-health-response';
import { LlmConnectionStatus } from './llm-connection-status';

/**
 * Aggregated connection health summary across all configured LLM models and read-only DuckDB.
 */
export interface LlmHealthSummaryResponse {
  /** Aggregate connection status across configured models. */
  overall_status?: LlmConnectionStatus;
  /** Total number of configured or discovered models evaluated. */
  active_count?: number;
  /** Number of models reporting \'connected\' status. */
  healthy_count?: number;
  /** Number of models with offline, auth, or crash errors. */
  unhealthy_count?: number;
  /** True if no live LLM providers are configured and synthetic fallback mode is active. */
  mock_mode?: boolean;
  /** True if the read-only DuckDB analytics connection is healthy. */
  duckdb_readonly_ready?: boolean;
  /** Per-model connection probe results. */
  providers?: LlmProviderHealthResponse[];
}
