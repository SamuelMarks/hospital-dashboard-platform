/**
 * @fileoverview Pure, stateless grid layout and bin-packing utilities for dashboard widgets.
 */

import {
  HttpConfig,
  SqlConfig,
  TextConfig,
  WidgetConfig,
  WidgetIn,
  WidgetResponse,
} from '../api-client';
import { SkeletonVariant } from '../shared/components/skeleton-loader.component';
import { narrowRecordPayload } from '../widget/widget-data.guards';

/**
 * Sorts widgets in ascending order by their `config.order` numeric property.
 *
 * @param widgets - Read-only array of widgets to sort.
 * @returns New array of widgets sorted by `config['order']`.
 */
export function sortWidgetsByOrder(widgets: readonly WidgetResponse[]): WidgetResponse[] {
  return [...widgets].sort((a, b) => {
    const rawA = a.config?.['order'];
    const rawB = b.config?.['order'];
    const orderA = typeof rawA === 'number' ? rawA : 0;
    const orderB = typeof rawB === 'number' ? rawB : 0;
    return orderA - orderB;
  });
}

/**
 * Checks whether a candidate grid rectangle `(x, y, w, h)` overlaps any existing widget.
 *
 * @param x - Candidate zero-based column index.
 * @param y - Candidate zero-based row index.
 * @param w - Candidate column width span.
 * @param h - Candidate row height span.
 * @param widgets - Existing widgets on the dashboard.
 * @returns `true` if the candidate rectangle collides with any existing widget.
 */
export function hasGridCollision(
  x: number,
  y: number,
  w: number,
  h: number,
  widgets: readonly WidgetResponse[],
): boolean {
  for (const widget of widgets) {
    const wx = Number(widget.config?.['x'] ?? 0);
    const wy = Number(widget.config?.['y'] ?? 0);
    const ww = Math.max(1, Number(widget.config?.['w'] ?? 6));
    const wh = Math.max(1, Number(widget.config?.['h'] ?? 4));

    const overlapsX = x < wx + ww && x + w > wx;
    const overlapsY = y < wy + wh && y + h > wy;
    if (overlapsX && overlapsY) {
      return true;
    }
  }
  return false;
}

/**
 * Finds the first non-overlapping `(x, y)` grid slot that fits a widget of size `(width, height)`.
 *
 * @param widgets - Existing widgets on the dashboard.
 * @param width - Desired column span (defaults to `6`).
 * @param height - Desired row span (defaults to `4`).
 * @param gridCols - Total number of columns in the dashboard grid (defaults to `12`).
 * @returns First available `{ x, y }` coordinates.
 */
export function findFirstAvailableSlot(
  widgets: readonly WidgetResponse[],
  width = 6,
  height = 4,
  gridCols = 12,
): { x: number; y: number } {
  const clampedWidth = Math.max(1, Math.min(gridCols, width));
  const clampedHeight = Math.max(1, height);

  let y = 0;
  while (y < 1000) {
    for (let x = 0; x <= gridCols - clampedWidth; x++) {
      if (!hasGridCollision(x, y, clampedWidth, clampedHeight, widgets)) {
        return { x, y };
      }
    }
    y++;
  }
  return { x: 0, y };
}

/**
 * Clones a widget configuration object and offsets its `(x, y)` coordinates for duplication.
 *
 * @param config - Source widget configuration model or dictionary.
 * @param maxColIndex - Maximum allowed zero-based column index (defaults to `11`).
 * @returns Cloned `WidgetConfig` with offset `x` and `y` coordinates.
 */
export function offsetWidgetCoordinates(config: WidgetConfig, maxColIndex = 11): WidgetConfig {
  const cloned = structuredClone(config);
  const currentX = typeof cloned.x === 'number' ? cloned.x : 0;
  const currentY = typeof cloned.y === 'number' ? cloned.y : 0;
  return {
    ...cloned,
    x: Math.min(maxColIndex, currentX + 1),
    y: currentY + 1,
  };
}

/**
 * Interpolates `{{param}}` placeholders in a SQL template string with values from `params`.
 *
 * @param sqlTemplate - SQL template string containing `{{key}}` placeholders.
 * @param params - Key-value map of parameter values to substitute.
 * @returns Interpolated SQL query string.
 */
export function interpolateSqlTemplate(
  sqlTemplate: string,
  params: Readonly<Record<string, unknown>>,
): string {
  let sql = sqlTemplate;
  for (const key of Object.keys(params)) {
    const val = params[key];
    sql = sql.replace(new RegExp(`\\{\\{\\s*${key}\\s*\\}\\}`, 'g'), String(val));
  }
  return sql;
}

/**
 * Extracts normalized `WidgetLayout` coordinates and optional caption fields from a widget configuration.
 *
 * @param config - Widget configuration model or raw record.
 * @returns Tuple of narrowed record and normalized base layout fields.
 */
function extractBaseWidgetLayout(config: WidgetConfig | Record<string, unknown> | null): {
  rec: Record<string, unknown>;
  layout: {
    x: number;
    y: number;
    w: number;
    h: number;
    subtitle?: string;
    description?: string;
  };
} {
  const rec = narrowRecordPayload(config) ?? {};
  return {
    rec,
    layout: {
      x: typeof rec['x'] === 'number' ? rec['x'] : 0,
      y: typeof rec['y'] === 'number' ? rec['y'] : 0,
      w: typeof rec['w'] === 'number' ? rec['w'] : 6,
      h: typeof rec['h'] === 'number' ? rec['h'] : 4,
      ...(typeof rec['subtitle'] === 'string' ? { subtitle: rec['subtitle'] } : {}),
      ...(typeof rec['description'] === 'string' ? { description: rec['description'] } : {}),
    },
  };
}

/**
 * Constructs a strongly-typed `HttpConfig` object from a widget configuration model or dictionary.
 *
 * @param config - Widget configuration model or map.
 * @returns Strictly typed `HttpConfig` payload.
 */
export function buildHttpWidgetConfig(
  config: WidgetConfig | Record<string, unknown> | null,
): HttpConfig {
  const { rec, layout } = extractBaseWidgetLayout(config);
  return {
    ...layout,
    url: typeof rec['url'] === 'string' ? rec['url'] : '',
    ...(rec['method'] === 'GET' ||
    rec['method'] === 'POST' ||
    rec['method'] === 'PUT' ||
    rec['method'] === 'DELETE'
      ? { method: rec['method'] }
      : {}),
    ...(typeof rec['xKey'] === 'string' ? { xKey: rec['xKey'] } : {}),
    ...(typeof rec['yKey'] === 'string' ? { yKey: rec['yKey'] } : {}),
  };
}

/**
 * Constructs a strongly-typed `TextConfig` object from a widget configuration model or dictionary.
 *
 * @param config - Widget configuration model or map.
 * @returns Strictly typed `TextConfig` payload.
 */
export function buildTextWidgetConfig(
  config: WidgetConfig | Record<string, unknown> | null,
): TextConfig {
  const { rec, layout } = extractBaseWidgetLayout(config);
  return {
    ...layout,
    content: typeof rec['content'] === 'string' ? rec['content'] : '',
  };
}

/**
 * Constructs a strongly-typed `SqlConfig` object from a widget configuration model or dictionary.
 *
 * @param config - Widget configuration model or map.
 * @returns Strictly typed `SqlConfig` payload.
 */
export function buildSqlWidgetConfig(
  config: WidgetConfig | Record<string, unknown> | null,
): SqlConfig {
  const { rec, layout } = extractBaseWidgetLayout(config);
  return {
    ...layout,
    query: typeof rec['query'] === 'string' ? rec['query'] : '',
    ...(typeof rec['xKey'] === 'string' || rec['xKey'] === null ? { xKey: rec['xKey'] } : {}),
    ...(typeof rec['yKey'] === 'string' || rec['yKey'] === null ? { yKey: rec['yKey'] } : {}),
    ...(typeof rec['allow_natural_text'] === 'boolean'
      ? { allow_natural_text: rec['allow_natural_text'] }
      : {}),
    ...(typeof rec['processor'] === 'string' ? { processor: rec['processor'] } : {}),
    ...(typeof rec['natural_text_prompt'] === 'string'
      ? { natural_text_prompt: rec['natural_text_prompt'] }
      : {}),
    ...(typeof rec['placeholder_text'] === 'string'
      ? { placeholder_text: rec['placeholder_text'] }
      : {}),
  };
}

/**
 * Constructs a typed `WidgetIn` duplication payload and offset configuration from a source `WidgetResponse`.
 *
 * @param source - Source widget to duplicate.
 * @returns Object containing the typed `payload` for the API and the `offsetConfig` model.
 */
export function buildDuplicateWidgetPayload(source: WidgetResponse): {
  payload: WidgetIn;
  offsetConfig: WidgetConfig;
} {
  const offsetConfig = offsetWidgetCoordinates(source.config);
  const copyTitle = $localize`:@@msg_copy_of_c255ad:Copy of ${source.title}`;

  if (source.type === 'HTTP') {
    return {
      offsetConfig,
      payload: {
        title: copyTitle,
        type: 'HTTP',
        visualization: source.visualization,
        config: buildHttpWidgetConfig(offsetConfig),
      },
    };
  }
  if (source.type === 'TEXT') {
    return {
      offsetConfig,
      payload: {
        title: copyTitle,
        type: 'TEXT',
        visualization: 'markdown',
        config: buildTextWidgetConfig(offsetConfig),
      },
    };
  }
  return {
    offsetConfig,
    payload: {
      title: copyTitle,
      type: 'SQL',
      visualization: source.visualization,
      config: buildSqlWidgetConfig(offsetConfig),
    },
  };
}

/**
 * Constructs an optimistic temporary `WidgetResponse` while widget duplication is in flight.
 *
 * @param source - Source widget being duplicated.
 * @param dashboardId - Target dashboard UUID.
 * @param tempId - Temporary optimistic widget ID.
 * @param title - Duplicated widget title.
 * @param offsetConfig - Offset grid configuration.
 * @returns Optimistic `WidgetResponse` placeholder.
 */
export function buildOptimisticDuplicateWidget(
  source: WidgetResponse,
  dashboardId: string,
  tempId: string,
  title: string,
  offsetConfig: WidgetConfig,
): WidgetResponse {
  return {
    id: tempId,
    dashboard_id: dashboardId,
    title,
    type: source.type,
    visualization: source.type === 'TEXT' ? 'markdown' : source.visualization,
    config: offsetConfig,
  };
}

/**
 * Returns the safe-mode fallback configuration dictionary for a widget being reset.
 *
 * @param widget - Target widget being reset to safe mode.
 * @returns Safe-mode configuration dictionary (`{ query: 'SELECT 1 as SafeMode' }` for SQL, `{}` otherwise).
 */
export function buildSafeModeWidgetConfig(widget: WidgetResponse): WidgetConfig {
  return widget.type === 'SQL' ? { query: 'SELECT 1 as SafeMode' } : {};
}

/**
 * Clamps a widget's configured column span into the valid `[1, 12]` CSS grid range.
 *
 * @param widget - Widget model whose `config['w']` determines column span.
 * @returns Column span integer between `1` and `12`.
 */
export function computeWidgetColSpan(widget: WidgetResponse): number {
  const w = Number(widget.config?.['w']);
  return Math.max(1, Math.min(12, w || 6));
}

/**
 * Clamps a widget's configured row span into the valid `[1, 8]` CSS grid range.
 *
 * @param widget - Widget model whose `config['h']` determines row span.
 * @returns Row span integer between `1` and `8`.
 */
export function computeWidgetRowSpan(widget: WidgetResponse): number {
  const h = Number(widget.config?.['h']);
  return Math.max(1, Math.min(8, h || 2));
}

/**
 * Maps a widget's visualization type string to its corresponding `SkeletonVariant`.
 *
 * @param widget - Target widget being rendered or dragged.
 * @returns Matching `SkeletonVariant` identifier.
 */
export function resolveWidgetSkeletonVariant(widget: WidgetResponse): SkeletonVariant {
  const viz = (widget.visualization || 'table').toLowerCase();
  if (viz.includes('chart') || viz.includes('graph')) return 'chart';
  if (viz === 'pie') return 'pie';
  if (viz === 'heatmap') return 'heatmap';
  if (viz.includes('metric') || viz.includes('scalar')) return 'metric';
  if (viz === 'table') return 'table';
  return 'card';
}
