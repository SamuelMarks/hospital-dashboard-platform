/**
 * @fileoverview Unit tests for DashboardCreateDialog.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DashboardCreateDialog } from './dashboard-create.dialog';
import { DashboardsService, DashboardResponse } from '../api-client';
import { MatDialogRef } from '@angular/material/dialog';
import { of, Subject, throwError } from 'rxjs';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';

describe('DashboardCreateDialog', () => {
  let component: DashboardCreateDialog;
  let fixture: ComponentFixture<DashboardCreateDialog>;
  let mockApi: { createDashboardApiV1DashboardsPost: ReturnType<typeof vi.fn> };
  let mockDialogRef: { close: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    mockApi = { createDashboardApiV1DashboardsPost: vi.fn() };
    mockDialogRef = { close: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [DashboardCreateDialog],
      providers: [
        { provide: DashboardsService, useValue: mockApi },
        { provide: MatDialogRef, useValue: mockDialogRef },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardCreateDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should validate form input', () => {
    expect(component.createForm().valid()).toBe(false);

    component.formModel.set({ name: 'ab' });
    fixture.detectChanges();

    // In Angular v22 signal forms, errors are collected in an array.
    const hasMinLengthError = component.createForm
      .name()
      .errors()
      .some((e) => e.kind === 'minLength');
    expect(hasMinLengthError).toBe(true);

    component.formModel.set({ name: 'Valid Name' });
    fixture.detectChanges();
    expect(component.createForm().valid()).toBe(true);
  });

  it('should call API and close dialog on success', () => {
    // Arrange
    const response: DashboardResponse = {
      id: 'd1',
      name: 'Valid Name',
      owner_id: 'u1',
      widgets: [],
    };
    mockApi.createDashboardApiV1DashboardsPost.mockReturnValue(of(response));

    // Act
    component.formModel.set({ name: 'Valid Name' });
    component.submit();

    // Assert
    expect(mockApi.createDashboardApiV1DashboardsPost).toHaveBeenCalledWith({ name: 'Valid Name' });
    expect(mockDialogRef.close).toHaveBeenCalledWith(response);
    expect(component.isSubmitting()).toBe(false);
  });

  it('should handle API errors', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});

    mockApi.createDashboardApiV1DashboardsPost.mockReturnValue(throwError(() => new Error('Fail')));

    component.formModel.set({ name: 'Fail Name' });
    component.submit();

    expect(component.isSubmitting()).toBe(false);
    expect(component.error()).toContain('Failed to create');
    expect(mockDialogRef.close).not.toHaveBeenCalled();

    fixture.detectChanges();
    const errorMsg = fixture.debugElement.query(By.css('[data-testid="error-msg"]'));
    expect(errorMsg).toBeTruthy();

    consoleSpy.mockRestore();
  });

  it('should not submit when form is invalid', () => {
    component.formModel.set({ name: '' });
    component.submit();

    expect(mockApi.createDashboardApiV1DashboardsPost).not.toHaveBeenCalled();
    expect(component.isSubmitting()).toBe(false);
  });

  it('should update formModel name via onNameInput', () => {
    const input = document.createElement('input');
    input.value = 'Telemetry Hub';
    const event = new Event('input');
    Object.defineProperty(event, 'target', { value: input });
    component.onNameInput(event);
    expect(component.formModel().name).toBe('Telemetry Hub');
  });

  it('should update formModel via DOM input event and submit via form submit event', () => {
    const response: DashboardResponse = {
      id: 'd-form',
      name: 'Telemetry Hub',
      owner_id: 'u1',
      widgets: [],
    };
    mockApi.createDashboardApiV1DashboardsPost.mockReturnValue(of(response));

    const inputDe = fixture.debugElement.query(By.css('[data-testid="input-name"]'));
    const rawInput: unknown = inputDe?.nativeElement;
    expect(rawInput).toBeInstanceOf(HTMLInputElement);
    if (rawInput instanceof HTMLInputElement) {
      rawInput.value = 'Telemetry Hub';
      rawInput.dispatchEvent(new Event('input'));
    }
    fixture.detectChanges();

    expect(component.formModel().name).toBe('Telemetry Hub');
    expect(component.createForm().valid()).toBe(true);

    const formDe = fixture.debugElement.query(By.css('form'));
    expect(formDe).toBeTruthy();
    formDe.triggerEventHandler('submit', new Event('submit', { cancelable: true }));
    fixture.detectChanges();

    expect(mockApi.createDashboardApiV1DashboardsPost).toHaveBeenCalledWith({
      name: 'Telemetry Hub',
    });
    expect(mockDialogRef.close).toHaveBeenCalledWith(response);
  });

  it('should submit via DOM button click and render Creating... state while submitting', () => {
    const pendingResponse$ = new Subject<DashboardResponse>();
    mockApi.createDashboardApiV1DashboardsPost.mockReturnValue(pendingResponse$.asObservable());

    const submitBtnDe = fixture.debugElement.query(By.css('[data-testid="btn-submit"]'));
    const rawBtn: unknown = submitBtnDe?.nativeElement;
    expect(rawBtn).toBeInstanceOf(HTMLButtonElement);

    if (rawBtn instanceof HTMLButtonElement) {
      expect(rawBtn.disabled).toBe(true);
      expect(rawBtn.textContent?.trim()).toBe('Create');
    }

    const inputDe = fixture.debugElement.query(By.css('[data-testid="input-name"]'));
    const rawInput: unknown = inputDe?.nativeElement;
    if (rawInput instanceof HTMLInputElement) {
      rawInput.value = 'Operations Workspace';
      rawInput.dispatchEvent(new Event('input'));
    }
    fixture.detectChanges();

    if (rawBtn instanceof HTMLButtonElement) {
      expect(rawBtn.disabled).toBe(false);
      expect(rawBtn.textContent?.trim()).toBe('Create');
    }

    submitBtnDe.triggerEventHandler('click', new MouseEvent('click'));
    fixture.detectChanges();

    expect(component.isSubmitting()).toBe(true);
    if (rawBtn instanceof HTMLButtonElement) {
      expect(rawBtn.disabled).toBe(true);
      expect(rawBtn.textContent?.trim()).toBe('Creating...');
    }

    const created: DashboardResponse = {
      id: 'd-ops',
      name: 'Operations Workspace',
      owner_id: 'u1',
      widgets: [],
    };
    pendingResponse$.next(created);
    pendingResponse$.complete();
    fixture.detectChanges();

    expect(component.isSubmitting()).toBe(false);
    if (rawBtn instanceof HTMLButtonElement) {
      expect(rawBtn.textContent?.trim()).toBe('Create');
    }
    expect(mockDialogRef.close).toHaveBeenCalledWith(created);
  });
});
