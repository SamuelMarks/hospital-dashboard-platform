/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { InstitutionProfileSchema } from './institution-profile-schema';
import { OptimizationSolutionPayload } from './optimization-solution-payload';
import { TpuOperationalCostEstimate } from './tpu-operational-cost-estimate';

/**
 * Response returned after screening, calibrating, and solving a custom non-PHI hospital census upload.
 */
export interface CustomCensusCalibrationResponse {
  /** Calibrated hospital display name. */
  hospital_name: string;
  /** True confirming automated non-PHI column and pattern screening succeeded. */
  zero_phi_screen_passed?: boolean;
  /** Derived non-PHI hospital institution profile. */
  derived_profile: InstitutionProfileSchema;
  /** Frobenius norm of the JAX LoRA calibration update computed on local priors. */
  lora_adapter_norm: number;
  /** Annual discrete data-point and TPU spot-cost summary. */
  footprint_estimate: TpuOperationalCostEstimate;
  /** Solved JAX/MPAX service-unit bed allocation on the custom dataset. */
  solution: OptimizationSolutionPayload;
}
