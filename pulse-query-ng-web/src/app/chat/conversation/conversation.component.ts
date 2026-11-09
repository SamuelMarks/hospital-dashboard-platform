/**
 * @fileoverview Conversation thread component rendering chat messages, multi-model
 * arena candidate comparisons, inline SQL execution previews, model connection health, and message composition.
 */
import {
  Component,
  DestroyRef,
  inject,
  viewChild,
  ElementRef,
  effect,
  signal,
} from '@angular/core';
import { FormRoot, FormField, form, disabled } from '@angular/forms/signals';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { retry } from 'rxjs/operators';

// Material
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';

// Core
import { ChatStore } from '../chat.store';
import { AskDataService } from '../../global/ask-data.service';
import { QueryCartService } from '../../global/query-cart.service';
import { VizMarkdownComponent } from '../../shared/visualizations/viz-markdown/viz-markdown.component';
import { SqlSnippetComponent } from './sql-snippet.component';
import {
  MessageResponse,
  MessageCandidateResponse,
  ModelInfo,
  SqlPreviewPayload,
} from '../../api-client';
import {
  VizTableComponent,
  TableDataSet,
} from '../../shared/visualizations/viz-table/viz-table.component';
import { ArenaSqlService } from '../arena-sql.service';

/** Interactive conversation thread component displaying messages, arena candidates, and SQL previews. */
@Component({
  selector: 'app-conversation',
  imports: [
    FormRoot,
    FormField,
    DatePipe,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatFormFieldModule,
    MatProgressSpinnerModule,
    MatCardModule,
    MatProgressBarModule,
    MatChipsModule,
    MatTooltipModule,
    VizMarkdownComponent,
    VizTableComponent,
    SqlSnippetComponent,
  ],

  templateUrl: './conversation.component.html',
  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        height: 100%;
        min-height: 0;
        min-width: 0;
        overflow: hidden;
        background-color: var(--sys-background);
      }
      .message-list {
        flex: 1 1 auto;
        min-height: 0;
        min-width: 0;
        overflow-y: auto;
        overflow-x: hidden;
        padding: 24px;
        display: flex;
        flex-direction: column;
        gap: 24px;
      }
      .empty-state-wrapper {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: 100%;
        color: var(--sys-text-secondary);
        user-select: none;
      }
      .icon-hero {
        font-size: 64px;
        height: 64px;
        width: 64px;
        margin-bottom: 16px;
        opacity: 0.5;
      }
      .message-row {
        display: flex;
        width: 100%;
        min-width: 0;
      }
      .message-row.user {
        justify-content: flex-end;
      }
      .message-row.assistant {
        justify-content: flex-start;
      }
      .message-bubble {
        max-width: min(90%, 100%);
        min-width: 0;
        overflow-x: auto;
        overflow-y: hidden;
        overflow-wrap: anywhere;
        word-break: break-word;
        border-radius: 16px;
        box-shadow: none !important;
        border: 1px solid var(--sys-surface-border);
        background-color: var(--sys-surface);
        color: var(--sys-on-surface);
      }
      .message-bubble ::ng-deep .mat-mdc-card-content {
        min-width: 0;
        max-width: 100%;
        overflow-x: auto;
      }
      .user-bubble {
        background-color: var(--sys-primary-container) !important;
        color: var(--sys-on-primary-container) !important;
        border: none;
        border-bottom-right-radius: 4px;
      }
      .message-footer {
        padding: 8px 16px;
        font-size: 11px;
        opacity: 0.7;
        text-align: right;
        color: inherit;
      }
      .arena-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        border-bottom: 1px solid var(--sys-surface-border);
        padding-bottom: 8px;
        width: 100%;
      }
      .mat-label-small {
        font-size: 11px;
        text-transform: uppercase;
        font-weight: 500;
        letter-spacing: 0.5px;
      }
      .candidates-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(min(280px, 100%), 1fr));
        gap: 16px;
        width: 100%;
        min-width: 0;
      }
      .candidate-item {
        border: 1px solid var(--sys-outline-variant);
        border-radius: 8px;
        background-color: var(--sys-background);
        overflow-x: auto;
        overflow-y: hidden;
        min-width: 0;
        max-width: 100%;
        display: flex;
        flex-direction: column;
      }
      .candidate-meta {
        background-color: var(--sys-surface-variant);
        padding: 8px 12px;
        font-size: 11px;
        font-weight: 500;
        display: flex;
        justify-content: space-between;
        align-items: center;
        color: var(--sys-on-surface-variant);
      }
      .candidate-body {
        padding: 12px;
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 12px;
        min-width: 0;
        max-width: 100%;
        overflow-x: auto;
      }
      .candidate-actions {
        padding: 8px;
        border-top: 1px solid var(--sys-surface-border);
      }
      .error-container {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 12px;
        border-radius: 4px;
        background-color: var(--sys-error-container);
        color: var(--sys-on-error-container);
        font-family: 'Roboto Mono', monospace;
        font-size: 12px;
        border-left: 3px solid var(--sys-error);
        overflow-x: auto;
        max-width: 100%;
      }
      .icon-small {
        width: 18px;
        height: 18px;
        font-size: 18px;
      }
      .loading-bubble {
        padding: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        min-width: 80px;
        min-height: 60px;
      }
      .composer-container {
        flex-shrink: 0;
        padding: 16px;
        background-color: var(--sys-surface);
        border-top: 1px solid var(--sys-surface-border);
        position: relative;
        z-index: 10;
      }
      .group-badge {
        background-color: var(--sys-secondary-container);
        color: var(--sys-on-secondary-container);
        padding: 2px 6px;
        border-radius: 4px;
        font-size: 10px;
        font-weight: 700;
      }
      .table-preview {
        width: 100%;
        max-width: 100%;
        max-height: 280px;
        overflow: auto;
        margin-top: 8px;
        border-radius: 4px;
        border: 1px solid var(--sys-surface-border);
      }
      .global-error-toast {
        padding: 12px;
        background-color: var(--sys-error-container);
        color: var(--sys-on-error-container);
        border-left: 4px solid var(--sys-error);
        border-radius: 4px;
        font-size: 12px;
        display: flex;
        align-items: center;
        gap: 12px;
        margin-top: 12px;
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
    `,
  ],
})
export class ConversationComponent {
  /** Access the chat store. */
  public readonly store = inject(ChatStore);
  /** Access the scratchpad service. */
  private readonly scratchpadService = inject(AskDataService);
  /** Access the arena SQL service. */
  private readonly arenaSql = inject(ArenaSqlService);
  /** Access the query cart service. */
  private readonly cart = inject(QueryCartService);
  /** Access the router. */
  private readonly router = inject(Router);
  /** Access the snackbar. */
  private readonly snackBar = inject(MatSnackBar);
  /** Destroy reference for cancelling pending scroll timers on component teardown. */
  private readonly destroyRef = inject(DestroyRef);
  /** Active scroll timer handle, if scheduled. */
  private scrollTimerId: ReturnType<typeof setTimeout> | null = null;

  /** Reference to the scroll container. */
  readonly scrollContainer = viewChild<ElementRef<HTMLElement>>('scrollContainer');
  /** Input text model. */
  readonly inputText = signal('');
  /** Signal Form binding the chat composer textarea. */
  readonly composerForm = form(this.inputText, (f) => {
    disabled(f, () => this.store.isGenerating());
  });

  /** Signal map for candidate and message SQL preview results. */
  readonly candidateResults = signal<Record<string, TableDataSet | null>>({});
  /** Signal map for candidate and message SQL execution errors. */
  readonly candidateErrors = signal<Record<string, string | null>>({});
  /** Signal map for candidate and message SQL loading states. */
  readonly candidateLoading = signal<Record<string, boolean>>({});

  /** Initializes reactive auto-scroll effect and hydrates inline SQL preview results when messages arrive. */
  constructor() {
    effect(() => {
      const msgs = this.store.messages();
      if (msgs.length > 0) {
        this.hydrateMessageSqlPreviews(msgs);
        this.scrollToBottom();
      }
    });
    this.destroyRef.onDestroy(() => {
      if (this.scrollTimerId) {
        clearTimeout(this.scrollTimerId);
      }
    });
  }

  /**
   * Seeds `candidateResults` and `candidateErrors` from `msg.sql_preview` and `cand.sql_preview`
   * payloads returned by the backend so inline query outputs (such as `SELECT 'gemma:2b' AS model;`)
   * are immediately visible without manual execution.
   *
   * @param msgs - Active conversation message list.
   */
  hydrateMessageSqlPreviews(msgs: readonly MessageResponse[]): void {
    const currentResults = this.candidateResults();
    const currentErrors = this.candidateErrors();
    const nextResults: Record<string, TableDataSet | null> = { ...currentResults };
    const nextErrors: Record<string, string | null> = { ...currentErrors };
    let mutated = false;

    const applyPreview = (id: string, preview: SqlPreviewPayload | null | undefined): void => {
      if (!preview || id in currentResults || id in currentErrors) return;
      if (preview.error) {
        nextErrors[id] = String(preview.error);
        nextResults[id] = null;
      } else {
        nextResults[id] = { columns: preview.columns, data: preview.data };
      }
      mutated = true;
    };

    const pendingExecutions: { readonly id: string; readonly sql: string }[] = [];

    for (const msg of msgs) {
      if (msg.sql_preview) {
        applyPreview(msg.id, msg.sql_preview);
      } else if (
        msg.role === 'assistant' &&
        msg.sql_snippet &&
        !this.isDirectSqlMessage(msg) &&
        !(msg.id in currentResults) &&
        !(msg.id in currentErrors) &&
        !this.candidateLoading()[msg.id]
      ) {
        pendingExecutions.push({ id: msg.id, sql: msg.sql_snippet });
      }
      if (msg.candidates) {
        for (const cand of msg.candidates) {
          if (cand.sql_preview) {
            applyPreview(cand.id, cand.sql_preview);
          } else if (
            cand.sql_snippet &&
            !this.isDirectSqlCandidate(cand) &&
            !(cand.id in currentResults) &&
            !(cand.id in currentErrors) &&
            !this.candidateLoading()[cand.id]
          ) {
            pendingExecutions.push({ id: cand.id, sql: cand.sql_snippet });
          }
        }
      }
    }

    if (mutated) {
      this.candidateResults.set(nextResults);
      this.candidateErrors.set(nextErrors);
    }

    for (const item of pendingExecutions) {
      this.executeSqlByKey(item.id, item.sql);
    }
  }

  /**
   * Returns a CSS class (`'connected'`, `'degraded'`, or `'error'`) for a model's connection status dot.
   *
   * @param model - The `ModelInfo` item to inspect.
   * @returns CSS class name for the status indicator.
   */
  modelStatusClass(model: ModelInfo): string {
    const st = model.status || 'connected';
    if (st === 'connected') return 'connected';
    if (st === 'degraded' || st === 'unconfigured') return 'degraded';
    return 'error';
  }

  /**
   * Builds a localized tooltip string describing a model's provider type, connection status, latency, and remediation.
   *
   * @param model - The `ModelInfo` item to describe.
   * @returns Tooltip text for the model chip.
   */
  modelStatusTooltip(model: ModelInfo): string {
    const status = model.status || 'connected';
    const latency = model.latency_ms != null ? ` (${model.latency_ms}ms)` : '';
    const err = model.error_message ? ` — ${model.error_message}` : '';
    const rem = model.remediation ? ` | Fix: ${model.remediation}` : '';
    return `${model.provider.toUpperCase()}: ${status}${latency}${err}${rem}`;
  }

  /**
   * Handles Enter key press in the message composer.
   *
   * @param e - The keyboard event triggered on Enter.
   */
  handleEnter(e: Event): void {
    if ('shiftKey' in e && Boolean(e.shiftKey)) return;
    e.preventDefault();
    this.send();
  }

  /** Sends the current message. */
  send(): void {
    const text = this.inputText().trim();
    if (!text) return;
    this.store.sendMessage(text);
    this.inputText.set('');
  }

  /**
   * Cleans message content by removing embedded SQL fenced blocks when a separate SQL snippet exists.
   *
   * If stripping the fenced SQL block leaves no prose text (for example when a model replies
   * solely with a `SELECT` block), falls back to a concise localized summary so the chat bubble
   * never renders an empty markdown section above the suggested query and output preview.
   *
   * @param msg - The message response object to clean.
   * @returns Cleaned markdown string without redundant SQL blocks.
   */
  cleanContent(msg: MessageResponse): string {
    const content = msg.content || '';
    if (!content.trim() && !msg.sql_snippet) {
      return '';
    }
    if (!msg.sql_snippet) return content;
    const stripped = content.replace(/```sql[\s\S]*?```/gi, '').trim();
    if (!stripped && content.trim()) {
      return $localize`Generated SQL query and inline result preview:`;
    }
    return stripped;
  }

  /**
   * Strips fenced SQL blocks from a raw text string.
   *
   * @param txt - Raw markdown string.
   * @returns Cleaned string without fenced SQL blocks.
   */
  cleanContentSimple(txt: string | null | undefined): string {
    return (txt || '').replace(/```sql[\s\S]*?```/gi, '').trim();
  }

  /**
   * Opens the global scratchpad drawer pre-populated with a SQL query, and optionally executes inline on DuckDB.
   *
   * @param sql - The SQL query string to inspect.
   * @param msgId - Optional message ID to also execute an inline read-only DuckDB preview.
   */
  runQuery(sql: string, msgId?: string): void {
    if (msgId) {
      this.executeSqlByKey(msgId, sql);
    }
    if (this.scratchpadService.openWithSql) {
      this.scratchpadService.openWithSql(sql);
    } else {
      this.scratchpadService.open();
    }
  }

  /**
   * Saves a SQL query snippet to the user's query cart.
   *
   * @param sql - The SQL query string to add to the cart.
   */
  saveToCart(sql: string): void {
    if (!sql) return;
    this.cart.add(sql);
    this.snackBar.open($localize`Saved to Query Cart 🛒`, $localize`OK`, { duration: 2500 });
  }

  /**
   * Navigates to the optimization workspace pre-populated with the given SQL query or prompt.
   *
   * @param sql - The SQL query string to inspect.
   */
  simulateQuery(sql: string): void {
    if (!sql) return;
    this.router.navigate(['/optimization'], { queryParams: { prompt: sql } });
  }

  /**
   * Executes a read-only DuckDB SQL preview for a given tracking key (`candidate.id` or `msg.id`).
   *
   * @param id - Tracking key (`candidate.id` or `msg.id`).
   * @param rawSql - Raw SQL query string to execute.
   */
  executeSqlByKey(id: string, rawSql: string | null | undefined): void {
    const sql = (rawSql || '').trim();
    if (!sql) return;
    if (this.candidateLoading()[id]) return;

    this.candidateLoading.update((state) => ({ ...state, [id]: true }));
    this.candidateErrors.update((state) => ({ ...state, [id]: null }));

    this.arenaSql
      .execute({ sql, max_rows: 200 })
      .pipe(retry(2))
      .subscribe({
        next: (res) => {
          if (res.error) {
            const errStr = String(res.error);
            this.candidateErrors.update((state) => ({ ...state, [id]: errStr }));
            this.candidateResults.update((state) => ({ ...state, [id]: null }));
          } else {
            this.candidateResults.update((state) => ({
              ...state,
              [id]: { columns: res.columns, data: res.data },
            }));
            this.scrollToBottom();
          }
        },
        error: (err: HttpErrorResponse) => {
          let msg = err?.message || $localize`Unknown error`;
          const errBody: unknown = err.error;
          if (err.status === 0) {
            msg = $localize`Network Error: Cannot reach server.`;
          } else if (
            errBody &&
            typeof errBody === 'object' &&
            'detail' in errBody &&
            errBody.detail
          ) {
            msg = String(errBody.detail);
          }

          this.candidateErrors.update((state) => ({ ...state, [id]: msg }));
          this.candidateResults.update((state) => ({ ...state, [id]: null }));
          this.candidateLoading.update((state) => ({ ...state, [id]: false }));
        },
        complete: () => {
          this.candidateLoading.update((state) => ({ ...state, [id]: false }));
        },
      });
  }

  /**
   * Runs a specific candidate's SQL query with automatic retry logic.
   *
   * @param candidate - The model candidate response containing the SQL snippet to execute.
   */
  runCandidateQuery(candidate: MessageCandidateResponse): void {
    this.executeSqlByKey(candidate.id, candidate.sql_snippet);
  }

  /**
   * Executes the SQL queries for all candidates in a message.
   *
   * @param msg - The assistant message containing candidate responses.
   */
  runAllCandidates(msg: MessageResponse): void {
    if (!msg.candidates) return;
    msg.candidates.forEach((c) => this.runCandidateQuery(c));
  }

  /**
   * Counts how many candidates in the message share the same normalized SQL hash.
   *
   * @param msg - The parent assistant message.
   * @param cand - The candidate whose SQL hash is being compared.
   * @returns Number of candidates with matching SQL hashes.
   */
  sqlGroupCount(msg: MessageResponse, cand: MessageCandidateResponse): number {
    if (!cand.sql_hash || !msg.candidates) return 0;
    return msg.candidates.filter((c) => c.sql_hash === cand.sql_hash).length;
  }

  /**
   * Checks whether a candidate query is currently executing.
   *
   * @param id - The candidate ID.
   * @returns True if the candidate's query is currently loading.
   */
  isCandidateLoading(id: string): boolean {
    return !!this.candidateLoading()[id];
  }

  /**
   * Retrieves the execution error message for a candidate, if any.
   *
   * @param id - The candidate ID.
   * @returns The error string or null.
   */
  candidateError(id: string): string | null {
    return this.candidateErrors()[id] || null;
  }

  /**
   * Retrieves the tabular execution result for a candidate, if available.
   *
   * @param id - The candidate ID.
   * @returns The table dataset or null.
   */
  candidateResult(id: string): TableDataSet | null {
    return this.candidateResults()[id] || null;
  }

  /**
   * Checks if an assistant message has multiple candidates awaiting a user vote.
   *
   * @param msg - The message response to inspect.
   * @returns True if the message has unselected candidates.
   */
  hasPendingCandidates(msg: MessageResponse): boolean {
    if (msg.role !== 'assistant' || !msg.candidates || msg.candidates.length === 0) return false;
    const isPending = !msg.candidates.some((c) => c.is_selected);
    if (!isPending && (!msg.content || msg.content.trim() === '')) {
      return true;
    }
    return isPending;
  }

  /**
   * Checks if any candidate in the message includes a SQL snippet.
   *
   * @param msg - The message response to inspect.
   * @returns True if at least one candidate has a SQL snippet.
   */
  hasSqlCandidates(msg: MessageResponse): boolean {
    return !!msg.candidates?.some((c) => !!c.sql_snippet && !this.isDirectSqlCandidate(c));
  }

  /**
   * Checks whether a candidate represents a direct `SQL [no model]` execution.
   *
   * @param cand - The candidate response to inspect.
   * @returns True when the candidate was executed directly on DuckDB without an LLM model.
   */
  isDirectSqlCandidate(cand: MessageCandidateResponse): boolean {
    const name = (cand.model_name || '').trim().toUpperCase();
    return name === 'SQL' || name.startsWith('SQL [NO MODEL]');
  }

  /**
   * Checks whether a message was produced exclusively by a direct `SQL [no model]` execution.
   *
   * @param msg - The message response to inspect.
   * @returns True when the message is a direct SQL execution result and should not show `'Suggested Query'`.
   */
  isDirectSqlMessage(msg: MessageResponse): boolean {
    if (msg.candidates && msg.candidates.length === 1) {
      const only = msg.candidates[0];
      if (only && this.isDirectSqlCandidate(only)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Submits a user vote selecting a preferred candidate for a message.
   *
   * @param msgId - The ID of the parent message.
   * @param candId - The ID of the winning candidate.
   */
  vote(msgId: string, candId: string): void {
    this.store.voteCandidate(msgId, candId);
  }

  /** Scrolls chat to bottom. */
  scrollToBottom(): void {
    if (this.scrollTimerId) {
      clearTimeout(this.scrollTimerId);
    }
    this.scrollTimerId = setTimeout(() => {
      this.scrollTimerId = null;
      const el = this.scrollContainer()?.nativeElement;
      if (el) el.scrollTop = el.scrollHeight;
    }, 50);
  }
}
