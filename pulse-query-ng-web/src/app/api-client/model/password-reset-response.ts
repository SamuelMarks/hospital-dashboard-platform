/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Status confirmation after password reset or recovery email dispatch.
 */
export interface PasswordResetResponse {
  /** Localized status confirmation message. */
  message: string;
  /** Serialized `reset_token` field (`string`) of `PasswordResetResponse`. */
  reset_token?: string | null;
}
