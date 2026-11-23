/**
 * @fileoverview Accessible Pie Chart Component.
 *
 * **Updates**:
 * - Integrated `ThemeService` for dynamic palette generation with safe default fallbacks.
 * - Uses Document CSS variables for consistent re-theming.
 * - Supports numeric strings via `toFiniteNumber` and guards against zero-total or duplicate-label datasets.
 */

import {
  Component,
  input,
  computed,
  signal,
  Signal,
  inject,
  PLATFORM_ID,
  effect,
} from '@angular/core';
import { DOCUMENT, isPlatformBrowser } from '@angular/common';
import { TableDataSet } from '../viz-table/viz-table.component';
import { ChartConfig } from '../viz-chart/viz-chart.component';
import { ThemeService } from '../../../core/theme/theme.service';
import { inferPieSliceKeys, toFiniteNumber } from '../viz-axis-inference.utils';

/** Represents a calculated SVG arc segment for a single pie slice. */
export interface PieSlice {
  /** SVG path command (`d` attribute) describing the slice wedge. */
  path: string;
  /** Resolved hexadecimal or CSS color string for the slice fill. */
  color: string;
  /** Category label associated with the slice. */
  label: string;
  /** Rounded integer percentage (0-100) of the total pie represented by the slice. */
  percentage: number;
}

/** Accessible SVG pie chart visualization component with dynamic Material 3 palette theming. */
@Component({
  selector: 'viz-pie',
  imports: [],

  styles: [
    `
      :host {
        display: block;
        width: 100%;
        height: 100%;
      }
      .container {
        position: relative;
        width: 100%;
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
      }
      svg {
        overflow: visible;
      }
      path {
        transition: opacity 0.2s;
        cursor: pointer;
        stroke: var(--sys-surface);
        stroke-width: 0.02;
      }
      path:hover,
      path:focus {
        opacity: 0.8;
        stroke: var(--sys-text-primary);
        outline: none;
      }

      .tooltip {
        position: absolute;
        background: rgba(0, 0, 0, 0.8);
        color: white;
        padding: 4px 8px;
        border-radius: 4px;
        font-size: 12px;
        pointer-events: none;
        opacity: 0;
        transition: opacity 0.2s;
      }
      .container:hover .tooltip {
        opacity: 1;
      }

      /* Interactive Legend */
      .legend {
        position: absolute;
        right: 10px;
        top: 10px;
        font-size: 12px;
        background: var(--sys-surface);
        padding: 8px;
        border-radius: 4px;
        border: 1px solid var(--sys-surface-border);
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        max-height: 80%;
        overflow-y: auto;
        pointer-events: auto;
        color: var(--sys-text-primary);
      }
      .legend-item {
        display: flex;
        align-items: center;
        gap: 6px;
        margin-bottom: 4px;
        cursor: pointer;
        padding: 2px 4px;
        border-radius: 2px;
      }
      .legend-item:hover,
      .legend-item:focus {
        background-color: var(--sys-hover);
        outline: none;
      }
      .dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;
      }
      .viz-empty-state {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 100%;
        font-size: 0.75rem;
        color: var(--sys-text-secondary);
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
      @media (prefers-reduced-motion: reduce) {
        path {
          transition: none;
        }
      }
    `,
  ],
  templateUrl: './viz-pie.component.html',
})
export class VizPieComponent {
  /** Tabular dataset containing category labels and numeric values for the pie slices. */
  readonly dataSet = input<TableDataSet | null | undefined>(null);
  /** Optional chart configuration specifying label (`xKey`) and value (`yKey`) column names. */
  readonly config = input<ChartConfig | undefined>();

  /** Reference to the DOM `Document` used to inspect computed CSS variables. */
  private readonly document = inject(DOCUMENT);
  /** Angular platform identifier used to guard browser-only DOM operations. */
  private readonly platformId = inject(PLATFORM_ID);
  /** Reactive theme service used to refresh slice colors when theme changes. */
  private readonly themeService = inject(ThemeService);

  /** Signal tracking the label of the currently hovered or focused slice. */
  readonly activeSlice = signal<string | null>(null);

  /** Whether the accessible tabular data summary is expanded visibly. */
  readonly showDataTable = signal<boolean>(false);

  /** Toggles visibility of the accessible tabular data summary. */
  toggleDataTable(): void {
    this.showDataTable.update((open) => !open);
  }

  /** Reactive signal storing the active hexadecimal color palette for slices. */
  readonly palette = signal<string[]>(['#1976d2', '#42a5f5', '#64b5f6']);

  /**
   * Registers a reactive effect to synchronize slice colors with the active Material 3 theme.
   */
  constructor() {
    effect(() => {
      this.themeService.seedColor();
      this.themeService.isDark();
      if (isPlatformBrowser(this.platformId)) {
        requestAnimationFrame(() => this.updatePaletteFomDom());
      }
    });
  }

  /**
   * Reads `--chart-color-*` CSS custom properties from the document root and updates `palette`
   * with safe fallback colors when custom properties are unset.
   */
  updatePaletteFomDom(): void {
    const style = getComputedStyle(this.document.documentElement);
    const p1 = style.getPropertyValue('--chart-color-1').trim() || '#1976d2';
    const p2 = style.getPropertyValue('--chart-color-2').trim() || '#00796b';
    const p3 = style.getPropertyValue('--chart-color-3').trim() || '#fbc02d';

    this.palette.set([p1, p2, p3, '#ffb74d', '#ffa726', '#f57c00', '#d32f2f', '#c2185b']);
  }

  /**
   * Determines whether a slice should be rendered at full opacity.
   *
   * @param l - Slice category label to check against the active hover/focus selection.
   * @returns True if no slice is currently highlighted or if `l` matches the active slice.
   */
  isActive(l: string): boolean {
    return !this.activeSlice() || this.activeSlice() === l;
  }

  /** Accessibility Label. */
  readonly accessibilityLabel = computed(() => {
    const s = this.slices();
    return $localize`:@@msg_pie_chart_with_b351de:Pie chart with ${s.length} slices. Use tab to navigate legend items for details.`;
  });

  /** Computed SVG pie slices derived from `dataSet`, `config`, and `palette`. */
  readonly slices: Signal<PieSlice[]> = computed(() => {
    const ds = this.dataSet();
    const colors = this.palette();

    const firstRow = ds?.data?.[0];
    if (!ds || !firstRow || !ds.columns.length) return [];

    const conf = this.config();
    const availableCols = ds.columns;
    const { labelKey, valueKey } = inferPieSliceKeys(availableCols, firstRow, conf);

    const total = ds.data.reduce(
      (acc, r) => acc + Math.max(0, toFiniteNumber(r[valueKey]) ?? 0),
      0,
    );
    if (total <= 0) {
      return [];
    }

    let cumPercent = 0;

    return ds.data.map((row, i): PieSlice => {
      const rawVal = toFiniteNumber(row[valueKey]) ?? 0;
      const val = Math.max(0, rawVal);
      const percent = val / total;

      const start = cumPercent;
      cumPercent += percent;

      const startX = Math.cos(2 * Math.PI * start);
      const startY = Math.sin(2 * Math.PI * start);
      const endX = Math.cos(2 * Math.PI * cumPercent);
      const endY = Math.sin(2 * Math.PI * cumPercent);

      const largeArc = percent > 0.5 ? 1 : 0;

      const pathCmd =
        percent >= 0.999
          ? `M 0 0 L 1 0 A 1 1 0 1 1 -1 0 A 1 1 0 1 1 1 0 Z`
          : `M 0 0 L ${startX} ${startY} A 1 1 0 ${largeArc} 1 ${endX} ${endY} Z`;

      return {
        label: String(row[labelKey]),
        percentage: Math.round(percent * 100),
        color: String(colors[i % colors.length]),
        path: pathCmd,
      };
    });
  });
}
