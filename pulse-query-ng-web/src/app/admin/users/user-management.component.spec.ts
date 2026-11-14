/**
 * @fileoverview Unit tests for UserManagementComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { MatSelect, MatSelectChange } from '@angular/material/select';
import { MatSlideToggle, MatSlideToggleChange } from '@angular/material/slide-toggle';
import { of, throwError } from 'rxjs';
import { describe, it, expect, beforeEach, vi } from 'vitest';

import { UserManagementComponent } from './user-management.component';
import { AdminUsersService } from '../../api-client/api/admin-users.service';
import { UserResponse } from '../../api-client/model/user-response';
import { createMockInputEvent } from '../../../test-utils/mock-factories';

describe('UserManagementComponent', () => {
  let component: UserManagementComponent;
  let fixture: ComponentFixture<UserManagementComponent>;
  let adminUsersServiceMock: {
    listUsersApiV1AdminUsersGet: ReturnType<typeof vi.fn>;
    updateUserRoleApiV1AdminUsersUserIdRolePut: ReturnType<typeof vi.fn>;
    updateUserStatusApiV1AdminUsersUserIdStatusPut: ReturnType<typeof vi.fn>;
  };

  const adminUser: UserResponse = {
    id: 'u1',
    email: 'admin@hospital.org',
    role: 'SUPER_ADMIN',
    is_admin: true,
    is_active: true,
    language_preference: 'en',
  };
  const nurseUser: UserResponse = {
    id: 'u2',
    email: 'nurse@hospital.org',
    role: 'CHARGE_NURSE',
    is_admin: false,
    is_active: false,
    language_preference: 'es',
  };
  const mockUsers: UserResponse[] = [adminUser, nurseUser];

  beforeEach(async () => {
    adminUsersServiceMock = {
      listUsersApiV1AdminUsersGet: vi.fn().mockReturnValue(of(mockUsers)),
      updateUserRoleApiV1AdminUsersUserIdRolePut: vi.fn().mockReturnValue(of(nurseUser)),
      updateUserStatusApiV1AdminUsersUserIdStatusPut: vi.fn().mockReturnValue(of(nurseUser)),
    };

    await TestBed.configureTestingModule({
      imports: [UserManagementComponent],
      providers: [
        provideRouter([]),
        { provide: AdminUsersService, useValue: adminUsersServiceMock },
      ],
    }).compileComponents();

    TestBed.runInInjectionContext(() => new UserManagementComponent());
    TestBed.flushEffects();
    fixture = TestBed.createComponent(UserManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create and load initial users', () => {
    expect(component).toBeTruthy();
    expect(adminUsersServiceMock.listUsersApiV1AdminUsersGet).toHaveBeenCalled();
    expect(component.users().length).toBe(2);
    expect(component.isLoading()).toBe(false);
  });

  it('should handle list users failure', () => {
    adminUsersServiceMock.listUsersApiV1AdminUsersGet.mockReturnValue(
      throwError(() => new Error('Forbidden')),
    );
    component.fetchUsers();
    expect(component.errorMessage()).toBe('Failed to load user list.');
    expect(component.isLoading()).toBe(false);
  });

  it('should filter by search query and role', () => {
    component.onSearchInput(createMockInputEvent('nurse'));
    component.onRoleFilterChange('CHARGE_NURSE');

    expect(adminUsersServiceMock.listUsersApiV1AdminUsersGet).toHaveBeenCalledWith(
      50,
      0,
      'CHARGE_NURSE',
      'nurse',
    );
  });

  it('should update user role on change', () => {
    component.changeUserRole(nurseUser, 'DEPARTMENT_CHAIR');
    expect(adminUsersServiceMock.updateUserRoleApiV1AdminUsersUserIdRolePut).toHaveBeenCalledWith(
      'u2',
      { role: 'DEPARTMENT_CHAIR' },
    );
  });

  it('should ignore role change if role is identical', () => {
    component.changeUserRole(nurseUser, 'CHARGE_NURSE');
    expect(adminUsersServiceMock.updateUserRoleApiV1AdminUsersUserIdRolePut).not.toHaveBeenCalled();
  });

  it('should handle role update error', () => {
    adminUsersServiceMock.updateUserRoleApiV1AdminUsersUserIdRolePut.mockReturnValue(
      throwError(() => new Error('Role error')),
    );
    component.changeUserRole(nurseUser, 'DEPARTMENT_CHAIR');
    expect(component.errorMessage()).toContain('Failed to update role for nurse@hospital.org');
  });

  it('should toggle user active status', () => {
    component.toggleUserStatus(nurseUser);
    expect(
      adminUsersServiceMock.updateUserStatusApiV1AdminUsersUserIdStatusPut,
    ).toHaveBeenCalledWith('u2', { is_active: true });
  });

  it('should handle status update error with server detail and fallback', () => {
    adminUsersServiceMock.updateUserStatusApiV1AdminUsersUserIdStatusPut.mockReturnValue(
      throwError(() => ({
        error: { detail: 'Administrators cannot suspend their own active account.' },
      })),
    );
    component.toggleUserStatus(adminUser);
    expect(component.errorMessage()).toBe(
      'Administrators cannot suspend their own active account.',
    );

    adminUsersServiceMock.updateUserStatusApiV1AdminUsersUserIdStatusPut.mockReturnValue(
      throwError(() => ({})),
    );
    component.toggleUserStatus(adminUser);
    expect(component.errorMessage()).toBe('Failed to update user status.');
  });

  it('should return appropriate CSS badge classes', () => {
    expect(component.getRoleBadgeClass('SUPER_ADMIN')).toBe('role-admin');
    expect(component.getRoleBadgeClass('DATA_ANALYST')).toBe('role-analyst');
    expect(component.getRoleBadgeClass('ATTENDING_PHYSICIAN')).toBe('role-clinical');
  });

  it('should render loading, error, fallback locale, and trigger all DOM template events', () => {
    const hostEl = fixture.nativeElement as HTMLElement;

    // Render loading bar and error banner
    component.isLoading.set(true);
    component.errorMessage.set('Temporary user load error');
    fixture.detectChanges();
    expect(hostEl.querySelector('[data-testid="loading-bar"]')).toBeTruthy();
    expect(hostEl.querySelector('[data-testid="error-message"]')?.textContent).toContain(
      'Temporary user load error',
    );

    // Render user with empty language_preference to cover @else locale branch
    const physicianNoLang: UserResponse = {
      id: 'u3',
      email: 'physician@hospital.org',
      role: 'ATTENDING_PHYSICIAN',
      is_admin: false,
      is_active: true,
      language_preference: '',
    };
    component.isLoading.set(false);
    component.errorMessage.set(null);
    component.users.set([adminUser, nurseUser, physicianNoLang]);
    TestBed.flushEffects();
    fixture.detectChanges();

    const languageCells = Array.from(
      hostEl.querySelectorAll<HTMLElement>('[data-testid="language-cell"]'),
    ).map((el) => el.textContent?.trim());
    expect(languageCells).toEqual(['EN', 'ES', 'EN']);

    // Trigger <form> (submit)
    adminUsersServiceMock.listUsersApiV1AdminUsersGet.mockClear();
    const formEl = hostEl.querySelector<HTMLFormElement>('form');
    expect(formEl).toBeTruthy();
    formEl?.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
    expect(adminUsersServiceMock.listUsersApiV1AdminUsersGet).toHaveBeenCalledTimes(1);

    // Trigger [data-testid="search-input"] (keyup.enter)
    const searchInput = hostEl.querySelector<HTMLInputElement>('[data-testid="search-input"]');
    expect(searchInput).toBeTruthy();
    searchInput?.dispatchEvent(new KeyboardEvent('keyup', { key: 'Enter' }));
    fixture.detectChanges();
    expect(adminUsersServiceMock.listUsersApiV1AdminUsersGet).toHaveBeenCalledTimes(2);

    // Trigger [data-testid="search-btn"] (click)
    const searchBtn = hostEl.querySelector<HTMLButtonElement>('[data-testid="search-btn"]');
    expect(searchBtn).toBeTruthy();
    searchBtn?.click();
    fixture.detectChanges();
    expect(adminUsersServiceMock.listUsersApiV1AdminUsersGet).toHaveBeenCalledTimes(3);

    // Trigger [data-testid="role-filter-select"] (selectionChange)
    const roleFilterSelect = fixture.debugElement
      .query(By.css('[data-testid="role-filter-select"]'))
      .injector.get(MatSelect);
    roleFilterSelect.selectionChange.emit(new MatSelectChange(roleFilterSelect, 'CHARGE_NURSE'));
    fixture.detectChanges();
    expect(component.roleFilter()).toBe('CHARGE_NURSE');
    expect(adminUsersServiceMock.listUsersApiV1AdminUsersGet).toHaveBeenCalledTimes(4);

    // Trigger [data-testid="apply-filters-btn"] (click)
    const applyFiltersBtn = hostEl.querySelector<HTMLButtonElement>(
      '[data-testid="apply-filters-btn"]',
    );
    expect(applyFiltersBtn).toBeTruthy();
    applyFiltersBtn?.click();
    fixture.detectChanges();
    expect(adminUsersServiceMock.listUsersApiV1AdminUsersGet).toHaveBeenCalledTimes(5);

    // Trigger [data-testid="user-role-select"] (selectionChange)
    const userRoleSelects = fixture.debugElement.queryAll(
      By.css('[data-testid="user-role-select"]'),
    );
    const nurseRoleSelect = userRoleSelects[1]?.injector.get(MatSelect);
    expect(nurseRoleSelect).toBeTruthy();
    if (nurseRoleSelect) {
      nurseRoleSelect.selectionChange.emit(
        new MatSelectChange(nurseRoleSelect, 'DEPARTMENT_CHAIR'),
      );
    }
    fixture.detectChanges();
    expect(adminUsersServiceMock.updateUserRoleApiV1AdminUsersUserIdRolePut).toHaveBeenCalledWith(
      'u2',
      { role: 'DEPARTMENT_CHAIR' },
    );

    // Trigger [data-testid="status-toggle"] (change)
    const statusToggles = fixture.debugElement.queryAll(By.css('[data-testid="status-toggle"]'));
    const nurseToggle = statusToggles[1]?.injector.get(MatSlideToggle);
    expect(nurseToggle).toBeTruthy();
    if (nurseToggle) {
      nurseToggle.change.emit(new MatSlideToggleChange(nurseToggle, true));
    }
    fixture.detectChanges();
    expect(
      adminUsersServiceMock.updateUserStatusApiV1AdminUsersUserIdStatusPut,
    ).toHaveBeenCalledWith('u2', { is_active: true });
  });
});
