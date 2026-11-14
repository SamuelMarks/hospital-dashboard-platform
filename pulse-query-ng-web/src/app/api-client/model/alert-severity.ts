/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */
export {};

/**
 * Severity classification constants for bed occupancy alerts.
 */
export const AlertSeverity = {
  /** Informational severity level. */
  Info: 'INFO',
  /** Warning severity level. */
  Warning: 'WARNING',
  /** Critical severity level. */
  Critical: 'CRITICAL',
} as const;

/**
 * Union type of supported bed occupancy alert severity strings.
 */
export type AlertSeverity = (typeof AlertSeverity)[keyof typeof AlertSeverity];
