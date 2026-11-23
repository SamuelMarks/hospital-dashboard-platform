/**
 * @fileoverview Single-responsibility compatibility validators for `scalar` (gauge) and `metric`
 * (KPI card) visualizations against tabular SQL query results.
 */

import { toFiniteNumber } from './viz-axis-inference.utils';
import {
  VisualizationCompatibilityResult,
  VisualizationCompatibilityWarning,
  VizValidationConfig,
} from './viz-compatibility.types';

/**
 * Validates dataset applicability for `scalar` (requires at least one numeric column in row 0).
 *
 * @param cols - Dataset column names.
 * @param rows - Dataset row records.
 * @returns Compatibility result for `scalar`.
 */
export function validateScalarCompatibility(
  cols: readonly string[],
  rows: readonly Record<string, unknown>[],
): VisualizationCompatibilityResult {
  const firstRow = rows[0];
  if (!firstRow) {
    return {
      compatible: true,
      normalizedViz: 'scalar',
      suggestedVisualizations: ['scalar', 'table'],
      warnings: [],
    };
  }

  const hasNumericCell = Object.keys(firstRow).some((k) => toFiniteNumber(firstRow[k]) !== null);
  if (!hasNumericCell) {
    return {
      compatible: false,
      normalizedViz: 'scalar',
      code: 'INCOMPATIBLE_NON_NUMERIC_SCALAR',
      reason: $localize`:@@msg_scalar_gauge_requires_a_numeric_b77df0:Scalar Gauge requires a numeric value in the query result, but the returned columns (${cols.join(', ')}) contain only non-numeric text.`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }

  const warnings: VisualizationCompatibilityWarning[] = [];
  if (rows.length > 1 || cols.length > 2) {
    warnings.push({
      code: 'WARNING_MULTI_ROW_TRUNCATED_TO_SCALAR',
      message: $localize`:@@msg_query_returned_ef8402:Query returned ${rows.length} row(s) and ${cols.length} column(s); Scalar Gauge displays only the first numeric metric from row 1.`,
    });
  }

  return {
    compatible: true,
    normalizedViz: 'scalar',
    suggestedVisualizations: ['scalar', 'metric', 'table'],
    warnings,
  };
}

/**
 * Validates dataset applicability for `metric` (KPI card).
 *
 * @param cols - Dataset column names.
 * @param rows - Dataset row records.
 * @param config - Optional metric threshold configuration.
 * @returns Compatibility result for `metric`.
 */
export function validateMetricCompatibility(
  cols: readonly string[],
  rows: readonly Record<string, unknown>[],
  config?: VizValidationConfig | null,
): VisualizationCompatibilityResult {
  const warnings: VisualizationCompatibilityWarning[] = [];
  const firstRow = rows[0];

  if (firstRow) {
    const primaryKey = String(cols[0]);
    const primaryVal = firstRow[primaryKey];
    const hasThresholds =
      config?.thresholds &&
      (config.thresholds.warning !== undefined || config.thresholds.critical !== undefined);
    if (hasThresholds && toFiniteNumber(primaryVal) === null) {
      warnings.push({
        code: 'WARNING_NON_NUMERIC_THRESHOLD_METRIC',
        message: $localize`:@@msg_warning_critical_thresholds_are_configured_80c4a5:Warning/critical thresholds are configured, but primary column "${primaryKey}" is non-numeric.`,
      });
    }
  }

  if (rows.length > 1) {
    warnings.push({
      code: 'WARNING_MULTI_ROW_TRUNCATED_TO_METRIC',
      message: $localize`:@@msg_query_returned_24a85e:Query returned ${rows.length} rows; Metric Card displays only the first row.`,
    });
  }

  return {
    compatible: true,
    normalizedViz: 'metric',
    suggestedVisualizations: ['metric', 'table'],
    warnings,
  };
}
