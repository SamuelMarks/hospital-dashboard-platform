/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Severity classification for bed occupancy alerts.
 */
export const AlertSeverity = {
  /** Enumerated value `'INFO'`. */
  Info: 'INFO',
  /** Enumerated value `'WARNING'`. */
  Warning: 'WARNING',
  /** Enumerated value `'CRITICAL'`. */
  Critical: 'CRITICAL',
} as const;

/**
 * Union type of supported `AlertSeverity` literal values.
 */
export type AlertSeverity = (typeof AlertSeverity)[keyof typeof AlertSeverity];
