/**
 * @fileoverview Widget execution error state overlay presenting actionable remediation
 * for missing DuckDB tables, storage lock errors, and query failures.
 */

import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

/**
 * Standalone error overlay rendered inside a widget card when execution fails.
 */
@Component({
  selector: 'app-widget-error-state',
  imports: [MatButtonModule, MatIconModule],
  template: `
    <div
      class="center-overlay overlay-padded"
      role="alert"
      data-testid="error-state"
      style="color: var(--sys-error)"
    >
      @if (isMissingTableError()) {
        <mat-icon aria-hidden="true" class="overlay-icon-lg">table_rows</mat-icon>
        <strong i18n class="overlay-title">Dataset Not Found</strong>
        <span i18n class="overlay-caption"
          >The analytics table referenced in this query is missing or not yet ingested.</span
        >
      } @else if (isDbUnavailableError()) {
        <mat-icon aria-hidden="true" class="overlay-icon-lg">storage</mat-icon>
        <strong i18n class="overlay-title">Database Storage Error</strong>
        <span class="overlay-caption">{{ errorMessage() }}</span>
      } @else {
        <mat-icon aria-hidden="true" class="overlay-icon-lg">warning</mat-icon>
        <span class="overlay-error-text">{{ errorMessage() }}</span>
      }

      <div class="overlay-actions-row">
        <button
          i18n
          type="button"
          mat-stroked-button
          (click)="retry.emit()"
          data-testid="btn-retry-widget"
        >
          <mat-icon aria-hidden="true">refresh</mat-icon> Retry
        </button>
        <button
          i18n
          type="button"
          mat-stroked-button
          (click)="openDiagnostics.emit()"
          data-testid="btn-diagnostics-widget"
        >
          <mat-icon aria-hidden="true">build</mat-icon> Diagnostics
        </button>
        @if (isEditMode()) {
          <button
            i18n
            type="button"
            mat-stroked-button
            (click)="fixQuery.emit()"
            data-testid="btn-fix-query"
          >
            Fix Query
          </button>
        }
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: contents;
      }
      .center-overlay {
        position: absolute;
        inset: 0;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        background: color-mix(in srgb, var(--sys-surface) 85%, transparent);
        backdrop-filter: blur(2px);
        z-index: 10;
      }
      .overlay-padded {
        padding: 16px;
      }
      .overlay-icon-lg {
        font-size: 36px;
        width: 36px;
        height: 36px;
        margin-bottom: 8px;
      }
      .overlay-title {
        font-size: 0.875rem;
        font-weight: 600;
        margin-bottom: 4px;
      }
      .overlay-caption {
        font-size: 0.75rem;
        text-align: center;
        margin-bottom: 12px;
      }
      .overlay-error-text {
        font-size: 0.875rem;
        font-weight: 500;
        text-align: center;
        margin-bottom: 12px;
      }
      .overlay-actions-row {
        display: flex;
        gap: 8px;
        align-items: center;
        flex-wrap: wrap;
        justify-content: center;
      }
    `,
  ],
})
export class WidgetErrorStateComponent {
  /** Error message string reported by widget execution. */
  readonly errorMessage = input.required<string>();
  /** Whether the error indicates a missing DuckDB table. */
  readonly isMissingTableError = input<boolean>(false);
  /** Whether the error indicates database storage lock or unavailability. */
  readonly isDbUnavailableError = input<boolean>(false);
  /** Whether the parent dashboard is in edit mode (showing `Fix Query`). */
  readonly isEditMode = input<boolean>(false);

  /** Emits when the clinician clicks `Retry`. */
  readonly retry = output<void>();
  /** Emits when the clinician clicks `Diagnostics`. */
  readonly openDiagnostics = output<void>();
  /** Emits when the clinician clicks `Fix Query` in edit mode. */
  readonly fixQuery = output<void>();
}
