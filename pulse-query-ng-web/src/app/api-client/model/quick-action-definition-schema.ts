/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { QuickActionType } from './quick-action-type';
import { OptimizationUseCase } from './optimization-use-case';

/**
 * Metadata describing a one-click Quick Action button in the Hospital Optimization Workspace.
 */
export interface QuickActionDefinitionSchema {
  /** Canonical Quick Action identifier. */
  action_id: QuickActionType;
  /** Localized display label shown on the Quick Action button. */
  label: string;
  /** Material icon identifier associated with the Quick Action. */
  icon: string;
  /** Localized explanation of the analysis or optimization performed. */
  description: string;
  /** Associated clinical optimization use case. */
  use_case: OptimizationUseCase;
  /** Default natural-language prompt executed by this action. */
  default_prompt: string;
}
