/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Public representation of a registered user returned by the API.
 */
export interface UserResponse {
  /** Unique database UUID of the user. */
  id: string;
  /** Registered email address of the user. */
  email: string;
  /** True when the user account is active. */
  is_active: boolean;
  /** True when the user holds administrative privileges. */
  is_admin: boolean;
  /** Assigned clinical or administrative RBAC role. */
  role?: string;
  /** Preferred UI and API locale (\'en\', \'es\', or \'fr\'). */
  language_preference?: string;
}
