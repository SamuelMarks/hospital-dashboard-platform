/**
 * @fileoverview Multi-model Arena comparison grid rendering candidate responses, SQL snippets,
 * inline DuckDB execution previews, and keyboard/pointer model voting controls.
 */

import { Component, computed, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MessageCandidateResponse, MessageResponse } from '../../api-client';
import { VizMarkdownComponent } from '../../shared/visualizations/viz-markdown/viz-markdown.component';
import {
  TableDataSet,
  VizTableComponent,
} from '../../shared/visualizations/viz-table/viz-table.component';
import { SqlSnippetComponent } from './sql-snippet.component';

/**
 * Payload emitted when a clinician votes for a winning Arena candidate.
 */
export interface CandidateVoteEvent {
  /** Parent assistant message UUID. */
  readonly messageId: string;
  /** Selected candidate UUID. */
  readonly candidateId: string;
}

/**
 * Checks whether a candidate represents a direct `SQL [no model]` execution.
 *
 * @param cand - Candidate response to inspect.
 * @returns True when the candidate was executed directly on DuckDB without an LLM model.
 */
export function isDirectSqlCandidateItem(cand: MessageCandidateResponse): boolean {
  const name = (cand.model_name || '').trim().toUpperCase();
  return name === 'SQL' || name.startsWith('SQL [NO MODEL]');
}

/**
 * Strips fenced SQL blocks from raw candidate markdown prose.
 *
 * @param txt - Raw candidate content string.
 * @returns Cleaned markdown string without fenced `sql` blocks.
 */
export function stripFencedSqlBlocks(txt: string | null | undefined): string {
  return (txt || '').replace(/```sql[\s\S]*?```/gi, '').trim();
}

/**
 * Renders the side-by-side LLM Arena candidate comparison cards for an assistant message.
 */
@Component({
  selector: 'app-candidate-arena-grid',
  imports: [
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    VizMarkdownComponent,
    VizTableComponent,
    SqlSnippetComponent,
  ],
  template: `
    <div class="arena-header">
      <span i18n class="mat-label-small">
        {message().candidates?.length || 0, plural,
          =1 {Compare 1 Model}
          other {Compare {{ message().candidates?.length }} Models}
        }
      </span>
      @if (hasSqlCandidates()) {
        <button i18n type="button" mat-button (click)="runAll.emit(message())">
          <mat-icon aria-hidden="true">play_arrow</mat-icon> Run All
        </button>
      }
    </div>

    <div class="candidates-grid">
      @for (cand of message().candidates ?? []; track cand.id) {
        <div
          class="candidate-item mat-elevation-z2"
          role="button"
          tabindex="0"
          [attr.aria-pressed]="cand.is_selected || false"
          (keydown.enter)="emitVote(cand.id)"
          (keydown.space)="emitVote(cand.id); $event.preventDefault()"
        >
          <div class="candidate-meta">
            <span class="model-tag">{{ cand.model_name }}</span>
            @if (sqlGroupCount(cand) > 1) {
              @let otherCount = sqlGroupCount(cand) - 1;
              <span i18n class="group-badge">
                {otherCount, plural, =1 {Matches 1 other} other {Matches {{ otherCount }} others}}
              </span>
            }
          </div>

          <div class="candidate-body">
            @if (candidateError(cand.id); as errMsg) {
              <div class="error-container" role="alert">
                <mat-icon aria-hidden="true" class="icon-small">warning</mat-icon>
                <span>{{ errMsg }}</span>
              </div>
            }

            <viz-markdown [content]="cleanContentSimple(cand.content)"></viz-markdown>

            @if (cand.sql_snippet && !isDirectSqlCandidate(cand)) {
              <app-sql-snippet
                class="mt-2"
                [sql]="cand.sql_snippet"
                (run)="runCandidate.emit(cand)"
                (addToCart)="saveToCart.emit(cand.sql_snippet)"
                (simulate)="simulateSql.emit(cand.sql_snippet)"
              ></app-sql-snippet>
            }

            @if (isCandidateLoading(cand.id)) {
              <mat-progress-bar
                mode="indeterminate"
                i18n-aria-label
                aria-label="Running candidate SQL query"
              ></mat-progress-bar>
            }

            @if (candidateResult(cand.id); as tableData) {
              <div class="table-preview mat-elevation-z1">
                <viz-table [dataSet]="tableData"></viz-table>
              </div>
            }
          </div>

          <div class="candidate-actions">
            <button i18n type="button" mat-flat-button class="w-full" (click)="emitVote(cand.id)">
              Select Model
            </button>
          </div>
        </div>
      }
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        width: 100%;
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
      .w-full {
        width: 100%;
      }
      .mt-2 {
        margin-top: 8px;
      }
    `,
  ],
})
export class CandidateArenaGridComponent {
  /** Assistant message containing `candidates` to compare. */
  readonly message = input.required<MessageResponse>();
  /** Map of candidate IDs to inline DuckDB preview `TableDataSet` payloads. */
  readonly resultsMap = input<Record<string, TableDataSet | null>>({});
  /** Map of candidate IDs to SQL execution error strings. */
  readonly errorsMap = input<Record<string, string | null>>({});
  /** Map of candidate IDs to active SQL loading flags. */
  readonly loadingMap = input<Record<string, boolean>>({});

  /** Emits when a clinician selects a candidate as the preferred response. */
  readonly vote = output<CandidateVoteEvent>();
  /** Emits when `Run All` is clicked for the message's SQL candidates. */
  readonly runAll = output<MessageResponse>();
  /** Emits when a single candidate's SQL snippet `Run` action is triggered. */
  readonly runCandidate = output<MessageCandidateResponse>();
  /** Emits a SQL query string to add to the user's Query Cart. */
  readonly saveToCart = output<string>();
  /** Emits a SQL query string to open in the Optimization workspace. */
  readonly simulateSql = output<string>();

  /** Computed flag indicating whether any candidate has an executable LLM SQL snippet. */
  readonly hasSqlCandidates = computed(() =>
    Boolean(
      this.message().candidates?.some(
        (c) => Boolean(c.sql_snippet) && !isDirectSqlCandidateItem(c),
      ),
    ),
  );

  /**
   * Emits a `CandidateVoteEvent` for `candidateId`.
   *
   * @param candidateId - Selected candidate UUID.
   */
  emitVote(candidateId: string): void {
    this.vote.emit({ messageId: this.message().id, candidateId });
  }

  /**
   * Counts how many candidates in `message()` share `cand.sql_hash`.
   *
   * @param cand - Candidate whose normalized SQL hash is compared.
   * @returns Count of matching candidates.
   */
  sqlGroupCount(cand: MessageCandidateResponse): number {
    const candidates = this.message().candidates;
    if (!cand.sql_hash || !candidates) return 0;
    return candidates.filter((c) => c.sql_hash === cand.sql_hash).length;
  }

  /**
   * Strips fenced SQL blocks from candidate markdown prose.
   *
   * @param txt - Raw candidate markdown text.
   * @returns Cleaned prose string.
   */
  cleanContentSimple(txt: string | null | undefined): string {
    return stripFencedSqlBlocks(txt);
  }

  /**
   * Checks whether `cand` is a direct `SQL [no model]` execution.
   *
   * @param cand - Candidate item to check.
   * @returns True if direct SQL candidate.
   */
  isDirectSqlCandidate(cand: MessageCandidateResponse): boolean {
    return isDirectSqlCandidateItem(cand);
  }

  /**
   * Returns the SQL execution error message for `id`, if any.
   *
   * @param id - Candidate UUID.
   * @returns Error string or `null`.
   */
  candidateError(id: string): string | null {
    return this.errorsMap()[id] || null;
  }

  /**
   * Returns whether SQL preview execution is currently loading for `id`.
   *
   * @param id - Candidate UUID.
   * @returns True when loading.
   */
  isCandidateLoading(id: string): boolean {
    return Boolean(this.loadingMap()[id]);
  }

  /**
   * Returns the `TableDataSet` preview for `id`, if available.
   *
   * @param id - Candidate UUID.
   * @returns Table dataset or `null`.
   */
  candidateResult(id: string): TableDataSet | null {
    return this.resultsMap()[id] || null;
  }
}
