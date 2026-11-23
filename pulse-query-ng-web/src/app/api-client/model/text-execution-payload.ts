/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Strongly typed Pydantic model for a static TEXT/Markdown widget execution payload.
 */
export interface TextExecutionPayload {
  /** Discriminator tag identifying a static text widget payload. */
  kind?: string;
  /** Fixed success status literal. */
  status?: string;
  /** Serialized `data` field (`string`) of `TextExecutionPayload`. */
  data?: string | null;
  /** Serialized `error` field (`string`) of `TextExecutionPayload`. */
  error?: string | null;
}
