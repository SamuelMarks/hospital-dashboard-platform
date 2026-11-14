/**
 * @fileoverview Unit and DOM tests for `WidgetErrorStateComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it } from 'vitest';
import { WidgetErrorStateComponent } from './widget-error-state.component';

describe('WidgetErrorStateComponent', () => {
  let fixture: ComponentFixture<WidgetErrorStateComponent>;
  let component: WidgetErrorStateComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WidgetErrorStateComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(WidgetErrorStateComponent);
    component = fixture.componentInstance;
  });

  it('renders missing-table, DB-unavailable, and generic error variants and emits actions', () => {
    let retries = 0;
    let diags = 0;
    let fixes = 0;
    component.retry.subscribe(() => (retries += 1));
    component.openDiagnostics.subscribe(() => (diags += 1));
    component.fixQuery.subscribe(() => (fixes += 1));

    // 1. Missing table variant
    fixture.componentRef.setInput('errorMessage', 'Table hospital_data does not exist');
    fixture.componentRef.setInput('isMissingTableError', true);
    fixture.componentRef.setInput('isEditMode', false);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Dataset Not Found');
    expect(fixture.debugElement.query(By.css('[data-testid="btn-fix-query"]'))).toBeNull();

    // 2. DB unavailable variant + edit mode
    fixture.componentRef.setInput('isMissingTableError', false);
    fixture.componentRef.setInput('isDbUnavailableError', true);
    fixture.componentRef.setInput('isEditMode', true);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Database Storage Error');

    fixture.debugElement
      .query(By.css('[data-testid="btn-retry-widget"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-diagnostics-widget"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-fix-query"]'))
      .triggerEventHandler('click', new Event('click'));
    expect([retries, diags, fixes]).toEqual([1, 1, 1]);

    // 3. Generic warning variant
    fixture.componentRef.setInput('isDbUnavailableError', false);
    fixture.componentRef.setInput('errorMessage', 'Syntax error near FROM');
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Syntax error near FROM');
  });
});
