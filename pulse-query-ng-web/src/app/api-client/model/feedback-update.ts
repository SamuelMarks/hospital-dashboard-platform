/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Payload reporting a user\'s candidate vote and optional execution telemetry.
 */
export interface FeedbackUpdate {
  /** True when marking this candidate as selected. */
  is_selected?: boolean;
  /** Serialized `execution_success` field (`boolean`) of `FeedbackUpdate`. */
  execution_success?: boolean | null;
  /** Serialized `error_message` field (`string`) of `FeedbackUpdate`. */
  error_message?: string | null;
}
