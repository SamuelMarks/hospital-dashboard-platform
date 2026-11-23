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
 * Injectable OpenAPI client service for `AnalyticsService`.
 */
@Service()
export class AnalyticsService extends BaseService {
  /**
   * Get Capacity Alerts
   * Evaluates real-time DuckDB hospital census against configured AlertRules.  Args:     current_user (User): Authenticated user requesting alerts.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[BedCapacityAlert]: List of active capacity alerts exceeding configured thresholds.
   * @endpoint get /api/v1/analytics/alerts
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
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
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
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
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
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
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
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
    const localVarPath = `/api/v1/analytics/alerts`;

    return this.executeRequest<BedCapacityAlert[]>(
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
   * List Llm Outputs
   * Returns a flattened, database-paginated (&#x60;UNION ALL&#x60;) view of chat, AI, and MPAX Arena candidates.  Args:     current_user (User): Authenticated user requesting LLM telemetry.     db (AsyncSession): Active transactional database session.     limit (int): Maximum number of combined rows to return.     offset (int): Number of rows to skip before returning results.  Returns:     list[LlmOutputAnalyticsRow]: Combined and chronologically sorted LLM candidate telemetry rows.
   * @endpoint get /api/v1/analytics/llm
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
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
   * Returns a flattened, database-paginated (&#x60;UNION ALL&#x60;) view of chat, AI, and MPAX Arena candidates.  Args:     current_user (User): Authenticated user requesting LLM telemetry.     db (AsyncSession): Active transactional database session.     limit (int): Maximum number of combined rows to return.     offset (int): Number of rows to skip before returning results.  Returns:     list[LlmOutputAnalyticsRow]: Combined and chronologically sorted LLM candidate telemetry rows.
   * @endpoint get /api/v1/analytics/llm
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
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
   * Returns a flattened, database-paginated (&#x60;UNION ALL&#x60;) view of chat, AI, and MPAX Arena candidates.  Args:     current_user (User): Authenticated user requesting LLM telemetry.     db (AsyncSession): Active transactional database session.     limit (int): Maximum number of combined rows to return.     offset (int): Number of rows to skip before returning results.  Returns:     list[LlmOutputAnalyticsRow]: Combined and chronologically sorted LLM candidate telemetry rows.
   * @endpoint get /api/v1/analytics/llm
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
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
   * Returns a flattened, database-paginated (&#x60;UNION ALL&#x60;) view of chat, AI, and MPAX Arena candidates.  Args:     current_user (User): Authenticated user requesting LLM telemetry.     db (AsyncSession): Active transactional database session.     limit (int): Maximum number of combined rows to return.     offset (int): Number of rows to skip before returning results.  Returns:     list[LlmOutputAnalyticsRow]: Combined and chronologically sorted LLM candidate telemetry rows.
   * @endpoint get /api/v1/analytics/llm
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listLlmOutputsApiV1AnalyticsLlmGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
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
    const localVarPath = `/api/v1/analytics/llm`;

    return this.executeRequest<LlmOutputAnalyticsRow[]>(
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
}
