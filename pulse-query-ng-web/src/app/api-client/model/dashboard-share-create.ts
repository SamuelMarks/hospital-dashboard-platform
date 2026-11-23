/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Payload for sharing a dashboard with another user by email.
 */
export interface DashboardShareCreate {
  /** Email address of the collaborator receiving access. */
  user_email: string;
  /** Requested access level (\'VIEW\' or \'EDIT\'). */
  permission_level?: string;
}
