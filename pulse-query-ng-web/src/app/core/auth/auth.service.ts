/**
 * @fileoverview Core authentication service keeping short-lived JWT access tokens strictly in memory
 * and delegating long-lived refresh token rotation/revocation to `HttpOnly; Secure; SameSite=Strict` cookies.
 */

import { safeStorage } from '../storage.utils';
import { Service, computed, signal, inject, PLATFORM_ID, Signal } from '@angular/core';
import { isPlatformBrowser, DOCUMENT } from '@angular/common';
import { Router } from '@angular/router';
import {
  tap,
  catchError,
  firstValueFrom,
  of,
  Observable,
  throwError,
  switchMap,
  finalize,
  shareReplay,
} from 'rxjs';
import { AuthService as AuthApiClient, Token, UserResponse, UserCreate } from '../../api-client';

/**
 * Singleton authentication service keeping short-lived access tokens in memory signals
 * while rotating long-lived refresh tokens via `HttpOnly; Secure; SameSite=Strict` cookies.
 */
@Service()
export class AuthService {
  /** Ephemeral bootstrap seed key consumed and purged into memory if pre-seeded before bootstrap. */
  private readonly BOOTSTRAP_SEED_KEY = 'pulse_auth_token';
  /** Legacy refresh token storage key purged unconditionally to prevent XSS exposure. */
  private readonly LEGACY_REFRESH_KEY = 'pulse_refresh_token';
  /** Generated OpenAPI authentication client. */
  private readonly api = inject(AuthApiClient);
  /** Angular router used for post-logout navigation. */
  private readonly router = inject(Router);
  /** Angular platform token used to guard browser operations during SSR. */
  private readonly platformId = inject(PLATFORM_ID);
  /** Injected DOM document reference for syncing document language attributes. */
  private readonly document = inject(DOCUMENT);

  /** In-memory signal storing the short-lived JWT access token (never persisted to `localStorage`). */
  private readonly _accessToken = signal<string | null>(null);
  /** Signal tracking whether an authenticated cookie-backed session has been established. */
  private readonly _hasSession = signal<boolean>(false);
  /** Internal writable signal holding the authenticated user profile. */
  private readonly _currentUser = signal<UserResponse | null>(null);
  /** Shared in-flight observable for concurrent token refresh requests. */
  private refreshInProgress$: Observable<Token> | null = null;

  /** Read-only signal exposing the currently authenticated user profile, or `null` when logged out. */
  readonly currentUser: Signal<UserResponse | null> = this._currentUser.asReadonly();

  /** Computed signal exposing the active user's preferred language code (defaults to `'en'`). */
  readonly preferredLanguage: Signal<string> = computed(
    () => this._currentUser()?.language_preference || 'en',
  );

  /** Computed signal indicating whether the user currently holds an active in-memory session. */
  readonly isAuthenticated: Signal<boolean> = computed(() => {
    return !!this._currentUser() || !!this._accessToken();
  });

  /**
   * Initializes authentication state during application bootstrap by migrating any pre-seeded token
   * into memory or silently rotating the `HttpOnly` refresh cookie to restore an active browser session.
   *
   * @returns Promise that resolves once initial session restoration completes.
   */
  async initialize(): Promise<void> {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }

    safeStorage.removeItem(this.LEGACY_REFRESH_KEY);
    const token = this.getToken();
    if (token) {
      await firstValueFrom(this.fetchMe$());
      return;
    }

    await firstValueFrom(
      this.api.refreshAccessTokenApiV1AuthRefreshPost(undefined, {}).pipe(
        switchMap((rotated: Token) => {
          this._accessToken.set(rotated.access_token);
          this._hasSession.set(true);
          return this.fetchMe$();
        }),
        catchError(() => of(null)),
      ),
    );
  }

  /**
   * Retrieves the current short-lived JWT access token from memory (consuming and purging any
   * pre-seeded bootstrap token from storage if present).
   *
   * @returns Active in-memory JWT access token string, or `null` if unauthenticated or on SSR.
   */
  getToken(): string | null {
    if (!isPlatformBrowser(this.platformId)) {
      return null;
    }
    const inMemory = this._accessToken();
    if (inMemory) {
      return inMemory;
    }
    const seeded = safeStorage.getItem(this.BOOTSTRAP_SEED_KEY);
    if (seeded) {
      safeStorage.removeItem(this.BOOTSTRAP_SEED_KEY);
      this._accessToken.set(seeded);
      this._hasSession.set(true);
      return seeded;
    }
    return null;
  }

  /**
   * Indicates whether `authInterceptor` may attempt silent rotation via the `HttpOnly` refresh cookie.
   *
   * @returns True when an authenticated browser session is active.
   */
  canAttemptRefresh(): boolean {
    return isPlatformBrowser(this.platformId) && this._hasSession();
  }

  /**
   * Rotates the active session via the `HttpOnly; Secure; SameSite=Strict` refresh cookie
   * without reading or storing refresh tokens in JavaScript-accessible storage.
   *
   * @returns Observable emitting the newly rotated `Token`.
   */
  refreshToken(): Observable<Token> {
    if (this.refreshInProgress$) {
      return this.refreshInProgress$;
    }

    if (!this.canAttemptRefresh()) {
      return throwError(() => new Error('No active refresh session available'));
    }

    this.refreshInProgress$ = this.api.refreshAccessTokenApiV1AuthRefreshPost(undefined, {}).pipe(
      tap((token: Token) => this.handleAuthSuccess(token)),
      catchError((err: unknown) => {
        this.logout();
        return throwError(() => err);
      }),
      finalize(() => {
        this.refreshInProgress$ = null;
      }),
      shareReplay(1),
    );

    return this.refreshInProgress$;
  }

  /**
   * Authenticates a user with email and password credentials, storing the short-lived access token
   * strictly in memory while the server sets the `HttpOnly; Secure; SameSite=Strict` refresh cookie.
   *
   * @param credentials - User login credentials containing email and password.
   * @returns Observable emitting the issued authentication `Token`.
   */
  login(credentials: UserCreate): Observable<Token> {
    return this.api
      .loginAccessTokenApiV1AuthLoginPost(credentials.email, credentials.password)
      .pipe(
        tap((token: Token) => this.handleAuthSuccess(token)),
        catchError((err: unknown) => throwError(() => err)),
      );
  }

  /**
   * Registers a new user account and automatically logs them in upon registration success.
   *
   * @param credentials - New user registration payload containing email and password.
   * @returns Observable emitting the authentication `Token` from the subsequent login call.
   */
  register(credentials: UserCreate): Observable<Token> {
    return this.api
      .registerUserApiV1AuthRegisterPost(credentials)
      .pipe(switchMap(() => this.login(credentials)));
  }

  /**
   * Clears in-memory authentication state, revokes and expires the `HttpOnly` refresh cookie,
   * and optionally redirects to `/login`.
   *
   * @param redirect - Whether to navigate to the `/login` page after clearing credentials.
   */
  logout(redirect = true): void {
    const hadSession = this._hasSession();
    this._accessToken.set(null);
    this._hasSession.set(false);
    this._currentUser.set(null);

    if (isPlatformBrowser(this.platformId)) {
      safeStorage.removeItem(this.BOOTSTRAP_SEED_KEY);
      safeStorage.removeItem(this.LEGACY_REFRESH_KEY);
      if (hadSession) {
        this.api
          .revokeSessionApiV1AuthRevokePost(undefined, {})
          .pipe(catchError(() => of(null)))
          .subscribe();
      }
    }

    if (redirect) {
      this.router.navigate(['/login']);
    }
  }

  /**
   * Checks whether a non-empty access token is currently held in memory (or bootstrap seed).
   *
   * @returns True if an access token is available on a browser platform.
   */
  hasStoredToken(): boolean {
    return this.getToken() !== null;
  }

  /**
   * Stores the issued short-lived access token in memory (purging any legacy `localStorage` keys)
   * and loads the authenticated user profile.
   *
   * @param token - Token response payload containing `access_token`.
   */
  private handleAuthSuccess(token: Token): void {
    this._accessToken.set(token.access_token);
    this._hasSession.set(true);
    if (isPlatformBrowser(this.platformId)) {
      safeStorage.removeItem(this.BOOTSTRAP_SEED_KEY);
      safeStorage.removeItem(this.LEGACY_REFRESH_KEY);
    }
    this.fetchMe$().subscribe();
  }

  /**
   * Fetches the authenticated user's profile from `/api/v1/auth/me` and logs out on failure.
   *
   * @returns Observable emitting the resolved `UserResponse` or `null` on failure.
   */
  private fetchMe$(): Observable<UserResponse | null> {
    return this.api.readUsersMeApiV1AuthMeGet().pipe(
      tap((user: UserResponse) => {
        this._currentUser.set(user);
        if (isPlatformBrowser(this.platformId) && this.document?.documentElement) {
          this.document.documentElement.lang = user.language_preference || 'en';
        }
      }),
      catchError(() => {
        this.logout();
        return of(null);
      }),
    );
  }
}
