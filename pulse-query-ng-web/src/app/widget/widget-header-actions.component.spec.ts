/**
 * @fileoverview Unit and DOM tests for `WidgetHeaderActionsComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it } from 'vitest';
import { WidgetResponse } from '../api-client';
import { WidgetHeaderActionsComponent } from './widget-header-actions.component';

describe('WidgetHeaderActionsComponent', () => {
  let fixture: ComponentFixture<WidgetHeaderActionsComponent>;
  let component: WidgetHeaderActionsComponent;

  const baseWidget: WidgetResponse = {
    id: 'w1',
    dashboard_id: 'd1',
    title: 'ICU Bed Occupancy',
    type: 'SQL',
    visualization: 'table',
    config: {},
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WidgetHeaderActionsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(WidgetHeaderActionsComponent);
    component = fixture.componentInstance;
  });

  it('renders SQL header chips, subtitle, edit-mode actions, focus icon states, and emits all outputs', () => {
    fixture.componentRef.setInput('widget', baseWidget);
    fixture.componentRef.setInput('subtitle', 'Live unit census');
    fixture.componentRef.setInput('allowsNaturalText', true);
    fixture.componentRef.setInput('processorDisplayLabel', 'SQL [no model]');
    fixture.componentRef.setInput('isFocused', false);
    fixture.componentRef.setInput('focusLabel', 'Full Screen');
    fixture.componentRef.setInput('isEditMode', true);
    fixture.componentRef.setInput('isLoading', false);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="widget-subtitle"]'))).toBeTruthy();
    expect(
      fixture.debugElement.query(By.css('[data-testid="chip-widget-processor"]')),
    ).toBeTruthy();

    let focusCount = 0;
    let simCount = 0;
    let expCount = 0;
    let dupCount = 0;
    let editCount = 0;
    let delCount = 0;
    let refCount = 0;
    component.toggleFocus.subscribe(() => (focusCount += 1));
    component.simulate.subscribe(() => (simCount += 1));
    component.exportData.subscribe(() => (expCount += 1));
    component.duplicate.subscribe(() => (dupCount += 1));
    component.edit.subscribe(() => (editCount += 1));
    component.delete.subscribe(() => (delCount += 1));
    component.refresh.subscribe(() => (refCount += 1));

    fixture.debugElement
      .query(By.css('[data-testid="focus-widget-btn"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('button[aria-label="Simulate Scenario"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-export-widget"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-duplicate"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-edit"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-delete"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('button[aria-label="Refresh"]'))
      .triggerEventHandler('click', new Event('click'));

    expect([focusCount, simCount, expCount, dupCount, editCount, delCount, refCount]).toEqual([
      1, 1, 1, 1, 1, 1, 1,
    ]);

    // Toggle focused=true, TEXT widget (hides simulate & refresh), editMode=false, subtitle=null
    fixture.componentRef.setInput('widget', { ...baseWidget, type: 'TEXT' });
    fixture.componentRef.setInput('subtitle', null);
    fixture.componentRef.setInput('allowsNaturalText', false);
    fixture.componentRef.setInput('isFocused', true);
    fixture.componentRef.setInput('isEditMode', false);
    fixture.componentRef.setInput('isLoading', true);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('button[aria-label="Refresh"]'))).toBeNull();
    expect(fixture.debugElement.query(By.css('[data-testid="btn-edit"]'))).toBeNull();
  });
});
