/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * OAuth2 access and refresh token response payload.
 */
export interface Token {
  /** Signed JWT bearer access token. */
  access_token: string;
  /** OAuth2 token scheme (\'bearer\'). */
  token_type?: string;
  /** Serialized `refresh_token` field (`string`) of `Token`. */
  refresh_token?: string | null;
  /** Access token lifetime in seconds. */
  expires_in?: number;
}
