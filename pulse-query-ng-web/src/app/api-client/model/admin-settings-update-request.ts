/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Request schema for updating admin settings.
 */
export interface AdminSettingsUpdateRequest {
  /** Map of LLM provider slugs to updated API keys. */
  api_keys?: Record<string, string>;
  /** Updated list of visible model identifiers. */
  visible_models?: string[];
  /** Serialized `configured_models` field (`string[]`) of `AdminSettingsUpdateRequest`. */
  configured_models?: string[] | null;
  /** Serialized `ollama_api_base` field (`string`) of `AdminSettingsUpdateRequest`. */
  ollama_api_base?: string | null;
  /** Serialized `gemma4_sql_enabled` field (`boolean`) of `AdminSettingsUpdateRequest`. */
  gemma4_sql_enabled?: boolean | null;
  /** Serialized `gemma4_sql_backend` field (`string`) of `AdminSettingsUpdateRequest`. */
  gemma4_sql_backend?: string | null;
  /** Serialized `gemma4_sql_model_name` field (`string`) of `AdminSettingsUpdateRequest`. */
  gemma4_sql_model_name?: string | null;
  /** Serialized `gemma4_sql_api_base` field (`string`) of `AdminSettingsUpdateRequest`. */
  gemma4_sql_api_base?: string | null;
}
