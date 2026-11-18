/**
 * @fileoverview Reproducible Model Compendium Comparison Chart, Privacy-Preserving Federated
 * Learning (`FedAvg` + Differential Privacy) Panel, and Chrome LiteRT `.litertlm` On-Device
 * Hot-Load Verifier (`OptimizationModelComparisonComponent`).
 */

import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { FederatedAggregationResponse, ModelComparisonReportResponse } from '../api-client';

/**
 * Renders reproducible Out-of-the-Box vs. JAX/MaxText/TPU Fine-Tuned LLM benchmark bars,
 * multi-institutional Federated DP status, and Chrome LiteRT INT4 hot-load verification.
 */
@Component({
  selector: 'app-optimization-model-comparison',
  imports: [MatButtonModule, MatCardModule, MatIconModule],
  template: `
    <section
      class="compendium-grid"
      role="region"
      i18n-aria-label
      aria-label="Model Compendium Benchmarks, Federated Learning, and LiteRT On-Device ML"
      data-testid="model-compendium-panel"
    >
      @if (comparison(); as report) {
        <mat-card class="comp-card" data-testid="model-comparison-card">
          <div class="card-top-row">
            <div>
              <h2 i18n class="panel-title">
                Reproducible LLM Compendium Benchmark (Out-of-the-Box vs. JAX/TPU Fine-Tuned)
              </h2>
              <p class="panel-sub">{{ report.maxtext_tpu_summary }}</p>
            </div>
            <button
              i18n
              type="button"
              mat-stroked-button
              (click)="handleExportJson(report)"
              data-testid="btn-export-benchmark-json"
            >
              Export Benchmark JSON
            </button>
          </div>

          <div class="summary-kpis">
            <div class="kpi-chip">
              <span i18n class="kpi-label">JAX/TPU Fine-Tuned Mean</span>
              <strong>{{ report.fine_tuned_mean_composite_pct }}%</strong>
            </div>
            <div class="kpi-chip">
              <span i18n class="kpi-label">Out-of-the-Box Mean</span>
              <strong>{{ report.out_of_box_mean_composite_pct }}%</strong>
            </div>
            <div class="kpi-chip highlight">
              <span i18n class="kpi-label">Fine-Tuning Gain</span>
              <strong i18n>+{{ report.fine_tuned_gain_pct }} pts</strong>
            </div>
            <div class="kpi-chip">
              <span i18n class="kpi-label">~700-Bed Annual Data Points</span>
              <strong>{{ report.reference_hospital_footprint.annual_discrete_data_points }}</strong>
            </div>
          </div>

          <div
            class="chart-bars"
            role="list"
            i18n-aria-label
            aria-label="Composite benchmark score by model"
          >
            @for (item of report.models; track item.model_id) {
              <div
                class="bar-row"
                role="listitem"
                [attr.data-testid]="'bench-bar-' + item.model_id"
              >
                <div class="bar-meta">
                  <strong>{{ item.display_name }}</strong>
                  <span class="tier-badge" [class.tuned]="item.is_fine_tuned">
                    @if (item.is_fine_tuned) {
                      <ng-container i18n>JAX/TPU Fine-Tuned</ng-container>
                    } @else {
                      <ng-container i18n>Out-of-the-Box</ng-container>
                    }
                  </span>
                </div>
                <div class="bar-track" aria-hidden="true">
                  <div
                    class="bar-fill"
                    [class.tuned]="item.is_fine_tuned"
                    [style.width.%]="item.mean_composite_score"
                  ></div>
                </div>
                <div class="bar-stats" i18n>
                  Composite: <strong>{{ item.mean_composite_score }}%</strong> · Constraint F1:
                  {{ item.mean_constraint_f1_score }}% · DES Attainment:
                  {{ item.mean_expert_attainment_pct }}% · {{ item.mean_latency_ms }} ms
                </div>
              </div>
            }
          </div>
        </mat-card>
      }

      <mat-card class="comp-card" data-testid="federated-litert-card">
        <div class="card-top-row">
          <div>
            <h2 i18n class="panel-title">
              Multi-Institutional Federated DP &amp; Chrome LiteRT Hot-Loader
            </h2>
            <p i18n class="panel-sub">
              Zero-PHI Federated Averaging across 7 partner hospitals &amp; On-Device INT4 AWQ
              verification.
            </p>
          </div>
          <div class="action-buttons">
            <button
              i18n
              type="button"
              mat-stroked-button
              (click)="runFederated.emit()"
              data-testid="btn-run-federated"
            >
              Run DP Federated Round
            </button>
            <button
              i18n
              type="button"
              mat-flat-button
              (click)="verifyChromeLitert.emit()"
              data-testid="btn-verify-chrome-litert"
            >
              Verify Chrome LiteRT INT4
            </button>
          </div>
        </div>

        @if (federatedStatus(); as fed) {
          <div class="fed-summary" data-testid="federated-status-summary" i18n>
            <strong>{{ fed.participating_institutions.length }} Partner Hospitals</strong> ({{
              fed.total_hospital_beds_covered
            }}
            licensed beds) · DP ε={{ fed.dp_epsilon }} · Consensus LOS Priors:
            {{ fed.aggregated_los_priors_days.join(', ') }} days · Zero-PHI Verified
          </div>
        }

        @if (chromeLitertStatus(); as litertMsg) {
          <div
            class="litert-banner"
            role="status"
            aria-live="polite"
            data-testid="chrome-litert-status"
          >
            <mat-icon aria-hidden="true">verified</mat-icon>
            <span>{{ litertMsg }}</span>
          </div>
        }
      </mat-card>
    </section>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .compendium-grid {
        display: flex;
        flex-direction: column;
        gap: 16px;
      }
      .comp-card {
        background: var(--sys-surface);
        border: 1px solid var(--sys-surface-border);
        border-radius: 12px;
        padding: 20px;
      }
      .card-top-row {
        display: flex;
        flex-wrap: wrap;
        justify-content: space-between;
        align-items: flex-start;
        gap: 12px;
        margin-bottom: 14px;
      }
      .panel-title {
        margin: 0;
        font-size: 17px;
        font-weight: 600;
      }
      .panel-sub {
        margin: 4px 0 0;
        font-size: 12px;
        color: var(--sys-text-secondary);
      }
      .summary-kpis,
      .action-buttons {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;
      }
      .kpi-chip {
        padding: 8px 12px;
        border-radius: 8px;
        border: 1px solid var(--sys-surface-border);
        background: var(--sys-background);
        display: flex;
        flex-direction: column;
        font-size: 13px;
      }
      .kpi-chip.highlight {
        border-color: var(--sys-primary);
      }
      .kpi-label {
        font-size: 11px;
        color: var(--sys-text-secondary);
      }
      .chart-bars {
        display: flex;
        flex-direction: column;
        gap: 12px;
        margin-top: 14px;
      }
      .bar-row {
        display: flex;
        flex-direction: column;
        gap: 4px;
      }
      .bar-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-size: 13px;
      }
      .tier-badge {
        padding: 2px 8px;
        border-radius: 999px;
        font-size: 11px;
        font-weight: 600;
        background: var(--sys-surface-variant);
        color: var(--sys-on-surface-variant);
      }
      .tier-badge.tuned {
        background: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .bar-track {
        height: 10px;
        border-radius: 999px;
        background: var(--sys-surface-variant);
        overflow: hidden;
      }
      .bar-fill {
        height: 100%;
        border-radius: 999px;
        background: var(--sys-text-secondary);
      }
      .bar-fill.tuned {
        background: var(--sys-primary);
      }
      .bar-stats,
      .fed-summary {
        font-size: 12px;
        color: var(--sys-text-secondary);
      }
      .litert-banner {
        margin-top: 12px;
        padding: 10px 12px;
        border-radius: 8px;
        background: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 13px;
      }
    `,
  ],
})
export class OptimizationModelComparisonComponent {
  /** Reproducible model compendium comparison report, or `null` before loading. */
  readonly comparison = input<ModelComparisonReportResponse | null>(null);
  /** Multi-institutional Federated Learning + Differential Privacy summary. */
  readonly federatedStatus = input<FederatedAggregationResponse | null>(null);
  /** Chrome On-Device ML LiteRT `.litertlm` hot-load verification banner message. */
  readonly chromeLitertStatus = input<string | null>(null);

  /** Emits serialized JSON when the clinician exports reproducible benchmark data. */
  readonly exportComparisonJson = output<string>();
  /** Emits when the clinician triggers a fresh Differential Privacy Federated round. */
  readonly runFederated = output<void>();
  /** Emits when the clinician verifies Chrome WebGPU/Wasm LiteRT INT4 hot-loading. */
  readonly verifyChromeLitert = output<void>();

  /**
   * Serializes `report` into formatted JSON and emits it via `exportComparisonJson`.
   *
   * @param report - Active `ModelComparisonReportResponse` payload.
   */
  handleExportJson(report: ModelComparisonReportResponse): void {
    this.exportComparisonJson.emit(JSON.stringify(report, null, 2));
  }
}
