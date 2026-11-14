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
 * Injectable OpenAPI client service.
 */
@Service()
export class SystemService extends BaseService {
  /**
   * Detailed system diagnostics and troubleshooting guides
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides. Requires an authenticated user session.  Args:     current_user (User): The authenticated user making the request.  Returns:     dict[str, Any]: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides. Requires an authenticated user session.  Args:     current_user (User): The authenticated user making the request.  Returns:     dict[str, Any]: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides. Requires an authenticated user session.  Args:     current_user (User): The authenticated user making the request.  Returns:     dict[str, Any]: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides. Requires an authenticated user session.  Args:     current_user (User): The authenticated user making the request.  Returns:     dict[str, Any]: Detailed diagnostic summary with copyable fix commands.
   * @endpoint get /api/v1/system/diagnostics
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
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

    let localVarHeaders = this.defaultHeaders;

    // authentication (OAuth2PasswordBearer) required
    localVarHeaders = this.configuration.addCredentialToHeaders(
      'OAuth2PasswordBearer',
      'Authorization',
      localVarHeaders,
      'Bearer ',
    );

    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    if (localVarHttpHeaderAcceptSelected !== undefined) {
      localVarHeaders = localVarHeaders.set('Accept', localVarHttpHeaderAcceptSelected);
    }

    const localVarHttpContext: HttpContext = options?.context ?? new HttpContext();

    const localVarTransferCache: boolean = options?.transferCache ?? true;

    let responseType_: 'text' | 'json' | 'blob' = 'json';
    if (localVarHttpHeaderAcceptSelected) {
      if (localVarHttpHeaderAcceptSelected.startsWith('text')) {
        responseType_ = 'text';
      } else if (this.configuration.isJsonMime(localVarHttpHeaderAcceptSelected)) {
        responseType_ = 'json';
      } else {
        responseType_ = 'blob';
      }
    }

    const localVarPath = `/api/v1/system/diagnostics`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<SystemDiagnosticsResponse>(
      this.httpClient,
      'get',
      `${basePath}${localVarPath}`,
      {
        context: localVarHttpContext,
        params: localVarQueryParameters.toHttpParams(),
        responseType: responseType_,
        ...(withCredentials ? { withCredentials } : {}),
        headers: localVarHeaders,
        observe: observe,
        transferCache: localVarTransferCache,
        reportProgress: reportProgress,
      },
    );
  }

  /**
   * Check aggregate system health and database readiness
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, and LLM configuration.  Args:     strict (bool): Whether to return HTTP 503 on critical errors.  Returns:     dict[str, Any]: Consolidated system health dictionary.  Raises:     HTTPException: If strict is True and overall_status is critical.
   * @endpoint get /api/v1/system/health
   * @param strict If true, returns HTTP 503 when critical components (PostgreSQL/DuckDB) are failing.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, and LLM configuration.  Args:     strict (bool): Whether to return HTTP 503 on critical errors.  Returns:     dict[str, Any]: Consolidated system health dictionary.  Raises:     HTTPException: If strict is True and overall_status is critical.
   * @endpoint get /api/v1/system/health
   * @param strict If true, returns HTTP 503 when critical components (PostgreSQL/DuckDB) are failing.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, and LLM configuration.  Args:     strict (bool): Whether to return HTTP 503 on critical errors.  Returns:     dict[str, Any]: Consolidated system health dictionary.  Raises:     HTTPException: If strict is True and overall_status is critical.
   * @endpoint get /api/v1/system/health
   * @param strict If true, returns HTTP 503 when critical components (PostgreSQL/DuckDB) are failing.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Queries live health states for PostgreSQL, DuckDB, data ingestion, and LLM configuration.  Args:     strict (bool): Whether to return HTTP 503 on critical errors.  Returns:     dict[str, Any]: Consolidated system health dictionary.  Raises:     HTTPException: If strict is True and overall_status is critical.
   * @endpoint get /api/v1/system/health
   * @param strict If true, returns HTTP 503 when critical components (PostgreSQL/DuckDB) are failing.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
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

    let localVarHeaders = this.defaultHeaders;

    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    if (localVarHttpHeaderAcceptSelected !== undefined) {
      localVarHeaders = localVarHeaders.set('Accept', localVarHttpHeaderAcceptSelected);
    }

    const localVarHttpContext: HttpContext = options?.context ?? new HttpContext();

    const localVarTransferCache: boolean = options?.transferCache ?? true;

    let responseType_: 'text' | 'json' | 'blob' = 'json';
    if (localVarHttpHeaderAcceptSelected) {
      if (localVarHttpHeaderAcceptSelected.startsWith('text')) {
        responseType_ = 'text';
      } else if (this.configuration.isJsonMime(localVarHttpHeaderAcceptSelected)) {
        responseType_ = 'json';
      } else {
        responseType_ = 'blob';
      }
    }

    const localVarPath = `/api/v1/system/health`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<SystemHealthResponse>(
      this.httpClient,
      'get',
      `${basePath}${localVarPath}`,
      {
        context: localVarHttpContext,
        params: localVarQueryParameters.toHttpParams(),
        responseType: responseType_,
        ...(withCredentials ? { withCredentials } : {}),
        headers: localVarHeaders,
        observe: observe,
        transferCache: localVarTransferCache,
        reportProgress: reportProgress,
      },
    );
  }

  /**
   * Trigger manual CSV re-ingestion into DuckDB
   * Forces reload of all CSV datasets from the data folder into DuckDB tables. Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     dict[str, Any]: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for direct browser downloads
   * @param acceptLanguage Parameter `acceptLanguage`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Forces reload of all CSV datasets from the data folder into DuckDB tables. Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     dict[str, Any]: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for direct browser downloads
   * @param acceptLanguage Parameter `acceptLanguage`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Forces reload of all CSV datasets from the data folder into DuckDB tables. Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     dict[str, Any]: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for direct browser downloads
   * @param acceptLanguage Parameter `acceptLanguage`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Forces reload of all CSV datasets from the data folder into DuckDB tables. Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     dict[str, Any]: ReingestResponse with updated table row counts.
   * @endpoint post /api/v1/system/reingest
   * @param token JWT token query parameter for direct browser downloads
   * @param acceptLanguage Parameter `acceptLanguage`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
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

    let localVarHeaders = this.defaultHeaders;
    if (acceptLanguage !== undefined && acceptLanguage !== null) {
      localVarHeaders = localVarHeaders.set('Accept-Language', String(acceptLanguage));
    }

    // authentication (OAuth2PasswordBearer) required
    localVarHeaders = this.configuration.addCredentialToHeaders(
      'OAuth2PasswordBearer',
      'Authorization',
      localVarHeaders,
      'Bearer ',
    );

    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    if (localVarHttpHeaderAcceptSelected !== undefined) {
      localVarHeaders = localVarHeaders.set('Accept', localVarHttpHeaderAcceptSelected);
    }

    const localVarHttpContext: HttpContext = options?.context ?? new HttpContext();

    const localVarTransferCache: boolean = options?.transferCache ?? true;

    let responseType_: 'text' | 'json' | 'blob' = 'json';
    if (localVarHttpHeaderAcceptSelected) {
      if (localVarHttpHeaderAcceptSelected.startsWith('text')) {
        responseType_ = 'text';
      } else if (this.configuration.isJsonMime(localVarHttpHeaderAcceptSelected)) {
        responseType_ = 'json';
      } else {
        responseType_ = 'blob';
      }
    }

    const localVarPath = `/api/v1/system/reingest`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<ReingestResponse>(
      this.httpClient,
      'post',
      `${basePath}${localVarPath}`,
      {
        context: localVarHttpContext,
        params: localVarQueryParameters.toHttpParams(),
        responseType: responseType_,
        ...(withCredentials ? { withCredentials } : {}),
        headers: localVarHeaders,
        observe: observe,
        transferCache: localVarTransferCache,
        reportProgress: reportProgress,
      },
    );
  }
}
