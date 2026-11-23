/**
 * @fileoverview Canonical visualization type normalization and SQL-to-visualization
 * applicability validation engine (`viz-compatibility.utils.ts`).
 *
 * Composes focused per-chart validators (`viz-bar-line.validator.ts`, `viz-pie.validator.ts`,
 * `viz-heatmap.validator.ts`, `viz-scalar.validator.ts`) to enforce structural compatibility
 * between SQL query result schemas and dashboard visualizations.
 */

import { toFiniteNumber } from './viz-axis-inference.utils';
import { validateBarCompatibility, validateLineCompatibility } from './viz-bar-line.validator';
import {
  CanonicalVisualizationType,
  NormalizedVisualizationType,
  SQL_APPLICABLE_VISUALIZATIONS,
  VisualizationCompatibilityResult,
  VisualizationCompatibilityWarning,
  VizIncompatibilityCode,
  VizValidationConfig,
  VizWarningCode,
} from './viz-compatibility.types';
import { validateHeatmapCompatibility } from './viz-heatmap.validator';
import { validatePieCompatibility } from './viz-pie.validator';
import { validateMetricCompatibility, validateScalarCompatibility } from './viz-scalar.validator';
import { TableDataSet } from './viz-table/viz-table.component';

export {
  SQL_APPLICABLE_VISUALIZATIONS,
  toFiniteNumber,
  validateBarCompatibility,
  validateHeatmapCompatibility,
  validateLineCompatibility,
  validateMetricCompatibility,
  validatePieCompatibility,
  validateScalarCompatibility,
};
export type {
  CanonicalVisualizationType,
  NormalizedVisualizationType,
  VisualizationCompatibilityResult,
  VisualizationCompatibilityWarning,
  VizIncompatibilityCode,
  VizValidationConfig,
  VizWarningCode,
};

/**
 * Normalizes a raw visualization wire string and optional widget source type
 * into a canonical `NormalizedVisualizationType`.
 *
 * @param rawViz - Raw visualization string stored on the widget (e.g. `'pie'`, `'pie_chart'`, `'line_graph'`).
 * @param widgetType - Optional widget source type (`'SQL'`, `'HTTP'`, `'TEXT'`, `'TEMPLATE'`).
 * @returns Canonical visualization identifier or `'unknown'`.
 */
export function normalizeVisualizationType(
  rawViz: string | null | undefined,
  widgetType?: string | null,
): NormalizedVisualizationType {
  if (typeof widgetType === 'string' && widgetType.trim().toUpperCase() === 'TEXT') {
    return 'markdown';
  }
  const cleaned = typeof rawViz === 'string' ? rawViz.trim().toLowerCase() : '';
  if (!cleaned || cleaned === 'table' || cleaned === 'grid') {
    return 'table';
  }
  if (cleaned === 'metric' || cleaned === 'kpi') {
    return 'metric';
  }
  if (cleaned === 'scalar' || cleaned === 'gauge') {
    return 'scalar';
  }
  if (cleaned === 'bar_chart' || cleaned === 'barchart' || cleaned === 'bar') {
    return 'bar_chart';
  }
  if (
    cleaned === 'line_chart' ||
    cleaned === 'line_graph' ||
    cleaned === 'linechart' ||
    cleaned === 'line'
  ) {
    return 'line_chart';
  }
  if (cleaned === 'pie_chart' || cleaned === 'pie' || cleaned === 'donut') {
    return 'pie_chart';
  }
  if (cleaned === 'heatmap' || cleaned === 'matrix') {
    return 'heatmap';
  }
  if (cleaned === 'markdown' || cleaned === 'text' || cleaned === 'note') {
    return 'markdown';
  }
  return 'unknown';
}

/**
 * Performs a static structural pre-check of a raw SQL query string against a target visualization
 * prior to or independent of query execution.
 *
 * @param sql - Raw SQL query string.
 * @param rawViz - Target visualization identifier.
 * @returns Structured `VisualizationCompatibilityResult`.
 */
export function validateSqlQueryForVisualization(
  sql: string | null | undefined,
  rawViz: string | null | undefined,
): VisualizationCompatibilityResult {
  const normalizedViz = normalizeVisualizationType(rawViz, 'SQL');
  if (normalizedViz === 'unknown') {
    return {
      compatible: false,
      normalizedViz,
      code: 'UNKNOWN_VISUALIZATION_TYPE',
      reason: $localize`:@@msg_unsupported_visualization_type_179af3:Unsupported visualization type "${String(rawViz)}".`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }
  if (normalizedViz === 'markdown') {
    return {
      compatible: false,
      normalizedViz,
      code: 'INCOMPATIBLE_SQL_FOR_MARKDOWN',
      reason: $localize`:@@msg_markdown_visualization_is_only_applicable_4fb038:Markdown visualization is only applicable to static text widgets, not SQL queries.`,
      suggestedVisualizations: ['table', 'metric'],
      warnings: [],
    };
  }

  const trimmedSql = typeof sql === 'string' ? sql.trim() : '';
  if (!trimmedSql) {
    return {
      compatible: false,
      normalizedViz,
      code: 'EMPTY_SQL_QUERY',
      reason: $localize`:@@msg_sql_query_cannot_be_empty_9263b4:SQL query cannot be empty.`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }

  const multiAxisVisualizations: readonly CanonicalVisualizationType[] = [
    'pie_chart',
    'bar_chart',
    'line_chart',
    'heatmap',
  ];
  if (multiAxisVisualizations.includes(normalizedViz) && isSingleScalarAggregateSql(trimmedSql)) {
    return {
      compatible: false,
      normalizedViz,
      code: 'SINGLE_SCALAR_SQL_FOR_MULTI_AXIS_VIZ',
      reason: $localize`:@@msg_this_sql_query_returns_a_d81467:This SQL query returns a single scalar aggregate with 1 column and no GROUP BY clause, which is not applicable to ${formatVizLabel(normalizedViz)}.`,
      suggestedVisualizations: ['metric', 'scalar', 'table'],
      warnings: [],
    };
  }

  return {
    compatible: true,
    normalizedViz,
    suggestedVisualizations: [normalizedViz],
    warnings: [],
  };
}

/**
 * Heuristically detects whether a SQL query is a single-column scalar aggregate
 * (`SELECT COUNT(*) FROM table` without commas, `SELECT *`, or `GROUP BY`).
 *
 * @param sql - Non-empty trimmed SQL query string.
 * @returns True if the query projects a single scalar expression without grouping.
 */
function isSingleScalarAggregateSql(sql: string): boolean {
  const normalized = sql.replace(/\s+/g, ' ').trim();
  if (/\bgroup\s+by\b/i.test(normalized) || /\bwith\b/i.test(normalized)) {
    return false;
  }
  const selectMatch = /^select\s+(.+?)\s+from\s+/i.exec(normalized);
  if (!selectMatch) {
    return false;
  }
  const projection = String(selectMatch[1]).trim();
  if (projection === '*' || projection.endsWith('.*')) {
    return false;
  }
  const withoutParens = projection.replace(/\([^()]*\)/g, '');
  if (withoutParens.includes(',')) {
    return false;
  }
  return /\b(count|sum|avg|min|max|round|coalesce)\s*\(/i.test(projection);
}

/**
 * Formats a canonical visualization type into a localized human-readable label.
 *
 * @param viz - Canonical visualization identifier.
 * @returns Localized display name.
 */
export function formatVizLabel(viz: CanonicalVisualizationType): string {
  switch (viz) {
    case 'pie_chart':
      return $localize`:@@msg_pie_chart_265bda:Pie Chart`;
    case 'bar_chart':
      return $localize`:@@msg_bar_chart_828394:Bar Chart`;
    case 'line_chart':
      return $localize`:@@msg_line_chart_d2c362:Line Chart`;
    case 'heatmap':
      return $localize`:@@msg_heatmap_fe1e49:Heatmap`;
    case 'scalar':
      return $localize`:@@msg_scalar_gauge_14cc9b:Scalar Gauge`;
    case 'metric':
      return $localize`:@@msg_metric_card_f0dfa2:Metric Card`;
    case 'markdown':
      return $localize`:@@msg_markdown_cd9b7b:Markdown`;
    case 'table':
      return $localize`:@@msg_table_0f7ffb:Table`;
  }
}

/**
 * Validates whether an executed SQL `TableDataSet` and optional axis configuration
 * are applicable to the requested visualization representation.
 *
 * @param rawViz - Requested visualization type string.
 * @param dataSet - Executed tabular dataset (`columns` and `data` rows).
 * @param config - Optional chart/metric configuration (`xKey`, `yKey`, `thresholds`).
 * @param widgetType - Optional widget source type (`'SQL'`, `'HTTP'`, `'TEXT'`, `'TEMPLATE'`).
 * @returns Structured `VisualizationCompatibilityResult`.
 */
export function validateVisualizationCompatibility(
  rawViz: string | null | undefined,
  dataSet: TableDataSet | null | undefined,
  config?: VizValidationConfig | null,
  widgetType?: string | null,
): VisualizationCompatibilityResult {
  const normalizedViz = normalizeVisualizationType(rawViz, widgetType);

  if (normalizedViz === 'unknown') {
    return {
      compatible: false,
      normalizedViz,
      code: 'UNKNOWN_VISUALIZATION_TYPE',
      reason: $localize`:@@msg_unsupported_visualization_type_179af3:Unsupported visualization type "${String(rawViz)}".`,
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }

  const upperWidgetType = typeof widgetType === 'string' ? widgetType.trim().toUpperCase() : 'SQL';
  if (upperWidgetType === 'TEXT') {
    return {
      compatible: true,
      normalizedViz: 'markdown',
      suggestedVisualizations: ['markdown'],
      warnings: [],
    };
  }

  if (normalizedViz === 'markdown') {
    return {
      compatible: false,
      normalizedViz,
      code: 'INCOMPATIBLE_SQL_FOR_MARKDOWN',
      reason: $localize`:@@msg_markdown_visualization_is_not_applicable_8af667:Markdown visualization is not applicable to SQL query results.`,
      suggestedVisualizations: ['table', 'metric'],
      warnings: [],
    };
  }

  const cols = dataSet?.columns ?? [];
  const rows = dataSet?.data ?? [];

  if (cols.length === 0) {
    return {
      compatible: true,
      normalizedViz,
      suggestedVisualizations: [normalizedViz],
      warnings: [],
    };
  }

  if (
    normalizedViz === 'pie_chart' ||
    normalizedViz === 'bar_chart' ||
    normalizedViz === 'line_chart' ||
    normalizedViz === 'heatmap'
  ) {
    if (config?.xKey && !cols.includes(config.xKey)) {
      return {
        compatible: false,
        normalizedViz,
        code: 'INCOMPATIBLE_MISSING_AXIS_COLUMN',
        reason: $localize`:@@msg_configured_x_axis_label_column_9c4b75:Configured X-axis/label column "${config.xKey}" is not present in the SQL query result columns (${cols.join(', ')}).`,
        suggestedVisualizations: ['table'],
        warnings: [],
      };
    }
    if (config?.yKey && !cols.includes(config.yKey)) {
      return {
        compatible: false,
        normalizedViz,
        code: 'INCOMPATIBLE_MISSING_AXIS_COLUMN',
        reason: $localize`:@@msg_configured_y_axis_value_column_6e12aa:Configured Y-axis/value column "${config.yKey}" is not present in the SQL query result columns (${cols.join(', ')}).`,
        suggestedVisualizations: ['table'],
        warnings: [],
      };
    }
  }

  switch (normalizedViz) {
    case 'pie_chart':
      return validatePieCompatibility(cols, rows, config);
    case 'bar_chart':
      return validateBarCompatibility(cols, rows, config);
    case 'line_chart':
      return validateLineCompatibility(cols, rows, config);
    case 'heatmap':
      return validateHeatmapCompatibility(cols, rows, config);
    case 'scalar':
      return validateScalarCompatibility(cols, rows);
    case 'metric':
      return validateMetricCompatibility(cols, rows, config);
    case 'table':
      return {
        compatible: true,
        normalizedViz: 'table',
        suggestedVisualizations: ['table'],
        warnings: [],
      };
  }
}

/**
 * Computes the list of all canonical SQL visualizations that are compatible with the given `TableDataSet`.
 *
 * @param dataSet - Executed SQL dataset to evaluate.
 * @param config - Optional axis mapping configuration.
 * @returns Array of compatible `CanonicalVisualizationType` identifiers.
 */
export function getCompatibleVisualizationsForDataSet(
  dataSet: TableDataSet | null | undefined,
  config?: VizValidationConfig | null,
): CanonicalVisualizationType[] {
  return SQL_APPLICABLE_VISUALIZATIONS.filter(
    (viz) => validateVisualizationCompatibility(viz, dataSet, config, 'SQL').compatible,
  );
}
