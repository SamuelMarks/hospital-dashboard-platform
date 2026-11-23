/**
 * @fileoverview Global Error Handler Strategy & Bus.
 * Replaces Angular's default ErrorHandler to intercept unhandled exceptions
 * and present a unified UI notification via Material SnackBar.
 */

import { ErrorHandler, Service, Injector, inject } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { MatSnackBar } from '@angular/material/snack-bar';
import { HttpErrorResponse } from '@angular/common/http';
import { BehaviorSubject } from 'rxjs';

/**
 * Global Error Handler implementation.
 *
 * **Updates:**
 * - Acts as an Observable Bus via `errors$`. Components (like `app-widget`) can subscribe
 *   to `errors$` to see if *they* crashed, or simply observe generic app crashes.
 * - Filters specific "Recoverable" messages vs "Fatal" ones.
 * - Removed `NgZone` usage as the application is now Zoneless.
 */
@Service()
export class GlobalErrorHandler implements ErrorHandler {
  /** Angular dependency injector used to lazily resolve `MatSnackBar` without cyclic dependency issues. */
  private readonly injector = inject(Injector);
  /** Injected DOM document reference for SSR-safe window reload access. */
  private readonly document = inject(DOCUMENT);

  /**
   * Reactive stream of errors happened in the app.
   * Subscribers can analyze the stack trace or type to determine if it affects them.
   */
  readonly errors$ = new BehaviorSubject<unknown>(null);

  /**
   * Main interception method called by Angular when an exception is thrown.
   *
   * @param {unknown} error - The caught exception.
   */
  handleError(error: unknown): void {
    // 1. Log mechanics (kept for debugging, but could be replaced by a logging service)
    console.error('Captured Global Error:', error);

    // 2. Broadcast for Boundaries or specialized listeners
    this.errors$.next(error);

    // 3. HTTP Filter (Handled by Interceptor usually, but acts as a safetynet here)
    const isHttp =
      error instanceof HttpErrorResponse ||
      (error &&
        typeof error === 'object' &&
        'rejection' in error &&
        error.rejection instanceof HttpErrorResponse);

    if (isHttp) return;

    // 4. UI Feedback (SnackBar) for Uncaught Runtime Errors (e.g. TypeError, ReferenceError)
    const snackBar = this.injector.get(MatSnackBar);
    const message = this.extractMessage(error);

    // In a Zoneless environment, we can trigger UI updates directly without NgZone.run()
    snackBar
      .open(
        $localize`:@@msg_application_error_b4a188:Application Error: ${message}`,
        $localize`:@@msg_reload_18bdf7:Reload`,
        {
          duration: 8000,
          // Accessibility: 'assertive' ensures screen readers announce the crash immediately.
          politeness: 'assertive',
          panelClass: ['snackbar-critical'],
        },
      )
      .onAction()
      .subscribe(() => this.reloadApp());
  }

  /** Reloads the current browser window to recover from a fatal runtime error when running in a browser. */
  reloadApp(): void {
    const win = this.document.defaultView;
    if (!win) return;
    try {
      win.location.reload();
    } catch {
      // Ignore reload errors in non-navigable test environments (e.g., JSDOM).
    }
  }

  /**
   * Manually clears the error stream (e.g., after a Retry action matches a successful recovery).
   */
  clearError(): void {
    this.errors$.next(null);
  }

  /**
   * Helper to parse unknown error objects into human-readable strings.
   *
   * @param {unknown} error - The raw error object.
   * @returns {string} The extracted message string.
   */
  private extractMessage(error: unknown): string {
    if (error instanceof Error) return error.message;
    if (typeof error === 'string') return error;
    // Handle Promise rejections
    if (error && typeof error === 'object' && 'rejection' in error)
      return this.extractMessage(error.rejection);
    return $localize`:@@msg_unknown_runtime_exception_d6ec22:Unknown runtime exception`;
  }
}
