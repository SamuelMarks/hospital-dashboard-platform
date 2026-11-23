/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ReingestResponse } from '../model/reingest-response';
import { SystemDiagnosticsResponse } from '../model/system-diagnostics-response';
import { SystemHealthResponse } from '../model/system-health-response';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `SystemService`.
 */
@Service()
export class SystemService extends BaseService {
  /**
   * Detailed system diagnostics and troubleshooting guides
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides.  Requires an authenticated user session.  Args:     response (Response): FastAPI response object for setting no-store cache headers.     current_user (User): The authenticated user making the request.  Returns:     SystemDiagnosticsResponse: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getSystemDiagnosticsApiV1SystemDiagnosticsGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<SystemDiagnosticsResponse>;
  /**
   * Detailed system diagnostics and troubleshooting guides
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides.  Requires an authenticated user session.  Args:     response (Response): FastAPI response object for setting no-store cache headers.     current_user (User): The authenticated user making the request.  Returns:     SystemDiagnosticsResponse: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getSystemDiagnosticsApiV1SystemDiagnosticsGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<SystemDiagnosticsResponse>>;
  /**
   * Detailed system diagnostics and troubleshooting guides
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides.  Requires an authenticated user session.  Args:     response (Response): FastAPI response object for setting no-store cache headers.     current_user (User): The authenticated user making the request.  Returns:     SystemDiagnosticsResponse: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getSystemDiagnosticsApiV1SystemDiagnosticsGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<SystemDiagnosticsResponse>>;
  /**
   * Detailed system diagnostics and troubleshooting guides
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides.  Requires an authenticated user session.  Args:     response (Response): FastAPI response object for setting no-store cache headers.     current_user (User): The authenticated user making the request.  Returns:     SystemDiagnosticsResponse: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getSystemDiagnosticsApiV1SystemDiagnosticsGet(
    token?: string,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    let localVarQueryParameters = OpenApiHttpParams.withOptions(this.encoder);
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'token',
      token,
      QueryParamStyle.Form,
      true,
    );
    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    let localVarHeaders = this.defaultHeaders;
    localVarHeaders = this.configuration.addCredentialToHeaders(
      'OAuth2PasswordBearer',
      'Authorization',
      localVarHeaders,
      'Bearer ',
    );
    localVarHeaders = this.setAcceptAndContentTypeHeaders(
      localVarHeaders,
      localVarHttpHeaderAcceptSelected,
      [],
      false,
    );
    const localVarPath = `/api/v1/system/diagnostics`;

    return this.executeRequest<SystemDiagnosticsResponse>(
      this.httpClient,
      'get',
      `${this.configuration.basePath}${localVarPath}`,
      {
        context: options?.context ?? new HttpContext(),
        params: localVarQueryParameters.toHttpParams(),
        responseType: this.resolveResponseType(localVarHttpHeaderAcceptSelected),
        withCredentials: this.configuration.withCredentials,
        headers: localVarHeaders,
        observe,
        transferCache: options?.transferCache ?? true,
        reportProgress,
      },
    );
  }
  /**
   * Check aggregate system health and database readiness
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, templates, and LLM configuration.  Returns HTTP 503 Service Unavailable with the full SystemHealthResponse payload whenever &#x60;summary.status !&#x3D; \&quot;healthy\&quot;&#x60;.  Args:     response (Response): FastAPI response object for setting status code 503 when unhealthy.     strict (bool): Whether to require populated datasets and templates.  Returns:     SystemHealthResponse: Consolidated system health model.
   * @endpoint get /api/v1/system/health
   * @param strict If true, requires clinical datasets and templates to be populated.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getSystemHealthApiV1SystemHealthGet(
    strict?: boolean,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<SystemHealthResponse>;
  /**
   * Check aggregate system health and database readiness
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, templates, and LLM configuration.  Returns HTTP 503 Service Unavailable with the full SystemHealthResponse payload whenever &#x60;summary.status !&#x3D; \&quot;healthy\&quot;&#x60;.  Args:     response (Response): FastAPI response object for setting status code 503 when unhealthy.     strict (bool): Whether to require populated datasets and templates.  Returns:     SystemHealthResponse: Consolidated system health model.
   * @endpoint get /api/v1/system/health
   * @param strict If true, requires clinical datasets and templates to be populated.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getSystemHealthApiV1SystemHealthGet(
    strict?: boolean,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<SystemHealthResponse>>;
  /**
   * Check aggregate system health and database readiness
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, templates, and LLM configuration.  Returns HTTP 503 Service Unavailable with the full SystemHealthResponse payload whenever &#x60;summary.status !&#x3D; \&quot;healthy\&quot;&#x60;.  Args:     response (Response): FastAPI response object for setting status code 503 when unhealthy.     strict (bool): Whether to require populated datasets and templates.  Returns:     SystemHealthResponse: Consolidated system health model.
   * @endpoint get /api/v1/system/health
   * @param strict If true, requires clinical datasets and templates to be populated.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getSystemHealthApiV1SystemHealthGet(
    strict?: boolean,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<SystemHealthResponse>>;
  /**
   * Check aggregate system health and database readiness
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, templates, and LLM configuration.  Returns HTTP 503 Service Unavailable with the full SystemHealthResponse payload whenever &#x60;summary.status !&#x3D; \&quot;healthy\&quot;&#x60;.  Args:     response (Response): FastAPI response object for setting status code 503 when unhealthy.     strict (bool): Whether to require populated datasets and templates.  Returns:     SystemHealthResponse: Consolidated system health model.
   * @endpoint get /api/v1/system/health
   * @param strict If true, requires clinical datasets and templates to be populated.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getSystemHealthApiV1SystemHealthGet(
    strict?: boolean,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    let localVarQueryParameters = OpenApiHttpParams.withOptions(this.encoder);
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'strict',
      strict,
      QueryParamStyle.Form,
      true,
    );
    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    let localVarHeaders = this.defaultHeaders;
    localVarHeaders = this.setAcceptAndContentTypeHeaders(
      localVarHeaders,
      localVarHttpHeaderAcceptSelected,
      [],
      false,
    );
    const localVarPath = `/api/v1/system/health`;

    return this.executeRequest<SystemHealthResponse>(
      this.httpClient,
      'get',
      `${this.configuration.basePath}${localVarPath}`,
      {
        context: options?.context ?? new HttpContext(),
        params: localVarQueryParameters.toHttpParams(),
        responseType: this.resolveResponseType(localVarHttpHeaderAcceptSelected),
        withCredentials: this.configuration.withCredentials,
        headers: localVarHeaders,
        observe,
        transferCache: options?.transferCache ?? true,
        reportProgress,
      },
    );
  }
  /**
   * Trigger manual CSV re-ingestion into DuckDB
   * Forces reload of all CSV datasets from the data folder into DuckDB tables.  Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     ReingestResponse: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `triggerReingestApiV1SystemReingestPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public triggerReingestApiV1SystemReingestPost(
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ReingestResponse>;
  /**
   * Trigger manual CSV re-ingestion into DuckDB
   * Forces reload of all CSV datasets from the data folder into DuckDB tables.  Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     ReingestResponse: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `triggerReingestApiV1SystemReingestPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public triggerReingestApiV1SystemReingestPost(
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ReingestResponse>>;
  /**
   * Trigger manual CSV re-ingestion into DuckDB
   * Forces reload of all CSV datasets from the data folder into DuckDB tables.  Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     ReingestResponse: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `triggerReingestApiV1SystemReingestPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public triggerReingestApiV1SystemReingestPost(
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ReingestResponse>>;
  /**
   * Trigger manual CSV re-ingestion into DuckDB
   * Forces reload of all CSV datasets from the data folder into DuckDB tables.  Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     ReingestResponse: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `triggerReingestApiV1SystemReingestPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public triggerReingestApiV1SystemReingestPost(
    token?: string,
    acceptLanguage?: string,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    let localVarQueryParameters = OpenApiHttpParams.withOptions(this.encoder);
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'token',
      token,
      QueryParamStyle.Form,
      true,
    );
    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    let localVarHeaders = this.defaultHeaders;
    localVarHeaders = this.setHeaderIfPresent(localVarHeaders, 'Accept-Language', acceptLanguage);
    localVarHeaders = this.configuration.addCredentialToHeaders(
      'OAuth2PasswordBearer',
      'Authorization',
      localVarHeaders,
      'Bearer ',
    );
    localVarHeaders = this.setAcceptAndContentTypeHeaders(
      localVarHeaders,
      localVarHttpHeaderAcceptSelected,
      [],
      false,
    );
    const localVarPath = `/api/v1/system/reingest`;

    return this.executeRequest<ReingestResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        context: options?.context ?? new HttpContext(),
        params: localVarQueryParameters.toHttpParams(),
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
