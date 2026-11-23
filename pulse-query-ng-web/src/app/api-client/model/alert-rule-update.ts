/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { AlertSeverity } from './alert-severity';

/**
 * Payload for updating an existing clinical alert rule with partial attributes.
 */
export interface AlertRuleUpdate {
  /** Serialized `unit_category` field (`string`) of `AlertRuleUpdate`. */
  unit_category?: string | null;
  /** Serialized `threshold_percentage` field (`number`) of `AlertRuleUpdate`. */
  threshold_percentage?: number | null;
  /** Serialized `severity` field (`AlertSeverity`) of `AlertRuleUpdate`. */
  severity?: AlertSeverity | null;
  /** Serialized `is_active` field (`boolean`) of `AlertRuleUpdate`. */
  is_active?: boolean | null;
}
