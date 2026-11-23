/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { OptimizationUseCase } from './optimization-use-case';

/**
 * Request payload for executing a deterministic Quick Action (`patient_days_by_unit`, etc.).
 */
export interface QuickActionExecutionRequest {
  /** Target hospital institution profile ID. */
  institution_id?: string;
  /** Active optimization use case. */
  use_case?: OptimizationUseCase;
  /** Serialized `unit_filter` field (`string`) of `QuickActionExecutionRequest`. */
  unit_filter?: string | null;
  /** Serialized `service_filter` field (`string`) of `QuickActionExecutionRequest`. */
  service_filter?: string | null;
}
