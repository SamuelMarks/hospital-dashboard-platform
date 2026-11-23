/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for a copyable troubleshooting remediation step.
 */
export interface TroubleshootingStep {
  /** Step title or action description. */
  title: string;
  /** Serialized `command` field (`string`) of `TroubleshootingStep`. */
  command?: string | null;
  /** Contextual explanation for why this step resolves the issue. */
  description: string;
}
