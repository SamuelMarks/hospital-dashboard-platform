/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Generated OpenAPI model `OptimizationUseCase`.
 */
export const OptimizationUseCase = {
  /** Enumerated value `'service_unit'`. */
  ServiceUnit: 'service_unit',
  /** Enumerated value `'surgical_scheduling'`. */
  SurgicalScheduling: 'surgical_scheduling',
  /** Enumerated value `'staffing_optimization'`. */
  StaffingOptimization: 'staffing_optimization',
} as const;

/**
 * Union type of supported `OptimizationUseCase` literal values.
 */
export type OptimizationUseCase = (typeof OptimizationUseCase)[keyof typeof OptimizationUseCase];
