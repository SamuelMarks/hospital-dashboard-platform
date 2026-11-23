/**
 * @fileoverview Single-responsibility compatibility validators for `bar_chart` and `line_chart`
 * visualizations against tabular SQL query results.
 */

import { inferChartAxisKeys, toFiniteNumber } from './viz-axis-inference.utils';
import { VisualizationCompatibilityResult, VizValidationConfig } from './viz-compatibility.types';

/**
 * Validates dataset applicability for `bar_chart` (requires >= 2 columns and a numeric Y-axis column).
 *
 * @param cols - Dataset column names.
 * @param rows - Dataset row records.
 * @param config - Optional axis mapping configuration.
 * @returns Compatibility result for `bar_chart`.
 */
export function validateBarCompatibility(
  cols: readonly string[],
  rows: readonly Record<string, unknown>[],
  config?: VizValidationConfig | null,
): VisualizationCompatibilityResult {
  if (cols.length < 2) {
    return {
      compatible: false,
      normalizedViz: 'bar_chart',
      code: 'INCOMPATIBLE_TOO_FEW_COLUMNS',
      reason: $localize`:@@msg_bar_chart_requires_at_least_4b33a2:Bar Chart requires at least 2 columns (an X-axis category column and a numeric Y-axis column), but the SQL query returned ${cols.length} column.`,
      suggestedVisualizations: ['metric', 'scalar', 'table'],
      warnings: [],
    };
  }

  const firstRow = rows[0];
  if (!firstRow) {
    return {
      compatible: true,
      normalizedViz: 'bar_chart',
      suggestedVisualizations: ['bar_chart', 'table'],
      warnings: [],
    };
  }

  const { y } = inferChartAxisKeys(cols, firstRow, config ?? undefined);
  const hasNumericY = rows.some((r) => toFiniteNumber(r[y]) !== null);
  if (!hasNumericY) {
    return {
      compatible: false,
      normalizedViz: 'bar_chart',
      code: 'INCOMPATIBLE_NON_NUMERIC_Y_AXIS',
      reason: $localize`:@@msg_bar_chart_requires_a_numeric_8d9483:Bar Chart requires a numeric Y-axis column, but column "${y}" contains only non-numeric text values.`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }

  return {
    compatible: true,
    normalizedViz: 'bar_chart',
    suggestedVisualizations: ['bar_chart', 'line_chart', 'table'],
    warnings: [],
  };
}

/**
 * Validates dataset applicability for `line_chart` (requires >= 2 columns, a numeric Y-axis column,
 * and >= 2 rows to plot a trend line).
 *
 * @param cols - Dataset column names.
 * @param rows - Dataset row records.
 * @param config - Optional axis mapping configuration.
 * @returns Compatibility result for `line_chart`.
 */
export function validateLineCompatibility(
  cols: readonly string[],
  rows: readonly Record<string, unknown>[],
  config?: VizValidationConfig | null,
): VisualizationCompatibilityResult {
  if (cols.length < 2) {
    return {
      compatible: false,
      normalizedViz: 'line_chart',
      code: 'INCOMPATIBLE_TOO_FEW_COLUMNS',
      reason: $localize`:@@msg_line_chart_requires_at_least_7bc573:Line Chart requires at least 2 columns (an X-axis sequence column and a numeric Y-axis column), but the SQL query returned ${cols.length} column.`,
      suggestedVisualizations: ['metric', 'scalar', 'table'],
      warnings: [],
    };
  }

  const firstRow = rows[0];
  if (!firstRow) {
    return {
      compatible: true,
      normalizedViz: 'line_chart',
      suggestedVisualizations: ['line_chart', 'table'],
      warnings: [],
    };
  }

  const { y } = inferChartAxisKeys(cols, firstRow, config ?? undefined);
  const hasNumericY = rows.some((r) => toFiniteNumber(r[y]) !== null);
  if (!hasNumericY) {
    return {
      compatible: false,
      normalizedViz: 'line_chart',
      code: 'INCOMPATIBLE_NON_NUMERIC_Y_AXIS',
      reason: $localize`:@@msg_line_chart_requires_a_numeric_8f6ac0:Line Chart requires a numeric Y-axis column, but column "${y}" contains only non-numeric text values.`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }

  if (rows.length < 2) {
    return {
      compatible: false,
      normalizedViz: 'line_chart',
      code: 'INCOMPATIBLE_SINGLE_ROW_FOR_LINE',
      reason: $localize`:@@msg_line_chart_requires_at_least_1710bb:Line Chart requires at least 2 data rows to plot a trend, but the SQL query returned only 1 row.`,
      suggestedVisualizations: ['metric', 'scalar', 'bar_chart', 'table'],
      warnings: [],
    };
  }

  return {
    compatible: true,
    normalizedViz: 'line_chart',
    suggestedVisualizations: ['line_chart', 'bar_chart', 'table'],
    warnings: [],
  };
}
