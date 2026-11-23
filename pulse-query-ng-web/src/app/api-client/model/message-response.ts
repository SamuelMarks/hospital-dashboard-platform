/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { MessageCandidateResponse } from './message-candidate-response';
import { SqlPreviewPayload } from './sql-preview-payload';

/**
 * API Response model for a persisted conversation message.
 */
export interface MessageResponse {
  /** Natural-language message text content. */
  content: string;
  /** Unique database UUID of the message. */
  id: string;
  /** UUID of the parent conversation. */
  conversation_id: string;
  /** Speaker role (\'user\' or \'assistant\'). */
  role: string;
  /** Lifecycle status of assistant message generation (\'pending\', \'complete\', \'failed\'). */
  status?: string;
  /** Serialized `sql_snippet` field (`string`) of `MessageResponse`. */
  sql_snippet?: string | null;
  /** UTC timestamp when the message was created. */
  created_at: string;
  /** Competing Arena candidate responses for voting. */
  candidates?: MessageCandidateResponse[];
  /** Serialized `sql_preview` field (`SqlPreviewPayload`) of `MessageResponse`. */
  sql_preview?: SqlPreviewPayload | null;
}
