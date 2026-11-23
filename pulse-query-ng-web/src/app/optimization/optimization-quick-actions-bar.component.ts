/**
 * @fileoverview "What I Can Do" capabilities summary, one-click Quick Actions grid,
 * Signal Forms conversational prompt bar, and follow-up suggestion pills for `OptimizationComponent`.
 */

import { Component, input, model, output } from '@angular/core';
import { FormField, FormRoot, form, required } from '@angular/forms/signals';
import { MatIconModule } from '@angular/material/icon';
import { QuickActionDefinitionSchema } from '../api-client';
import { QuickActionType } from './optimization.store';

/**
 * Standalone Quick Actions & Conversational Optimization Copilot composer card.
 */
@Component({
  selector: 'app-optimization-quick-actions-bar',
  imports: [FormRoot, FormField, MatIconModule],
  template: `
    <section class="alpha-copilot-card" aria-labelledby="what-i-can-do-heading">
      <h2 i18n id="what-i-can-do-heading" class="alpha-section-heading">What I Can Do</h2>
      <p i18n class="alpha-intro">
        I can help you analyze this patient census data and iteratively optimize hospital
        operations:
      </p>
      <ul class="alpha-capabilities-list">
        <li i18n>
          <strong>Patient days by unit</strong> - How many patient days each hospital unit had
        </li>
        <li i18n>
          <strong>Patient days by service</strong> - How many patient days each medical service had
        </li>
        <li i18n>
          <strong>Combined breakdowns</strong> - Detailed analysis by both unit and service
        </li>
        <li i18n>
          <strong>Specific queries &amp; MPAX constraints</strong> - Iteratively add or modify bed
          capacities, service-unit locks, BEDS/POINTS blocks, and nurse staffing rules
        </li>
      </ul>

      <h2 i18n id="quick-actions-heading" class="alpha-section-heading">Quick Actions</h2>
      <p i18n class="alpha-intro">
        Use the buttons below for common analyses, or ask me any question about your data:
      </p>

      <div class="quick-actions-grid" role="group" aria-labelledby="quick-actions-heading">
        @for (qa of quickActions(); track qa.action_id) {
          <button
            type="button"
            class="quick-action-chip"
            (click)="executeQuickAction.emit(qa.action_id)"
            [disabled]="isLoading()"
            [attr.data-testid]="'quick-action-' + qa.action_id"
          >
            <span class="chip-icon" aria-hidden="true">{{ qa.icon }}</span>
            <span class="chip-label">{{ qa.label }}</span>
          </button>
        }
      </div>

      <form class="alpha-chat-composer" [formRoot]="promptForm" (submit)="handleSubmit()">
        <label for="optimization-prompt-input" class="sr-only" i18n>
          Natural language optimization prompt
        </label>
        <textarea
          id="optimization-prompt-input"
          rows="2"
          class="alpha-chat-textarea"
          [formField]="promptForm"
          placeholder="Type your message here..."
          i18n-placeholder
          data-testid="input-optimization-prompt"
        ></textarea>
        <div class="alpha-composer-actions">
          <div class="composer-left-tools">
            <label
              class="alpha-attach-btn"
              for="custom-census-csv-input"
              i18n-aria-label
              aria-label="Attach non-PHI hospital census CSV"
              data-testid="btn-attach-census-csv"
            >
              <mat-icon aria-hidden="true">attach_file</mat-icon>
              <span i18n class="attach-label">Attach Non-PHI CSV</span>
            </label>
            <input
              id="custom-census-csv-input"
              type="file"
              [attr.accept]="'.csv,text/csv'"
              class="sr-only"
              (change)="onCsvFileSelected($event)"
              data-testid="input-census-csv-file"
            />
            <span i18n class="composer-context-badge">
              Active Model: <strong>{{ selectedModelId() }}</strong>
            </span>
          </div>
          <button
            type="submit"
            class="alpha-send-btn"
            [disabled]="isLoading() || promptForm().invalid()"
            i18n-aria-label
            aria-label="Submit optimization prompt"
            data-testid="btn-submit-optimization"
          >
            <mat-icon aria-hidden="true">arrow_upward</mat-icon>
          </button>
        </div>
      </form>
      <p i18n class="alpha-disclaimer">LLMs can make mistakes. Check important info.</p>

      @if (clarifyingQuestions().length > 0) {
        <div
          class="clarifying-bar"
          role="region"
          i18n-aria-label
          aria-label="Clarifying questions from Copilot"
          data-testid="clarifying-questions-bar"
        >
          <span i18n class="suggestions-label">Clarify operational target:</span>
          @for (q of clarifyingQuestions(); track q) {
            <button
              type="button"
              class="suggestion-pill"
              (click)="applySuggestion.emit(q)"
              data-testid="btn-clarifying-question"
            >
              {{ q }}
            </button>
          }
        </div>
      }

      @if (followUpSuggestions().length > 0) {
        <div
          class="suggestions-bar"
          role="region"
          i18n-aria-label
          aria-label="Suggested follow-up iterations"
        >
          <span i18n class="suggestions-label">Try next iteration:</span>
          @for (suggestion of followUpSuggestions(); track suggestion) {
            <button
              type="button"
              class="suggestion-pill"
              (click)="applySuggestion.emit(suggestion)"
              data-testid="btn-followup-suggestion"
            >
              {{ suggestion }}
            </button>
          }
        </div>
      }
    </section>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .alpha-copilot-card {
        background: var(--sys-surface);
        border: 1px solid var(--sys-surface-border);
        border-radius: 12px;
        padding: 20px;
      }
      .alpha-section-heading {
        font-size: 19px;
        font-weight: 600;
        margin: 0 0 8px;
        padding-bottom: 6px;
        border-bottom: 1px solid var(--sys-surface-border);
      }
      .alpha-intro {
        margin: 4px 0 0;
        color: var(--sys-text-secondary);
        font-size: 13px;
      }
      .alpha-capabilities-list {
        margin: 8px 0 18px 20px;
        padding: 0;
        display: flex;
        flex-direction: column;
        gap: 6px;
        font-size: 14px;
      }
      .quick-actions-grid,
      .suggestions-bar,
      .clarifying-bar,
      .composer-left-tools {
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        gap: 10px;
      }
      .alpha-attach-btn {
        display: inline-flex;
        align-items: center;
        gap: 4px;
        padding: 4px 10px;
        border-radius: 999px;
        border: 1px solid var(--sys-surface-border);
        background: var(--sys-surface-variant);
        color: var(--sys-on-surface-variant);
        font-size: 12px;
        font-weight: 500;
        cursor: pointer;
      }
      .quick-action-chip {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        padding: 8px 14px;
        border-radius: 8px;
        border: 1px solid var(--sys-surface-border);
        background: var(--sys-surface-variant);
        color: var(--sys-on-surface-variant);
        font-size: 13px;
        font-weight: 500;
        cursor: pointer;
      }
      .alpha-chat-composer {
        display: flex;
        flex-direction: column;
        gap: 8px;
        padding: 14px;
        margin-top: 14px;
        border-radius: 12px;
        border: 1px solid var(--sys-surface-border);
        background: var(--sys-background);
      }
      .alpha-chat-textarea {
        width: 100%;
        border: none;
        outline: none;
        background: transparent;
        color: var(--sys-text-primary);
        font: inherit;
        font-size: 14px;
      }
      .alpha-composer-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      .composer-context-badge,
      .suggestions-label,
      .alpha-disclaimer {
        font-size: 12px;
        color: var(--sys-text-secondary);
      }
      .alpha-send-btn {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        border: 0;
        background: var(--sys-primary);
        color: var(--sys-on-primary);
        cursor: pointer;
      }
      .alpha-send-btn:disabled {
        opacity: 0.45;
      }
      .suggestion-pill {
        padding: 4px 10px;
        border-radius: 999px;
        font-size: 12px;
        font-weight: 600;
        border: 1px dashed var(--sys-primary);
        background: transparent;
        color: var(--sys-primary);
        cursor: pointer;
      }
      .sr-only {
        position: absolute;
        width: 1px;
        height: 1px;
        overflow: hidden;
        clip: rect(0, 0, 0, 0);
      }
    `,
  ],
})
export class OptimizationQuickActionsBarComponent {
  /** Two-way bound conversational optimization prompt text (`[(prompt)]`). */
  readonly prompt = model<string>('');
  /** Visible one-click Quick Actions for the active clinical use case. */
  readonly quickActions = input<readonly QuickActionDefinitionSchema[]>([]);
  /** Active model identifier displayed in the composer context badge. */
  readonly selectedModelId = input<string>('');
  /** Whether an optimization or quick-action request is currently running. */
  readonly isLoading = input<boolean>(false);
  /** Suggested follow-up natural-language iterations. */
  readonly followUpSuggestions = input<readonly string[]>([]);
  /** Clarifying questions surfaced when the clinician's prompt is underspecified. */
  readonly clarifyingQuestions = input<readonly string[]>([]);

  /** Emits the selected Quick Action identifier when clicked. */
  readonly executeQuickAction = output<QuickActionType>();
  /** Emits when the conversational prompt form is submitted. */
  readonly submitPrompt = output<void>();
  /** Emits a follow-up suggestion string when clicked. */
  readonly applySuggestion = output<string>();
  /** Emits non-PHI hospital census CSV text uploaded by clinic/hospital staff. */
  readonly uploadCensusCsv = output<{ hospitalName: string; csvText: string }>();

  /** Signal Form validating that `prompt` is non-empty. */
  readonly promptForm = form(this.prompt, (f) => {
    required(f, { message: $localize`:@@msg_prompt_is_required_468cfb:Prompt is required` });
  });

  /**
   * Emits `submitPrompt` when the Signal Form is valid and trimmed `prompt` is non-empty.
   */
  handleSubmit(): void {
    if (this.promptForm().invalid() || !this.prompt().trim()) return;
    this.submitPrompt.emit();
  }

  /**
   * Emits normalized `{ hospitalName, csvText }` when non-empty CSV text is provided.
   *
   * @param rawFileName - Source CSV filename.
   * @param csvText - Raw CSV text content.
   */
  emitCsvPayload(rawFileName: string, csvText: string): void {
    if (!csvText.trim()) return;
    const hospitalName = rawFileName.replace(/\.csv$/i, '').trim() || 'Custom Partner Hospital';
    this.uploadCensusCsv.emit({ hospitalName, csvText });
  }

  /**
   * Reads a selected `.csv` file from the hidden file input and delegates to `emitCsvPayload`.
   *
   * @param event - DOM file input `change` event.
   */
  onCsvFileSelected(event: Event): void {
    const target = event.target;
    if (!(target instanceof HTMLInputElement)) return;
    const file = target.files?.item(0);
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      this.emitCsvPayload(file.name, String(reader.result));
    };
    reader.readAsText(file);
  }
}
