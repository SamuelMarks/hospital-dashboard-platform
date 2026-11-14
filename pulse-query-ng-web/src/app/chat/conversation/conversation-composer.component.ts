/**
 * @fileoverview Chat message composer component with Signal Forms (`@angular/forms/signals`),
 * model combatant selection chips, live connection status indicators, and Enter-to-send handling.
 */

import { TextFieldModule } from '@angular/cdk/text-field';
import { Component, input, model, output } from '@angular/core';
import { FormField, FormRoot, disabled, form } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ModelInfo } from '../../api-client';

/**
 * Computes the CSS indicator class (`'connected'`, `'degraded'`, or `'error'`) for a model's status dot.
 *
 * @param model - Model descriptor to inspect.
 * @returns Status dot CSS class name.
 */
export function resolveModelStatusClass(model: ModelInfo): string {
  const st = model.status || 'connected';
  if (st === 'connected') return 'connected';
  if (st === 'degraded' || st === 'unconfigured') return 'degraded';
  return 'error';
}

/**
 * Formats a diagnostic tooltip describing a model's provider, status, latency, error, and remediation.
 *
 * @param model - Model descriptor to format.
 * @returns Human-readable diagnostic tooltip text.
 */
export function formatModelStatusTooltip(model: ModelInfo): string {
  const status = model.status || 'connected';
  const latency = model.latency_ms != null ? ` (${model.latency_ms}ms)` : '';
  const err = model.error_message ? ` — ${model.error_message}` : '';
  const rem = model.remediation ? ` | Fix: ${model.remediation}` : '';
  return `${model.provider.toUpperCase()}: ${status}${latency}${err}${rem}`;
}

/**
 * Standalone chat composer with Signal Forms binding, model selector chips, and connection verification.
 */
@Component({
  selector: 'app-conversation-composer',
  imports: [
    FormRoot,
    FormField,
    TextFieldModule,
    MatButtonModule,
    MatChipsModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatTooltipModule,
  ],
  template: `
    <div class="composer-container mat-elevation-z4">
      @if (availableModels().length > 0) {
        <div class="model-selector">
          <mat-chip-listbox multiple i18n-aria-label aria-label="Select Models to Query">
            @for (modelItem of availableModels(); track modelItem.id) {
              <mat-chip-option
                [selected]="selectedModelIds().includes(modelItem.id)"
                (click)="toggleModel.emit(modelItem.id)"
              >
                <span [matTooltip]="modelStatusTooltip(modelItem)">
                  <span
                    class="status-dot"
                    [class]="modelStatusClass(modelItem)"
                    aria-hidden="true"
                  ></span>
                  {{ modelItem.name }}
                </span>
              </mat-chip-option>
            }
          </mat-chip-listbox>

          <button
            type="button"
            mat-stroked-button
            data-testid="btn-verify-models"
            (click)="verifyConnections.emit()"
          >
            <mat-icon aria-hidden="true">sync</mat-icon>
            <span i18n>Verify Connections</span>
          </button>
        </div>
      }

      <form [formRoot]="composerForm" (submit)="submitPrompt()">
        <mat-form-field appearance="outline" subscriptSizing="dynamic" class="w-full">
          <textarea
            matInput
            [formField]="composerForm"
            i18n-aria-label
            aria-label="Ask about hospital data"
            i18n-placeholder
            placeholder="Ask about hospital data..."
            (keydown.enter)="handleEnter($event)"
            cdkTextareaAutosize
            cdkAutosizeMinRows="1"
            cdkAutosizeMaxRows="5"
          ></textarea>
          <button
            type="button"
            mat-icon-button
            matSuffix
            (click)="submitPrompt()"
            [disabled]="!inputText().trim() || isGenerating()"
            i18n-aria-label
            aria-label="Send Message"
          >
            <mat-icon aria-hidden="true">send</mat-icon>
          </button>
        </mat-form-field>
      </form>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        flex-shrink: 0;
      }
      .composer-container {
        padding: 16px;
        background-color: var(--sys-surface);
        border-top: 1px solid var(--sys-surface-border);
        position: relative;
        z-index: 10;
      }
      .model-selector {
        padding-bottom: 12px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 8px;
        flex-wrap: wrap;
      }
      .status-dot {
        display: inline-block;
        width: 8px;
        height: 8px;
        border-radius: 50%;
        margin-right: 6px;
      }
      .status-dot.connected {
        background-color: #2e7d32;
      }
      .status-dot.degraded {
        background-color: #ef6c00;
      }
      .status-dot.error {
        background-color: #c62828;
      }
      .w-full {
        width: 100%;
      }
    `,
  ],
})
export class ConversationComposerComponent {
  /** Two-way bound draft prompt text (`[(inputText)]`). */
  readonly inputText = model<string>('');
  /** Available LLM / SQL models displayed in the chip selector. */
  readonly availableModels = input<readonly ModelInfo[]>([]);
  /** Currently selected model IDs for Arena queries. */
  readonly selectedModelIds = input<readonly string[]>([]);
  /** Whether assistant generation is currently in flight (disabling the composer). */
  readonly isGenerating = input<boolean>(false);

  /** Emits a model ID when its selection chip is clicked. */
  readonly toggleModel = output<string>();
  /** Emits when the clinician clicks `Verify Connections`. */
  readonly verifyConnections = output<void>();
  /** Emits the trimmed user message when submitted via Enter or Send button. */
  readonly sendMessage = output<string>();

  /** Signal Form binding the composer `<textarea>` and disabling input during generation. */
  readonly composerForm = form(this.inputText, (f) => {
    disabled(f, () => this.isGenerating());
  });

  /**
   * Computes the status dot CSS class for `model`.
   *
   * @param model - Model item to inspect.
   * @returns CSS class string.
   */
  modelStatusClass(model: ModelInfo): string {
    return resolveModelStatusClass(model);
  }

  /**
   * Computes the diagnostic tooltip text for `model`.
   *
   * @param model - Model item to describe.
   * @returns Tooltip text string.
   */
  modelStatusTooltip(model: ModelInfo): string {
    return formatModelStatusTooltip(model);
  }

  /**
   * Submits on plain `Enter` while allowing multi-line newlines via `Shift+Enter`.
   *
   * @param event - Keyboard event dispatched from the `<textarea>`.
   */
  handleEnter(event: Event): void {
    if ('shiftKey' in event && Boolean(event.shiftKey)) return;
    event.preventDefault();
    this.submitPrompt();
  }

  /**
   * Emits trimmed `inputText` via `sendMessage` and clears the composer when non-empty.
   */
  submitPrompt(): void {
    const trimmed = this.inputText().trim();
    if (!trimmed) return;
    this.sendMessage.emit(trimmed);
    this.inputText.set('');
  }
}
