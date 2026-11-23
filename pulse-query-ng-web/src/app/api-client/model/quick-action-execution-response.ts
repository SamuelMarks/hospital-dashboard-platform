/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { SqlScalar } from './sql-scalar';
import { QuickActionType } from './quick-action-type';
import { OptimizationSolutionPayload } from './optimization-solution-payload';

/**
 * Response returned when a user clicks one of the Quick Action buttons in the workspace.
 */
export interface QuickActionExecutionResponse {
  /** Executed Quick Action identifier. */
  action_id: QuickActionType;
  /** Localized human-readable report title. */
  title: string;
  /** Clinical narrative explaining the table or MPAX output. */
  summary_markdown: string;
  /** Ordered column headers for tabular display. */
  columns: string[];
  /** Tabular rows computed from DuckDB census data or MPAX. */
  rows: Record<string, SqlScalar>[];
  /** Serialized `optimization_solution` field (`OptimizationSolutionPayload`) of `QuickActionExecutionResponse`. */
  optimization_solution?: OptimizationSolutionPayload | null;
}
