/**
 * @fileoverview Single-responsibility renderer component for standard and stacked vertical
 * bar columns inside `VizChartComponent`.
 */

import { Component, input } from '@angular/core';
import { ChartItem } from './viz-chart-geometry.utils';

/**
 * Renders interactive single-bar and stacked-bar columns, value badges, and keyboard/hover tooltips.
 */
@Component({
  selector: 'viz-bar-stack-renderer',
  styles: [
    `
      :host {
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
      .bar-segment {
        position: absolute;
        width: 100%;
        transition:
          height 0.3s,
          bottom 0.3s;
      }
      .col-wrapper:hover .bar-segment {
        opacity: 0.9;
      }
      .bar {
        position: absolute;
        width: 100%;
        border-radius: 2px 2px 0 0;
        transition: all 0.3s;
      }
      .col-wrapper:hover .bar {
        opacity: 0.8;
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
        .bar-segment,
        .bar {
          transition: none;
        }
      }
    `,
  ],
  template: `
    @for (item of items(); track $index) {
      <div class="col-wrapper" tabindex="0" [attr.aria-label]="item.label + ': ' + item.value">
        @if (item.isStacked && item.segments) {
          @for (seg of item.segments; track $index) {
            <div
              class="bar-segment"
              [style.background-color]="seg.color"
              [style.height]="seg.heightPct"
              [style.bottom]="seg.bottomPct"
            ></div>
          }
          <span class="bar-value-badge" [style.bottom]="item.topPct">{{ item.value }}</span>
          <div class="tooltip">
            <strong>{{ item.label }}</strong>
            @for (seg of item.segments; track $index) {
              <div>{{ seg.label }}: {{ seg.value }}</div>
            }
          </div>
        } @else {
          <div
            class="bar"
            [style.background-color]="item.isNegative ? negativeColor() : positiveColor()"
            [style.height]="item.heightPct"
            [style.bottom]="item.bottomPct"
          ></div>
          <span class="bar-value-badge" [style.bottom]="item.topPct">{{ item.value }}</span>
          <div class="tooltip" [style.bottom]="item.isNegative ? '-25px' : '100%'">
            <strong>{{ item.label }}</strong
            >: {{ item.value }}
          </div>
        }
      </div>
    } @empty {
      <div i18n class="viz-empty-state">No Data</div>
    }
  `,
})
export class VizBarStackRendererComponent {
  /** Normalized bar/stacked-bar items to render. */
  readonly items = input.required<readonly ChartItem[]>();
  /** Resolved hexadecimal color for positive bars. */
  readonly positiveColor = input.required<string>();
  /** Resolved hexadecimal color for negative bars. */
  readonly negativeColor = input.required<string>();
}
