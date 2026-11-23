/**
 * @fileoverview Single-scalar and correlation coefficient gauge visualization component.
 */

import { Component, input, computed, Signal, inject, LOCALE_ID } from '@angular/core';
import { formatNumber } from '@angular/common';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { toFiniteNumber } from '../viz-axis-inference.utils';

/**
 * Input data payload accepted by `VizScalarComponent`.
 */
export interface ScalarData {
  /** Direct numeric scalar value when provided outside a tabular row set. */
  value?: number;
  /** Optional array of tabular result rows containing a numeric column. */
  data?: Record<string, unknown>[];
  /** Optional list of column names corresponding to `data`. */
  columns?: string[];
  [key: string]: unknown;
}

/**
 * Renders a prominent scalar number and, when the column represents a correlation or probability,
 * a linear progress bar gauge with qualitative strength interpretation.
 */
@Component({
  selector: 'viz-scalar',
  imports: [MatTooltipModule, MatProgressBarModule],
  host: {
    role: 'region',
    '[attr.aria-label]': 'scalarAriaLabel()',
  },

  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: 100%;
        width: 100%;
        padding: 16px;
      }
      .value-display {
        font-size: 3rem;
        font-weight: 300;
        color: var(--sys-text-primary);
        line-height: 1;
        margin-bottom: 8px;
      }
      .label-display {
        font-size: 0.875rem;
        text-transform: uppercase;
        color: var(--sys-text-secondary);
        letter-spacing: 1px;
        text-align: center;
      }
      .gauge-wrapper {
        width: 100%;
        max-width: 200px;
        margin-top: 16px;
        position: relative;
      }
      .interpret-text {
        margin-top: 8px;
        font-weight: 500;
        font-size: 0.75rem;
        color: var(--sys-text-secondary);
        text-align: center;
      }
      .gauge-pos {
        --mdc-linear-progress-active-indicator-color: var(--sys-success);
      }
      .gauge-neg {
        --mdc-linear-progress-active-indicator-color: var(--sys-error);
      }
      .gauge-neutral {
        --mdc-linear-progress-active-indicator-color: var(--sys-text-secondary);
      }
    `,
  ],
  template: `
    <div class="value-display" role="status">{{ formattedValue() }}</div>
    <div class="label-display">{{ label() }}</div>

    @if (isCorrelation()) {
      <div class="gauge-wrapper" i18n-matTooltip matTooltip="Correlation Scale: -1 to +1">
        <mat-progress-bar
          mode="determinate"
          [value]="gaugePosition()"
          [class]="colorClass()"
          role="meter"
          i18n-aria-label
          aria-label="Correlation strength meter"
          [attr.aria-valuenow]="value()"
          aria-valuemin="-1"
          aria-valuemax="1"
        ></mat-progress-bar>
      </div>
      <div class="interpret-text" [style.color]="strengthColor()">
        {{ strengthLabel() }}
      </div>
    }
  `,
})
export class VizScalarComponent {
  /** Injected application locale identifier. */
  private readonly localeId = inject(LOCALE_ID);
  /** Scalar or single-row tabular dataset to display. */
  readonly data = input<ScalarData | null | undefined>();

  /** Computed numeric scalar value extracted from `data`, or `null` if unavailable. */
  readonly value: Signal<number | null> = computed(() => {
    const d = this.data();
    if (!d) return null;
    if (Array.isArray(d.data)) {
      const row = d.data[0];
      if (row) {
        for (const k of Object.keys(row)) {
          const num = toFiniteNumber(row[k]);
          if (num !== null) {
            return num;
          }
        }
      }
      return null;
    }
    return toFiniteNumber(d.value);
  });

  /** Computed formatted string representation of `value` (2 decimals for unit-interval values, locale string otherwise). */
  readonly formattedValue = computed(() => {
    const v = this.value();
    if (v === null) return '-';
    if (Math.abs(v) <= 1) return formatNumber(v, this.localeId, '1.2-2');
    return formatNumber(v, this.localeId);
  });

  /** Computed uppercase label derived from the dataset's primary column name. */
  readonly label = computed(() => {
    const d = this.data();
    const firstCol = d?.columns?.[0];
    if (d?.columns && firstCol !== undefined) {
      return d.columns.find((c: string) => c !== 'value') || firstCol;
    }
    return $localize`:@@msg_result_dc7549:Result`;
  });

  /** Computed flag indicating whether the scalar represents a correlation or probability in `[-1, 1]`. */
  readonly isCorrelation = computed(() => {
    const v = this.value();
    const l = this.label().toLowerCase();
    if (
      l.includes('correlation') ||
      l.includes('coef') ||
      l.includes('prob') ||
      l.includes('risk')
    ) {
      return v !== null && v >= -1 && v <= 1;
    }
    return false;
  });

  /** Computed 0-100 percentage position mapping a `[-1, 1]` correlation value onto the progress bar. */
  readonly gaugePosition = computed(() => {
    const v = this.value() || 0;
    return ((v + 1) / 2) * 100;
  });

  /** Computed CSS modifier class coloring the progress gauge positive, negative, or neutral. */
  readonly colorClass = computed(() => {
    const v = this.value() || 0;
    if (Math.abs(v) < 0.3) return 'gauge-neutral';
    return v > 0 ? 'gauge-pos' : 'gauge-neg';
  });

  /** Computed qualitative description of correlation magnitude (Weak, Moderate, or Strong). */
  readonly strengthLabel = computed(() => {
    const v = this.value() || 0;
    const abs = Math.abs(v);
    if (abs < 0.3) return $localize`:@@msg_weak_no_correlation_df6962:Weak / No Correlation`;
    if (abs < 0.7) return $localize`:@@msg_moderate_correlation_9c4430:Moderate Correlation`;
    return $localize`:@@msg_strong_correlation_8e2aba:Strong Correlation`;
  });

  /** Computed CSS color variable matching the sign and strength of the correlation. */
  readonly strengthColor = computed(() => {
    const v = this.value() || 0;
    if (Math.abs(v) < 0.3) return 'var(--sys-text-secondary)';
    return v > 0 ? 'var(--sys-success)' : 'var(--sys-error)';
  });

  /** Localized ARIA summary label describing the scalar value and label for screen readers. */
  readonly scalarAriaLabel = computed(() => {
    return $localize`:@@msg_text_63fc40:${this.label()}\: ${this.formattedValue()}`;
  });
}
