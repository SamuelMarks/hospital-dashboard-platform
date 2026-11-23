/**
 * @fileoverview Unit tests for Application Routes (`app.routes.ts`).
 * Verifies lazy-loaded route components/children and functional route guard (`authGuard`,
 * `guestGuard`, `adminGuard`, `registrationGuard`) behavior across authenticated,
 * unauthenticated, admin, and non-admin states.
 */

import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter, UrlTree, type Routes } from '@angular/router';
import { firstValueFrom, isObservable } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { adminGuard } from './core/auth/admin.guard';
import { authGuard } from './core/auth/auth.guard';
import { AuthService } from './core/auth/auth.service';
import { guestGuard } from './core/auth/guest.guard';
import { registrationGuard } from './core/auth/registration.guard';
import { UserResponse } from './api-client';
import { createMockRouterStateSnapshot } from '../test-utils/mock-factories';

describe('AppRoutes', () => {
  let routes: Routes;
  let isAuthenticatedSig: ReturnType<typeof signal<boolean>>;
  let currentUserSig: ReturnType<typeof signal<UserResponse | null>>;
  let hasStoredTokenMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    isAuthenticatedSig = signal(false);
    currentUserSig = signal<UserResponse | null>(null);
    hasStoredTokenMock = vi.fn().mockReturnValue(false);

    const mod = await import('./app.routes');
    routes = mod.routes;

    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        {
          provide: AuthService,
          useValue: {
            isAuthenticated: isAuthenticatedSig,
            currentUser: currentUserSig,
            hasStoredToken: hasStoredTokenMock,
          },
        },
      ],
    });
  });

  it('should resolve LoginComponent on login route and enforce guestGuard redirect when authenticated', async () => {
    const { LoginComponent } = await import('./login/login.component');
    const route = routes.find((r) => r.path === 'login');
    expect(route?.canActivate).toEqual([guestGuard]);
    expect(await route?.loadComponent?.()).toBe(LoginComponent);

    const unauthRes = TestBed.runInInjectionContext(() =>
      guestGuard(new ActivatedRouteSnapshot(), createMockRouterStateSnapshot('/login')),
    );
    expect(unauthRes).toBe(true);

    isAuthenticatedSig.set(true);
    const authRes = TestBed.runInInjectionContext(() =>
      guestGuard(new ActivatedRouteSnapshot(), createMockRouterStateSnapshot('/login')),
    );
    expect(authRes).toBeInstanceOf(UrlTree);
    expect(String(authRes)).toBe('/');
  });

  it('should resolve RegisterComponent on register route with guestGuard and registrationGuard', async () => {
    const { RegisterComponent } = await import('./register/register.component');
    const route = routes.find((r) => r.path === 'register');
    expect(route?.canActivate).toEqual([guestGuard, registrationGuard]);
    expect(await route?.loadComponent?.()).toBe(RegisterComponent);
  });

  it('should resolve HomeComponent, DashboardLayoutComponent, ChatLayoutComponent, AnalyticsComponent, and AlertRulesComponent', async () => {
    const { HomeComponent } = await import('./home/home.component');
    const { DashboardLayoutComponent } = await import('./dashboard/dashboard-layout.component');
    const { ChatLayoutComponent } = await import('./chat/chat-layout.component');
    const { AnalyticsComponent } = await import('./analytics/analytics.component');
    const { AlertRulesComponent } = await import('./analytics/alert-rules/alert-rules.component');

    const rootRoute = routes.find((r) => r.path === '');
    expect(rootRoute?.canActivate).toEqual([authGuard]);
    expect(await rootRoute?.loadComponent?.()).toBe(HomeComponent);

    const dashRoute = routes.find((r) => r.path === 'dashboard/:id');
    expect(dashRoute?.canActivate).toEqual([authGuard]);
    expect(await dashRoute?.loadComponent?.()).toBe(DashboardLayoutComponent);

    const chatRoute = routes.find((r) => r.path === 'chat');
    expect(chatRoute?.canActivate).toEqual([authGuard]);
    expect(await chatRoute?.loadComponent?.()).toBe(ChatLayoutComponent);

    const analyticsRoute = routes.find((r) => r.path === 'analytics');
    expect(analyticsRoute?.canActivate).toEqual([authGuard]);
    expect(await analyticsRoute?.loadComponent?.()).toBe(AnalyticsComponent);

    const alertRulesRoute = routes.find((r) => r.path === 'analytics/alert-rules');
    expect(alertRulesRoute?.canActivate).toEqual([authGuard]);
    expect(await alertRulesRoute?.loadComponent?.()).toBe(AlertRulesComponent);
  });

  it('should lazy load optimizationRoutes andOptimizationComponent child route', async () => {
    const { optimizationRoutes } = await import('./optimization/optimization.routes');
    const { OptimizationComponent } = await import('./optimization/optimization.component');

    const route = routes.find((r) => r.path === 'optimization');
    expect(route?.canActivate).toEqual([authGuard]);

    const childRoutes = (await route?.loadChildren?.()) as Routes;
    expect(childRoutes).toBe(optimizationRoutes);
    expect(await childRoutes[0]?.loadComponent?.()).toBe(OptimizationComponent);
  });

  it('should enforce adminGuard on admin and admin/users routes for admin vs non-admin users', async () => {
    const { AdminComponent } = await import('./admin/admin.component');
    const { UserManagementComponent } = await import('./admin/users/user-management.component');

    const adminRoute = routes.find((r) => r.path === 'admin');
    expect(adminRoute?.canActivate).toEqual([authGuard, adminGuard]);
    expect(await adminRoute?.loadComponent?.()).toBe(AdminComponent);

    const adminUsersRoute = routes.find((r) => r.path === 'admin/users');
    expect(adminUsersRoute?.canActivate).toEqual([authGuard, adminGuard]);
    expect(await adminUsersRoute?.loadComponent?.()).toBe(UserManagementComponent);

    // Non-admin user is redirected to '/'
    currentUserSig.set({
      id: 'u-std',
      email: 'nurse@hospital.org',
      is_active: true,
      is_admin: false,
      language_preference: 'en',
    });
    const deniedOut = TestBed.runInInjectionContext(() =>
      adminGuard(new ActivatedRouteSnapshot(), createMockRouterStateSnapshot('/admin')),
    );
    const deniedVal = isObservable(deniedOut) ? await firstValueFrom(deniedOut) : deniedOut;
    expect(deniedVal).toBeInstanceOf(UrlTree);
    expect(String(deniedVal)).toBe('/');

    // Admin user is permitted (`true`)
    currentUserSig.set({
      id: 'u-adm',
      email: 'admin@hospital.org',
      is_active: true,
      is_admin: true,
      language_preference: 'en',
    });
    const allowedOut = TestBed.runInInjectionContext(() =>
      adminGuard(new ActivatedRouteSnapshot(), createMockRouterStateSnapshot('/admin')),
    );
    const allowedVal = isObservable(allowedOut) ? await firstValueFrom(allowedOut) : allowedOut;
    expect(allowedVal).toBe(true);
  });

  it('should resolve BenchmarksComponent, redirect unknown wildcard paths, and enforce authGuard', async () => {
    const { BenchmarksComponent } = await import('./benchmarks/benchmarks.component');
    const wildcard = routes.find((r) => r.path === '**');
    expect(wildcard?.redirectTo).toBe('');

    const route = routes.find((r) => r.path === 'benchmarks');
    expect(route?.canActivate).toEqual([authGuard]);
    expect(await route?.loadComponent?.()).toBe(BenchmarksComponent);

    const unauthResult = TestBed.runInInjectionContext(() =>
      authGuard(new ActivatedRouteSnapshot(), createMockRouterStateSnapshot('/benchmarks')),
    );
    expect(unauthResult).toBeInstanceOf(UrlTree);
    expect(String(unauthResult)).toBe('/login?returnUrl=%2Fbenchmarks');

    isAuthenticatedSig.set(true);
    const authResult = TestBed.runInInjectionContext(() =>
      authGuard(new ActivatedRouteSnapshot(), createMockRouterStateSnapshot('/benchmarks')),
    );
    expect(authResult).toBe(true);
  });
});
