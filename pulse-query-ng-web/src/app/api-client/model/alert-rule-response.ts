/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { AlertSeverity } from './alert-severity';

/**
 * Response model representing a persisted clinical alert rule.
 */
export interface AlertRuleResponse {
  /** Target hospital unit or department category. */
  unit_category: string;
  /** Bed occupancy trigger percentage (1.0-100.0). */
  threshold_percentage: number;
  /** Alert severity classification. */
  severity?: AlertSeverity;
  /** Whether the alert rule is actively evaluated. */
  is_active?: boolean;
  /** Unique database UUID of the alert rule. */
  id: string;
  /** UTC timestamp when the alert rule was registered. */
  created_at: string;
}
