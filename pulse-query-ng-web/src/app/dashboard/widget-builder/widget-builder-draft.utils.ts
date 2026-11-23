/**
 * @fileoverview Pure, stateless draft initialization, preview merging, SQL compatibility
 * validation, and `WidgetIn` payload builders for `WidgetBuilderStore`.
 */

import {
  SqlWidgetConfig,
  TemplateResponse,
  WidgetConfig,
  WidgetIn,
  WidgetResponse,
} from '../../api-client';
import {
  validateSqlQueryForVisualization,
  validateVisualizationCompatibility,
  VisualizationCompatibilityResult,
} from '../../shared/visualizations/viz-compatibility.utils';
import { readWidgetConfigString } from '../../widget/widget-data.guards';
import {
  buildHttpWidgetConfig,
  buildSqlWidgetConfig,
  buildTextWidgetConfig,
} from '../dashboard-grid-layout.utils';
import { VisualizationOption } from './widget-builder-visualize-step.component';

/** Sentinel ID used for client-memory draft widgets prior to final persistence. */
export const LOCAL_DRAFT_WIDGET_ID = 'draft-local';

/**
 * Canonical visualization options supported across frontend and backend.
 */
export const CANONICAL_VISUALIZATIONS: VisualizationOption[] = [
  { id: 'table', icon: 'table_chart', label: $localize`:@@msg_table_0f7ffb:Table` },
  {
    id: 'metric',
    icon: 'exposure_plus_1',
    label: $localize`:@@msg_metric_card_f0dfa2:Metric Card`,
  },
  { id: 'scalar', icon: 'speed', label: $localize`:@@msg_scalar_gauge_14cc9b:Scalar Gauge` },
  { id: 'bar_chart', icon: 'bar_chart', label: $localize`:@@msg_bar_chart_828394:Bar Chart` },
  { id: 'pie_chart', icon: 'pie_chart', label: $localize`:@@msg_pie_chart_265bda:Pie Chart` },
  { id: 'line_chart', icon: 'show_chart', label: $localize`:@@msg_line_chart_d2c362:Line Chart` },
  { id: 'heatmap', icon: 'grid_on', label: $localize`:@@msg_heatmap_fe1e49:Heatmap` },
];

/** Reactive Signal Form model shape for the Widget Builder visualize step. */
export interface WidgetBuilderVizFormValue {
  /** Widget display title. */
  title: string;
  /** Optional widget subtitle/caption. */
  subtitle: string;
  /** Selected X-axis / category column key, or `null`. */
  xKey: string | null;
  /** Selected Y-axis / metric column key, or `null`. */
  yKey: string | null;
}

/** Interactive natural-text prompt settings merged into SQL widget configurations. */
export interface WidgetBuilderNaturalTextSettings {
  /** Whether interactive natural text entry is enabled on the dashboard card. */
  allowNaturalText: boolean;
  /** Selected processor ID (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`). */
  selectedProcessor: string;
  /** Saved default natural text prompt. */
  naturalTextPrompt: string;
  /** Custom input placeholder string. */
  placeholderText: string;
}

/**
 * Constructs an initial client-memory `WidgetResponse` draft from either a selected marketplace
 * template or a custom source type (`'SQL'`, `'HTTP'`, or `'TEXT'`).
 *
 * @param dashboardId - Target dashboard UUID.
 * @param selectedTemplate - Selected marketplace template, or `null` in custom mode.
 * @param selectedCustomType - Selected custom widget type, or `null` in template mode.
 * @returns Object containing the initialized `draft` widget and its extracted `subtitle`.
 */
export function createInitialDraftWidget(
  dashboardId: string,
  selectedTemplate: TemplateResponse | null,
  selectedCustomType: 'SQL' | 'HTTP' | 'TEXT' | null,
): { draft: WidgetResponse; subtitle: string } {
  let title = $localize`:@@msg_new_widget_6a93d4:New Widget`;
  let type: 'SQL' | 'HTTP' | 'TEXT' = selectedCustomType || 'SQL';
  let config: WidgetConfig;
  let visualization = 'table';
  let subtitle = '';

  if (selectedTemplate) {
    title = selectedTemplate.title;
    subtitle = selectedTemplate.description?.trim() ?? '';
    type = 'SQL';
    config = {
      query: selectedTemplate.sql_template,
      ...(subtitle ? { subtitle, description: subtitle } : {}),
    };
  } else if (type === 'SQL') {
    config = { query: 'SELECT * FROM hospital_data LIMIT 5' };
  } else if (type === 'HTTP') {
    config = { url: 'https://example.com', method: 'GET' };
    visualization = 'metric';
  } else {
    config = {
      content: $localize`:@@msg_new_text_widget_edit_this_34c21c:### New Text Widget
Edit this content.`,
    };
    visualization = 'markdown';
    title = $localize`:@@msg_text_block_42f56e:Text Block`;
  }

  const draft: WidgetResponse = {
    id: LOCAL_DRAFT_WIDGET_ID,
    dashboard_id: dashboardId,
    title,
    ...(subtitle ? { subtitle } : {}),
    type,
    visualization,
    config,
  };

  return { draft, subtitle };
}

/**
 * Evaluates SQL-to-visualization compatibility for the active draft widget and preview table data.
 *
 * @param draft - Active draft widget, or `null` when uninitialized.
 * @param formVal - Current visualization form values (`xKey`, `yKey`, `title`, `subtitle`).
 * @param tableData - Preview table dataset (`columns` and `data` rows).
 * @param tableData.columns - Ordered array of result column names.
 * @param tableData.data - Array of result row records.
 * @returns Compatibility status, normalized visualization ID, suggestions, and warnings.
 */
export function evaluateDraftVizCompatibility(
  draft: WidgetResponse | null,
  formVal: WidgetBuilderVizFormValue,
  tableData: { columns: string[]; data: Record<string, unknown>[] },
): VisualizationCompatibilityResult {
  if (!draft) {
    return {
      compatible: true,
      normalizedViz: 'table',
      suggestedVisualizations: ['table'],
      warnings: [],
    };
  }
  if (tableData.columns.length > 0 || draft.type !== 'SQL') {
    return validateVisualizationCompatibility(
      draft.visualization,
      tableData,
      {
        xKey: formVal.xKey,
        yKey: formVal.yKey,
      },
      draft.type,
    );
  }
  const q = readWidgetConfigString(draft.config, 'query');
  if (typeof q === 'string' && q.trim().length > 0) {
    return validateSqlQueryForVisualization(q, draft.visualization);
  }
  return validateVisualizationCompatibility(draft.visualization, tableData, null, draft.type);
}

/**
 * Merges the active `draftWidget` with live `vizFormModel` fields and natural-text settings
 * into an immutable preview `WidgetResponse` snapshot.
 *
 * @param draft - Active draft widget, or `null`.
 * @param formVal - Current visualization form values.
 * @param naturalText - Interactive natural-text processor settings.
 * @returns Merged preview `WidgetResponse`, or `null` when no draft exists.
 */
export function buildPreviewWidgetSnapshot(
  draft: WidgetResponse | null,
  formVal: WidgetBuilderVizFormValue,
  naturalText: WidgetBuilderNaturalTextSettings,
): WidgetResponse | null {
  if (!draft) {
    return null;
  }
  const extraSqlConfig: Partial<SqlWidgetConfig> = {};
  if (
    draft.type === 'SQL' &&
    (naturalText.allowNaturalText || naturalText.selectedProcessor !== 'SQL')
  ) {
    extraSqlConfig.allow_natural_text = naturalText.allowNaturalText;
    extraSqlConfig.processor = naturalText.selectedProcessor;
    if (naturalText.naturalTextPrompt.trim()) {
      extraSqlConfig.natural_text_prompt = naturalText.naturalTextPrompt.trim();
    }
    if (naturalText.placeholderText.trim()) {
      extraSqlConfig.placeholder_text = naturalText.placeholderText.trim();
    }
  }
  const trimmedSubtitle = formVal.subtitle.trim();
  const baseConfig: WidgetConfig = { ...draft.config };
  if ('subtitle' in baseConfig && !trimmedSubtitle && formVal.subtitle === '') {
    delete baseConfig.subtitle;
  }
  const mergedConfig: WidgetConfig =
    draft.type === 'TEXT'
      ? {
          ...baseConfig,
          ...(trimmedSubtitle ? { subtitle: trimmedSubtitle } : {}),
        }
      : {
          ...baseConfig,
          xKey: formVal.xKey,
          yKey: formVal.yKey,
          ...extraSqlConfig,
          ...(trimmedSubtitle ? { subtitle: trimmedSubtitle } : {}),
        };
  return {
    ...draft,
    title: formVal.title || draft.title,
    ...(trimmedSubtitle ? { subtitle: trimmedSubtitle } : {}),
    config: mergedConfig,
  };
}

/**
 * Builds a strongly typed `WidgetIn` creation payload from a preview widget snapshot.
 *
 * @param previewWidget - Merged preview `WidgetResponse` snapshot.
 * @param resolvedTitle - Non-empty widget title string.
 * @param resolvedSubtitle - Trimmed widget subtitle or `null`.
 * @returns Discriminated `WidgetIn` payload ready for `POST /api/v1/dashboards/{id}/widgets`.
 */
export function buildWidgetCreatePayload(
  previewWidget: WidgetResponse,
  resolvedTitle: string,
  resolvedSubtitle: string | null,
): WidgetIn {
  if (previewWidget.type === 'HTTP') {
    return {
      title: resolvedTitle,
      subtitle: resolvedSubtitle,
      type: 'HTTP',
      visualization: previewWidget.visualization,
      config: buildHttpWidgetConfig(previewWidget.config),
    };
  }
  if (previewWidget.type === 'TEXT') {
    return {
      title: resolvedTitle,
      subtitle: resolvedSubtitle,
      type: 'TEXT',
      visualization: 'markdown',
      config: buildTextWidgetConfig(previewWidget.config),
    };
  }
  return {
    title: resolvedTitle,
    subtitle: resolvedSubtitle,
    type: 'SQL',
    visualization: previewWidget.visualization,
    config: buildSqlWidgetConfig(previewWidget.config),
  };
}

/**
 * Safely extracts a string configuration field (such as `'query'` or `'content'`) from a draft widget.
 *
 * @param draft - Active draft widget, or `null`.
 * @param key - Configuration dictionary key to inspect.
 * @returns String value if present and typed as string, otherwise `''`.
 */
export function extractDraftStringField(draft: WidgetResponse | null, key: string): string {
  return readWidgetConfigString(draft?.config, key) ?? '';
}

/**
 * Returns an updated `WidgetResponse` with `xKey` and `yKey` synchronized into `config`,
 * or the original reference if unchanged or `null`.
 *
 * @param draft - Current draft widget, or `null`.
 * @param xKey - Selected X-axis column key or `null`.
 * @param yKey - Selected Y-axis column key or `null`.
 * @returns Updated `WidgetResponse` or original `draft` when no change is required.
 */
export function syncDraftAxisKeys(
  draft: WidgetResponse | null,
  xKey: string | null,
  yKey: string | null,
): WidgetResponse | null {
  if (!draft) return null;
  const curX = readWidgetConfigString(draft.config, 'xKey') ?? null;
  const curY = readWidgetConfigString(draft.config, 'yKey') ?? null;
  if (curX === xKey && curY === yKey) {
    return draft;
  }
  return {
    ...draft,
    config: {
      ...draft.config,
      xKey,
      yKey,
    },
  };
}
