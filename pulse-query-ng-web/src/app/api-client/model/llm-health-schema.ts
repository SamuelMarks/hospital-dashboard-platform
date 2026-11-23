/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { LlmProviderHealthResponse } from './llm-provider-health-response';

/**
 * Schema for LLM swarm configuration and readiness.
 */
export interface LlmHealthSchema {
  /** Number of configured LLM providers. */
  providers_count: number;
  /** True if running in mock/fallback AI mode. */
  mock_mode: boolean;
  /** List of active model display names. */
  models?: string[];
  /** Live connection statuses for configured LLM providers. */
  provider_statuses?: LlmProviderHealthResponse[];
}
