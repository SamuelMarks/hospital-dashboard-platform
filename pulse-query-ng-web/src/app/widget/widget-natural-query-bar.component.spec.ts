/**
 * @fileoverview Unit and DOM tests for `WidgetNaturalQueryBarComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it } from 'vitest';
import { createMockInputEvent } from '../../test-utils/mock-factories';
import { WidgetNaturalQueryBarComponent } from './widget-natural-query-bar.component';

describe('WidgetNaturalQueryBarComponent', () => {
  let fixture: ComponentFixture<WidgetNaturalQueryBarComponent>;
  let component: WidgetNaturalQueryBarComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WidgetNaturalQueryBarComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(WidgetNaturalQueryBarComponent);
    component = fixture.componentInstance;
  });

  it('synchronizes processor and naturalTextInput models, renders generatedSql, and emits runQuery', () => {
    fixture.componentRef.setInput('availableProcessors', [
      { id: 'SQL', name: 'SQL [no model]', isLocal: true, provider: 'sql' },
      { id: 'ollama:gemma:2b', name: 'Gemma 2B', isLocal: true, provider: 'ollama' },
    ]);
    fixture.componentRef.setInput('placeholderText', 'Ask...');
    fixture.componentRef.setInput('generatedSql', null);
    fixture.componentRef.setInput('isLoading', false);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="widget-generated-sql"]'))).toBeNull();

    let runs = 0;
    component.runQuery.subscribe(() => (runs += 1));

    const selectEl = fixture.debugElement.query(By.css('[data-testid="widget-processor-select"]'));
    selectEl.triggerEventHandler('change', createMockInputEvent('ollama:gemma:2b'));
    expect(component.activeProcessor()).toBe('ollama:gemma:2b');

    // Empty processor value is ignored
    selectEl.triggerEventHandler('change', createMockInputEvent('   '));
    expect(component.activeProcessor()).toBe('ollama:gemma:2b');

    const inputEl = fixture.debugElement.query(By.css('[data-testid="widget-natural-text-input"]'));
    inputEl.triggerEventHandler('input', createMockInputEvent('Count patients'));
    fixture.detectChanges();
    expect(component.naturalTextInput()).toBe('Count patients');

    inputEl.triggerEventHandler('keydown.enter', new KeyboardEvent('keydown', { key: 'Enter' }));
    const runBtn = fixture.debugElement.query(By.css('[data-testid="btn-submit-natural-text"]'));
    runBtn.triggerEventHandler('click', new Event('click'));
    expect(runs).toBe(2);

    fixture.componentRef.setInput('generatedSql', 'SELECT COUNT(*) FROM patients;');
    fixture.componentRef.setInput('isLoading', true);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="widget-generated-sql"]'))).toBeTruthy();
  });
});
