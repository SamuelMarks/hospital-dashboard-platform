/**
 * @fileoverview Single-responsibility compatibility validator for `heatmap` visualizations
 * against 3+ column tabular SQL query results.
 */

import { toFiniteNumber } from './viz-axis-inference.utils';
import {
  CanonicalVisualizationType,
  VisualizationCompatibilityResult,
  VizValidationConfig,
} from './viz-compatibility.types';

/**
 * Validates dataset applicability for `heatmap` (requires >= 3 columns: Y category, X category,
 * and a numeric intensity column).
 *
 * @param cols - Dataset column names.
 * @param rows - Dataset row records.
 * @param config - Optional axis mapping configuration.
 * @returns Compatibility result for `heatmap`.
 */
export function validateHeatmapCompatibility(
  cols: readonly string[],
  rows: readonly Record<string, unknown>[],
  config?: VizValidationConfig | null,
): VisualizationCompatibilityResult {
  if (cols.length < 3) {
    const fallbackSuggestions: CanonicalVisualizationType[] =
      cols.length === 2 ? ['bar_chart', 'pie_chart', 'table'] : ['metric', 'scalar', 'table'];
    return {
      compatible: false,
      normalizedViz: 'heatmap',
      code: 'INCOMPATIBLE_HEATMAP_DIMENSIONS',
      reason: $localize`:@@msg_heatmap_requires_at_least_3_834db0:Heatmap requires at least 3 columns (Y-axis category, X-axis bucket, and numeric intensity), but the SQL query returned ${cols.length} column(s).`,
      suggestedVisualizations: fallbackSuggestions,
      warnings: [],
    };
  }

  if (rows.length === 0) {
    return {
      compatible: true,
      normalizedViz: 'heatmap',
      suggestedVisualizations: ['heatmap', 'table'],
      warnings: [],
    };
  }

  const valKey =
    (config?.yKey && cols.includes(config.yKey) ? config.yKey : undefined) ||
    cols.find((c) => c.toLowerCase() === 'net_bottleneck') ||
    String(cols.length > 3 ? cols[cols.length - 1] : cols[2]);

  const hasNumericIntensity = rows.some((r) => toFiniteNumber(r[valKey]) !== null);
  if (!hasNumericIntensity) {
    return {
      compatible: false,
      normalizedViz: 'heatmap',
      code: 'INCOMPATIBLE_NON_NUMERIC_VALUES',
      reason: $localize`:@@msg_heatmap_requires_numeric_intensity_values_25e092:Heatmap requires numeric intensity values, but column "${valKey}" contains only non-numeric text values.`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }

  return {
    compatible: true,
    normalizedViz: 'heatmap',
    suggestedVisualizations: ['heatmap', 'table'],
    warnings: [],
  };
}
