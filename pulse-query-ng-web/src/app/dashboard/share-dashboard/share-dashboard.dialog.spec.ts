/**
 * @fileoverview Unit tests for ShareDashboardDialog.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { ShareDashboardDialog } from './share-dashboard.dialog';
import { HttpClient } from '@angular/common/http';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { of, Subject, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

describe('ShareDashboardDialog', () => {
  let component: ShareDashboardDialog;
  let fixture: ComponentFixture<ShareDashboardDialog>;
  let mockHttp: {
    get: ReturnType<typeof vi.fn>;
    post: ReturnType<typeof vi.fn>;
    delete: ReturnType<typeof vi.fn>;
  };
  let mockDialogRef: { close: ReturnType<typeof vi.fn> };

  const sampleShares = [
    {
      id: 's1',
      dashboard_id: 'd1',
      user_id: 'u1',
      user_email: 'collab@hospital.org',
      permission_level: 'VIEW',
    },
  ];

  beforeEach(async () => {
    mockHttp = {
      get: vi.fn().mockReturnValue(of(sampleShares)),
      post: vi.fn(),
      delete: vi.fn(),
    };
    mockDialogRef = { close: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [ShareDashboardDialog],
      providers: [
        { provide: HttpClient, useValue: mockHttp },
        { provide: MatDialogRef, useValue: mockDialogRef },
        {
          provide: MAT_DIALOG_DATA,
          useValue: { dashboardId: 'd1', dashboardName: 'Clinical Operations' },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ShareDashboardDialog);
    component = fixture.componentInstance;
  });

  it('should initialize and load shares', () => {
    fixture.detectChanges();
    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d1/shares');
    expect(component.shares().length).toBe(1);
    expect(component.shares()[0]?.user_email).toBe('collab@hospital.org');
  });

  it('should handle error when loading shares fails', () => {
    mockHttp.get.mockReturnValue(throwError(() => ({ error: { detail: 'Forbidden' } })));
    component.loadShares();
    expect(component.isLoading()).toBe(false);
    expect(component.errorMessage()).toBe('Forbidden');
  });

  it('should add a new share successfully', () => {
    fixture.detectChanges();
    const newShare = {
      id: 's2',
      dashboard_id: 'd1',
      user_id: 'u2',
      user_email: 'doctor@hospital.org',
      permission_level: 'EDIT',
    };
    mockHttp.post.mockReturnValue(of(newShare));

    const emailInputEl = (fixture.nativeElement as HTMLElement).querySelector(
      '[data-testid="input-share-email"]',
    ) as HTMLInputElement;
    emailInputEl.value = 'doctor@hospital.org';
    emailInputEl.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    component.roleInput.set('EDIT');
    component.addShare();

    expect(mockHttp.post).toHaveBeenCalledWith('/api/v1/dashboards/d1/shares', {
      user_email: 'doctor@hospital.org',
      permission_level: 'EDIT',
    });
    expect(component.shares().length).toBe(2);
    expect(component.emailInput()).toBe('');
    expect(component.isSubmitting()).toBe(false);
  });

  it('should update existing share in list if user already shared', () => {
    fixture.detectChanges();
    const updatedShare = {
      id: 's1',
      dashboard_id: 'd1',
      user_id: 'u1',
      user_email: 'collab@hospital.org',
      permission_level: 'EDIT',
    };
    mockHttp.post.mockReturnValue(of(updatedShare));

    component.emailInput.set('collab@hospital.org');
    component.roleInput.set('EDIT');
    component.addShare();

    expect(component.shares().length).toBe(1);
    expect(component.shares()[0]?.permission_level).toBe('EDIT');
  });

  it('should do nothing if emailInput is blank', () => {
    component.emailInput.set('   ');
    component.addShare();
    expect(mockHttp.post).not.toHaveBeenCalled();
  });

  it('should handle error when addShare fails', () => {
    mockHttp.post.mockReturnValue(throwError(() => ({ error: { detail: 'User not found' } })));
    component.emailInput.set('unknown@hospital.org');
    component.addShare();

    expect(component.isSubmitting()).toBe(false);
    expect(component.errorMessage()).toBe('User not found');

    mockHttp.post.mockReturnValue(throwError(() => ({})));
    component.emailInput.set('unknown2@hospital.org');
    component.addShare();
    expect(component.errorMessage()).toBe('Failed to share dashboard');
  });

  it('should revoke a share successfully', () => {
    fixture.detectChanges();
    mockHttp.delete.mockReturnValue(of(null));

    component.revokeShare('s1');

    expect(mockHttp.delete).toHaveBeenCalledWith('/api/v1/dashboards/d1/shares/s1');
    expect(component.shares().length).toBe(0);
  });

  it('should handle error when revokeShare fails', () => {
    mockHttp.delete.mockReturnValue(throwError(() => ({ error: { detail: 'Cannot revoke' } })));
    component.revokeShare('s1');
    expect(component.errorMessage()).toBe('Cannot revoke');

    mockHttp.delete.mockReturnValue(throwError(() => ({})));
    component.revokeShare('s1');
    expect(component.errorMessage()).toBe('Failed to revoke share');
  });

  it('should fallback to default error when loading shares fails without detail', () => {
    mockHttp.get.mockReturnValue(throwError(() => ({})));
    component.loadShares();
    expect(component.errorMessage()).toBe('Failed to load collaborators');
  });

  it('should render loading spinner, private hint, error banner, and handle template events', () => {
    const loadSubject = new Subject<typeof sampleShares>();
    mockHttp.get.mockReturnValue(loadSubject.asObservable());

    const loadingFixture = TestBed.createComponent(ShareDashboardDialog);
    loadingFixture.detectChanges();
    expect(loadingFixture.debugElement.query(By.css('mat-spinner'))).toBeTruthy();

    loadSubject.next([]);
    loadSubject.complete();
    loadingFixture.detectChanges();
    expect(loadingFixture.debugElement.query(By.css('.private-hint'))).toBeTruthy();
    loadingFixture.destroy();

    mockHttp.get.mockReturnValue(of(sampleShares));
    fixture.detectChanges();

    const emailInputDebug = fixture.debugElement.query(By.css('[data-testid="input-share-email"]'));
    expect(emailInputDebug.nativeElement instanceof HTMLInputElement).toBe(true);
    if (emailInputDebug.nativeElement instanceof HTMLInputElement) {
      emailInputDebug.nativeElement.value = 'doctor@hospital.org';
      emailInputDebug.nativeElement.dispatchEvent(new Event('input'));
    }
    fixture.detectChanges();
    expect(component.emailInput()).toBe('doctor@hospital.org');

    const roleSelectDebug = fixture.debugElement.query(By.css('[data-testid="select-share-role"]'));
    roleSelectDebug.triggerEventHandler('valueChange', 'EDIT');
    fixture.detectChanges();
    expect(component.roleInput()).toBe('EDIT');

    const postSubject = new Subject<(typeof sampleShares)[number]>();
    mockHttp.post.mockReturnValue(postSubject.asObservable());

    const addBtnDebug = fixture.debugElement.query(By.css('[data-testid="btn-add-share"]'));
    if (addBtnDebug.nativeElement instanceof HTMLButtonElement) {
      expect(addBtnDebug.nativeElement.disabled).toBe(false);
      addBtnDebug.nativeElement.click();
    }
    fixture.detectChanges();
    expect(component.isSubmitting()).toBe(true);
    if (addBtnDebug.nativeElement instanceof HTMLButtonElement) {
      expect(addBtnDebug.nativeElement.disabled).toBe(true);
    }

    postSubject.next({
      id: 's2',
      dashboard_id: 'd1',
      user_id: 'u2',
      user_email: 'doctor@hospital.org',
      permission_level: 'EDIT',
    });
    postSubject.complete();
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('.role-badge-edit'))).toBeTruthy();

    if (emailInputDebug.nativeElement instanceof HTMLInputElement) {
      emailInputDebug.nativeElement.value = 'invalid@hospital.org';
      emailInputDebug.nativeElement.dispatchEvent(new Event('input'));
    }
    fixture.detectChanges();

    mockHttp.post.mockReturnValue(throwError(() => ({ error: { detail: 'Invite rejected' } })));
    const formDebug = fixture.debugElement.query(By.css('.share-form'));
    if (formDebug.nativeElement instanceof HTMLFormElement) {
      formDebug.nativeElement.dispatchEvent(new Event('submit', { cancelable: true }));
    }
    fixture.detectChanges();
    const errorBanner = fixture.debugElement.query(By.css('.share-error-banner'));
    expect(errorBanner).toBeTruthy();
    if (errorBanner.nativeElement instanceof HTMLElement) {
      expect(errorBanner.nativeElement.textContent).toContain('Invite rejected');
    }

    mockHttp.delete.mockReturnValue(of(null));
    const revokeBtnDebug = fixture.debugElement.query(By.css('[data-testid="btn-revoke-s2"]'));
    if (revokeBtnDebug.nativeElement instanceof HTMLButtonElement) {
      revokeBtnDebug.nativeElement.click();
    }
    fixture.detectChanges();
    expect(mockHttp.delete).toHaveBeenCalledWith('/api/v1/dashboards/d1/shares/s2');
  });
});
