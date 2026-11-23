/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ProcessorType } from './processor-type';
import { LlmConnectionStatus } from './llm-connection-status';

/**
 * Live connection probe result for a single LLM provider/model.
 */
export interface LlmProviderHealthResponse {
  /** Provider slug (\'ollama\', \'gemini\', \'gemma4sql\', \'openai\'). */
  provider: string;
  /** Probed model identifier. */
  model_id: string;
  /** Friendly UI display label for the model. */
  display_name: string;
  /** Processor classification category. */
  processor_type?: ProcessorType;
  /** True if hosted on a local runtime. */
  is_local?: boolean;
  /** Connection health status. */
  status?: LlmConnectionStatus;
  /** Serialized `latency_ms` field (`number`) of `LlmProviderHealthResponse`. */
  latency_ms?: number | null;
  /** Human-readable connection status summary. */
  message?: string;
  /** Serialized `error_code` field (`string`) of `LlmProviderHealthResponse`. */
  error_code?: string | null;
  /** Serialized `remediation` field (`string`) of `LlmProviderHealthResponse`. */
  remediation?: string | null;
  /** UTC timestamp when the health probe completed. */
  checked_at?: string;
}
