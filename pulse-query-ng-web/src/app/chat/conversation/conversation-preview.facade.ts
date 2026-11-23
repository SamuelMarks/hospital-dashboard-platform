/**
 * @fileoverview Single-responsibility facade managing inline DuckDB SQL preview state,
 * hydration of backend `sql_preview` payloads, Query Cart persistence, scratchpad opening,
 * and candidate inspection helpers for `ConversationComponent`.
 */

import { HttpErrorResponse } from '@angular/common/http';
import { Service, inject, signal } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { retry } from 'rxjs/operators';

import { MessageCandidateResponse, MessageResponse, SqlPreviewPayload } from '../../api-client';
import { AskDataService } from '../../global/ask-data.service';
import { QueryCartService } from '../../global/query-cart.service';
import { TableDataSet } from '../../shared/visualizations/viz-table/viz-table.component';
import { ArenaSqlService } from '../arena-sql.service';
import { isDirectSqlCandidateItem, stripFencedSqlBlocks } from './candidate-arena-grid.component';

/**
 * Component-provided facade isolating DuckDB SQL preview state and message action handlers
 * from `ConversationComponent`'s view layout and scroll coordination.
 */
@Service()
export class ConversationPreviewFacade {
  /** Scratchpad drawer service for inspecting generated SQL. */
  private readonly scratchpadService = inject(AskDataService);
  /** Read-only DuckDB SQL preview execution service. */
  private readonly arenaSql = inject(ArenaSqlService);
  /** Query Cart service for saving SQL snippets. */
  private readonly cart = inject(QueryCartService);
  /** Angular Router for launching the optimization workspace. */
  private readonly router = inject(Router);
  /** Material snackbar for user feedback notifications. */
  private readonly snackBar = inject(MatSnackBar);

  /** Signal map for candidate and message SQL preview results. */
  readonly candidateResults = signal<Record<string, TableDataSet | null>>({});
  /** Signal map for candidate and message SQL execution errors. */
  readonly candidateErrors = signal<Record<string, string | null>>({});
  /** Signal map for candidate and message SQL loading states. */
  readonly candidateLoading = signal<Record<string, boolean>>({});

  /**
   * Seeds `candidateResults` and `candidateErrors` from `msg.sql_preview` and `cand.sql_preview`
   * payloads returned by the backend and dispatches pending auto-previews.
   *
   * @param msgs - Active conversation message list.
   * @param onPreviewLoaded - Optional callback invoked when an async preview succeeds.
   */
  hydrateMessageSqlPreviews(msgs: readonly MessageResponse[], onPreviewLoaded?: () => void): void {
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
        nextResults[id] = {
          columns: preview.columns ?? [],
          data: preview.data ?? [],
        };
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
      this.executeSqlByKey(item.id, item.sql, onPreviewLoaded);
    }
  }

  /**
   * Executes a read-only DuckDB SQL preview for a given tracking key (`candidate.id` or `msg.id`).
   *
   * @param id - Tracking key (`candidate.id` or `msg.id`).
   * @param rawSql - Raw SQL query string to execute.
   * @param onPreviewLoaded - Optional callback invoked when a tabular dataset arrives.
   */
  executeSqlByKey(
    id: string,
    rawSql: string | null | undefined,
    onPreviewLoaded?: () => void,
  ): void {
    const sql = (rawSql || '').trim();
    if (!sql || this.candidateLoading()[id]) return;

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
            onPreviewLoaded?.();
          }
        },
        error: (err: HttpErrorResponse) => {
          let msg = err?.message || $localize`:@@msg_unknown_error_7a2baa:Unknown error`;
          const errBody: unknown = err.error;
          if (err.status === 0) {
            msg = $localize`:@@msg_network_error_cannot_reach_server_01761b:Network Error: Cannot reach server.`;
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
   * Opens the global scratchpad drawer pre-populated with a SQL query and optionally runs an inline preview.
   *
   * @param sql - The SQL query string to inspect.
   * @param msgId - Optional message ID to also execute an inline read-only DuckDB preview.
   * @param onPreviewLoaded - Optional callback invoked when preview rows arrive.
   */
  runQuery(sql: string, msgId?: string, onPreviewLoaded?: () => void): void {
    if (msgId) {
      this.executeSqlByKey(msgId, sql, onPreviewLoaded);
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
    this.snackBar.open(
      $localize`:@@msg_saved_to_query_cart_d38307:Saved to Query Cart 🛒`,
      $localize`:@@msg_ok_66e67d:OK`,
      { duration: 2500 },
    );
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
      return $localize`:@@msg_generated_sql_query_and_inline_35bcbf:Generated SQL query and inline result preview:`;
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
}
