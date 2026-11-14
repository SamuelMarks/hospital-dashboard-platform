/**
 * @fileoverview Unit tests for RegisterComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RegisterComponent } from './register.component';
import { AuthService } from '../core/auth/auth.service';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';

describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let mockAuthService: { register: ReturnType<typeof vi.fn> };
  let router: Router;

  beforeEach(async () => {
    mockAuthService = { register: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [provideRouter([]), { provide: AuthService, useValue: mockAuthService }],
    }).compileComponents();

    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create with default form state', () => {
    expect(component).toBeTruthy();
    expect(component.isLoading()).toBe(false);
    expect(component.hidePassword()).toBe(true);
    expect(component.errorMessage()).toBeNull();
  });

  it('should validate matching passwords', () => {
    component.formModel.set({
      email: 'test@test.com',
      password: 'pass',
      confirmPassword: 'wrong',
    });
    fixture.detectChanges();

    expect(
      component.registerForm
        .confirmPassword()
        .errors()
        .some((e) => e.kind === 'mismatch'),
    ).toBe(true);
    expect(component.registerForm().invalid()).toBe(true);

    component.formModel.set({
      email: 'test@test.com',
      password: 'pass',
      confirmPassword: 'pass',
    });
    fixture.detectChanges();

    expect(
      component.registerForm
        .confirmPassword()
        .errors()
        .some((e) => e.kind === 'mismatch'),
    ).toBe(false);
    expect(component.registerForm().valid()).toBe(true);
  });

  it('should call authService.register on submit', () => {
    mockAuthService.register.mockReturnValue(of({ access_token: 'abc', token_type: 'bearer' }));

    component.formModel.set({
      email: 'new@user.com',
      password: 'strongPassword',
      confirmPassword: 'strongPassword',
    });
    fixture.detectChanges();

    component.onSubmit();

    expect(component.isLoading()).toBe(false);

    expect(mockAuthService.register).toHaveBeenCalledWith({
      email: 'new@user.com',
      password: 'strongPassword',
    });
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should display error on API failure', () => {
    mockAuthService.register.mockReturnValue(
      throwError(() => ({ error: { detail: 'Email already exists' } })),
    );

    component.formModel.set({
      email: 'taken@user.com',
      password: 'pass',
      confirmPassword: 'pass',
    });
    fixture.detectChanges();

    component.onSubmit();

    expect(component.errorMessage()).toBe('Email already exists');
    fixture.detectChanges();

    const alert = fixture.debugElement.query(By.css('[data-testid="error-alert"]'));
    expect(alert).toBeTruthy();
  });

  it('should use fallback error message when detail is missing', () => {
    mockAuthService.register.mockReturnValue(throwError(() => ({ error: {} })));

    component.formModel.set({
      email: 'taken@user.com',
      password: 'pass',
      confirmPassword: 'pass',
    });
    fixture.detectChanges();

    component.onSubmit();

    expect(component.errorMessage()).toContain('Registration failed');
  });

  it('should mark form as touched when invalid', () => {
    // Component starts with empty model which is invalid
    const spy = vi.spyOn(component.registerForm(), 'markAsTouched');
    component.onSubmit();
    expect(spy).toHaveBeenCalled();
  });

  it('should submit form via DOM submit event and call authService.register', () => {
    mockAuthService.register.mockReturnValue(of({ access_token: 'abc', token_type: 'bearer' }));

    component.formModel.set({
      email: 'dom@user.com',
      password: 'strongPassword',
      confirmPassword: 'strongPassword',
    });
    fixture.detectChanges();

    const formEl = (fixture.nativeElement as HTMLElement).querySelector('form');
    expect(formEl).toBeTruthy();
    formEl?.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();

    expect(mockAuthService.register).toHaveBeenCalledWith({
      email: 'dom@user.com',
      password: 'strongPassword',
    });
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should toggle password visibility', () => {
    expect(component.passwordToggleLabel()).toBe('Show password');
    const initial = component.hidePassword();
    component.togglePasswordVisibility(new Event('click'));
    expect(component.hidePassword()).toBe(!initial);
    expect(component.passwordToggleLabel()).toBe('Hide password');
  });

  it('should toggle password visibility from template button and render text inputs and visibility icon', () => {
    const hostEl = fixture.nativeElement as HTMLElement;
    const passwordInput = hostEl.querySelector(
      '[data-testid="input-password"]',
    ) as HTMLInputElement;
    const confirmInput = hostEl.querySelector(
      '[data-testid="input-confirm-password"]',
    ) as HTMLInputElement;
    const btnDebug = fixture.debugElement.query(By.css('button[matSuffix]'));
    const btnEl = btnDebug.nativeElement as HTMLButtonElement;

    expect(passwordInput.type).toBe('password');
    expect(confirmInput.type).toBe('password');
    expect(btnEl.querySelector('mat-icon')?.textContent?.trim()).toBe('visibility_off');

    btnEl.click();
    fixture.detectChanges();

    expect(component.hidePassword()).toBe(false);
    expect(passwordInput.type).toBe('text');
    expect(confirmInput.type).toBe('text');
    expect(btnEl.querySelector('mat-icon')?.textContent?.trim()).toBe('visibility');
  });

  it('should show loading bar when loading', () => {
    component.formModel.set({
      email: 'valid@user.com',
      password: 'strongPassword',
      confirmPassword: 'strongPassword',
    });
    component.isLoading.set(true);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="loading-bar"]'))).toBeTruthy();
    const submitBtn = (fixture.nativeElement as HTMLElement).querySelector(
      '[data-testid="submit-btn"]',
    ) as HTMLButtonElement;
    expect(submitBtn.disabled).toBe(true);
    expect(submitBtn.textContent).toContain('Creating Account...');
  });

  it('should render login link', () => {
    expect(fixture.debugElement.query(By.css('[data-testid="link-login"]'))).toBeTruthy();
  });
});
