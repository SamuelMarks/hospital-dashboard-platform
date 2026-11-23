/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Payload for starting a new conversation thread.
 */
export interface ConversationCreate {
  /** Serialized `title` field (`string`) of `ConversationCreate`. */
  title?: string | null;
  /** Serialized `message` field (`string`) of `ConversationCreate`. */
  message?: string | null;
  /** Serialized `target_models` field (`string[]`) of `ConversationCreate`. */
  target_models?: string[] | null;
  /** Whether to automatically execute generated SQL against read-only DuckDB. */
  auto_execute_sql?: boolean;
  /** If true, immediately returns a \'pending\' assistant MessageResponse and completes LLM generation asynchronously in the background for polling. */
  async_poll?: boolean;
}
