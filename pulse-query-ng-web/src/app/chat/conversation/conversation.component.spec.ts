/**
 * @fileoverview Unit tests for ConversationComponent.
 * Verifies message rendering, sql execution, and interactions.
 */
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ConversationComponent } from './conversation.component';
import { ChatStore } from '../chat.store';
import { AskDataService } from '../../global/ask-data.service';
import { ElementRef, signal, WritableSignal, NO_ERRORS_SCHEMA } from '@angular/core';
import { By } from '@angular/platform-browser';
import { MessageResponse, ModelInfo } from '../../api-client';
import { ArenaSqlService } from '../arena-sql.service';
import { QueryCartService } from '../../global/query-cart.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { of, throwError } from 'rxjs';
import { createMockCandidate, createMockMessage } from '../../../test-utils/mock-factories';
import { ConversationComposerComponent } from './conversation-composer.component';
import { SqlSnippetComponent } from './sql-snippet.component';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { vi } from 'vitest';

describe('ConversationComponent', () => {
  let component: ConversationComponent;
  let fixture: ComponentFixture<ConversationComponent>;
  let mockStore: {
    messages: WritableSignal<MessageResponse[]>;
    isGenerating: WritableSignal<boolean>;
    isStreaming: WritableSignal<boolean>;
    streamingMessageContent: WritableSignal<string | null>;
    error: WritableSignal<string | null>;
    availableModels: WritableSignal<ModelInfo[]>;
    selectedModelIds: WritableSignal<string[]>;
    toggleModelSelection: ReturnType<typeof vi.fn>;
    verifyModelConnections: ReturnType<typeof vi.fn>;
    sendMessage: ReturnType<typeof vi.fn>;
    streamResponse: ReturnType<typeof vi.fn>;
    voteCandidate: ReturnType<typeof vi.fn>;
  };
  let mockScratchpad: {
    open: ReturnType<typeof vi.fn>;
    openWithSql?: ReturnType<typeof vi.fn>;
  };
  let mockArenaSql: { execute: ReturnType<typeof vi.fn> };
  let mockCart: { add: ReturnType<typeof vi.fn> };
  let mockSnackBar: { open: ReturnType<typeof vi.fn> };
  let mockRouter: { navigate: ReturnType<typeof vi.fn> };
  let messagesSig: WritableSignal<MessageResponse[]>;

  beforeEach(async () => {
    messagesSig = signal([]);
    mockStore = {
      messages: messagesSig,
      isGenerating: signal(false),
      isStreaming: signal(false),
      streamingMessageContent: signal(null),
      error: signal(null),
      availableModels: signal([]),
      selectedModelIds: signal([]),
      toggleModelSelection: vi.fn(),
      verifyModelConnections: vi.fn(),
      sendMessage: vi.fn(),
      streamResponse: vi.fn(),
      voteCandidate: vi.fn(),
    };
    mockScratchpad = { open: vi.fn(), openWithSql: vi.fn() };
    mockArenaSql = { execute: vi.fn().mockReturnValue(of({ data: [], columns: [] })) };
    mockCart = { add: vi.fn() };
    mockSnackBar = { open: vi.fn() };
    mockRouter = { navigate: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [ConversationComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        { provide: ChatStore, useValue: mockStore },
        { provide: AskDataService, useValue: mockScratchpad },
        { provide: ArenaSqlService, useValue: mockArenaSql },
        { provide: QueryCartService, useValue: mockCart },
        { provide: MatSnackBar, useValue: mockSnackBar },
        { provide: Router, useValue: mockRouter },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ConversationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should call saveToCart when snippet emits addToCart', () => {
    const msg: MessageResponse = {
      id: 'm1',
      conversation_id: 'c1',
      role: 'assistant',
      content: 'Here is SQL',
      sql_snippet: 'SELECT 1',
      created_at: '',
    };
    messagesSig.set([msg]);
    fixture.detectChanges();

    const snippet = fixture.debugElement.query(By.directive(SqlSnippetComponent));
    snippet.triggerEventHandler('addToCart', 'SELECT 1');

    expect(mockCart.add).toHaveBeenCalledWith('SELECT 1');
    expect(mockSnackBar.open).toHaveBeenCalledWith('Saved to Query Cart 🛒', 'OK', {
      duration: 2500,
    });
  });

  it('should call saveToCart for Candidates too', () => {
    const msg: MessageResponse = {
      id: 'm2',
      conversation_id: 'c1',
      role: 'assistant',
      content: 'Candidates',
      created_at: '',
      candidates: [
        { id: 'c1', content: 'A', model_name: 'M1', sql_snippet: 'SELECT C', is_selected: false },
      ],
    };
    messagesSig.set([msg]);
    fixture.detectChanges();

    const snippet = fixture.debugElement.query(By.directive(SqlSnippetComponent));
    snippet.triggerEventHandler('addToCart', 'SELECT C');

    expect(mockCart.add).toHaveBeenCalledWith('SELECT C');
  });

  it('should run candidate query via ArenaSql service', () => {
    const cand = createMockCandidate({ id: 'c9', sql_snippet: 'SELECT 1' });
    component.runCandidateQuery(cand);

    expect(mockArenaSql.execute).toHaveBeenCalledWith({ sql: 'SELECT 1', max_rows: 200 });
    expect(component.candidateResults()['c9']).toBeTruthy();
  });

  it('should handle candidate execution error', () => {
    const cand = createMockCandidate({ id: 'c10', sql_snippet: 'SELECT error' });
    mockArenaSql.execute.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 500, error: { detail: 'Boom' } })),
    );

    component.runCandidateQuery(cand);

    expect(component.candidateErrors()['c10']).toBe('Boom');
    expect(component.candidateLoading()['c10']).toBe(false);
  });

  it('should navigate to simulation on simulate event', () => {
    const msg: MessageResponse = {
      id: 'm3',
      conversation_id: 'c1',
      role: 'assistant',
      content: 'Here is SQL',
      sql_snippet: 'SELECT * FROM patients',
      created_at: '',
    };
    messagesSig.set([msg]);
    fixture.detectChanges();

    const snippet = fixture.debugElement.query(By.directive(SqlSnippetComponent));
    snippet.triggerEventHandler('simulate', 'SELECT * FROM patients');

    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { prompt: 'SELECT * FROM patients' },
    });
  });

  it('should do nothing if simulate is called with empty sql', () => {
    component.simulateQuery('');
    expect(mockRouter.navigate).not.toHaveBeenCalled();
  });

  describe('handleEnter and send', () => {
    it('should not send if shift key is pressed', () => {
      const e = new KeyboardEvent('keydown', { key: 'Enter', shiftKey: true, cancelable: true });
      const preventSpy = vi.spyOn(e, 'preventDefault');
      component.handleEnter(e);
      expect(preventSpy).not.toHaveBeenCalled();
      expect(mockStore.sendMessage).not.toHaveBeenCalled();
    });

    it('should send and clear inputText if valid', () => {
      component.inputText.set('Hello');
      const e = new KeyboardEvent('keydown', { key: 'Enter', shiftKey: false, cancelable: true });
      const preventSpy = vi.spyOn(e, 'preventDefault');
      component.handleEnter(e);
      expect(preventSpy).toHaveBeenCalled();
      expect(mockStore.sendMessage).toHaveBeenCalledWith('Hello');
      expect(component.inputText()).toBe('');
    });

    it('should not send if inputText is empty', () => {
      component.inputText.set('   ');
      component.send();
      expect(mockStore.sendMessage).not.toHaveBeenCalled();
    });
  });

  describe('cleanContent and cleanContentSimple', () => {
    it('cleanContent: should return empty string if content and snippet are empty', () => {
      expect(component.cleanContent(createMockMessage({ content: '   ' }))).toBe('');
    });
    it('cleanContent: should handle missing content gracefully', () => {
      expect(component.cleanContent(createMockMessage({ content: '' }))).toBe('');
    });
    it('cleanContent: should return content if no sql_snippet', () => {
      expect(component.cleanContent(createMockMessage({ content: 'hi' }))).toBe('hi');
    });
    it('cleanContent: should strip sql block if sql_snippet exists and fall back when only SQL block was in content', () => {
      expect(
        component.cleanContent(
          createMockMessage({
            content: `test \`\`\`sql 
 SELECT 1 
 \`\`\` end`,
            sql_snippet: 'a',
          }),
        ),
      ).toBe('test  end');

      expect(
        component.cleanContent(
          createMockMessage({
            content: `\`\`\`sql
SELECT 'gemma:2b' AS model;
\`\`\``,
            sql_snippet: "SELECT 'gemma:2b' AS model;",
          }),
        ),
      ).toContain('Generated SQL query and inline result preview:');
    });
    it('cleanContentSimple: should strip sql block and handle empty', () => {
      expect(
        component.cleanContentSimple(`test \`\`\`sql
 SELECT 
\`\`\``),
      ).toBe('test');
      expect(component.cleanContentSimple(null)).toBe('');
    });

    it('hydrateMessageSqlPreviews: seeds candidateResults and candidateErrors from msg.sql_preview and cand.sql_preview', () => {
      const msgWithPreview = createMockMessage({
        id: 'm-prev-1',
        role: 'assistant',
        sql_snippet: "SELECT 'gemma:2b' AS model;",
        sql_preview: {
          columns: ['model'],
          data: [{ model: 'gemma:2b' }],
          row_count: 1,
          execution_time_ms: 1,
          error: null,
        },
        candidates: [
          createMockCandidate({
            id: 'c-prev-err',
            sql_snippet: 'SELECT bad',
            sql_preview: {
              columns: [],
              data: [],
              row_count: 0,
              execution_time_ms: 1,
              error: 'Table not found',
            },
          }),
          createMockCandidate({
            id: 'c-prev-empty-cols',
            sql_snippet: 'SELECT 0',
            sql_preview: {
              row_count: 0,
              execution_time_ms: 1,
              error: null,
            },
          }),
        ],
      });
      messagesSig.set([msgWithPreview]);
      fixture.detectChanges();

      expect(component.candidateResult('m-prev-1')).toEqual({
        columns: ['model'],
        data: [{ model: 'gemma:2b' }],
      });
      expect(component.candidateError('c-prev-err')).toBe('Table not found');

      // Calling again when already populated does not overwrite
      component.hydrateMessageSqlPreviews([msgWithPreview]);
      expect(component.candidateResult('m-prev-1')?.columns).toEqual(['model']);

      // Candidate without sql_preview but with sql_snippet auto-executes unless direct SQL or loading
      const msgAutoCand = createMockMessage({
        id: 'm-auto-cand',
        role: 'assistant',
        candidates: [
          createMockCandidate({
            id: 'c-auto-run',
            model_name: 'gemma:2b',
            sql_snippet: "SELECT 'gemma:2b' AS model;",
          }),
          createMockCandidate({
            id: 'c-direct-sql',
            model_name: 'SQL [no model]',
            sql_snippet: 'SELECT 1',
          }),
        ],
      });
      component.hydrateMessageSqlPreviews([msgAutoCand]);
      expect(mockArenaSql.execute).toHaveBeenCalledWith({
        sql: "SELECT 'gemma:2b' AS model;",
        max_rows: 200,
      });
    });
  });

  describe('runQuery and model status helpers', () => {
    it('should execute inline DuckDB preview when msgId is provided and open scratchpad with SQL', () => {
      component.runQuery('SELECT 1', 'm1');
      expect(mockArenaSql.execute).toHaveBeenCalledWith({ sql: 'SELECT 1', max_rows: 200 });
      expect(mockScratchpad.openWithSql).toHaveBeenCalledWith('SELECT 1');

      delete mockScratchpad.openWithSql;
      component.runQuery('SELECT 2');
      expect(mockScratchpad.open).toHaveBeenCalled();
    });

    it('should compute modelStatusClass and modelStatusTooltip for all statuses', () => {
      expect(
        component.modelStatusClass({
          id: 'm1',
          name: 'M1',
          provider: 'gemini',
          is_local: false,
        }),
      ).toBe('connected');
      expect(
        component.modelStatusClass({
          id: 'm2',
          name: 'M2',
          provider: 'ollama',
          is_local: true,
          status: 'degraded',
        }),
      ).toBe('degraded');
      expect(
        component.modelStatusClass({
          id: 'm3',
          name: 'M3',
          provider: 'ollama',
          is_local: true,
          status: 'crashed',
        }),
      ).toBe('error');

      const tipFull = component.modelStatusTooltip({
        id: 'ollama:llama3',
        name: 'Llama 3',
        provider: 'ollama',
        is_local: true,
        status: 'crashed',
        latency_ms: 12,
        error_message: 'SIGSEGV',
        remediation: 'Restart',
      });
      expect(tipFull).toContain('OLLAMA: crashed (12ms) — SIGSEGV | Fix: Restart');

      const tipMin = component.modelStatusTooltip({
        id: 'sql',
        name: 'SQL',
        provider: 'sql',
        is_local: true,
      });
      expect(tipMin).toBe('SQL: connected');
    });
  });

  describe('saveToCart', () => {
    it('should not add if sql is empty', () => {
      component.saveToCart('');
      expect(mockCart.add).not.toHaveBeenCalled();
    });
  });

  describe('runCandidateQuery', () => {
    it('should early exit if sql is empty', () => {
      component.runCandidateQuery(createMockCandidate({ id: 'c1', sql_snippet: '   ' }));
      expect(mockArenaSql.execute).not.toHaveBeenCalled();
    });

    it('should early exit if sql is missing', () => {
      component.runCandidateQuery(createMockCandidate({ id: 'c1', sql_snippet: null }));
      expect(mockArenaSql.execute).not.toHaveBeenCalled();
    });

    it('should early exit if already loading', () => {
      component.candidateLoading.set({ c1: true });
      component.runCandidateQuery(createMockCandidate({ id: 'c1', sql_snippet: 'SELECT 1' }));
      expect(mockArenaSql.execute).not.toHaveBeenCalled();
    });

    it('should set error if res.error is present', () => {
      mockArenaSql.execute.mockReturnValue(of({ error: 'Some err' }));
      component.runCandidateQuery(createMockCandidate({ id: 'c1', sql_snippet: 'SELECT 1' }));
      expect(component.candidateErrors()['c1']).toBe('Some err');
      expect(component.candidateResults()['c1']).toBeNull();
    });

    it('should handle status 0 error', () => {
      mockArenaSql.execute.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
      component.runCandidateQuery(createMockCandidate({ id: 'c1', sql_snippet: 'SELECT 1' }));
      expect(component.candidateErrors()['c1']).toBe('Network Error: Cannot reach server.');
    });

    it('should handle error without detail', () => {
      mockArenaSql.execute.mockReturnValue(throwError(() => new Error('Generic error')));
      component.runCandidateQuery(createMockCandidate({ id: 'c1', sql_snippet: 'SELECT 1' }));
      expect(component.candidateErrors()['c1']).toBe('Generic error');
    });

    it('should handle error without message', () => {
      mockArenaSql.execute.mockReturnValue(throwError(() => ({})));
      component.runCandidateQuery(createMockCandidate({ id: 'c1', sql_snippet: 'SELECT 1' }));
      expect(component.candidateErrors()['c1']).toBe('Unknown error');
    });
  });

  describe('runAllCandidates', () => {
    it('should do nothing if no candidates', () => {
      const msg = createMockMessage();
      delete msg.candidates;
      component.runAllCandidates(msg);
      expect(mockArenaSql.execute).not.toHaveBeenCalled();
    });
    it('should run for each candidate', () => {
      component.runAllCandidates(
        createMockMessage({
          candidates: [
            createMockCandidate({ id: '1', sql_snippet: 's1' }),
            createMockCandidate({ id: '2', sql_snippet: 's2' }),
          ],
        }),
      );
      expect(mockArenaSql.execute).toHaveBeenCalledTimes(2);
    });
  });

  describe('sqlGroupCount', () => {
    it('should return 0 if no sql_hash or no candidates', () => {
      const msgNoCands = createMockMessage();
      delete msgNoCands.candidates;
      expect(component.sqlGroupCount(msgNoCands, createMockCandidate({ sql_hash: 'a' }))).toBe(0);
      expect(
        component.sqlGroupCount(
          createMockMessage({ candidates: [] }),
          createMockCandidate({ sql_hash: null }),
        ),
      ).toBe(0);
    });
    it('should return matching count', () => {
      expect(
        component.sqlGroupCount(
          createMockMessage({
            candidates: [
              createMockCandidate({ sql_hash: 'a' }),
              createMockCandidate({ sql_hash: 'a' }),
              createMockCandidate({ sql_hash: 'b' }),
            ],
          }),
          createMockCandidate({ sql_hash: 'a' }),
        ),
      ).toBe(2);
    });
  });

  describe('candidate accessors', () => {
    it('isCandidateLoading', () => {
      component.candidateLoading.set({ c1: true });
      expect(component.isCandidateLoading('c1')).toBe(true);
      expect(component.isCandidateLoading('c2')).toBe(false);
    });
    it('candidateError', () => {
      component.candidateErrors.set({ c1: 'err' });
      expect(component.candidateError('c1')).toBe('err');
      expect(component.candidateError('c2')).toBeNull();
    });
    it('candidateResult', () => {
      component.candidateResults.set({ c1: { data: [], columns: [] } });
      expect(component.candidateResult('c1')).toEqual({ data: [], columns: [] });
      expect(component.candidateResult('c2')).toBeNull();
    });
  });

  describe('hasPendingCandidates', () => {
    it('should return false if not assistant or no candidates', () => {
      expect(component.hasPendingCandidates(createMockMessage({ role: 'user' }))).toBe(false);
      expect(
        component.hasPendingCandidates(createMockMessage({ role: 'assistant', candidates: [] })),
      ).toBe(false);
    });
    it('should return true if none selected', () => {
      expect(
        component.hasPendingCandidates(
          createMockMessage({
            role: 'assistant',
            candidates: [createMockCandidate({ is_selected: false })],
          }),
        ),
      ).toBe(true);
    });
    it('should return true if some selected but content is empty', () => {
      expect(
        component.hasPendingCandidates(
          createMockMessage({
            role: 'assistant',
            content: '   ',
            candidates: [createMockCandidate({ is_selected: true })],
          }),
        ),
      ).toBe(true);
    });
    it('should return false if some selected and content is present', () => {
      expect(
        component.hasPendingCandidates(
          createMockMessage({
            role: 'assistant',
            content: 'hi',
            candidates: [createMockCandidate({ is_selected: true })],
          }),
        ),
      ).toBe(false);
    });
  });

  describe('hasSqlCandidates', () => {
    it('should return true if any candidate has sql_snippet and is not direct SQL', () => {
      expect(
        component.hasSqlCandidates(
          createMockMessage({
            candidates: [
              createMockCandidate({ sql_snippet: '' }),
              createMockCandidate({ sql_snippet: 'select', model_name: 'MedGemma' }),
            ],
          }),
        ),
      ).toBe(true);
    });
    it('should return false if none have sql_snippet, only direct SQL candidates exist, or no candidates', () => {
      expect(
        component.hasSqlCandidates(
          createMockMessage({ candidates: [createMockCandidate({ sql_snippet: '' })] }),
        ),
      ).toBe(false);
      expect(
        component.hasSqlCandidates(
          createMockMessage({
            candidates: [
              createMockCandidate({ sql_snippet: 'SELECT 1', model_name: 'SQL [no model]' }),
            ],
          }),
        ),
      ).toBe(false);
      const msgNoCands = createMockMessage();
      delete msgNoCands.candidates;
      expect(component.hasSqlCandidates(msgNoCands)).toBe(false);
    });
    it('should identify direct SQL candidates and messages accurately', () => {
      expect(component.isDirectSqlCandidate(createMockCandidate({ model_name: 'SQL' }))).toBe(true);
      expect(
        component.isDirectSqlCandidate(createMockCandidate({ model_name: 'SQL [no model]' })),
      ).toBe(true);
      expect(component.isDirectSqlCandidate(createMockCandidate({ model_name: '' }))).toBe(false);
      expect(component.isDirectSqlCandidate(createMockCandidate({ model_name: 'MedGemma' }))).toBe(
        false,
      );

      expect(
        component.isDirectSqlMessage(
          createMockMessage({
            candidates: [createMockCandidate({ model_name: 'SQL [no model]' })],
          }),
        ),
      ).toBe(true);
      expect(
        component.isDirectSqlMessage(
          createMockMessage({
            candidates: [createMockCandidate({ model_name: 'MedGemma' })],
          }),
        ),
      ).toBe(false);
      expect(component.isDirectSqlMessage(createMockMessage({ candidates: [] }))).toBe(false);
    });
  });

  describe('vote', () => {
    it('should call store.voteCandidate', () => {
      component.vote('m1', 'c1');
      expect(mockStore.voteCandidate).toHaveBeenCalledWith('m1', 'c1');
    });
  });

  describe('scrollToBottom', () => {
    it('should set scrollTop to scrollHeight if element exists', () => {
      vi.useFakeTimers();
      const div = document.createElement('div');
      Object.defineProperty(div, 'scrollHeight', { value: 100 });
      const mockEl = new ElementRef<HTMLElement>(div);
      vi.spyOn(component, 'scrollContainer').mockReturnValue(mockEl);
      component.scrollToBottom();
      vi.advanceTimersByTime(50);
      expect(div.scrollTop).toBe(100);
      vi.useRealTimers();
    });
    it('should do nothing if scrollContainer is missing and clean up pending timer on destroy', () => {
      vi.useFakeTimers();
      const scrollSpy = vi.spyOn(component, 'scrollContainer').mockReturnValue(undefined);
      component.scrollToBottom();
      vi.advanceTimersByTime(50);
      expect(scrollSpy).toHaveBeenCalled();

      const emptyDiv = document.createElement('div');
      const emptyRef = new ElementRef<HTMLElement>(emptyDiv);
      Reflect.set(emptyRef, 'nativeElement', undefined);
      scrollSpy.mockReturnValue(emptyRef);
      component.scrollToBottom();
      vi.advanceTimersByTime(50);
      expect(emptyDiv.scrollTop).toBe(0);

      component.scrollToBottom();
      component.scrollToBottom();
      fixture.destroy();
      vi.advanceTimersByTime(50);
      expect(vi.getTimerCount()).toBe(0);
      vi.useRealTimers();
    });
  });

  describe('streaming mode and decomposed child outputs', () => {
    it('renders streaming message bubble, spinner, global error, message SQL preview/error/loading, and child outputs', () => {
      // Empty prompts selection via template output binding
      fixture.detectChanges();
      const emptyPrompts = fixture.debugElement.query(By.css('app-chat-empty-prompts'));
      expect(emptyPrompts).toBeTruthy();
      emptyPrompts.triggerEventHandler('promptSelect', 'Show ICU occupancy');
      expect(mockStore.sendMessage).toHaveBeenCalledWith('Show ICU occupancy');

      // Candidate Arena Grid template output bindings
      const candItem = createMockCandidate({
        id: 'ca-1',
        model_name: 'gpt-4o',
        content: 'SQL ans',
        sql_snippet: 'SELECT 1;',
      });
      const arenaMsg = createMockMessage({
        id: 'm-arena',
        role: 'assistant',
        candidates: [candItem],
      });
      mockStore.messages.set([arenaMsg]);
      fixture.detectChanges();
      const arenaGrid = fixture.debugElement.query(By.css('app-candidate-arena-grid'));
      arenaGrid.triggerEventHandler('vote', { messageId: 'm-arena', candidateId: 'ca-1' });
      arenaGrid.triggerEventHandler('runAll', arenaMsg);
      arenaGrid.triggerEventHandler('runCandidate', candItem);
      arenaGrid.triggerEventHandler('saveToCart', 'SELECT 1;');
      arenaGrid.triggerEventHandler('simulateSql', 'SELECT 1;');
      expect(mockStore.voteCandidate).toHaveBeenCalledWith('m-arena', 'ca-1');

      // Composer outputs + two-way [(inputText)] model binding via By.directive(ConversationComposerComponent)
      const composer = fixture.debugElement.query(By.directive(ConversationComposerComponent));
      expect(composer).toBeTruthy();
      composer.triggerEventHandler('inputTextChange', 'Draft sync');
      expect(component.inputText()).toBe('Draft sync');
      const composerInstance = composer.componentInstance as ConversationComposerComponent;
      composerInstance.inputText.set('Model signal sync');
      fixture.detectChanges();
      expect(component.inputText()).toBe('Model signal sync');
      composer.triggerEventHandler('toggleModel', 'gpt-4o');
      composer.triggerEventHandler('verifyConnections', undefined);
      composer.triggerEventHandler('sendMessage', 'From composer');
      expect(mockStore.toggleModelSelection).toHaveBeenCalledWith('gpt-4o');
      expect(mockStore.verifyModelConnections).toHaveBeenCalledWith(true);
      expect(mockStore.sendMessage).toHaveBeenCalledWith('From composer');

      // Generating spinner without streaming content + global error toast
      mockStore.isGenerating.set(true);
      mockStore.isStreaming.set(false);
      mockStore.streamingMessageContent.set(null);
      mockStore.error.set('Global error banner');
      fixture.detectChanges();
      expect(
        (fixture.nativeElement as HTMLElement).querySelector('mat-progress-spinner'),
      ).toBeTruthy();
      expect(
        (fixture.nativeElement as HTMLElement).querySelector('.global-error-toast'),
      ).toBeTruthy();

      // Streaming content bubble
      mockStore.isStreaming.set(true);
      mockStore.streamingMessageContent.set('Streaming token content');
      fixture.detectChanges();

      const el = fixture.nativeElement as HTMLElement;
      expect(el.querySelector('.streaming-content')).toBeTruthy();
      expect(el.querySelector('.streaming-content viz-markdown')).toBeTruthy();
      expect(el.querySelector('mat-progress-bar')).toBeTruthy();

      // Assistant message with SQL error and null candidateResult (falsy branch of @if (candidateResult(msg.id); as msgData))
      const errOnlyMsg = createMockMessage({
        id: 'm-err-only',
        role: 'assistant',
        content: 'Failed query',
        sql_snippet: 'SELECT bad;',
      });
      component.candidateErrors.set({ 'm-err-only': 'Syntax error' });
      component.candidateLoading.set({ 'm-err-only': false });
      component.candidateResults.set({});
      mockStore.messages.set([errOnlyMsg]);
      fixture.detectChanges();
      expect(el.querySelector('[data-testid="message-sql-preview"]')).toBeNull();
      expect(el.querySelector('.error-container')?.textContent).toContain('Syntax error');

      // Standard assistant message with SQL error, loading bar, and table preview (truthy branch of @if (candidateResult(msg.id); as msgData))
      const sqlMsg = createMockMessage({
        id: 'm-sql',
        role: 'assistant',
        content: 'Result',
        sql_snippet: 'SELECT 1;',
      });
      component.candidateErrors.set({ 'm-sql': 'DuckDB warning' });
      component.candidateLoading.set({ 'm-sql': true });
      component.candidateResults.set({ 'm-sql': { columns: ['c'], data: [{ c: 1 }] } });
      mockStore.messages.set([sqlMsg]);
      fixture.detectChanges();
      const previewEl = el.querySelector('[data-testid="message-sql-preview"]');
      expect(previewEl).toBeTruthy();
      expect(previewEl?.querySelector('viz-table')).toBeTruthy();
      const msgSnippet = fixture.debugElement.query(By.directive(SqlSnippetComponent));
      msgSnippet.triggerEventHandler('run', 'SELECT 1;');
      msgSnippet.triggerEventHandler('simulate', 'SELECT 1;');
      expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
        queryParams: { prompt: 'SELECT 1;' },
      });

      // Direct SQL message branch where !isDirectSqlMessage(msg) is false
      const directSqlMsg = createMockMessage({
        id: 'm-direct',
        role: 'assistant',
        content: 'Direct SQL output',
        sql_snippet: 'SELECT 1;',
        candidates: [
          createMockCandidate({
            id: 'cd-1',
            model_name: 'SQL [no model]',
            sql_snippet: 'SELECT 1;',
            is_selected: true,
          }),
        ],
      });
      mockStore.messages.set([directSqlMsg]);
      fixture.detectChanges();
      expect(fixture.debugElement.query(By.directive(SqlSnippetComponent))).toBeNull();
    });
  });
});
