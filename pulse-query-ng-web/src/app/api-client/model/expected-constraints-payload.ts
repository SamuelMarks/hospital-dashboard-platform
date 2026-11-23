/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ServiceUnitConstraint } from './service-unit-constraint';
import { StaffingConstraint } from './staffing-constraint';
import { SurgicalScheduleConstraint } from './surgical-schedule-constraint';

/**
 * Gold-standard extracted optimization constraint bundle across all three clinical use cases.
 */
export interface ExpectedConstraintsPayload {
  /** Expected Use Case 1 service-unit assignment constraints. */
  service_constraints?: ServiceUnitConstraint[];
  /** Expected Use Case 2 surgical scheduling constraints. */
  surgical_constraints?: SurgicalScheduleConstraint[];
  /** Expected Use Case 3 clinician staffing constraints. */
  staffing_constraints?: StaffingConstraint[];
}
