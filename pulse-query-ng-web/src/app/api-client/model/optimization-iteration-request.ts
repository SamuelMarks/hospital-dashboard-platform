/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { QuickActionType } from './quick-action-type';
import { ServiceUnitConstraint } from './service-unit-constraint';
import { StaffingConstraint } from './staffing-constraint';
import { SurgicalScheduleConstraint } from './surgical-schedule-constraint';

/**
 * Request payload for submitting a conversational prompt or constraint update in an active session.
 */
export interface OptimizationIterationRequest {
  /** Natural-language instruction from the hospital decision maker. */
  prompt: string;
  /** Serialized `quick_action_id` field (`QuickActionType`) of `OptimizationIterationRequest`. */
  quick_action_id?: QuickActionType | null;
  /** Selected LLM or LiteRT model identifier. */
  model_id?: string;
  /** Serialized `service_constraints` field (`ServiceUnitConstraint[]`) of `OptimizationIterationRequest`. */
  service_constraints?: ServiceUnitConstraint[] | null;
  /** Serialized `surgical_constraints` field (`SurgicalScheduleConstraint[]`) of `OptimizationIterationRequest`. */
  surgical_constraints?: SurgicalScheduleConstraint[] | null;
  /** Serialized `staffing_constraints` field (`StaffingConstraint[]`) of `OptimizationIterationRequest`. */
  staffing_constraints?: StaffingConstraint[] | null;
  /** If true, clears prior session constraints before applying the new turn. */
  reset_constraints?: boolean;
}
