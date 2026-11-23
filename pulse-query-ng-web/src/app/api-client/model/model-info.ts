/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ProcessorType } from './processor-type';
import { LlmConnectionStatus } from './llm-connection-status';

/**
 * Information about a configured LLM or SQL processor in the platform.
 */
export interface ModelInfo {
  /** Unique processor identifier (e.g. \'SQL\', \'ollama/llama3\', \'openai/gpt-4o\'). */
  id: string;
  /** Human-readable display label (e.g. \'SQL [no model]\', \'GPT-4o\'). */
  name: string;
  /** Provider slug (\'sql\', \'ollama\', \'openai\', \'gemini\', \'gemma4sql\'). */
  provider: string;
  /** True if the processor executes locally without external cloud calls. */
  is_local: boolean;
  /** High-level processor category (\'SQL\', \'OLLAMA\', \'ANY_LLM\', \'GEMMA_4_SQL\', or \'GEMINI\'). */
  processor_type?: ProcessorType;
  /** Current connection health status of the model or provider. */
  status?: LlmConnectionStatus;
  /** Serialized `latency_ms` field (`number`) of `ModelInfo`. */
  latency_ms?: number | null;
  /** Serialized `error_message` field (`string`) of `ModelInfo`. */
  error_message?: string | null;
  /** Serialized `remediation` field (`string`) of `ModelInfo`. */
  remediation?: string | null;
  /** True if the processor translates natural-language prompts into SQL. */
  supports_sql_generation?: boolean;
  /** True if the processor supports incremental SSE token streaming. */
  supports_streaming?: boolean;
  /** Serialized `backend_engine` field (`string`) of `ModelInfo`. */
  backend_engine?: string | null;
}
