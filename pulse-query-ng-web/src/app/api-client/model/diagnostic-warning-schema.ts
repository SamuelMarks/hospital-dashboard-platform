/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for diagnostic warning items.
 */
export interface DiagnosticWarningSchema {
  /** Unique code identifying the warning category. */
  code: string;
  /** Human-readable warning message. */
  message: string;
  /** Severity classification (e.g., info, warning, critical). */
  severity: string;
  /** Recommended troubleshooting action. */
  remediation: string;
  /** ISO timestamp when warning was recorded. */
  timestamp: string;
}
