/**
 * @fileoverview Single-responsibility SVG polyline and point marker renderer component for
 * trend-line mode inside `VizChartComponent`.
 */

import { Component, input } from '@angular/core';
import { ChartItem } from './viz-chart-geometry.utils';

/**
 * Renders the connected SVG `<polyline>` and focusable point markers for trend-line charts.
 */
@Component({
  selector: 'viz-trend-line-renderer',
  styles: [
    `
      :host {
        position: absolute;
        inset: 0;
        display: block;
      }
      .line-svg {
        position: absolute;
        inset: 0;
        width: 100%;
        height: 100%;
        pointer-events: none;
        z-index: 8;
        overflow: visible;
      }
      .points-container {
        position: absolute;
        inset: 0;
        display: flex;
        align-items: flex-end;
        justify-content: space-between;
        gap: 4px;
        z-index: 10;
        padding-bottom: 1px;
      }
      .col-wrapper {
        flex: 1;
        height: 100%;
        position: relative;
      }
      .line-point {
        position: absolute;
        left: 50%;
        width: 8px;
        height: 8px;
        border-radius: 50%;
        transform: translate(-50%, 50%);
        border: 2px solid var(--sys-surface, #ffffff);
        z-index: 12;
        transition: transform 0.2s;
      }
      .col-wrapper:hover .line-point,
      .col-wrapper:focus-within .line-point {
        transform: translate(-50%, 50%) scale(1.35);
      }
      .bar-value-badge {
        position: absolute;
        left: 50%;
        transform: translateX(-50%);
        font-size: 12px;
        font-weight: 600;
        color: var(--sys-text-secondary);
        white-space: nowrap;
        pointer-events: none;
        margin-bottom: 2px;
      }
      .tooltip {
        visibility: hidden;
        position: absolute;
        left: 50%;
        transform: translateX(-50%);
        bottom: 100%;
        background: var(--sys-surface-border);
        color: var(--sys-text-primary);
        padding: 4px 8px;
        border-radius: 4px;
        font-size: 12px;
        white-space: pre;
        z-index: 20;
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
        border: 1px solid var(--sys-text-secondary);
        pointer-events: none;
      }
      .col-wrapper:hover .tooltip,
      .col-wrapper:focus-within .tooltip {
        visibility: visible;
      }
      .viz-empty-state {
        display: flex;
        align-items: center;
        justify-content: center;
        height: 100%;
        width: 100%;
        opacity: 0.7;
        font-size: 0.75rem;
        color: var(--sys-text-secondary);
      }
      @media (prefers-reduced-motion: reduce) {
        .line-point {
          transition: none;
        }
        .col-wrapper:hover .line-point,
        .col-wrapper:focus-within .line-point {
          transform: translate(-50%, 50%);
        }
      }
    `,
  ],
  template: `
    @if (items().length > 0) {
      <svg
        class="line-svg"
        data-testid="viz-line-svg"
        viewBox="0 0 100 100"
        preserveAspectRatio="none"
        aria-hidden="true"
      >
        <polyline
          fill="none"
          [attr.stroke]="positiveColor()"
          stroke-width="2"
          vector-effect="non-scaling-stroke"
          [attr.points]="polylinePoints()"
        ></polyline>
      </svg>
    }
    <div class="points-container">
      @for (item of items(); track $index) {
        <div class="col-wrapper" tabindex="0" [attr.aria-label]="item.label + ': ' + item.value">
          <div
            class="line-point"
            data-testid="viz-line-point"
            [style.bottom]="item.pointBottomNum + '%'"
            [style.background-color]="item.isNegative ? negativeColor() : positiveColor()"
          ></div>
          <span class="bar-value-badge" [style.bottom]="item.topPct">{{ item.value }}</span>
          <div class="tooltip" [style.bottom]="item.isNegative ? '-25px' : '100%'">
            <strong>{{ item.label }}</strong
            >: {{ item.value }}
          </div>
        </div>
      } @empty {
        <div i18n class="viz-empty-state">No Data</div>
      }
    </div>
  `,
})
export class VizTrendLineRendererComponent {
  /** Normalized trend-line items to render. */
  readonly items = input.required<readonly ChartItem[]>();
  /** Precomputed SVG `<polyline>` coordinate string. */
  readonly polylinePoints = input.required<string>();
  /** Resolved stroke and positive marker color. */
  readonly positiveColor = input.required<string>();
  /** Resolved negative marker color. */
  readonly negativeColor = input.required<string>();
}
