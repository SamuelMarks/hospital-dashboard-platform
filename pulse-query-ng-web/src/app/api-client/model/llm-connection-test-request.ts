/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Request payload to verify connectivity and optional 1-token inference for an LLM provider/model.
 */
export interface LlmConnectionTestRequest {
  /** Provider slug (\'ollama\', \'gemini\', \'gemma4sql\', \'openai\'). */
  provider: string;
  /** Serialized `model_id` field (`string`) of `LlmConnectionTestRequest`. */
  model_id?: string | null;
  /** Serialized `api_key` field (`string`) of `LlmConnectionTestRequest`. */
  api_key?: string | null;
  /** Serialized `api_base` field (`string`) of `LlmConnectionTestRequest`. */
  api_base?: string | null;
  /** Serialized `gemma4_sql_backend` field (`string`) of `LlmConnectionTestRequest`. */
  gemma4_sql_backend?: string | null;
  /** True to execute a minimal 1-token inference smoke test. */
  run_inference_smoke_test?: boolean;
}
