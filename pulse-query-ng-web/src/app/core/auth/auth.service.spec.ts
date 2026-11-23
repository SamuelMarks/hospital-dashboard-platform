/**
 * @fileoverview Unit tests for AuthService verifying in-memory access token storage
 * and `HttpOnly; Secure; SameSite=Strict` cookie-backed refresh/revocation flows.
 */

import { safeStorage } from '../storage.utils';
import { TestBed } from '@angular/core/testing';
import { AuthService } from './auth.service';
import { AuthService as AuthApiClient, Token, UserResponse } from '../../api-client';
import { Router } from '@angular/router';
import { of, throwError, Subject } from 'rxjs';
import { PLATFORM_ID } from '@angular/core';
import { vi } from 'vitest';

describe('AuthService', () => {
  let service: AuthService;
  let mockApiClient: {
    loginAccessTokenApiV1AuthLoginPost: ReturnType<typeof vi.fn>;
    registerUserApiV1AuthRegisterPost: ReturnType<typeof vi.fn>;
    readUsersMeApiV1AuthMeGet: ReturnType<typeof vi.fn>;
    refreshAccessTokenApiV1AuthRefreshPost: ReturnType<typeof vi.fn>;
    revokeSessionApiV1AuthRevokePost: ReturnType<typeof vi.fn>;
  };
  let mockRouter: { navigate: ReturnType<typeof vi.fn> };

  const mockToken: Token = {
    access_token: 'abc-123',
    token_type: 'bearer',
  };
  const mockUser: UserResponse = {
    id: 'u1',
    email: 'test@test.com',
    is_active: true,
    is_admin: false,
    language_preference: 'en',
  };

  beforeEach(() => {
    mockApiClient = {
      loginAccessTokenApiV1AuthLoginPost: vi.fn(),
      registerUserApiV1AuthRegisterPost: vi.fn(),
      readUsersMeApiV1AuthMeGet: vi.fn(),
      refreshAccessTokenApiV1AuthRefreshPost: vi
        .fn()
        .mockReturnValue(throwError(() => new Error('No cookie'))),
      revokeSessionApiV1AuthRevokePost: vi.fn().mockReturnValue(of(null)),
    };
    mockRouter = {
      navigate: vi.fn(),
    };

    safeStorage.clear();

    TestBed.configureTestingModule({
      providers: [
        AuthService,
        { provide: AuthApiClient, useValue: mockApiClient },
        { provide: Router, useValue: mockRouter },
        { provide: PLATFORM_ID, useValue: 'browser' },
      ],
    });

    service = TestBed.inject(AuthService);
  });

  afterEach(() => {
    safeStorage.clear();
  });

  it('should keep access token strictly in memory on login without writing to localStorage', () => {
    safeStorage.setItem('pulse_refresh_token', 'legacy-xss-token');
    mockApiClient.loginAccessTokenApiV1AuthLoginPost.mockReturnValue(of(mockToken));
    mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(of(mockUser));

    service.login({ email: 'u', password: 'p' }).subscribe();

    expect(service.getToken()).toBe('abc-123');
    expect(safeStorage.getItem('pulse_auth_token')).toBeNull();
    expect(safeStorage.getItem('pulse_refresh_token')).toBeNull();
    expect(service.canAttemptRefresh()).toBe(true);
    expect(service.currentUser()).toEqual(mockUser);
    expect(service.preferredLanguage()).toBe('en');
    expect(document.documentElement.lang).toBe('en');
    expect(service.isAuthenticated()).toBe(true);
  });

  it('should fall back to en when user has no language_preference', () => {
    mockApiClient.loginAccessTokenApiV1AuthLoginPost.mockReturnValue(of(mockToken));
    mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(
      of({ ...mockUser, language_preference: undefined }),
    );

    service.login({ email: 'u', password: 'p' }).subscribe();
    expect(service.preferredLanguage()).toBe('en');
    expect(document.documentElement.lang).toBe('en');
  });

  it('should propagate error on login failure', () =>
    new Promise<void>((done) => {
      mockApiClient.loginAccessTokenApiV1AuthLoginPost.mockReturnValue(
        throwError(() => new Error('401')),
      );

      service.login({ email: 'u', password: 'p' }).subscribe({
        error: (err: Error) => {
          expect(err.message).toBe('401');
          done();
        },
      });
    }));

  it('should consume and purge pre-seeded bootstrap token into memory on first read', () => {
    safeStorage.setItem('pulse_auth_token', 'seeded-jwt');
    expect(service.hasStoredToken()).toBe(true);
    expect(service.getToken()).toBe('seeded-jwt');
    expect(safeStorage.getItem('pulse_auth_token')).toBeNull();
    expect(service.isAuthenticated()).toBe(true);
  });

  it('should return false when no token is held in memory or storage', () => {
    expect(service.hasStoredToken()).toBe(false);
    expect(service.canAttemptRefresh()).toBe(false);
  });

  describe('refreshToken (HttpOnly cookie)', () => {
    it('should error when no active session exists', () =>
      new Promise<void>((done) => {
        service.refreshToken().subscribe({
          error: (err: Error) => {
            expect(err.message).toBe('No active refresh session available');
            done();
          },
        });
      }));

    it('should rotate via HttpOnly cookie with empty payload and update in-memory access token', () => {
      mockApiClient.loginAccessTokenApiV1AuthLoginPost.mockReturnValue(of(mockToken));
      mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(of(mockUser));
      service.login({ email: 'u', password: 'p' }).subscribe();

      const rotatedToken: Token = {
        access_token: 'new-acc',
        token_type: 'bearer',
      };
      mockApiClient.refreshAccessTokenApiV1AuthRefreshPost.mockReturnValue(of(rotatedToken));

      service.refreshToken().subscribe((res) => {
        expect(res).toEqual(rotatedToken);
      });

      expect(mockApiClient.refreshAccessTokenApiV1AuthRefreshPost).toHaveBeenCalledWith(
        undefined,
        {},
      );
      expect(service.getToken()).toBe('new-acc');
      expect(safeStorage.getItem('pulse_auth_token')).toBeNull();
      expect(safeStorage.getItem('pulse_refresh_token')).toBeNull();
    });

    it('should serialize concurrent refreshToken calls into a single API request', () => {
      safeStorage.setItem('pulse_auth_token', 'seed-1');
      service.getToken();
      const refreshSubject = new Subject<Token>();
      mockApiClient.refreshAccessTokenApiV1AuthRefreshPost.mockReturnValue(refreshSubject);
      mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(of(mockUser));

      let res1: Token | undefined;
      let res2: Token | undefined;
      service.refreshToken().subscribe((t) => (res1 = t));
      service.refreshToken().subscribe((t) => (res2 = t));

      refreshSubject.next(mockToken);
      refreshSubject.complete();

      expect(mockApiClient.refreshAccessTokenApiV1AuthRefreshPost).toHaveBeenCalledTimes(1);
      expect(res1).toEqual(mockToken);
      expect(res2).toEqual(mockToken);
    });

    it('should logout and revoke cookie on refresh failure', () =>
      new Promise<void>((done) => {
        safeStorage.setItem('pulse_auth_token', 'seed-1');
        service.getToken();
        mockApiClient.refreshAccessTokenApiV1AuthRefreshPost.mockReturnValue(
          throwError(() => new Error('Expired cookie')),
        );
        mockApiClient.revokeSessionApiV1AuthRevokePost.mockReturnValue(
          throwError(() => new Error('Network error ignored')),
        );

        service.refreshToken().subscribe({
          error: () => {
            expect(service.getToken()).toBeNull();
            expect(service.canAttemptRefresh()).toBe(false);
            expect(mockApiClient.revokeSessionApiV1AuthRevokePost).toHaveBeenCalledWith(
              undefined,
              {},
            );
            expect(mockRouter.navigate).toHaveBeenCalledWith(['/login']);
            done();
          },
        });
      }));
  });

  describe('logout', () => {
    it('should clear in-memory state, revoke server cookie session, and redirect', () => {
      safeStorage.setItem('pulse_auth_token', 'active-tok');
      service.getToken();

      service.logout();

      expect(service.getToken()).toBeNull();
      expect(service.currentUser()).toBeNull();
      expect(mockApiClient.revokeSessionApiV1AuthRevokePost).toHaveBeenCalledWith(undefined, {});
      expect(mockRouter.navigate).toHaveBeenCalledWith(['/login']);
    });

    it('should allow logout without redirect and skip revoke when no session was active', () => {
      service.logout(false);

      expect(mockApiClient.revokeSessionApiV1AuthRevokePost).not.toHaveBeenCalled();
      expect(mockRouter.navigate).not.toHaveBeenCalled();
    });
  });

  describe('register', () => {
    it('should register and then switchMap to login', () => {
      mockApiClient.registerUserApiV1AuthRegisterPost.mockReturnValue(of(mockUser));
      mockApiClient.loginAccessTokenApiV1AuthLoginPost.mockReturnValue(of(mockToken));
      mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(of(mockUser));

      service.register({ email: 'u', password: 'p' }).subscribe((res) => {
        expect(res).toEqual(mockToken);
      });

      expect(mockApiClient.registerUserApiV1AuthRegisterPost).toHaveBeenCalledWith({
        email: 'u',
        password: 'p',
      });
      expect(mockApiClient.loginAccessTokenApiV1AuthLoginPost).toHaveBeenCalledWith('u', 'p');
      expect(service.isAuthenticated()).toBe(true);
    });
  });

  describe('initialize', () => {
    it('should migrate seeded token into memory and fetch profile', async () => {
      safeStorage.setItem('pulse_auth_token', 'valid-seed');
      mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(of(mockUser));

      await service.initialize();

      expect(safeStorage.getItem('pulse_auth_token')).toBeNull();
      expect(service.getToken()).toBe('valid-seed');
      expect(service.currentUser()).toEqual(mockUser);
    });

    it('should silently restore session via HttpOnly refresh cookie on page reload', async () => {
      mockApiClient.refreshAccessTokenApiV1AuthRefreshPost.mockReturnValue(
        of({ access_token: 'cookie-restored-jwt', token_type: 'bearer' }),
      );
      mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(of(mockUser));

      await service.initialize();

      expect(mockApiClient.refreshAccessTokenApiV1AuthRefreshPost).toHaveBeenCalledWith(
        undefined,
        {},
      );
      expect(service.getToken()).toBe('cookie-restored-jwt');
      expect(service.currentUser()).toEqual(mockUser);
    });

    it('should remain unauthenticated without redirect when guest has no HttpOnly cookie', async () => {
      mockApiClient.refreshAccessTokenApiV1AuthRefreshPost.mockReturnValue(
        throwError(() => new Error('401 Unauthorized')),
      );

      await service.initialize();

      expect(service.isAuthenticated()).toBe(false);
      expect(mockRouter.navigate).not.toHaveBeenCalled();
    });
  });

  it('should guard browser-only storage and cookie calls on the server platform', async () => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        AuthService,
        { provide: AuthApiClient, useValue: mockApiClient },
        { provide: Router, useValue: mockRouter },
        { provide: PLATFORM_ID, useValue: 'server' },
      ],
    });

    const serverService = TestBed.inject(AuthService);
    safeStorage.setItem('pulse_auth_token', 'valid');

    await serverService.initialize();
    expect(serverService.getToken()).toBeNull();
    expect(serverService.canAttemptRefresh()).toBe(false);
    expect(serverService.hasStoredToken()).toBe(false);
    expect(mockApiClient.readUsersMeApiV1AuthMeGet).not.toHaveBeenCalled();

    const storageSpy = vi.spyOn(safeStorage, 'removeItem');
    mockApiClient.loginAccessTokenApiV1AuthLoginPost.mockReturnValue(of(mockToken));
    mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(of(mockUser));
    serverService.login({ email: 'u', password: 'p' }).subscribe();
    serverService.logout(false);
    expect(storageSpy).not.toHaveBeenCalled();
    storageSpy.mockRestore();
  });

  it('should logout when profile fetch fails', () => {
    mockApiClient.loginAccessTokenApiV1AuthLoginPost.mockReturnValue(of(mockToken));
    mockApiClient.readUsersMeApiV1AuthMeGet.mockReturnValue(
      throwError(() => new Error('bad token')),
    );

    service.login({ email: 'u', password: 'p' }).subscribe();

    expect(mockRouter.navigate).toHaveBeenCalledWith(['/login']);
  });
});
