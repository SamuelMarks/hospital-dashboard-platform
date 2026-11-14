/**
 * @fileoverview Dashboard widget header toolbar displaying title, type/processor chips,
 * subtitle, and action buttons (focus, simulate, CSV export, duplicate, edit, delete, refresh).
 */

import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { WidgetResponse } from '../api-client';

/**
 * Standalone header bar and action buttons for a dashboard widget card.
 */
@Component({
  selector: 'app-widget-header-actions',
  imports: [MatButtonModule, MatChipsModule, MatIconModule, MatTooltipModule],
  template: `
    <div class="widget-header-row">
      <div class="title-area">
        <div class="title-row">
          <span class="title-text" [title]="widget().title">
            {{ widget().title }}
          </span>
          <mat-chip-set>
            <mat-chip class="widget-chip" highlighted>{{ widget().type }}</mat-chip>
            @if (allowsNaturalText()) {
              <mat-chip class="widget-chip" data-testid="chip-widget-processor">
                {{ processorDisplayLabel() }}
              </mat-chip>
            }
          </mat-chip-set>
        </div>
        @if (subtitle(); as sub) {
          <span
            class="subtitle-text"
            [title]="sub"
            [matTooltip]="sub"
            data-testid="widget-subtitle"
            >{{ sub }}</span
          >
        }
      </div>

      <div class="action-group">
        <button
          type="button"
          mat-icon-button
          [attr.aria-label]="focusLabel()"
          [attr.aria-pressed]="isFocused()"
          class="icon-btn-compact"
          (click)="toggleFocus.emit()"
          [matTooltip]="focusLabel()"
          data-testid="focus-widget-btn"
          style="color: var(--sys-secondary)"
        >
          <mat-icon aria-hidden="true">{{
            isFocused() ? 'close_fullscreen' : 'open_in_full'
          }}</mat-icon>
        </button>

        @if (widget().type === 'SQL') {
          <button
            type="button"
            mat-icon-button
            i18n-aria-label
            aria-label="Simulate Scenario"
            class="icon-btn-compact"
            (click)="simulate.emit()"
            i18n-matTooltip
            matTooltip="Simulate Scenario"
            style="color: var(--sys-secondary)"
          >
            <mat-icon aria-hidden="true">science</mat-icon>
          </button>
        }

        <button
          type="button"
          mat-icon-button
          i18n-aria-label
          aria-label="Export Data"
          class="icon-btn-compact"
          (click)="exportData.emit()"
          i18n-matTooltip
          matTooltip="Export Data"
          data-testid="btn-export-widget"
          style="color: var(--sys-secondary)"
        >
          <mat-icon aria-hidden="true">download</mat-icon>
        </button>

        @if (isEditMode()) {
          <button
            type="button"
            mat-icon-button
            i18n-aria-label
            aria-label="Duplicate"
            class="icon-btn-compact"
            (click)="duplicate.emit()"
            i18n-matTooltip
            matTooltip="Duplicate"
            data-testid="btn-duplicate"
            style="color: var(--sys-secondary)"
          >
            <mat-icon aria-hidden="true">content_copy</mat-icon>
          </button>
          <button
            type="button"
            mat-icon-button
            i18n-aria-label
            aria-label="Edit"
            class="icon-btn-compact"
            (click)="edit.emit()"
            i18n-matTooltip
            matTooltip="Edit"
            data-testid="btn-edit"
            style="color: var(--sys-secondary)"
          >
            <mat-icon aria-hidden="true">edit</mat-icon>
          </button>
          <button
            type="button"
            mat-icon-button
            i18n-aria-label
            aria-label="Delete"
            class="icon-btn-compact"
            (click)="delete.emit()"
            i18n-matTooltip
            matTooltip="Delete"
            data-testid="btn-delete"
            style="color: var(--sys-error)"
          >
            <mat-icon aria-hidden="true">delete</mat-icon>
          </button>
        }

        @if (widget().type !== 'TEXT') {
          <button
            type="button"
            mat-icon-button
            i18n-aria-label
            aria-label="Refresh"
            class="icon-btn-compact"
            (click)="refresh.emit()"
            [disabled]="isLoading()"
            i18n-matTooltip
            matTooltip="Refresh"
            style="color: var(--sys-primary)"
          >
            <mat-icon aria-hidden="true" [class.animate-spin]="isLoading()">refresh</mat-icon>
          </button>
        }
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .widget-header-row {
        padding: 12px 16px;
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        border-bottom: 1px solid var(--sys-surface-border);
        min-height: 48px;
        gap: 8px;
      }
      .title-area {
        flex: 1;
        min-width: 0;
        display: flex;
        flex-direction: column;
        align-items: flex-start;
        gap: 2px;
      }
      .title-row {
        display: flex;
        align-items: center;
        gap: 8px;
        width: 100%;
        min-width: 0;
      }
      .title-text {
        font-size: 0.875rem;
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 0.5px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .subtitle-text {
        font-size: 0.75rem;
        line-height: 1.35;
        color: var(--sys-text-secondary);
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        text-overflow: ellipsis;
        max-width: 100%;
      }
      .widget-chip {
        --mdc-chip-label-text-color: var(--sys-on-surface-variant);
        transform: scale(0.8);
        margin-left: -4px;
      }
      .action-group {
        display: flex;
        gap: 4px;
        align-items: center;
        margin-right: -8px;
      }
      .icon-btn-compact {
        width: 32px;
        height: 32px;
        padding: 0;
        display: flex;
        align-items: center;
        justify-content: center;
      }
      .icon-btn-compact mat-icon {
        font-size: 18px;
        width: 18px;
        height: 18px;
      }
      .animate-spin {
        animation: spin 1s linear infinite;
      }
      @media (prefers-reduced-motion: reduce) {
        .animate-spin {
          animation: none;
        }
      }
      @keyframes spin {
        from {
          transform: rotate(0deg);
        }
        to {
          transform: rotate(360deg);
        }
      }
    `,
  ],
})
export class WidgetHeaderActionsComponent {
  /** Widget metadata model. */
  readonly widget = input.required<WidgetResponse>();
  /** Optional subtitle caption displayed beneath the widget title. */
  readonly subtitle = input<string | null>(null);
  /** Whether the widget supports interactive natural-text querying. */
  readonly allowsNaturalText = input<boolean>(false);
  /** Localized display label for the active query processor chip. */
  readonly processorDisplayLabel = input<string>('');
  /** Whether this widget currently holds dashboard focus/fullscreen mode. */
  readonly isFocused = input<boolean>(false);
  /** Localized label for the focus/fullscreen toggle button. */
  readonly focusLabel = input<string>('');
  /** Whether the parent dashboard is in layout edit mode. */
  readonly isEditMode = input<boolean>(false);
  /** Whether this widget is currently refreshing its execution payload. */
  readonly isLoading = input<boolean>(false);

  /** Emits when the focus/fullscreen button is clicked. */
  readonly toggleFocus = output<void>();
  /** Emits when the Simulate Scenario button is clicked. */
  readonly simulate = output<void>();
  /** Emits when the Export Data CSV button is clicked. */
  readonly exportData = output<void>();
  /** Emits when the Duplicate button is clicked in edit mode. */
  readonly duplicate = output<void>();
  /** Emits when the Edit button is clicked in edit mode. */
  readonly edit = output<void>();
  /** Emits when the Delete button is clicked in edit mode. */
  readonly delete = output<void>();
  /** Emits when the manual Refresh button is clicked. */
  readonly refresh = output<void>();
}
