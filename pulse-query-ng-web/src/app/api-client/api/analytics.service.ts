/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';

import { BedCapacityAlert } from '../model/bed-capacity-alert';
import { LlmOutputAnalyticsRow } from '../model/llm-output-analytics-row';

import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service.
 */
@Service()
export class AnalyticsService extends BaseService {
  /**
   * Get Capacity Alerts
   * Evaluates real-time DuckDB hospital census against configured AlertRules.  Args:     current_user (User): Authenticated user requesting alerts.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[BedCapacityAlert]: List of active capacity alerts exceeding configured thresholds.
   * @endpoint get /api/v1/analytics/alerts
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public getCapacityAlertsApiV1AnalyticsAlertsGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<BedCapacityAlert[]>;
  /**
   * Get Capacity Alerts
   * Evaluates real-time DuckDB hospital census against configured AlertRules.  Args:     current_user (User): Authenticated user requesting alerts.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[BedCapacityAlert]: List of active capacity alerts exceeding configured thresholds.
   * @endpoint get /api/v1/analytics/alerts
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public getCapacityAlertsApiV1AnalyticsAlertsGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<BedCapacityAlert[]>>;
  /**
   * Get Capacity Alerts
   * Evaluates real-time DuckDB hospital census against configured AlertRules.  Args:     current_user (User): Authenticated user requesting alerts.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[BedCapacityAlert]: List of active capacity alerts exceeding configured thresholds.
   * @endpoint get /api/v1/analytics/alerts
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public getCapacityAlertsApiV1AnalyticsAlertsGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<BedCapacityAlert[]>>;
  /**
   * Get Capacity Alerts
   * Evaluates real-time DuckDB hospital census against configured AlertRules.  Args:     current_user (User): Authenticated user requesting alerts.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[BedCapacityAlert]: List of active capacity alerts exceeding configured thresholds.
   * @endpoint get /api/v1/analytics/alerts
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public getCapacityAlertsApiV1AnalyticsAlertsGet(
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

    const localVarPath = `/api/v1/analytics/alerts`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<BedCapacityAlert[]>(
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
   * List Llm Outputs
   * Returns a flattened view of chat arena candidates, including: - user query (nearest prior user message) - LLM candidate output and SQL snippet - user selection (is_selected)
   * @endpoint get /api/v1/analytics/llm
   * @param limit Parameter `limit`.
   * @param offset Parameter `offset`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listLlmOutputsApiV1AnalyticsLlmGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<LlmOutputAnalyticsRow[]>;
  /**
   * List Llm Outputs
   * Returns a flattened view of chat arena candidates, including: - user query (nearest prior user message) - LLM candidate output and SQL snippet - user selection (is_selected)
   * @endpoint get /api/v1/analytics/llm
   * @param limit Parameter `limit`.
   * @param offset Parameter `offset`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listLlmOutputsApiV1AnalyticsLlmGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<LlmOutputAnalyticsRow[]>>;
  /**
   * List Llm Outputs
   * Returns a flattened view of chat arena candidates, including: - user query (nearest prior user message) - LLM candidate output and SQL snippet - user selection (is_selected)
   * @endpoint get /api/v1/analytics/llm
   * @param limit Parameter `limit`.
   * @param offset Parameter `offset`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listLlmOutputsApiV1AnalyticsLlmGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<LlmOutputAnalyticsRow[]>>;
  /**
   * List Llm Outputs
   * Returns a flattened view of chat arena candidates, including: - user query (nearest prior user message) - LLM candidate output and SQL snippet - user selection (is_selected)
   * @endpoint get /api/v1/analytics/llm
   * @param limit Parameter `limit`.
   * @param offset Parameter `offset`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public listLlmOutputsApiV1AnalyticsLlmGet(
    limit?: number,
    offset?: number,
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
      'limit',
      limit,
      QueryParamStyle.Form,
      true,
    );

    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'offset',
      offset,
      QueryParamStyle.Form,
      true,
    );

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

    const localVarPath = `/api/v1/analytics/llm`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<LlmOutputAnalyticsRow[]>(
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
}
