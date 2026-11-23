/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Response schema containing the currently configured admin settings.
 */
export interface AdminSettingsResponse {
  /** Map of LLM provider slugs to masked configured API keys. */
  api_keys?: Record<string, string>;
  /** List of model identifiers visible in the Arena and Widget selectors. */
  visible_models?: string[];
  /** Additional provider/model entries registered for any-llm. */
  configured_models?: string[];
  /** Serialized `ollama_api_base` field (`string`) of `AdminSettingsResponse`. */
  ollama_api_base?: string | null;
  /** Whether the specialized gemma-4-sql text-to-SQL engine is enabled. */
  gemma4_sql_enabled?: boolean;
  /** Selected gemma-4-sql execution backend (\'mlx\', \'jax\', \'pytorch\', \'keras\', \'maxtext\', \'api\'). */
  gemma4_sql_backend?: string;
  /** Target gemma-4-sql model identifier. */
  gemma4_sql_model_name?: string;
  /** Serialized `gemma4_sql_api_base` field (`string`) of `AdminSettingsResponse`. */
  gemma4_sql_api_base?: string | null;
}
