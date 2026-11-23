/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { MessageResponse } from './message-response';

/**
 * Detailed conversation view including ordered message history.
 */
export interface ConversationDetail {
  /** Serialized `title` field (`string`) of `ConversationDetail`. */
  title?: string | null;
  /** Unique database UUID of the conversation. */
  id: string;
  /** UUID of the user who owns the conversation. */
  user_id: string;
  /** UTC timestamp when the conversation started. */
  created_at: string;
  /** UTC timestamp of the most recent conversation activity. */
  updated_at: string;
  /** Chronological message history for the conversation. */
  messages?: MessageResponse[];
}
