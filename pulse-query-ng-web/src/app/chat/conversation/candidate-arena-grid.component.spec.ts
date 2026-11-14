/**
 * @fileoverview Unit and DOM tests for `CandidateArenaGridComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it, vi } from 'vitest';
import { createMockCandidate, createMockMessage } from '../../../test-utils/mock-factories';
import { CandidateArenaGridComponent, CandidateVoteEvent } from './candidate-arena-grid.component';
import { SqlSnippetComponent } from './sql-snippet.component';

describe('CandidateArenaGridComponent', () => {
  let fixture: ComponentFixture<CandidateArenaGridComponent>;
  let component: CandidateArenaGridComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CandidateArenaGridComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(CandidateArenaGridComponent);
    component = fixture.componentInstance;
  });

  it('renders candidate cards, SQL group counts, error/loading/result states, and emits all outputs', () => {
    const c1 = createMockCandidate({
      id: 'c1',
      model_name: 'gpt-4o',
      content: '```sql\nSELECT 1;\n``` Prose 1',
      sql_snippet: 'SELECT 1;',
      sql_hash: 'h1',
      is_selected: false,
    });
    const c2 = createMockCandidate({
      id: 'c2',
      model_name: 'claude-3',
      content: '',
      sql_snippet: 'SELECT 1;',
      sql_hash: 'h1',
      is_selected: true,
    });
    const cDirect = createMockCandidate({
      id: 'c3',
      model_name: 'SQL [no model]',
      content: 'Direct table',
      sql_snippet: 'SELECT 2;',
      sql_hash: null,
    });
    const msg = createMockMessage({
      id: 'm1',
      role: 'assistant',
      candidates: [c1, c2, cDirect],
    });

    fixture.componentRef.setInput('message', msg);
    fixture.componentRef.setInput('errorsMap', { c1: 'Syntax error' });
    fixture.componentRef.setInput('loadingMap', { c1: true });
    fixture.componentRef.setInput('resultsMap', {
      c2: { columns: ['val'], data: [{ val: 1 }] },
    });
    fixture.detectChanges();

    expect(component.hasSqlCandidates()).toBe(true);
    expect(component.sqlGroupCount(c1)).toBe(2);
    expect(component.sqlGroupCount(cDirect)).toBe(0);

    const votes: CandidateVoteEvent[] = [];
    const runAlls: string[] = [];
    const runCands: string[] = [];
    const carts: string[] = [];
    const sims: string[] = [];

    component.vote.subscribe((v) => votes.push(v));
    component.runAll.subscribe((m) => runAlls.push(m.id));
    component.runCandidate.subscribe((c) => runCands.push(c.id));
    component.saveToCart.subscribe((s) => carts.push(s));
    component.simulateSql.subscribe((s) => sims.push(s));

    const runAllBtn = fixture.debugElement.query(By.css('.arena-header button'));
    runAllBtn.triggerEventHandler('click', new Event('click'));
    expect(runAlls).toEqual(['m1']);

    const cards = fixture.debugElement.queryAll(By.css('.candidate-item'));
    expect(cards).toHaveLength(3);
    expect(component.cleanContentSimple(null)).toBe('');

    cards[0]?.triggerEventHandler('keydown.enter', new KeyboardEvent('keydown', { key: 'Enter' }));
    const spaceEvt = new KeyboardEvent('keydown', { key: ' ', cancelable: true });
    const preventSpy = vi.spyOn(spaceEvt, 'preventDefault');
    cards[0]?.triggerEventHandler('keydown.space', spaceEvt);
    expect(preventSpy).toHaveBeenCalled();

    const selectBtn = cards[1]?.query(By.css('.candidate-actions button'));
    selectBtn?.triggerEventHandler('click', new Event('click'));
    expect(votes).toEqual([
      { messageId: 'm1', candidateId: 'c1' },
      { messageId: 'm1', candidateId: 'c1' },
      { messageId: 'm1', candidateId: 'c2' },
    ]);

    const snippet = fixture.debugElement.query(By.directive(SqlSnippetComponent));
    snippet.triggerEventHandler('run', 'SELECT 1;');
    snippet.triggerEventHandler('addToCart', 'SELECT 1;');
    snippet.triggerEventHandler('simulate', 'SELECT 1;');
    expect(runCands).toEqual(['c1']);
    expect(carts).toEqual(['SELECT 1;']);
    expect(sims).toEqual(['SELECT 1;']);
  });

  it('handles messages with undefined or non-SQL candidates cleanly', () => {
    const emptyMsg = createMockMessage({ id: 'm2', role: 'assistant', candidates: undefined });
    fixture.componentRef.setInput('message', emptyMsg);
    fixture.detectChanges();

    expect(component.hasSqlCandidates()).toBe(false);
    expect(component.sqlGroupCount(createMockCandidate({ id: 'cx', sql_hash: 'h1' }))).toBe(0);
  });
});
