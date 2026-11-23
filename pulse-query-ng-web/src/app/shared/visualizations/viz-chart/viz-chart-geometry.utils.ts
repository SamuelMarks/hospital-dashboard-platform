/**
 * @fileoverview Pure SVG/CSS geometry calculators, reference-line scalers, and chart item
 * data models for `VizChartComponent`, `VizBarStackRendererComponent`, and `VizTrendLineRendererComponent`.
 */

import { toFiniteNumber } from '../viz-axis-inference.utils';

/**
 * Configuration for reference lines (e.g. thresholds).
 */
export interface ChartReferenceLine {
  /** Y-axis value at which the horizontal reference line is drawn. */
  y: number;
  /** Optional text label rendered alongside the reference line. */
  label?: string;
  /** Optional CSS color string overriding the default reference line color. */
  color?: string;
  /** Optional stroke style for the reference line. */
  style?: 'solid' | 'dashed' | 'dotted';
}

/**
 * Configuration schema passed from parent widgets.
 */
export interface ChartConfig {
  /** Column name mapped to the horizontal X-axis categories. */
  xKey?: string;
  /** Column name mapped to the vertical Y-axis numeric values. */
  yKey?: string;
  /** Optional column name used to group bars into stacked segments. */
  stackBy?: string;
  /** Optional list of horizontal threshold reference lines rendered across the plot area. */
  referenceLines?: ChartReferenceLine[];
}

/**
 * Normalized reference line item ready for DOM rendering.
 */
export interface ProcessedReferenceLine {
  /** Y-axis value of the threshold line. */
  y: number;
  /** CSS bottom percentage string relative to the plot area. */
  bottomPct: string;
  /** Formatted text label displayed on the threshold line. */
  label: string;
  /** CSS color string for the line and badge. */
  color: string;
  /** Border stroke style (`solid`, `dashed`, or `dotted`). */
  style: 'solid' | 'dashed' | 'dotted';
}

/**
 * Individual stacked bar segment geometry and color.
 */
export interface ChartStackSegment {
  /** Sub-category series label. */
  label: string;
  /** Numeric magnitude of the segment. */
  value: number;
  /** Resolved CSS color string. */
  color: string;
  /** CSS height percentage string. */
  heightPct: string;
  /** CSS bottom offset percentage string. */
  bottomPct: string;
}

/**
 * Internal representation for chart rendering logic.
 */
export interface ChartItem {
  /** Stacked bar segments when `isStacked` is true. */
  segments?: ChartStackSegment[];
  /** Category label displayed on the X-axis. */
  label: string;
  /** Total numeric value represented by the bar or line point. */
  value: number;
  /** CSS height percentage string for non-stacked bars. */
  heightPct: string;
  /** CSS bottom offset percentage string relative to the zero baseline. */
  bottomPct: string;
  /** CSS bottom offset percentage string for the top of the bar or line marker (used by value badges). */
  topPct: string;
  /** Numeric 0-100 Y position from the bottom of the plot area used for line chart points. */
  pointBottomNum: number;
  /** Whether the bar or point represents a negative numeric value. */
  isNegative: boolean;
  /** Whether the bar is composed of multiple stacked segments. */
  isStacked: boolean;
}

/**
 * Safely resolves a series color from `colors` by index (`-1` selects the negative color).
 *
 * @param colors - Active hex palette array.
 * @param index - Zero-based series index, or `-1` for negative values.
 * @returns Resolved hexadecimal color string.
 */
export function resolvePaletteColor(colors: readonly string[], index: number): string {
  if (colors.length === 0) {
    return index === -1 ? '#ba1a1a' : '#1976d2';
  }
  const targetIdx = index === -1 ? colors.length - 1 : index % (colors.length - 1);
  return String(colors[targetIdx]);
}

/**
 * Computes the maximum Y value across configured reference lines so the plot scale includes them.
 *
 * @param lines - Optional reference lines array.
 * @returns Maximum reference line Y value, or `0` if none are configured.
 */
export function computeReferenceMax(lines: readonly ChartReferenceLine[] | undefined): number {
  return (lines || []).reduce((acc, l) => Math.max(acc, l.y), 0);
}

/**
 * Computes SVG `<polyline>` coordinate string (`"x1,y1 x2,y2 ..."`) in a `0..100` viewBox.
 *
 * @param items - Normalized `ChartItem` array.
 * @returns Space-separated SVG coordinate string.
 */
export function computeLinePolylinePoints(items: readonly ChartItem[]): string {
  if (items.length === 0) {
    return '';
  }
  const n = items.length;
  return items
    .map((item, idx) => {
      const xCoord = n === 1 ? 50 : ((idx + 0.5) / n) * 100;
      const yCoord = 100 - item.pointBottomNum;
      return `${xCoord.toFixed(2)},${yCoord.toFixed(2)}`;
    })
    .join(' ');
}

/**
 * Computes normalized horizontal reference lines positioned relative to the active Y-axis scale.
 *
 * @param lines - Configured threshold reference lines.
 * @param rows - Dataset row records.
 * @param xKey - X-axis category column key.
 * @param yKey - Y-axis value column key.
 * @param stackKey - Optional stacking column key.
 * @param mode - Active chart mode (`'bar'` or `'line'`).
 * @returns Positioned `ProcessedReferenceLine` array.
 */
export function computeProcessedReferenceLines(
  lines: readonly ChartReferenceLine[] | undefined,
  rows: readonly Record<string, unknown>[],
  xKey: string,
  yKey: string,
  stackKey: string,
  mode: 'bar' | 'line',
): ProcessedReferenceLine[] {
  if (!lines || lines.length === 0 || !xKey || !yKey) {
    return [];
  }

  let min = 0;
  let max = computeReferenceMax(lines);
  if (stackKey && mode === 'bar') {
    const totals: Record<string, number> = {};
    rows.forEach((r) => {
      const xVal = String(r[xKey]);
      const yVal = Math.max(0, toFiniteNumber(r[yKey]) ?? 0);
      totals[xVal] = (totals[xVal] || 0) + yVal;
    });
    Object.values(totals).forEach((t) => {
      if (t > max) max = t;
    });
  } else {
    const values = rows.map((r) => toFiniteNumber(r[yKey]) ?? 0);
    min = Math.min(...values, 0);
    max = Math.max(...values, 0, max);
  }
  const range = max - min || 10;

  return lines.map((line) => {
    const pct = Math.max(0, Math.min(100, ((line.y - min) / range) * 100));
    return {
      y: line.y,
      bottomPct: `${pct}%`,
      label: line.label || `${line.y}`,
      color: line.color || 'var(--chart-neg, #ba1a1a)',
      style: line.style || 'dashed',
    };
  });
}

/**
 * Computes CSS percentage geometry for standard single-series bar and trend-line charts.
 *
 * @param rows - Array of data records to transform into chart items.
 * @param xKey - Column name providing category labels on the X-axis.
 * @param yKey - Column name providing numeric heights on the Y-axis.
 * @param refMax - Maximum configured reference line Y value.
 * @returns Array of normalized `ChartItem` entries.
 */
export function computeSimpleChartItems(
  rows: readonly Record<string, unknown>[],
  xKey: string,
  yKey: string,
  refMax: number,
): ChartItem[] {
  const values = rows.map((r) => toFiniteNumber(r[yKey]) ?? 0);
  const min = Math.min(...values, 0);
  const max = Math.max(...values, 0, refMax);
  const range = max - min || 10;
  const zeroPct = ((0 - min) / range) * 100;

  return rows.map((row) => {
    const val = toFiniteNumber(row[yKey]) ?? 0;
    const isNeg = val < 0;
    const hPct = (Math.abs(val) / range) * 100;
    const bPct = isNeg ? zeroPct - hPct : zeroPct;
    const pointBottom = isNeg ? bPct : bPct + hPct;
    const tPct = isNeg ? zeroPct : Math.min(92, bPct + hPct);

    return {
      label: String(row[xKey]),
      value: val,
      heightPct: `${hPct}%`,
      bottomPct: `${bPct}%`,
      topPct: `${tPct}%`,
      pointBottomNum: Math.max(0, Math.min(100, pointBottom)),
      isNegative: isNeg,
      isStacked: false,
    };
  });
}

/**
 * Computes CSS percentage geometry for stacked multi-series bar charts.
 *
 * @param rows - Array of data records to group and stack.
 * @param xKey - Column name providing primary X-axis category groupings.
 * @param yKey - Column name providing numeric segment magnitudes.
 * @param stackKey - Column name providing sub-category series labels for stacking.
 * @param refMax - Maximum configured reference line Y value.
 * @param paletteFn - Function resolving color strings per series index.
 * @returns Array of stacked `ChartItem` objects with positioned segments.
 */
export function computeStackedChartItems(
  rows: readonly Record<string, unknown>[],
  xKey: string,
  yKey: string,
  stackKey: string,
  refMax: number,
  paletteFn: (index: number) => string,
): ChartItem[] {
  const groups: Record<string, { label: string; val: number; color: string }[]> = {};
  const colorMap: Record<string, string> = {};
  let ci = 0;

  rows.forEach((r) => {
    const xVal = String(r[xKey]);
    const stackVal = String(r[stackKey]);
    const yVal = Math.max(0, toFiniteNumber(r[yKey]) ?? 0);

    if (!groups[xVal]) groups[xVal] = [];
    if (!colorMap[stackVal]) {
      colorMap[stackVal] = paletteFn(ci++);
    }

    groups[xVal].push({ label: stackVal, val: yVal, color: colorMap[stackVal] });
  });

  let maxTotal = refMax;
  Object.values(groups).forEach((stackArr) => {
    const total = stackArr.reduce((sum, item) => sum + item.val, 0);
    if (total > maxTotal) maxTotal = total;
  });
  const scale = maxTotal || 1;

  return Object.entries(groups).map(([xLabel, stackArr]) => {
    let currentBottom = 0;

    const segments = stackArr.map((seg) => {
      const hPctNum = (seg.val / scale) * 100;
      const bPctNum = (currentBottom / scale) * 100;
      const segment: ChartStackSegment = {
        label: seg.label,
        value: seg.val,
        color: seg.color,
        heightPct: `${hPctNum}%`,
        bottomPct: `${bPctNum}%`,
      };
      currentBottom += seg.val;
      return segment;
    });

    const pctOfMax = (currentBottom / scale) * 100;
    const totalTopPct = Math.min(92, pctOfMax);

    return {
      label: xLabel,
      value: currentBottom,
      heightPct: '',
      bottomPct: '',
      topPct: `${totalTopPct}%`,
      pointBottomNum: Math.max(0, Math.min(100, pctOfMax)),
      isNegative: false,
      isStacked: true,
      segments: segments.reverse(),
    };
  });
}
