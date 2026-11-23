/**
 * @fileoverview Single-responsibility compatibility validator for `pie_chart` visualizations
 * against tabular SQL query results.
 */

import { inferPieSliceKeys, toFiniteNumber } from './viz-axis-inference.utils';
import {
  VisualizationCompatibilityResult,
  VisualizationCompatibilityWarning,
  VizValidationConfig,
} from './viz-compatibility.types';

/**
 * Validates dataset applicability for `pie_chart` (requires >= 2 columns, numeric values,
 * non-negative numbers, and total > 0).
 *
 * @param cols - Dataset column names.
 * @param rows - Dataset row records.
 * @param config - Optional axis mapping configuration.
 * @returns Compatibility result for `pie_chart`.
 */
export function validatePieCompatibility(
  cols: readonly string[],
  rows: readonly Record<string, unknown>[],
  config?: VizValidationConfig | null,
): VisualizationCompatibilityResult {
  if (cols.length < 2) {
    return {
      compatible: false,
      normalizedViz: 'pie_chart',
      code: 'INCOMPATIBLE_TOO_FEW_COLUMNS',
      reason: $localize`:@@msg_pie_chart_requires_at_least_004b0b:Pie Chart requires at least 2 columns (a category label column and a numeric size column), but the SQL query returned ${cols.length} column.`,
      suggestedVisualizations: ['metric', 'scalar', 'table'],
      warnings: [],
    };
  }

  const firstRow = rows[0];
  if (!firstRow) {
    return {
      compatible: true,
      normalizedViz: 'pie_chart',
      suggestedVisualizations: ['pie_chart', 'table'],
      warnings: [],
    };
  }

  const { valueKey } = inferPieSliceKeys(cols, firstRow, config ?? undefined);
  const numericValues: number[] = [];
  for (const row of rows) {
    const num = toFiniteNumber(row[valueKey]);
    if (num !== null) {
      numericValues.push(num);
    }
  }

  if (numericValues.length === 0) {
    return {
      compatible: false,
      normalizedViz: 'pie_chart',
      code: 'INCOMPATIBLE_NON_NUMERIC_VALUES',
      reason: $localize`:@@msg_pie_chart_requires_numeric_slice_f0c7dc:Pie Chart requires numeric slice values, but column "${valueKey}" contains only non-numeric values.`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }

  if (numericValues.some((v) => v < 0)) {
    return {
      compatible: false,
      normalizedViz: 'pie_chart',
      code: 'INCOMPATIBLE_NEGATIVE_VALUES_FOR_PIE',
      reason: $localize`:@@msg_pie_chart_cannot_represent_negative_54efcd:Pie Chart cannot represent negative values found in column "${valueKey}". Use a Bar Chart or Table for signed metrics.`,
      suggestedVisualizations: ['bar_chart', 'table'],
      warnings: [],
    };
  }

  const total = numericValues.reduce((acc, v) => acc + v, 0);
  if (total <= 0) {
    return {
      compatible: false,
      normalizedViz: 'pie_chart',
      code: 'INCOMPATIBLE_ZERO_TOTAL_FOR_PIE',
      reason: $localize`:@@msg_pie_chart_requires_a_positive_e3f262:Pie Chart requires a positive total sum across slices, but column "${valueKey}" sums to 0.`,
      suggestedVisualizations: ['table', 'bar_chart'],
      warnings: [],
    };
  }

  const warnings: VisualizationCompatibilityWarning[] = [];
  if (rows.length > 25) {
    warnings.push({
      code: 'WARNING_HIGH_CARDINALITY_PIE',
      message: $localize`:@@msg_query_returned_8245db:Query returned ${rows.length} rows; Pie Charts are hardest to read above 25 slices. Consider a Bar Chart, Table, or SQL LIMIT.`,
    });
  }

  return {
    compatible: true,
    normalizedViz: 'pie_chart',
    suggestedVisualizations: ['pie_chart', 'bar_chart', 'table'],
    warnings,
  };
}
