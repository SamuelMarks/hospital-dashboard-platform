/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Flattened analytics row representing a single LLM candidate response or optimization iteration.
 */
export interface LlmOutputAnalyticsRow {
  /** Originating subsystem (\'chat\', \'ai\', or \'optimization\'). */
  source: string;
  /** Unique candidate or optimization iteration UUID. */
  candidate_id: string;
  /** Serialized `assistant_message_id` field (`string`) of `LlmOutputAnalyticsRow`. */
  assistant_message_id?: string | null;
  /** Serialized `conversation_id` field (`string`) of `LlmOutputAnalyticsRow`. */
  conversation_id?: string | null;
  /** Serialized `conversation_title` field (`string`) of `LlmOutputAnalyticsRow`. */
  conversation_title?: string | null;
  /** UUID of the user who initiated the prompt. */
  user_id: string;
  /** Email address of the user who initiated the prompt. */
  user_email: string;
  /** Serialized `query_text` field (`string`) of `LlmOutputAnalyticsRow`. */
  query_text?: string | null;
  /** Serialized `prompt_strategy` field (`string`) of `LlmOutputAnalyticsRow`. */
  prompt_strategy?: string | null;
  /** Generating LLM or processor identifier. */
  llm: string;
  /** Serialized `sql_snippet` field (`string`) of `LlmOutputAnalyticsRow`. */
  sql_snippet?: string | null;
  /** Serialized `sql_hash` field (`string`) of `LlmOutputAnalyticsRow`. */
  sql_hash?: string | null;
  /** True if the user voted for or selected this candidate. */
  is_selected: boolean;
  /** UTC timestamp when the candidate was recorded. */
  created_at: string;
}
