/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Payload supplying a password reset token and replacement password.
 */
export interface ResetPasswordRequest {
  /** Signed time-bound password reset token. */
  token: string;
  /** Replacement password (1-128 characters). */
  new_password: string;
}
