/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Payload for registering a new user account.
 */
export interface UserCreate {
  /** Unique email address for login and notifications. */
  email: string;
  /** Account password (1-128 characters). */
  password: string;
  /** Preferred UI and API locale (\'en\', \'es\', or \'fr\'). */
  language_preference?: string;
}
