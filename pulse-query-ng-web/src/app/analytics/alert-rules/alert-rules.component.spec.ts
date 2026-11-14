/**
 * @fileoverview Unit tests for AlertRulesComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { MatSlideToggle, MatSlideToggleChange } from '@angular/material/slide-toggle';
import { of, throwError } from 'rxjs';
import { describe, it, expect, beforeEach, vi } from 'vitest';

import { AlertRulesComponent } from './alert-rules.component';
import { AlertRulesService } from '../../api-client/api/alert-rules.service';
import { AlertRuleResponse } from '../../api-client/model/alert-rule-response';
import { AlertSeverity } from '../../api-client/model/alert-severity';

describe('AlertRulesComponent', () => {
  let component: AlertRulesComponent;
  let fixture: ComponentFixture<AlertRulesComponent>;
  let alertRulesServiceMock: {
    listAlertRulesApiV1AnalyticsAlertRulesGet: ReturnType<typeof vi.fn>;
    createAlertRuleApiV1AnalyticsAlertRulesPost: ReturnType<typeof vi.fn>;
    updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut: ReturnType<typeof vi.fn>;
    deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete: ReturnType<typeof vi.fn>;
  };

  const rule1: AlertRuleResponse = {
    id: 'rule-1',
    unit_category: 'ICU',
    threshold_percentage: 90,
    severity: AlertSeverity.Critical,
    is_active: true,
    created_at: '2026-09-15T00:00:00Z',
  };
  const rule2: AlertRuleResponse = {
    id: 'rule-2',
    unit_category: 'Cardiology',
    threshold_percentage: 80,
    severity: AlertSeverity.Warning,
    is_active: false,
    created_at: '2026-09-15T01:00:00Z',
  };
  const mockRules: AlertRuleResponse[] = [rule1, rule2];

  beforeEach(async () => {
    alertRulesServiceMock = {
      listAlertRulesApiV1AnalyticsAlertRulesGet: vi.fn().mockReturnValue(of(mockRules)),
      createAlertRuleApiV1AnalyticsAlertRulesPost: vi.fn().mockReturnValue(of(rule1)),
      updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut: vi.fn().mockReturnValue(of(rule1)),
      deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete: vi.fn().mockReturnValue(of(null)),
    };

    await TestBed.configureTestingModule({
      imports: [AlertRulesComponent],
      providers: [
        provideRouter([]),
        { provide: AlertRulesService, useValue: alertRulesServiceMock },
      ],
    }).compileComponents();

    TestBed.runInInjectionContext(() => new AlertRulesComponent());
    TestBed.flushEffects();
    fixture = TestBed.createComponent(AlertRulesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create and load initial rules', () => {
    expect(component).toBeTruthy();
    expect(alertRulesServiceMock.listAlertRulesApiV1AnalyticsAlertRulesGet).toHaveBeenCalled();
    expect(component.alertRules().length).toBe(2);
    expect(component.isLoading()).toBe(false);
  });

  it('should handle fetch rules error', () => {
    alertRulesServiceMock.listAlertRulesApiV1AnalyticsAlertRulesGet.mockReturnValue(
      throwError(() => new Error('Network error')),
    );
    component.fetchRules();
    expect(component.errorMessage()).toBe('Failed to load alert rules.');
    expect(component.isLoading()).toBe(false);
  });

  it('should validate form fields', () => {
    component.ruleFormModel.update((m) => ({
      ...m,
      unit_category: '',
      threshold_percentage: 0,
    }));
    expect(component.ruleForm().invalid()).toBe(true);

    component.submitRule();
    expect(
      alertRulesServiceMock.createAlertRuleApiV1AnalyticsAlertRulesPost,
    ).not.toHaveBeenCalled();

    component.ruleFormModel.update((m) => ({ ...m, threshold_percentage: 150 }));
    expect(component.ruleForm.threshold_percentage().invalid()).toBe(true);
  });

  it('should create a new alert rule on valid submit', () => {
    component.ruleFormModel.set({
      unit_category: 'Pediatrics',
      threshold_percentage: 75,
      severity: AlertSeverity.Info,
      is_active: true,
    });

    component.submitRule();
    expect(alertRulesServiceMock.createAlertRuleApiV1AnalyticsAlertRulesPost).toHaveBeenCalledWith({
      unit_category: 'Pediatrics',
      threshold_percentage: 75,
      severity: AlertSeverity.Info,
      is_active: true,
    });
  });

  it('should handle creation failure gracefully', () => {
    alertRulesServiceMock.createAlertRuleApiV1AnalyticsAlertRulesPost.mockReturnValue(
      throwError(() => new Error('Server error')),
    );

    component.ruleFormModel.set({
      unit_category: 'Pediatrics',
      threshold_percentage: 75,
      severity: AlertSeverity.Info,
      is_active: true,
    });

    component.submitRule();
    expect(component.errorMessage()).toBe('Failed to create alert rule.');
    expect(component.isLoading()).toBe(false);
  });

  it('should populate form when editing and update rule on submit', () => {
    component.startEditing({
      id: 'rule-3',
      unit_category: 'ER',
      threshold_percentage: 70,
      created_at: '2026-09-15T02:00:00Z',
    });
    expect(component.ruleFormModel().severity).toBe(AlertSeverity.Warning);
    expect(component.ruleFormModel().is_active).toBe(true);

    component.startEditing(rule1);
    expect(component.editingRuleId()).toBe('rule-1');
    expect(component.ruleFormModel().unit_category).toBe('ICU');

    component.ruleFormModel.update((m) => ({
      ...m,
      threshold_percentage: 95,
      severity: AlertSeverity.Warning,
      is_active: true,
    }));
    component.submitRule();

    expect(
      alertRulesServiceMock.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut,
    ).toHaveBeenCalledWith('rule-1', {
      unit_category: 'ICU',
      threshold_percentage: 95,
      severity: AlertSeverity.Warning,
      is_active: true,
    });
    expect(component.editingRuleId()).toBeNull();
  });

  it('should handle update failure gracefully', () => {
    alertRulesServiceMock.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut.mockReturnValue(
      throwError(() => new Error('Update error')),
    );

    component.startEditing(rule1);
    component.submitRule();

    expect(component.errorMessage()).toBe('Failed to update alert rule.');
    expect(component.isLoading()).toBe(false);
  });

  it('should cancel editing mode', () => {
    component.startEditing(rule1);
    expect(component.editingRuleId()).toBe('rule-1');

    component.cancelEditing();
    expect(component.editingRuleId()).toBeNull();
    expect(component.ruleFormModel().unit_category).toBe('');
  });

  it('should toggle rule active state', () => {
    component.toggleRuleActive(rule1);
    expect(
      alertRulesServiceMock.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut,
    ).toHaveBeenCalledWith('rule-1', { is_active: false });
  });

  it('should handle toggle active failure', () => {
    alertRulesServiceMock.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut.mockReturnValue(
      throwError(() => new Error('Toggle error')),
    );

    component.toggleRuleActive(rule1);
    expect(component.errorMessage()).toBe('Failed to update rule status.');
  });

  it('should delete a rule and reload', () => {
    component.deleteRule('rule-1');
    expect(
      alertRulesServiceMock.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete,
    ).toHaveBeenCalledWith('rule-1');
    expect(alertRulesServiceMock.listAlertRulesApiV1AnalyticsAlertRulesGet).toHaveBeenCalledTimes(
      2,
    );
  });

  it('should handle delete failure gracefully', () => {
    alertRulesServiceMock.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete.mockReturnValue(
      throwError(() => new Error('Delete error')),
    );

    component.deleteRule('rule-1');
    expect(component.errorMessage()).toBe('Failed to delete alert rule.');
    expect(component.isLoading()).toBe(false);
  });

  it('should return correct severity classes', () => {
    expect(component.getSeverityClass('CRITICAL')).toBe('severity-critical');
    expect(component.getSeverityClass('WARNING')).toBe('severity-warning');
    expect(component.getSeverityClass('INFO')).toBe('severity-info');
    expect(component.getSeverityClass(undefined)).toBe('severity-info');
  });

  it('should render template branches, validation errors, and trigger all DOM actions', () => {
    const hostEl = fixture.nativeElement as HTMLElement;

    // Render loading bar and error banner
    component.isLoading.set(true);
    component.errorMessage.set('Rule sync error');
    fixture.detectChanges();
    expect(hostEl.querySelector('[data-testid="loading-bar"]')).toBeTruthy();
    expect(hostEl.querySelector('[data-testid="error-message"]')?.textContent).toContain(
      'Rule sync error',
    );

    component.isLoading.set(false);
    component.errorMessage.set(null);
    fixture.detectChanges();

    // Render invalid untouched threshold_percentage first, then mark touched + blur to render @for mat-error
    component.ruleFormModel.set({
      unit_category: '',
      threshold_percentage: 0,
      severity: AlertSeverity.Warning,
      is_active: true,
    });
    fixture.detectChanges();
    expect(component.ruleForm.unit_category().touched()).toBe(false);
    expect(component.ruleForm.threshold_percentage().touched()).toBe(false);

    const unitInput = hostEl.querySelector<HTMLInputElement>('[data-testid="unit-category-input"]');
    const thresholdInput = hostEl.querySelector<HTMLInputElement>(
      '[data-testid="threshold-input"]',
    );
    expect(unitInput).toBeTruthy();
    expect(thresholdInput).toBeTruthy();
    component.ruleForm.unit_category().markAsTouched();
    component.ruleForm.threshold_percentage().markAsTouched();
    unitInput?.dispatchEvent(new Event('blur'));
    thresholdInput?.dispatchEvent(new Event('blur'));
    fixture.detectChanges();

    expect(component.ruleForm.unit_category().invalid()).toBe(true);
    expect(component.ruleForm.unit_category().touched()).toBe(true);
    expect(component.ruleForm.unit_category().errors().length).toBeGreaterThan(0);
    expect(component.ruleForm.threshold_percentage().invalid()).toBe(true);
    expect(component.ruleForm.threshold_percentage().touched()).toBe(true);
    expect(component.ruleForm.threshold_percentage().errors().length).toBeGreaterThan(0);

    // Update threshold_percentage error kind (min -> max) while touched to exercise track err.kind
    component.ruleFormModel.update((m) => ({ ...m, threshold_percentage: 150 }));
    fixture.detectChanges();
    expect(component.ruleForm.threshold_percentage().errors()[0]?.kind).toBe('max');

    // Valid ruleForm with isLoading() false vs true to cover RHS of ruleForm().invalid() || isLoading()
    component.ruleFormModel.set({
      unit_category: 'Neurology',
      threshold_percentage: 85,
      severity: AlertSeverity.Critical,
      is_active: true,
    });
    component.isLoading.set(false);
    fixture.detectChanges();
    const submitBtn = hostEl.querySelector<HTMLButtonElement>('[data-testid="submit-rule-btn"]');
    expect(submitBtn?.disabled).toBe(false);

    component.isLoading.set(true);
    fixture.detectChanges();
    expect(submitBtn?.disabled).toBe(true);

    component.isLoading.set(false);
    fixture.detectChanges();

    // Trigger <form> (submit)
    alertRulesServiceMock.createAlertRuleApiV1AnalyticsAlertRulesPost.mockClear();
    const formEl = hostEl.querySelector<HTMLFormElement>('form.rule-form');
    expect(formEl).toBeTruthy();
    formEl?.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
    expect(alertRulesServiceMock.createAlertRuleApiV1AnalyticsAlertRulesPost).toHaveBeenCalledWith({
      unit_category: 'Neurology',
      threshold_percentage: 85,
      severity: AlertSeverity.Critical,
      is_active: true,
    });

    // Click [data-testid="edit-rule-btn"] to enter edit mode and render editingRuleId() branches
    const editBtn = hostEl.querySelector<HTMLButtonElement>('[data-testid="edit-rule-btn"]');
    expect(editBtn).toBeTruthy();
    editBtn?.click();
    fixture.detectChanges();
    expect(component.editingRuleId()).toBe('rule-1');
    expect(hostEl.textContent).toContain('Edit Alert Rule');
    expect(hostEl.textContent).toContain('Save Changes');

    // Click [data-testid="cancel-edit-btn"] to exit edit mode
    const cancelBtn = hostEl.querySelector<HTMLButtonElement>('[data-testid="cancel-edit-btn"]');
    expect(cancelBtn).toBeTruthy();
    cancelBtn?.click();
    fixture.detectChanges();
    expect(component.editingRuleId()).toBeNull();
    expect(hostEl.querySelector('[data-testid="cancel-edit-btn"]')).toBeNull();

    // Trigger [data-testid="row-toggle"] (change)
    const rowToggle = fixture.debugElement
      .query(By.css('[data-testid="row-toggle"]'))
      .injector.get(MatSlideToggle);
    rowToggle.change.emit(new MatSlideToggleChange(rowToggle, false));
    fixture.detectChanges();
    expect(
      alertRulesServiceMock.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut,
    ).toHaveBeenCalledWith('rule-1', { is_active: false });

    // Click [data-testid="delete-rule-btn"]
    alertRulesServiceMock.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete.mockClear();
    const deleteBtn = hostEl.querySelector<HTMLButtonElement>('[data-testid="delete-rule-btn"]');
    expect(deleteBtn).toBeTruthy();
    deleteBtn?.click();
    fixture.detectChanges();
    expect(
      alertRulesServiceMock.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete,
    ).toHaveBeenCalledWith('rule-1');
  });
});
