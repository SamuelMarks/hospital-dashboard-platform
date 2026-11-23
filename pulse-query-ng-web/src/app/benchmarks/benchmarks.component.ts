/**
 * @fileoverview Component rendering benchmark scenarios and real-time execution progress telemetry.
 */

import { Component, inject, signal, OnInit, OnDestroy, computed } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatTabsModule } from '@angular/material/tabs';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { forkJoin, Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { BenchmarksService, SqlBenchmark, OptimizationBenchmark } from './benchmarks.service';
import { BenchmarkProgressService } from './benchmark-progress.service';
import { SqlSnippetComponent } from '../chat/conversation/sql-snippet.component';

/**
 * Component providing exploration of gold-standard text-to-SQL and Hospital Operations Optimization
 * benchmark datasets along with real-time SSE progress tracking during active evaluation runs.
 */
@Component({
  selector: 'app-benchmarks',
  imports: [
    MatCardModule,
    MatTabsModule,
    MatProgressSpinnerModule,
    MatProgressBarModule,
    MatIconModule,
    SqlSnippetComponent,
  ],
  templateUrl: './benchmarks.component.html',
  styles: [
    `
      .benchmarks-container {
        padding: 24px;
        max-width: 1200px;
        margin: 0 auto;
      }
      .header {
        margin-bottom: 24px;
      }
      .page-title {
        font-size: 1.5rem;
        font-weight: 300;
        margin: 0 0 4px;
      }
      .page-subtitle {
        color: var(--sys-text-secondary);
        margin: 0;
      }
      .error-box {
        padding: 16px;
        margin-bottom: 24px;
        border-left: 4px solid var(--sys-error);
        border-radius: 6px;
        background-color: var(--sys-error-container);
        color: var(--sys-on-error-container);
        display: flex;
        align-items: center;
        gap: 8px;
      }
      .progress-card {
        padding: 16px;
        margin-bottom: 20px;
        border-left: 4px solid var(--sys-primary);
        background-color: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .progress-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 8px;
      }
      .progress-title-row {
        display: flex;
        align-items: center;
        gap: 8px;
      }
      .progress-icon {
        color: var(--sys-primary);
      }
      .progress-model {
        font-size: 0.875rem;
        font-weight: 600;
      }
      .progress-counter {
        font-size: 0.75rem;
        font-family: monospace;
        color: var(--sys-text-secondary);
      }
      .progress-bar {
        margin-bottom: 8px;
      }
      .progress-meta {
        display: flex;
        justify-content: space-between;
        font-size: 0.75rem;
        color: var(--sys-text-secondary);
      }
      .loading-box {
        display: flex;
        justify-content: center;
        padding: 48px 0;
      }
      .tab-content {
        padding-top: 16px;
      }
      .sql-grid {
        display: grid;
        grid-template-columns: 1fr;
        gap: 24px;
      }
      .opt-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
        gap: 24px;
      }
      .benchmark-card {
        padding: 16px;
        border: 1px solid var(--sys-surface-border);
        background-color: var(--sys-surface);
      }
      .scenario-card {
        position: relative;
        display: flex;
        flex-direction: column;
        transition: border-color 0.15s ease;
      }
      .scenario-card:hover {
        border-color: var(--sys-primary);
      }
      .card-header-row {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        gap: 8px;
        margin-bottom: 8px;
      }
      .sql-card-title {
        font-size: 1.125rem;
        font-weight: 700;
        color: var(--sys-primary);
        margin: 0;
      }
      .scenario-title {
        font-size: 0.875rem;
        font-weight: 700;
        margin: 0;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .scenario-launch-btn {
        background: transparent;
        border: none;
        padding: 0;
        text-align: left;
        font: inherit;
        color: var(--sys-primary);
        cursor: pointer;
      }
      .scenario-launch-btn::after {
        content: '';
        position: absolute;
        inset: 0;
      }
      .scenario-launch-btn:focus-visible {
        outline: 2px solid var(--sys-primary);
        outline-offset: 2px;
      }
      .complexity-pill {
        padding: 4px 8px;
        font-size: 0.75rem;
        font-weight: 700;
        border-radius: 999px;
        flex-shrink: 0;
        background-color: var(--sys-surface-variant);
        color: var(--sys-on-surface-variant);
      }
      .card-body-text {
        margin: 0 0 16px;
        color: var(--sys-text-primary);
      }
      .scenario-prompt {
        font-size: 0.875rem;
        margin: 0 0 16px;
        flex-grow: 1;
        color: var(--sys-text-primary);
      }
      .gold-sql-heading {
        margin-bottom: 8px;
      }
      .gold-sql-label {
        font-size: 0.75rem;
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: var(--sys-text-secondary);
      }
      .scenario-meta-grid {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 8px;
        font-size: 0.75rem;
        margin-top: auto;
        padding: 8px;
        border-radius: 6px;
        background-color: var(--sys-surface-variant);
        color: var(--sys-on-surface-variant);
      }
    `,
  ],
})
export class BenchmarksComponent implements OnInit, OnDestroy {
  /** Injected benchmark data service. */
  private readonly benchmarksService = inject(BenchmarksService);
  /** Injected SSE benchmark progress tracker service. */
  private readonly progressService = inject(BenchmarkProgressService);
  /** Injected Angular router instance. */
  private readonly router = inject(Router);

  /** Active SSE stream subscription. */
  private progressSub?: Subscription;

  /** Loading state flag while fetching benchmark scenarios. */
  readonly loading = signal<boolean>(true);
  /** Error message banner content. */
  readonly error = signal<string | null>(null);

  /** Parsed SQL benchmark scenario items. */
  readonly sqlBenchmarks = signal<SqlBenchmark[]>([]);
  /** Parsed Hospital Operations Optimization benchmark scenario items. */
  readonly optimizationBenchmarks = signal<OptimizationBenchmark[]>([]);

  /** Valid text-to-SQL benchmark count. */
  readonly sqlCount = signal<number>(0);
  /** Valid optimization benchmark count. */
  readonly optimizationCount = signal<number>(0);

  /** Signal exposing live benchmark progress telemetry. */
  readonly progress = this.progressService.progress;

  /** Computed percentage of completed benchmarks. */
  readonly progressPercent = computed<number>(() => {
    const p = this.progress();
    if (!p || p.total <= 0) return 0;
    return Math.min(100, Math.round((p.completed / p.total) * 100));
  });

  /**
   * Initializes component by loading datasets and establishing progress SSE listener.
   */
  ngOnInit(): void {
    this.progressSub = this.progressService.connect().subscribe({
      error: () => {
        // SSE stream connection errors are handled non-blockingly
      },
    });

    forkJoin({
      sql: this.benchmarksService.getSqlBenchmarks(),
      optimization: this.benchmarksService.getOptimizationBenchmarks(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ sql, optimization }) => {
          this.sqlBenchmarks.set(sql);
          this.sqlCount.set(sql.filter((s) => s.question).length);

          this.optimizationBenchmarks.set(optimization);
          this.optimizationCount.set(optimization.length);
        },
        error: (err: { message?: string }) => {
          this.error.set(
            err.message ||
              $localize`:@@msg_failed_to_load_benchmarks_eb88f0:Failed to load benchmarks.`,
          );
        },
      });
  }

  /**
   * Cleans up SSE subscription when navigating away from the view.
   */
  ngOnDestroy(): void {
    this.progressSub?.unsubscribe();
    this.progressService.disconnect();
  }

  /**
   * Navigates to the Hospital Optimization Copilot pre-filled with the selected benchmark prompt and use case.
   *
   * @param item Selected optimization benchmark scenario item.
   */
  launchOptimizationScenario(item: OptimizationBenchmark): void {
    this.router.navigate(['/optimization'], {
      queryParams: {
        prompt: item.prompt,
        useCase: item.use_case ?? 'service_unit',
      },
    });
  }
}
