/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Generated OpenAPI model `QuickActionType`.
 */
export const QuickActionType = {
  /** Enumerated value `'patient_days_by_unit'`. */
  PatientDaysByUnit: 'patient_days_by_unit',
  /** Enumerated value `'patient_days_by_service'`. */
  PatientDaysByService: 'patient_days_by_service',
  /** Enumerated value `'combined_analysis'`. */
  CombinedAnalysis: 'combined_analysis',
  /** Enumerated value `'summary_statistics'`. */
  SummaryStatistics: 'summary_statistics',
  /** Enumerated value `'optimize_service_units'`. */
  OptimizeServiceUnits: 'optimize_service_units',
  /** Enumerated value `'smooth_surgical_schedule'`. */
  SmoothSurgicalSchedule: 'smooth_surgical_schedule',
  /** Enumerated value `'optimize_nurse_staffing'`. */
  OptimizeNurseStaffing: 'optimize_nurse_staffing',
} as const;

/**
 * Union type of supported `QuickActionType` literal values.
 */
export type QuickActionType = (typeof QuickActionType)[keyof typeof QuickActionType];
