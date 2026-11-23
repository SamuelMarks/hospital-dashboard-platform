/**
 * @fileoverview Markdown text editor component for configuring and saving TEXT dashboard widgets.
 */
import { Component, input, model, signal, linkedSignal, inject } from '@angular/core';
import { FormRoot, FormField, form, required } from '@angular/forms/signals';
import { DashboardsService, WidgetUpdate } from '../api-client';
import { extractApiErrorMessage } from '../core/error.utils';
import { LoggerService } from '../core/logging/logger.service';
import { LOCAL_DRAFT_WIDGET_ID } from '../dashboard/widget-builder/widget-builder.store';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';

/**
 * Editor component for authoring and persisting markdown content in a TEXT widget.
 */
@Component({
  selector: 'app-text-editor',
  imports: [
    FormRoot,
    FormField,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],

  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        height: 100%;
      }
      form {
        flex: 1;
        display: flex;
        flex-direction: column;
        padding: 16px;
        gap: 16px;
        min-height: 0;
      }
      mat-form-field {
        flex: 1;
        width: 100%;
        min-height: 0;
      }
      textarea {
        font-family: monospace;
        resize: none;
        height: 100% !important;
        min-height: 200px;
      }
      .footer {
        display: flex;
        justify-content: flex-end;
        padding: 8px 16px;
        border-top: 1px solid var(--sys-surface-border);
      }
      .save-error {
        margin: 0 16px 8px;
        padding: 8px 12px;
        border-radius: 4px;
        background-color: var(--sys-error-container);
        color: var(--sys-on-error-container);
        font-size: 13px;
      }
      .btn-spinner {
        margin-right: 8px;
      }
    `,
  ],
  template: `
    <form [formRoot]="form" (submit)="save()">
      <mat-form-field appearance="outline">
        <mat-label i18n>Markdown Content</mat-label>
        <textarea
          matInput
          [formField]="form.content"
          i18n-placeholder
          placeholder="# Header

      **Bold Text**

      - List Item"
        ></textarea>
        <mat-hint i18n>Supports basic Markdown syntax.</mat-hint>
      </mat-form-field>
    </form>

    @if (saveError()) {
      <div class="save-error" role="alert" aria-live="assertive" data-testid="text-editor-error">
        {{ saveError() }}
      </div>
    }

    <div class="footer">
      <button
        i18n
        type="button"
        mat-flat-button
        (click)="save()"
        [disabled]="form().invalid() || isRunning()"
      >
        @if (isRunning()) {
          <mat-spinner
            diameter="18"
            class="btn-spinner"
            i18n-aria-label
            aria-label="Saving markdown content"
          ></mat-spinner>
        }
        Save Content
      </button>
    </div>
  `,
})
export class TextEditorComponent {
  /** Backend dashboards API service. */
  private readonly dashboardsApi = inject(DashboardsService);
  /** Centralized diagnostic logger service. */
  private readonly logger = inject(LoggerService);

  /** Parent dashboard ID containing the widget. */
  readonly dashboardId = input<string>('');

  /** Target widget ID being edited. */
  readonly widgetId = input<string>('');

  /** Two-way bound markdown content string for the editor (`[(content)]`). */
  readonly content = model<string>('');

  /** Whether a save request is currently in flight. */
  readonly isRunning = signal(false);

  /** Localized error message when saving markdown content fails, or `null`. */
  readonly saveError = signal<string | null>(null);

  /** Reactive signal model synchronized with `content`. */
  readonly formModel = linkedSignal(() => ({ content: this.content() }));

  /** Signal-based form instance enforcing required markdown content. */
  readonly form = form(this.formModel, (f) => {
    required(f.content);
  });

  /** Persists the current markdown content to the backend widget configuration. */
  save(): void {
    if (this.form().invalid()) return;

    const val = this.formModel().content;
    this.saveError.set(null);
    if (this.widgetId() === LOCAL_DRAFT_WIDGET_ID) {
      this.content.set(val);
      return;
    }

    this.isRunning.set(true);
    const update: WidgetUpdate = {
      config: { content: val },
    };

    this.dashboardsApi
      .updateWidgetApiV1DashboardsWidgetsWidgetIdPut(this.widgetId(), update)
      .pipe(finalize(() => this.isRunning.set(false)))
      .subscribe({
        next: () => this.content.set(val),
        error: (err: unknown) => {
          this.logger.error('Failed to save text widget', err);
          this.saveError.set(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_failed_to_save_text_widget_66d75e:Failed to save text widget`,
            ),
          );
        },
      });
  }
}
