/**
 * @fileoverview Interactive natural-language / SQL query execution bar displayed inside
 * SQL dashboard widgets configured with `allowNaturalText`.
 */

import { Component, input, model, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { ProcessorOption } from '../shared/services/processor-catalog.service';
import { extractEventInputValue } from '../shared/utils/dom-event.utils';

/**
 * Standalone inline query execution bar with processor selector, input box, and generated SQL preview.
 */
@Component({
  selector: 'app-widget-natural-query-bar',
  imports: [MatButtonModule],
  template: `
    <div class="natural-text-bar" data-testid="widget-natural-text-bar">
      <div class="natural-text-controls">
        <select
          data-testid="widget-processor-select"
          class="processor-select"
          [value]="activeProcessor()"
          (change)="onProcessorChange($event)"
          i18n-aria-label
          aria-label="Select query processor or model"
        >
          @for (proc of availableProcessors(); track proc.id) {
            <option [value]="proc.id">{{ proc.name }}</option>
          }
        </select>
        <input
          type="text"
          data-testid="widget-natural-text-input"
          class="natural-text-input"
          [value]="naturalTextInput()"
          [placeholder]="placeholderText()"
          (input)="onNaturalTextChange($event)"
          (keydown.enter)="runQuery.emit()"
          i18n-aria-label
          aria-label="Enter natural text or SQL query for this widget"
        />
        <button
          type="button"
          mat-stroked-button
          data-testid="btn-submit-natural-text"
          class="run-inline-btn"
          (click)="runQuery.emit()"
          [disabled]="isLoading() || !naturalTextInput().trim()"
          i18n-aria-label
          aria-label="Run natural text query"
        >
          <span i18n>Run</span>
        </button>
      </div>
      @if (generatedSql(); as sql) {
        <div
          class="generated-sql-caption"
          [title]="sql"
          aria-live="polite"
          data-testid="widget-generated-sql"
        >
          <span i18n>SQL:</span> {{ sql }}
        </div>
      }
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .natural-text-bar {
        padding: 8px 16px;
        border-bottom: 1px solid var(--sys-surface-border);
        display: flex;
        flex-direction: column;
        gap: 4px;
        background-color: var(--sys-surface-variant);
      }
      .natural-text-controls {
        display: flex;
        align-items: center;
        gap: 8px;
      }
      .processor-select,
      .natural-text-input {
        padding: 4px 8px;
        font-size: 0.75rem;
        border-radius: 4px;
        border: 1px solid var(--sys-surface-border);
        background-color: var(--sys-surface);
        color: var(--sys-text-primary);
      }
      .natural-text-input {
        flex-grow: 1;
      }
      .run-inline-btn {
        font-size: 0.75rem;
      }
      .generated-sql-caption {
        font-size: 11px;
        font-family: monospace;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        color: var(--sys-text-secondary);
      }
    `,
  ],
})
export class WidgetNaturalQueryBarComponent {
  /** Two-way bound active processor identifier (`[(activeProcessor)]`). */
  readonly activeProcessor = model<string>('SQL');
  /** Two-way bound natural-language or SQL input text (`[(naturalTextInput)]`). */
  readonly naturalTextInput = model<string>('');
  /** Selectable processor options (`SQL [no model]`, Ollama, and cloud models). */
  readonly availableProcessors = input<readonly ProcessorOption[]>([]);
  /** Input placeholder text. */
  readonly placeholderText = input<string>('');
  /** Generated SQL string from the latest LLM execution, if applicable. */
  readonly generatedSql = input<string | null>(null);
  /** Whether the parent widget is currently refreshing. */
  readonly isLoading = input<boolean>(false);

  /** Emits when the clinician triggers execution via Enter or the Run button. */
  readonly runQuery = output<void>();

  /**
   * Updates `activeProcessor` when a non-empty option is selected.
   *
   * @param event - DOM change event from the `<select>` control.
   */
  onProcessorChange(event: Event): void {
    const val = extractEventInputValue(event).trim();
    if (val) {
      this.activeProcessor.set(val);
    }
  }

  /**
   * Synchronizes `naturalTextInput` with DOM `<input>` edits.
   *
   * @param event - DOM input event.
   */
  onNaturalTextChange(event: Event): void {
    this.naturalTextInput.set(extractEventInputValue(event));
  }
}
