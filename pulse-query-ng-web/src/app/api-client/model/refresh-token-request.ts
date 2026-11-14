/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */
export {};

/**
 * Payload requesting rotation or revocation of an active refresh token (optional when sent via `HttpOnly` cookie).
 */
export interface RefreshTokenRequest {
  /** Optional explicit refresh token string for non-cookie native clients. */
  refresh_token?: string | null;
}
