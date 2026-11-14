/**
 * @fileoverview Conversation thread component orchestrating message history, inline DuckDB
 * SQL previews, and single-responsibility child views (`ChatEmptyPromptsComponent`,
 * `CandidateArenaGridComponent`, and `ConversationComposerComponent`).
 */

import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  DestroyRef,
  ElementRef,
  effect,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { retry } from 'rxjs/operators';

import {
  MessageCandidateResponse,
  MessageResponse,
  ModelInfo,
  SqlPreviewPayload,
} from '../../api-client';
import { AskDataService } from '../../global/ask-data.service';
import { QueryCartService } from '../../global/query-cart.service';
import { VizMarkdownComponent } from '../../shared/visualizations/viz-markdown/viz-markdown.component';
import {
  TableDataSet,
  VizTableComponent,
} from '../../shared/visualizations/viz-table/viz-table.component';
import { ArenaSqlService } from '../arena-sql.service';
import { ChatStore } from '../chat.store';
import {
  CandidateArenaGridComponent,
  isDirectSqlCandidateItem,
  stripFencedSqlBlocks,
} from './candidate-arena-grid.component';
import { ChatEmptyPromptsComponent } from './chat-empty-prompts.component';
import {
  ConversationComposerComponent,
  formatModelStatusTooltip,
  resolveModelStatusClass,
} from './conversation-composer.component';
import { SqlSnippetComponent } from './sql-snippet.component';

/** Interactive conversation thread component displaying messages, arena candidates, and SQL previews. */
@Component({
  selector: 'app-conversation',
  imports: [
    DatePipe,
    MatCardModule,
    MatIconModule,
    MatProgressBarModule,
    MatProgressSpinnerModule,
    VizMarkdownComponent,
    VizTableComponent,
    SqlSnippetComponent,
    ChatEmptyPromptsComponent,
    CandidateArenaGridComponent,
    ConversationComposerComponent,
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
      .mt-2 {
        margin-top: 8px;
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
  /** Two-way bound composer text signal passed to `ConversationComposerComponent`. */
  readonly inputText = signal('');
  /** Suggested clinical starter prompts shown in `ChatEmptyPromptsComponent`. */
  readonly starterPrompts: readonly string[] = [
    'Show average length of stay by unit',
    'Which units have the highest bed occupancy today?',
  ];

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
   * Sends a starter prompt selected from `ChatEmptyPromptsComponent`.
   *
   * @param prompt - Selected starter prompt text.
   */
  onStarterPromptSelected(prompt: string): void {
    this.store.sendMessage(prompt);
  }

  /**
   * Forwards a submitted message from `ConversationComposerComponent` to `ChatStore`.
   *
   * @param text - Trimmed prompt string emitted by the composer.
   */
  onComposerSend(text: string): void {
    this.store.sendMessage(text);
  }

  /**
   * Seeds `candidateResults` and `candidateErrors` from `msg.sql_preview` and `cand.sql_preview`
   * payloads returned by the backend.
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
   * Returns a CSS class (`'connected'`, `'degraded'`, or `'error'`) for a model's status dot.
   *
   * @param model - The `ModelInfo` item to inspect.
   * @returns CSS class name for the status indicator.
   */
  modelStatusClass(model: ModelInfo): string {
    return resolveModelStatusClass(model);
  }

  /**
   * Builds a tooltip string describing a model's provider, status, latency, and remediation.
   *
   * @param model - The `ModelInfo` item to describe.
   * @returns Tooltip text for the model chip.
   */
  modelStatusTooltip(model: ModelInfo): string {
    return formatModelStatusTooltip(model);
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

  /** Sends the current `inputText` message via `ChatStore`. */
  send(): void {
    const text = this.inputText().trim();
    if (!text) return;
    this.store.sendMessage(text);
    this.inputText.set('');
  }

  /**
   * Cleans message content by removing embedded SQL fenced blocks when a separate SQL snippet exists.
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
    return stripFencedSqlBlocks(txt);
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
    return isDirectSqlCandidateItem(cand);
  }

  /**
   * Checks whether a message was produced exclusively by a direct `SQL [no model]` execution.
   *
   * @param msg - The message response to inspect.
   * @returns True when the message is a direct SQL execution result.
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
