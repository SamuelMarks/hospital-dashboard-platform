/**
 * @fileoverview Quantitative JAX Discrete Event Simulation (DES) Expert Baseline Comparison
 * KPI grid for solved `OptimizationSolutionPayload` policies.
 */

import { Component, input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { OptimizationSolutionPayload } from '../api-client';

/**
 * Renders the JAX DES Monte Carlo evaluation summary header and metric comparison KPI cards.
 */
@Component({
  selector: 'app-optimization-des-comparison-card',
  imports: [MatCardModule],
  template: `
    <div class="section-header-bar">
      <div>
        <h2 i18n id="des-baseline-heading" class="section-title">
          JAX Discrete Event Simulation (DES) — Expert Baseline Comparison
        </h2>
        <p i18n class="section-subtitle">
          Evaluated across {{ solution().des_evaluation.replications }} Monte Carlo trajectories
          over a {{ solution().des_evaluation.horizon_days }}-day horizon · Solver status:
          <strong>{{ solution().solver_status }}</strong> ({{ solution().solve_time_ms }} ms)
        </p>
      </div>
      <span i18n class="expert-gap-badge" data-testid="expert-gap-badge">
        Expert Baseline Optimality Gap: {{ solution().des_evaluation.overall_expert_gap_pct }}%
      </span>
    </div>

    <div class="metrics-kpi-grid">
      @for (m of solution().des_evaluation.metrics; track m.metric_key) {
        <mat-card class="kpi-card" [attr.data-testid]="'metric-card-' + m.metric_key">
          <h3 class="kpi-title">{{ m.label }}</h3>
          <div class="kpi-values-row">
            <div class="kpi-col">
              <span i18n class="kpi-sublabel">Manual Historical</span>
              <strong class="kpi-num muted">{{ m.manual_historical_value }}</strong>
            </div>
            <div class="kpi-col">
              <span i18n class="kpi-sublabel">Expert Baseline</span>
              <strong class="kpi-num">{{ m.expert_baseline_value }}</strong>
            </div>
            <div class="kpi-col highlight">
              <span i18n class="kpi-sublabel">Your LLM+MPAX Policy</span>
              <strong class="kpi-num primary">{{ m.llm_mpax_value }}</strong>
            </div>
          </div>
          <div class="kpi-footer">
            <span i18n class="improvement-tag">
              {{ m.improvement_vs_manual_pct }}% improvement vs. manual ({{ m.unit_label }})
            </span>
            <span i18n class="attainment-tag">
              {{ m.expert_attainment_pct }}% of expert gain captured
            </span>
          </div>
        </mat-card>
      }
    </div>
  `,
  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        gap: 14px;
      }
      .section-header-bar {
        display: flex;
        flex-wrap: wrap;
        justify-content: space-between;
        align-items: center;
        gap: 12px;
      }
      .section-title,
      .kpi-title {
        margin: 0;
        font-size: 17px;
        font-weight: 600;
      }
      .section-subtitle {
        margin: 4px 0 0;
        color: var(--sys-text-secondary);
        font-size: 13px;
      }
      .expert-gap-badge {
        padding: 4px 10px;
        border-radius: 999px;
        font-size: 12px;
        font-weight: 600;
        background: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .metrics-kpi-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
        gap: 12px;
      }
      .kpi-card {
        background: var(--sys-surface);
        border: 1px solid var(--sys-surface-border);
        border-radius: 12px;
        padding: 20px;
      }
      .kpi-values-row {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 8px;
        margin: 12px 0;
      }
      .kpi-col {
        display: flex;
        flex-direction: column;
        padding: 8px;
        border-radius: 6px;
        background: var(--sys-background);
      }
      .kpi-col.highlight {
        background: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .kpi-sublabel {
        font-size: 12px;
        opacity: 0.85;
      }
      .kpi-num {
        font-size: 18px;
        font-weight: 700;
      }
      .kpi-footer {
        display: flex;
        flex-direction: column;
        gap: 2px;
        font-size: 12px;
        color: var(--sys-text-secondary);
      }
    `,
  ],
})
export class OptimizationDesComparisonCardComponent {
  /** Solved optimization payload containing `des_evaluation` metrics and solver metadata. */
  readonly solution = input.required<OptimizationSolutionPayload>();
}
