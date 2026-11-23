/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { WidgetResponse } from './widget-response';

/**
 * API Response model for a persisted Dashboard including ordered widgets and caller permission level.
 */
export interface DashboardResponse {
  /** Human-readable dashboard display name. */
  name: string;
  /** Unique database UUID of the dashboard. */
  id: string;
  /** UUID of the user who owns the dashboard. */
  owner_id: string;
  /** Effective permission level for the caller (\'OWNER\', \'EDIT\', or \'VIEW\'). */
  permission_level?: string;
  /** Ordered widgets configured on the dashboard. */
  widgets?: WidgetResponse[];
}
