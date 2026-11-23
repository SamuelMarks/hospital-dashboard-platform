/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseService } from '../api.base.service';

/**
 * Injectable OpenAPI client service for `DefaultService`.
 */
@Service()
export class DefaultService extends BaseService {
  /**
   * Root
   * Health check endpoint for the API root.  Returns:     dict[str, str]: Welcome status message dictionary.
   * @endpoint get /
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public rootGet(
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<Record<string, string | null>>;
  /**
   * Root
   * Health check endpoint for the API root.  Returns:     dict[str, str]: Welcome status message dictionary.
   * @endpoint get /
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public rootGet(
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<Record<string, string | null>>>;
  /**
   * Root
   * Health check endpoint for the API root.  Returns:     dict[str, str]: Welcome status message dictionary.
   * @endpoint get /
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public rootGet(
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<Record<string, string | null>>>;
  /**
   * Root
   * Health check endpoint for the API root.  Returns:     dict[str, str]: Welcome status message dictionary.
   * @endpoint get /
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public rootGet(
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    let localVarHeaders = this.defaultHeaders;
    localVarHeaders = this.setAcceptAndContentTypeHeaders(
      localVarHeaders,
      localVarHttpHeaderAcceptSelected,
      [],
      false,
    );
    const localVarPath = `/`;

    return this.executeRequest<Record<string, string | null>>(
      this.httpClient,
      'get',
      `${this.configuration.basePath}${localVarPath}`,
      {
        context: options?.context ?? new HttpContext(),

        responseType: this.resolveResponseType(localVarHttpHeaderAcceptSelected),
        withCredentials: this.configuration.withCredentials,
        headers: localVarHeaders,
        observe,
        transferCache: options?.transferCache ?? true,
        reportProgress,
      },
    );
  }
}
