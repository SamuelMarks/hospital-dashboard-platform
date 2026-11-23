/**
 * @fileoverview Responsive bar, stacked-column, and trend-line chart visualization coordinator
 * composing `VizBarStackRendererComponent`, `VizTrendLineRendererComponent`, and pure SVG/CSS
 * geometry calculators (`viz-chart-geometry.utils.ts`).
 */

import { DOCUMENT, isPlatformBrowser } from '@angular/common';
import { Component, PLATFORM_ID, computed, effect, inject, input, signal } from '@angular/core';
import { ThemeService } from '../../../core/theme/theme.service';
import { inferChartAxisKeys } from '../viz-axis-inference.utils';
import { VizBarStackRendererComponent } from './viz-bar-stack-renderer.component';
import {
  ChartConfig,
  ChartItem,
  ChartReferenceLine,
  ChartStackSegment,
  ProcessedReferenceLine,
  computeLinePolylinePoints,
  computeProcessedReferenceLines,
  computeReferenceMax,
  computeSimpleChartItems,
  computeStackedChartItems,
  resolvePaletteColor,
} from './viz-chart-geometry.utils';
import { VizTrendLineRendererComponent } from './viz-trend-line-renderer.component';

export type {
  ChartConfig,
  ChartItem,
  ChartReferenceLine,
  ChartStackSegment,
  ProcessedReferenceLine,
};

/**
 * Visualization coordinator for Bar/Column, Stacked-Column, and Line/Trend charts.
 */
@Component({
  selector: 'viz-chart',
  imports: [VizBarStackRendererComponent, VizTrendLineRendererComponent],
  templateUrl: './viz-chart.component.html',
  styles: [
    `
      :host {
        display: block;
        height: 100%;
        width: 100%;
        padding: 16px;
      }
      .wrapper {
        display: flex;
        flex-direction: column;
        height: 100%;
      }
      .header {
        display: flex;
        justify-content: space-between;
        color: var(--sys-text-secondary);
        font-size: 12px;
        font-weight: 500;
        text-transform: uppercase;
        margin-bottom: 8px;
      }
      .plot-area {
        flex-grow: 1;
        position: relative;
        border-left: 1px solid var(--sys-surface-border);
        min-height: 100px;
        margin-left: 8px;
      }
      .x-axis {
        margin-top: 4px;
        margin-left: 8px;
        height: 24px;
        border-top: 1px solid var(--sys-surface-border);
        display: flex;
        justify-content: space-between;
        gap: 4px;
      }
      .x-label {
        flex: 1;
        text-align: center;
        font-size: 12px;
        color: var(--sys-text-secondary);
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        padding-top: 4px;
      }
      .reference-line {
        position: absolute;
        left: 0;
        right: 0;
        border-top-width: 1.5px;
        z-index: 15;
        pointer-events: none;
      }
      .reference-label {
        position: absolute;
        right: 4px;
        bottom: 2px;
        font-size: 12px;
        font-weight: 600;
        padding: 1px 4px;
        border-radius: 3px;
        background: var(--sys-surface-border);
        color: var(--sys-text-primary);
      }
      .sr-only-table {
        position: absolute;
        width: 1px;
        height: 1px;
        padding: 0;
        margin: -1px;
        overflow: hidden;
        clip: rect(0, 0, 0, 0);
        white-space: nowrap;
        border: 0;
      }
    `,
  ],
})
export class VizChartComponent {
  /** Tabular dataset containing rows and columns to plot. */
  readonly dataSet = input<
    | {
        columns?: string[];
        data: Record<string, unknown>[];
      }
    | null
    | undefined
  >(null);
  /** Optional chart axis and stacking configuration. */
  readonly config = input<ChartConfig | undefined>();
  /** Visual rendering mode (`'bar'` for vertical/stacked bars, `'line'` for connected trend line). */
  readonly mode = input<'bar' | 'line'>('bar');

  /** Injected DOM document reference used to read computed CSS custom properties. */
  private readonly document = inject(DOCUMENT);
  /** Angular platform identifier used to guard browser-only DOM queries. */
  private readonly platformId = inject(PLATFORM_ID);
  /** Reactive theme service triggering palette updates when appearance changes. */
  private readonly themeService = inject(ThemeService);

  /** Stores resolved hex codes from CSS variables. */
  readonly palette = signal<string[]>([]);
  /** Whether the accessible tabular data summary is expanded visibly below the chart. */
  readonly showDataTable = signal<boolean>(false);

  /** Synchronizes chart colors with DOM CSS variables whenever theme signals change. */
  private readonly syncPaletteEffect = effect(() => {
    this.themeService.seedColor();
    this.themeService.isDark();

    if (isPlatformBrowser(this.platformId)) {
      requestAnimationFrame(() => this.updatePaletteFromDom());
    }
  });

  /** Toggles visibility of the accessible tabular data summary. */
  toggleDataTable(): void {
    this.showDataTable.update((open) => !open);
  }

  /** Extracts runtime CSS variables for charting consistency. */
  updatePaletteFromDom(): void {
    const style = getComputedStyle(this.document.documentElement);
    const p1 = style.getPropertyValue('--chart-color-1').trim() || '#1976d2';
    const p2 = style.getPropertyValue('--chart-color-2').trim() || '#585e71';
    const p3 = style.getPropertyValue('--chart-color-3').trim() || '#735471';
    const neg = style.getPropertyValue('--chart-neg').trim() || '#ba1a1a';
    this.palette.set([p1, p2, p3, '#fbc02d', '#7b1fa2', '#e64a19', '#0288d1', neg]);
  }

  /**
   * Safely accesses the active chart palette by series index.
   *
   * @param index - Zero-based series index, or `-1` for the negative value color.
   * @returns Resolved hexadecimal color string.
   */
  getPalette(index: number): string {
    return resolvePaletteColor(this.palette(), index);
  }

  /** Determines X, Y, and stack keys for plotting. */
  readonly axisKeys = computed(() => {
    const ds = this.dataSet();
    const conf = this.config();
    const firstRow = ds?.data?.[0];
    if (!ds || !firstRow) return { x: '', y: '', stack: '' };
    return inferChartAxisKeys(ds.columns, firstRow, conf);
  });

  /** Localized ARIA summary label describing the chart axes and item count. */
  readonly chartAriaLabel = computed(() => {
    const { x, y } = this.axisKeys();
    const yName = y || $localize`:@@msg_value_f9bc9a:Value`;
    const xName = x || $localize`:@@msg_category_6d5df6:Category`;
    const count = this.processedData().length;
    if (this.mode() === 'line') {
      return $localize`:@@msg_line_chart_c6f4d7:Line chart: ${yName} by ${xName} (${count} items)`;
    }
    return $localize`:@@msg_bar_chart_96a79b:Bar chart: ${yName} by ${xName} (${count} items)`;
  });

  /** Computes the normalized renderable chart items via pure geometry calculators. */
  readonly processedData = computed<ChartItem[]>(() => {
    const ds = this.dataSet();
    const { x, y, stack } = this.axisKeys();
    this.palette();

    if (!ds || !x || !y) return [];
    const refMax = computeReferenceMax(this.config()?.referenceLines);

    if (stack && this.mode() === 'bar') {
      return computeStackedChartItems(ds.data, x, y, stack, refMax, (idx) => this.getPalette(idx));
    }
    return computeSimpleChartItems(ds.data, x, y, refMax);
  });

  /** Computes SVG `<polyline>` coordinate string in a `0..100` viewBox for trend-line mode. */
  readonly linePolylinePoints = computed<string>(() =>
    computeLinePolylinePoints(this.processedData()),
  );

  /** Computes normalized horizontal reference lines positioned relative to the active Y-axis scale. */
  readonly processedReferenceLines = computed<ProcessedReferenceLine[]>(() => {
    const ds = this.dataSet();
    const { x, y, stack } = this.axisKeys();
    if (!ds) return [];
    return computeProcessedReferenceLines(
      this.config()?.referenceLines,
      ds.data,
      x,
      y,
      stack,
      this.mode(),
    );
  });
}
