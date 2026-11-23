/**
 * @fileoverview Shared TypeScript interfaces, union types, and constants for SQL-to-visualization
 * compatibility validation across dashboard charts, tables, and scalar/KPI cards.
 */

import { AxisInferenceConfig } from './viz-axis-inference.utils';

/**
 * Canonical visualization identifiers supported across the web and mobile clients.
 */
export type CanonicalVisualizationType =
  'table' | 'metric' | 'scalar' | 'bar_chart' | 'line_chart' | 'pie_chart' | 'heatmap' | 'markdown';

/**
 * Normalized visualization identifier including `'unknown'` for unrecognized legacy strings.
 */
export type NormalizedVisualizationType = CanonicalVisualizationType | 'unknown';

/**
 * Machine-readable error codes describing why a SQL query or dataset is incompatible
 * with a target visualization representation.
 */
export type VizIncompatibilityCode =
  | 'EMPTY_SQL_QUERY'
  | 'SINGLE_SCALAR_SQL_FOR_MULTI_AXIS_VIZ'
  | 'INCOMPATIBLE_TOO_FEW_COLUMNS'
  | 'INCOMPATIBLE_MISSING_AXIS_COLUMN'
  | 'INCOMPATIBLE_NON_NUMERIC_VALUES'
  | 'INCOMPATIBLE_NON_NUMERIC_Y_AXIS'
  | 'INCOMPATIBLE_NEGATIVE_VALUES_FOR_PIE'
  | 'INCOMPATIBLE_ZERO_TOTAL_FOR_PIE'
  | 'INCOMPATIBLE_SINGLE_ROW_FOR_LINE'
  | 'INCOMPATIBLE_HEATMAP_DIMENSIONS'
  | 'INCOMPATIBLE_NON_NUMERIC_SCALAR'
  | 'INCOMPATIBLE_SQL_FOR_MARKDOWN'
  | 'UNKNOWN_VISUALIZATION_TYPE';

/**
 * Machine-readable non-blocking usability warning codes for SQL-to-visualization pairings.
 */
export type VizWarningCode =
  | 'WARNING_HIGH_CARDINALITY_PIE'
  | 'WARNING_MULTI_ROW_TRUNCATED_TO_SCALAR'
  | 'WARNING_MULTI_ROW_TRUNCATED_TO_METRIC'
  | 'WARNING_NON_NUMERIC_THRESHOLD_METRIC';

/**
 * Non-blocking usability warning emitted when a visualization is renderable
 * but may truncate or crowd the underlying SQL dataset.
 */
export interface VisualizationCompatibilityWarning {
  /** Machine-readable warning code. */
  code: VizWarningCode;
  /** Localized human-readable warning message. */
  message: string;
}

/**
 * Optional configuration inspected during visualization compatibility validation.
 */
export interface VizValidationConfig extends AxisInferenceConfig {
  /** Optional numeric alert thresholds configured on metric or table widgets. */
  thresholds?: {
    warning?: number;
    critical?: number;
  };
}

/**
 * Structured result returned by `validateVisualizationCompatibility` and `validateSqlQueryForVisualization`.
 */
export interface VisualizationCompatibilityResult {
  /** Whether the dataset or SQL query can be validly represented by the target visualization. */
  compatible: boolean;
  /** Canonical normalized visualization type. */
  normalizedViz: NormalizedVisualizationType;
  /** Machine-readable incompatibility reason code when `compatible` is `false`. */
  code?: VizIncompatibilityCode;
  /** Localized explanation of why the visualization is not applicable when `compatible` is `false`. */
  reason?: string;
  /** Ordered list of alternative visualizations that are applicable to the dataset. */
  suggestedVisualizations: CanonicalVisualizationType[];
  /** Non-blocking usability warnings when `compatible` is `true`. */
  warnings: VisualizationCompatibilityWarning[];
}

/**
 * Ordered list of all SQL-applicable canonical visualization types.
 */
export const SQL_APPLICABLE_VISUALIZATIONS: readonly CanonicalVisualizationType[] = [
  'table',
  'metric',
  'scalar',
  'bar_chart',
  'line_chart',
  'pie_chart',
  'heatmap',
];
