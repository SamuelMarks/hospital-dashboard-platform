/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * API Response model for an active dashboard share grant.
 */
export interface DashboardShareResponse {
  /** Unique database UUID of the share grant. */
  id: string;
  /** UUID of the shared dashboard. */
  dashboard_id: string;
  /** UUID of the recipient collaborator user. */
  user_id: string;
  /** Email address of the recipient collaborator. */
  user_email: string;
  /** Granted access level (\'VIEW\' or \'EDIT\'). */
  permission_level: string;
}
