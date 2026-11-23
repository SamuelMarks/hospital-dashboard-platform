/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { AlertSeverity } from './alert-severity';

/**
 * Payload for creating a new clinical alert rule.
 */
export interface AlertRuleCreate {
  /** Target hospital unit or department category. */
  unit_category: string;
  /** Bed occupancy trigger percentage (1.0-100.0). */
  threshold_percentage: number;
  /** Alert severity classification. */
  severity?: AlertSeverity;
  /** Whether the alert rule is actively evaluated. */
  is_active?: boolean;
}
