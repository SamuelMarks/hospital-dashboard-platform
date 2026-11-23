/**
 * @fileoverview HTTP Interceptor dedicated to API error feedback.
 */

import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';
import { ConnectionStatusService } from '../health/connection-status.service';
import { DATE_NOW } from '../time.token';
import { narrowRecordPayload } from '../../widget/widget-data.guards';

/** Timestamp of the last network unreachable toast to prevent spamming. */
let lastNetworkToastTime = 0;

/**
 * Functional HTTP Interceptor for global API error feedback.
 *
 * Responsibilities:
 * 1. Intercepts `HttpErrorResponse` from the HTTP pipeline.
 * 2. Filters out **401 Unauthorized** errors (handled by authentication guards/interceptors).
 * 3. Handles status 0 network errors and notifies ConnectionStatusService.
 * 4. Extracts meaningful error messages from the backend response (FastAPI `detail` or structured database errors).
 * 5. Displays a visual notification via `MatSnackBar` with optional "Troubleshoot" action.
 * 6. Re-throws the error so specific components can still handle loading states.
 *
 * @param {import('@angular/common/http').HttpRequest<unknown>} req - The outgoing HTTP request.
 * @param {import('@angular/common/http').HttpHandlerFn} next - The next interceptor handling function.
 * @returns {import('rxjs').Observable<import('@angular/common/http').HttpEvent<unknown>>} An Observable of the HTTP Event.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const snackBar = inject(MatSnackBar);
  const connectionService = inject(ConnectionStatusService);
  const dateNow = inject(DATE_NOW);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // Skip 401s; Auth mechanism handles redirection/refresh logic.
      if (error.status !== 401) {
        const troubleshootAction = $localize`:@@msg_troubleshoot_f5ae46:Troubleshoot`;
        let message = $localize`:@@msg_an_unexpected_error_occurred_6552e3:An unexpected error occurred.`;
        let action = $localize`:@@msg_close_e8a138:Close`;

        if (error.status === 0) {
          connectionService.markBackendUnreachable();
          message = $localize`:@@msg_cannot_reach_pulse_query_backend_9f6b77:Cannot reach Pulse Query Backend server. Please verify the API is running.`;
          action = troubleshootAction;

          const now = dateNow().getTime();
          if (now - lastNetworkToastTime < 3000) {
            return throwError(() => error);
          }
          lastNetworkToastTime = now;
        } else if (error.status === 503) {
          message = $localize`:@@msg_database_service_unavailable_backend_database_adb6bf:Database service unavailable. Backend database may be misconfigured.`;
          action = troubleshootAction;
        } else {
          const errObj = narrowRecordPayload(error.error);
          if (errObj) {
            if (errObj['code'] && errObj['message']) {
              message = String(errObj['message']);
              if (errObj['remediation_hint']) {
                message += ` (${String(errObj['remediation_hint'])})`;
              }
            } else if (errObj['detail']) {
              message = Array.isArray(errObj['detail'])
                ? $localize`:@@msg_validation_error_check_input_fields_938726:Validation Error: Check input fields.`
                : String(errObj['detail']);
            }
          } else if (error.message) {
            // Fallback to client-side error message
            message = error.message;
          }
        }

        // Dispatch UI Notification
        const ref = snackBar.open(message, action, {
          duration: action === troubleshootAction ? 7000 : 5000,
          horizontalPosition: 'end',
          verticalPosition: 'bottom',
          politeness: 'assertive',
          panelClass: ['snackbar-error'],
        });

        if (action === troubleshootAction) {
          ref.onAction().subscribe(() => {
            connectionService.openDiagnosticsDialog();
          });
        }
      }

      // Propagate error to subscribers
      return throwError(() => error);
    }),
  );
};
