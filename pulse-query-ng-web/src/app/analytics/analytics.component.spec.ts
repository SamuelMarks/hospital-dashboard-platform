/**
 * @fileoverview Unit tests for `AnalyticsComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { of, throwError } from 'rxjs';
import { AnalyticsComponent } from './analytics.component';
import { AnalyticsFilterBarComponent } from './analytics-filter-bar.component';
import { AnalyticsService, LlmAnalyticsRow } from './analytics.service';

describe('AnalyticsComponent', () => {
  let fixture: ComponentFixture<AnalyticsComponent>;
  let component: AnalyticsComponent;
  let mockApi: { listLlmOutputs: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    mockApi = {
      listLlmOutputs: vi.fn().mockReturnValue(of([])),
    };

    await TestBed.configureTestingModule({
      imports: [AnalyticsComponent],
      providers: [provideRouter([]), { provide: AnalyticsService, useValue: mockApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(AnalyticsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create with default filter state', () => {
    expect(component).toBeTruthy();
    expect(component.rows()).toEqual([]);
    expect(component.modelFilter()).toBe('all');
    expect(component.userFilter()).toBe('all');
    expect(component.sourceFilter()).toBe('all');
  });

  it('should load analytics on init', () => {
    expect(mockApi.listLlmOutputs).toHaveBeenCalled();
  });

  it('filters rows, searches, and clears filters', () => {
    const row1: LlmAnalyticsRow = {
      source: 'chat',
      candidate_id: 'c1',
      assistant_message_id: 'm1',
      conversation_id: 'conv1',
      conversation_title: 'Sales',
      user_id: 'u1',
      user_email: 'a@example.com',
      query_text: 'Revenue query',
      prompt_strategy: null,
      llm: 'GPT-4o',
      sql_snippet: 'SELECT 1',
      sql_hash: 'hash1',
      is_selected: true,
      created_at: '2024-01-01T00:00:00Z',
    };
    const row2: LlmAnalyticsRow = {
      source: 'ai',
      candidate_id: 'c2',
      assistant_message_id: 'm2',
      conversation_id: null,
      conversation_title: null,
      user_id: 'u2',
      user_email: 'b@example.com',
      query_text: 'Inventory',
      prompt_strategy: 'schema-aware',
      llm: 'Mistral',
      sql_snippet: null,
      sql_hash: null,
      is_selected: false,
      created_at: '2024-01-02T00:00:00Z',
    };
    const rows: LlmAnalyticsRow[] = [row1, row2];

    component.rows.set(rows);
    TestBed.flushEffects();

    expect(component.models()).toEqual(['GPT-4o', 'Mistral']);
    expect(component.users()).toEqual(['a@example.com', 'b@example.com']);
    expect(component.sourceLabel(row1)).toBe('Chat Arena');
    expect(component.sourceLabel(row2)).toBe('AI Arena');
    component.selectRow(row2);
    expect(component.selectedRow()).toEqual(row2);

    component.modelFilter.set('GPT-4o');
    expect(component.filteredRows().length).toBe(1);

    component.modelFilter.set('all');
    component.userFilter.set('b@example.com');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c2');

    component.userFilter.set('all');
    component.sourceFilter.set('ai');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c2');

    component.sourceFilter.set('all');
    component.scoreFilter.set('selected');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c1');
    component.scoreFilter.set('unselected');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c2');

    component.scoreFilter.set('all');
    component.sqlFilter.set('with_sql');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c1');
    component.sqlFilter.set('no_sql');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c2');

    component.sqlFilter.set('all');
    component.searchText.set('schema-aware');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c2');
    component.searchText.set('Revenue');
    expect(component.filteredRows()[0]?.candidate_id).toBe('c1');

    const missingRow: LlmAnalyticsRow = {
      source: 'chat',
      candidate_id: 'c3',
      assistant_message_id: null,
      conversation_id: null,
      conversation_title: null,
      user_id: 'u3',
      user_email: '',
      query_text: null,
      prompt_strategy: null,
      llm: '',
      sql_snippet: '',
      sql_hash: null,
      is_selected: false,
      created_at: '2024-01-03T00:00:00Z',
    };
    Object.assign(missingRow, { source: '' });
    component.rows.set([...rows, missingRow]);
    component.searchText.set('missing');
    component.filteredRows();

    component.clearFilters();
    expect(component.searchText()).toBe('');
    expect(component.modelFilter()).toBe('all');
    expect(component.userFilter()).toBe('all');
    expect(component.scoreFilter()).toBe('all');
    expect(component.sqlFilter()).toBe('all');
    expect(component.sourceFilter()).toBe('all');
    expect(component.scoreLabel(row1)).toBe('Selected');
    expect(component.scoreLabel(row2)).toBe('Not selected');
  });

  it('computes summary metrics and maintains selection', () => {
    const row1: LlmAnalyticsRow = {
      source: 'chat',
      candidate_id: 'c1',
      assistant_message_id: 'm1',
      conversation_id: 'conv1',
      conversation_title: 'Sales',
      user_id: 'u1',
      user_email: 'a@example.com',
      query_text: 'Revenue query',
      prompt_strategy: null,
      llm: 'GPT-4o',
      sql_snippet: 'SELECT 1',
      sql_hash: 'hash1',
      is_selected: true,
      created_at: '2024-01-01T00:00:00Z',
    };
    const row2: LlmAnalyticsRow = {
      source: 'chat',
      candidate_id: 'c2',
      assistant_message_id: 'm1',
      conversation_id: 'conv1',
      conversation_title: 'Sales',
      user_id: 'u1',
      user_email: 'a@example.com',
      query_text: 'Revenue query',
      prompt_strategy: null,
      llm: 'Mistral',
      sql_snippet: null,
      sql_hash: null,
      is_selected: false,
      created_at: '2024-01-01T00:00:00Z',
    };
    const rows: LlmAnalyticsRow[] = [row1, row2];

    component.rows.set(rows);
    TestBed.flushEffects();

    const summary = component.summary();
    expect(summary.totalCandidates).toBe(2);
    expect(summary.totalQueries).toBe(1);
    expect(summary.totalUsers).toBe(1);
    expect(summary.totalModels).toBe(2);
    expect(summary.selected).toBe(1);
    expect(summary.selectionRate).toBe(50);
    expect(summary.sqlCoverage).toBe(50);

    component.selectedRow.set(row2);
    component.modelFilter.set('Mistral');
    TestBed.flushEffects();
    expect(component.selectedRow()?.candidate_id).toBe('c2');

    component.modelFilter.set('GPT-4o');
    TestBed.flushEffects();
    expect(component.selectedRow()?.candidate_id).toBe('c1');

    component.searchText.set('no-match');
    TestBed.flushEffects();
    expect(component.selectedRow()).toBeNull();

    const emptySummary = component.summary();
    expect(emptySummary.totalCandidates).toBe(0);
    expect(emptySummary.selectionRate).toBe(0);
    expect(emptySummary.sqlCoverage).toBe(0);
  });

  it('loads data and handles errors', () => {
    const rows: LlmAnalyticsRow[] = [
      {
        source: 'chat',
        candidate_id: 'c1',
        assistant_message_id: 'm1',
        conversation_id: 'conv1',
        conversation_title: 'Sales',
        user_id: 'u1',
        user_email: 'a@example.com',
        query_text: 'Revenue query',
        prompt_strategy: null,
        llm: 'GPT-4o',
        sql_snippet: 'SELECT 1',
        sql_hash: 'hash1',
        is_selected: true,
        created_at: '2024-01-01T00:00:00Z',
      },
    ];

    mockApi.listLlmOutputs.mockReturnValueOnce(of(rows));
    component.load();
    expect(component.rows().length).toBe(1);
    expect(component.selectedRow()?.candidate_id).toBe('c1');
    expect(component.isLoading()).toBe(false);

    const errorSpy = vi.spyOn(console, 'error').mockImplementation(() => undefined);
    mockApi.listLlmOutputs.mockReturnValueOnce(throwError(() => new Error('boom')));
    component.load();
    expect(component.error()).toBe('Failed to load analytics. Please try again.');
    expect(component.isLoading()).toBe(false);
    errorSpy.mockRestore();
  });

  it('renders loading, error, fallback table cells, row interactions, and filter bar bindings', () => {
    const hostEl = fixture.nativeElement as HTMLElement;

    // Render loading state
    component.isLoading.set(true);
    fixture.detectChanges();
    expect(hostEl.textContent).toContain('Loading analytics...');

    // Render error state and click Retry button
    component.isLoading.set(false);
    component.error.set('Failed to load analytics. Please try again.');
    fixture.detectChanges();
    const retryBtn = Array.from(hostEl.querySelectorAll<HTMLButtonElement>('button')).find((btn) =>
      btn.textContent?.includes('Retry'),
    );
    expect(retryBtn).toBeTruthy();
    mockApi.listLlmOutputs.mockClear();
    retryBtn?.click();
    fixture.detectChanges();
    expect(mockApi.listLlmOutputs).toHaveBeenCalledTimes(1);

    // Click header Refresh button
    const refreshBtn = Array.from(hostEl.querySelectorAll<HTMLButtonElement>('button')).find(
      (btn) => btn.textContent?.includes('Refresh'),
    );
    expect(refreshBtn).toBeTruthy();
    refreshBtn?.click();
    fixture.detectChanges();
    expect(mockApi.listLlmOutputs).toHaveBeenCalledTimes(2);

    // Render rows covering all @if / @else branches in table columns
    const rowChatWithTitle: LlmAnalyticsRow = {
      source: 'chat',
      candidate_id: 'c1',
      assistant_message_id: 'm1',
      conversation_id: 'conv1',
      conversation_title: 'Sales Overview',
      user_id: 'u1',
      user_email: 'a@example.com',
      query_text: 'Revenue query',
      prompt_strategy: null,
      llm: 'GPT-4o',
      sql_snippet: 'SELECT 1',
      sql_hash: 'hash1',
      is_selected: true,
      created_at: '2024-01-01T00:00:00Z',
    };
    const rowAiWithStrategy: LlmAnalyticsRow = {
      source: 'ai',
      candidate_id: 'c2',
      assistant_message_id: 'm2',
      conversation_id: null,
      conversation_title: null,
      user_id: 'u2',
      user_email: 'b@example.com',
      query_text: 'Inventory check',
      prompt_strategy: 'schema-aware',
      llm: 'Mistral',
      sql_snippet: null,
      sql_hash: null,
      is_selected: false,
      created_at: '2024-01-02T00:00:00Z',
    };
    const rowChatMissingTextAndTitle: LlmAnalyticsRow = {
      source: 'chat',
      candidate_id: 'c3',
      assistant_message_id: 'm3',
      conversation_id: null,
      conversation_title: null,
      user_id: 'u3',
      user_email: 'c@example.com',
      query_text: null,
      prompt_strategy: null,
      llm: 'Claude',
      sql_snippet: null,
      sql_hash: null,
      is_selected: false,
      created_at: '2024-01-03T00:00:00Z',
    };
    const rowAiDefaultStrategy: LlmAnalyticsRow = {
      source: 'ai',
      candidate_id: 'c4',
      assistant_message_id: 'm4',
      conversation_id: null,
      conversation_title: null,
      user_id: 'u4',
      user_email: 'd@example.com',
      query_text: 'Bed occupancy',
      prompt_strategy: null,
      llm: 'Gemma',
      sql_snippet: 'SELECT 2',
      sql_hash: 'hash4',
      is_selected: false,
      created_at: '2024-01-04T00:00:00Z',
    };

    component.rows.set([
      rowChatWithTitle,
      rowAiWithStrategy,
      rowChatMissingTextAndTitle,
      rowAiDefaultStrategy,
    ]);
    TestBed.flushEffects();
    fixture.detectChanges();

    expect(hostEl.textContent).toContain('Unknown query');
    expect(hostEl.textContent).toContain('Unknown conversation');
    expect(hostEl.textContent).toContain('AI Arena Experiment');
    expect(hostEl.textContent).toContain('No SQL snippet');
    expect(hostEl.textContent).toContain('default');
    expect(hostEl.textContent).toContain('4 records');

    // Cover selectedRow()?.candidate_id nullish optional chaining while table rows are rendered
    component.selectedRow.set(null);
    fixture.detectChanges();

    // Trigger row (click), (keydown.enter), and (keydown.space)
    const tableRows = hostEl.querySelectorAll<HTMLTableRowElement>('tr.row');
    expect(tableRows.length).toBe(4);

    tableRows[1]?.click();
    fixture.detectChanges();
    expect(component.selectedRow()?.candidate_id).toBe('c2');

    tableRows[2]?.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter' }));
    fixture.detectChanges();
    expect(component.selectedRow()?.candidate_id).toBe('c3');

    const spaceEvent = new KeyboardEvent('keydown', { key: ' ', cancelable: true });
    tableRows[3]?.dispatchEvent(spaceEvent);
    fixture.detectChanges();
    expect(component.selectedRow()?.candidate_id).toBe('c4');
    expect(spaceEvent.defaultPrevented).toBe(true);

    // Trigger all <app-analytics-filter-bar> two-way (*Change) bindings and (clearFilters)
    const filterBarDebugEl = fixture.debugElement.query(By.directive(AnalyticsFilterBarComponent));
    expect(filterBarDebugEl).toBeTruthy();
    const filterBar = filterBarDebugEl.injector.get(AnalyticsFilterBarComponent);

    filterBar.searchText.set('Bed occupancy');
    fixture.detectChanges();
    expect(component.searchText()).toBe('Bed occupancy');
    expect(hostEl.textContent).toContain('1 record');

    filterBar.modelFilter.set('GPT-4o');
    fixture.detectChanges();
    expect(component.modelFilter()).toBe('GPT-4o');

    filterBar.userFilter.set('a@example.com');
    fixture.detectChanges();
    expect(component.userFilter()).toBe('a@example.com');

    filterBar.scoreFilter.set('selected');
    fixture.detectChanges();
    expect(component.scoreFilter()).toBe('selected');

    filterBar.sqlFilter.set('with_sql');
    fixture.detectChanges();
    expect(component.sqlFilter()).toBe('with_sql');

    filterBar.sourceFilter.set('ai');
    fixture.detectChanges();
    expect(component.sourceFilter()).toBe('ai');

    filterBar.clearFilters.emit();
    fixture.detectChanges();
    expect(component.searchText()).toBe('');
    expect(component.modelFilter()).toBe('all');
    expect(component.userFilter()).toBe('all');
    expect(component.scoreFilter()).toBe('all');
    expect(component.sqlFilter()).toBe('all');
    expect(component.sourceFilter()).toBe('all');
  });
});
