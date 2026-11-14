/**
 * @fileoverview Empty-state hero and optional starter-prompt chips for the conversational AI assistant.
 */

import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

/**
 * Displays the empty conversation welcome banner and optional clinical starter prompt buttons.
 */
@Component({
  selector: 'app-chat-empty-prompts',
  imports: [MatButtonModule, MatIconModule],
  template: `
    <div class="empty-state-wrapper">
      <mat-icon aria-hidden="true" class="icon-hero">assistant</mat-icon>
      <h2 i18n>Data Assistant</h2>
      <p i18n>Ask questions about hospital census, throughput, or capacity.</p>
      @if (prompts().length > 0) {
        <div class="starter-prompts">
          @for (prompt of prompts(); track prompt) {
            <button
              type="button"
              mat-stroked-button
              class="prompt-btn"
              (click)="promptSelect.emit(prompt)"
            >
              {{ prompt }}
            </button>
          }
        </div>
      }
    </div>
  `,
  styles: [
    `
      :host {
        display: flex;
        flex: 1;
        align-items: center;
        justify-content: center;
      }
      .empty-state-wrapper {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: 100%;
        color: var(--sys-text-secondary);
        user-select: none;
        text-align: center;
      }
      .icon-hero {
        font-size: 64px;
        height: 64px;
        width: 64px;
        margin-bottom: 16px;
        opacity: 0.5;
      }
      .starter-prompts {
        display: flex;
        flex-wrap: wrap;
        justify-content: center;
        gap: 8px;
        margin-top: 16px;
      }
    `,
  ],
})
export class ChatEmptyPromptsComponent {
  /** Optional starter prompt strings displayed as quick-launch buttons. */
  readonly prompts = input<readonly string[]>([]);
  /** Emits the selected starter prompt text when clicked. */
  readonly promptSelect = output<string>();
}
