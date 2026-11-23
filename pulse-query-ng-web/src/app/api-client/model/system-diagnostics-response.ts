/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { SystemHealthResponse } from './system-health-response';
import { EnvironmentChecksSchema } from './environment-checks-schema';
import { TroubleshootingStep } from './troubleshooting-step';

/**
 * Schema for comprehensive system diagnostics and troubleshooting guides.
 */
export interface SystemDiagnosticsResponse {
  /** Current system health summary. */
  health: SystemHealthResponse;
  /** Strongly typed runtime environment diagnostic checks. */
  environment_checks?: EnvironmentChecksSchema;
  /** Curated troubleshooting steps. */
  troubleshooting_guides?: TroubleshootingStep[];
}
