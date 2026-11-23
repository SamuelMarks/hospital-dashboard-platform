/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * API Response model for conversation summary metadata.
 */
export interface ConversationResponse {
  /** Serialized `title` field (`string`) of `ConversationResponse`. */
  title?: string | null;
  /** Unique database UUID of the conversation. */
  id: string;
  /** UUID of the user who owns the conversation. */
  user_id: string;
  /** UTC timestamp when the conversation started. */
  created_at: string;
  /** UTC timestamp of the most recent conversation activity. */
  updated_at: string;
}
