/**
 * @fileoverview Active optimization session history sidebar/card displaying iterative
 * natural-language constraint refinements and replay controls.
 */

import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { OptimizationSessionResponse } from '../api-client';

/**
 * Standalone sidebar/panel listing iterations within an active `OptimizationSessionResponse`.
 */
@Component({
  selector: 'app-optimization-session-sidebar',
  imports: [MatButtonModule, MatCardModule],
  template: `
    @if (session(); as active) {
      @if (active.iterations && active.iterations.length > 0) {
        <aside class="session-sidebar-card" data-testid="optimization-session-sidebar">
          <div class="sidebar-header">
            <h2 class="section-title">{{ active.title }}</h2>
            <span class="solver-pill">#{{ active.iterations.length }}</span>
          </div>
          <ol class="iteration-list">
            @for (iter of active.iterations; track iter.id) {
              <li class="iteration-item">
                <div class="iteration-meta">
                  <strong>#{{ iter.turn_index }}</strong>
                  <span>{{ iter.model_id }}</span>
                </div>
                <p class="iteration-prompt">{{ iter.user_prompt }}</p>
                <button
                  type="button"
                  mat-stroked-button
                  data-testid="btn-replay-iteration"
                  (click)="replayPrompt.emit(iter.user_prompt)"
                >
                  ↺
                </button>
              </li>
            }
          </ol>
        </aside>
      }
    }
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .session-sidebar-card {
        background: var(--sys-surface);
        border: 1px solid var(--sys-surface-border);
        border-radius: 12px;
        padding: 16px 20px;
      }
      .sidebar-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
      }
      .section-title {
        margin: 0;
        font-size: 16px;
        font-weight: 600;
      }
      .solver-pill {
        padding: 3px 10px;
        border-radius: 999px;
        font-size: 12px;
        font-weight: 600;
        background: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .iteration-list {
        list-style: none;
        margin: 0;
        padding: 0;
        display: flex;
        flex-direction: column;
        gap: 8px;
      }
      .iteration-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 12px;
        padding: 8px 12px;
        border-radius: 8px;
        background: var(--sys-background);
        border: 1px solid var(--sys-surface-border);
      }
      .iteration-meta {
        display: flex;
        flex-direction: column;
        font-size: 12px;
        color: var(--sys-text-secondary);
        min-width: 110px;
      }
      .iteration-prompt {
        flex: 1;
        margin: 0;
        font-size: 13px;
      }
    `,
  ],
})
export class OptimizationSessionSidebarComponent {
  /** Active conversational optimization session, or `null` when no session exists yet. */
  readonly session = input<OptimizationSessionResponse | null>(null);
  /** Emits an iteration's `user_prompt` when replayed by the clinician. */
  readonly replayPrompt = output<string>();
}
