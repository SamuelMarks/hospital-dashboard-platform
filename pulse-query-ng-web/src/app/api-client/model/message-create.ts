/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Payload for sending a user message in an active conversation.
 */
export interface MessageCreate {
  /** Natural-language message text content. */
  content: string;
  /** Serialized `target_models` field (`string[]`) of `MessageCreate`. */
  target_models?: string[] | null;
  /** Whether to automatically execute extracted SQL against read-only DuckDB and attach a preview. */
  auto_execute_sql?: boolean;
  /** If true, immediately returns a \'pending\' assistant MessageResponse and completes LLM generation asynchronously in the background for polling. */
  async_poll?: boolean;
}
