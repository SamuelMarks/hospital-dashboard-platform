/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { GlobalFilterParams } from '../model/global-filter-params';
import { WidgetExecutionPayload } from '../model/widget-execution-payload';
import { WidgetRefreshRequest } from '../model/widget-refresh-request';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `ExecutionService`.
 */
@Service()
export class ExecutionService extends BaseService {
  /**
   * Refresh Dashboard
   * Refreshes data for ALL widgets in a specific dashboard.  Injects &#x60;global_params&#x60; into SQL queries before execution.  Args:     dashboard_id (UUID): ID of the target dashboard to refresh.     current_user (User): Authenticated user requesting the refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Authorization header for token forwarding.     accept_language (str | None): Preferred response language header.     global_params (GlobalFilterParams): Global filter parameters for queries.  Returns:     dict[UUID, WidgetCachePayload]: Map of widget UUID to execution results.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param globalFilterParams OpenAPI request argument `globalFilterParams` (`GlobalFilterParams`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
    dashboardId: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    globalFilterParams?: GlobalFilterParams,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<Record<string, WidgetExecutionPayload>>;
  /**
   * Refresh Dashboard
   * Refreshes data for ALL widgets in a specific dashboard.  Injects &#x60;global_params&#x60; into SQL queries before execution.  Args:     dashboard_id (UUID): ID of the target dashboard to refresh.     current_user (User): Authenticated user requesting the refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Authorization header for token forwarding.     accept_language (str | None): Preferred response language header.     global_params (GlobalFilterParams): Global filter parameters for queries.  Returns:     dict[UUID, WidgetCachePayload]: Map of widget UUID to execution results.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param globalFilterParams OpenAPI request argument `globalFilterParams` (`GlobalFilterParams`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
    dashboardId: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    globalFilterParams?: GlobalFilterParams,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<Record<string, WidgetExecutionPayload>>>;
  /**
   * Refresh Dashboard
   * Refreshes data for ALL widgets in a specific dashboard.  Injects &#x60;global_params&#x60; into SQL queries before execution.  Args:     dashboard_id (UUID): ID of the target dashboard to refresh.     current_user (User): Authenticated user requesting the refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Authorization header for token forwarding.     accept_language (str | None): Preferred response language header.     global_params (GlobalFilterParams): Global filter parameters for queries.  Returns:     dict[UUID, WidgetCachePayload]: Map of widget UUID to execution results.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param globalFilterParams OpenAPI request argument `globalFilterParams` (`GlobalFilterParams`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
    dashboardId: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    globalFilterParams?: GlobalFilterParams,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<Record<string, WidgetExecutionPayload>>>;
  /**
   * Refresh Dashboard
   * Refreshes data for ALL widgets in a specific dashboard.  Injects &#x60;global_params&#x60; into SQL queries before execution.  Args:     dashboard_id (UUID): ID of the target dashboard to refresh.     current_user (User): Authenticated user requesting the refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Authorization header for token forwarding.     accept_language (str | None): Preferred response language header.     global_params (GlobalFilterParams): Global filter parameters for queries.  Returns:     dict[UUID, WidgetCachePayload]: Map of widget UUID to execution results.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param globalFilterParams OpenAPI request argument `globalFilterParams` (`GlobalFilterParams`) passed to `refreshDashboardApiV1DashboardsDashboardIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
    dashboardId: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    globalFilterParams?: GlobalFilterParams,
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
    localVarHeaders = this.setHeaderIfPresent(localVarHeaders, 'authorization', authorization);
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/refresh`;

    return this.executeRequest<Record<string, WidgetExecutionPayload>>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: globalFilterParams,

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
   * Refresh Widget
   * Refreshes data for a SINGLE widget.  Supports &#x60;?force_refresh&#x3D;true&#x60; to bypass cache, optional &#x60;natural_text&#x60; and &#x60;processor&#x60; (either as query params or inside &#x60;WidgetRefreshRequest&#x60;), and optional global filter parameters.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Optional authorization header for forwarding.     accept_language (str | None): Preferred response language header.     force_refresh (bool): Whether to bypass query cache.     natural_text (str | None): Optional user-entered natural text or SQL query.     processor (str | None): Optional processor override (&#x60;\&#39;SQL\&#39;&#x60;, &#x60;\&#39;ollama:&lt;model&gt;\&#39;&#x60;, or &#x60;\&#39;&lt;provider&gt;:&lt;model&gt;\&#39;&#x60;).     refresh_request (WidgetRefreshRequest | None): Optional strongly typed widget refresh request body.  Returns:     dict[UUID, WidgetCachePayload]: Dictionary mapping widget ID to query execution payload.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param forceRefresh OpenAPI request argument `forceRefresh` (`boolean`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param naturalText OpenAPI request argument `naturalText` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param processor OpenAPI request argument `processor` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetRefreshRequest OpenAPI request argument `widgetRefreshRequest` (`WidgetRefreshRequest`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(
    dashboardId: string,
    widgetId: string,
    forceRefresh?: boolean,
    naturalText?: string,
    processor?: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    widgetRefreshRequest?: WidgetRefreshRequest,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<Record<string, WidgetExecutionPayload>>;
  /**
   * Refresh Widget
   * Refreshes data for a SINGLE widget.  Supports &#x60;?force_refresh&#x3D;true&#x60; to bypass cache, optional &#x60;natural_text&#x60; and &#x60;processor&#x60; (either as query params or inside &#x60;WidgetRefreshRequest&#x60;), and optional global filter parameters.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Optional authorization header for forwarding.     accept_language (str | None): Preferred response language header.     force_refresh (bool): Whether to bypass query cache.     natural_text (str | None): Optional user-entered natural text or SQL query.     processor (str | None): Optional processor override (&#x60;\&#39;SQL\&#39;&#x60;, &#x60;\&#39;ollama:&lt;model&gt;\&#39;&#x60;, or &#x60;\&#39;&lt;provider&gt;:&lt;model&gt;\&#39;&#x60;).     refresh_request (WidgetRefreshRequest | None): Optional strongly typed widget refresh request body.  Returns:     dict[UUID, WidgetCachePayload]: Dictionary mapping widget ID to query execution payload.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param forceRefresh OpenAPI request argument `forceRefresh` (`boolean`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param naturalText OpenAPI request argument `naturalText` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param processor OpenAPI request argument `processor` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetRefreshRequest OpenAPI request argument `widgetRefreshRequest` (`WidgetRefreshRequest`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(
    dashboardId: string,
    widgetId: string,
    forceRefresh?: boolean,
    naturalText?: string,
    processor?: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    widgetRefreshRequest?: WidgetRefreshRequest,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<Record<string, WidgetExecutionPayload>>>;
  /**
   * Refresh Widget
   * Refreshes data for a SINGLE widget.  Supports &#x60;?force_refresh&#x3D;true&#x60; to bypass cache, optional &#x60;natural_text&#x60; and &#x60;processor&#x60; (either as query params or inside &#x60;WidgetRefreshRequest&#x60;), and optional global filter parameters.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Optional authorization header for forwarding.     accept_language (str | None): Preferred response language header.     force_refresh (bool): Whether to bypass query cache.     natural_text (str | None): Optional user-entered natural text or SQL query.     processor (str | None): Optional processor override (&#x60;\&#39;SQL\&#39;&#x60;, &#x60;\&#39;ollama:&lt;model&gt;\&#39;&#x60;, or &#x60;\&#39;&lt;provider&gt;:&lt;model&gt;\&#39;&#x60;).     refresh_request (WidgetRefreshRequest | None): Optional strongly typed widget refresh request body.  Returns:     dict[UUID, WidgetCachePayload]: Dictionary mapping widget ID to query execution payload.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param forceRefresh OpenAPI request argument `forceRefresh` (`boolean`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param naturalText OpenAPI request argument `naturalText` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param processor OpenAPI request argument `processor` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetRefreshRequest OpenAPI request argument `widgetRefreshRequest` (`WidgetRefreshRequest`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(
    dashboardId: string,
    widgetId: string,
    forceRefresh?: boolean,
    naturalText?: string,
    processor?: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    widgetRefreshRequest?: WidgetRefreshRequest,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<Record<string, WidgetExecutionPayload>>>;
  /**
   * Refresh Widget
   * Refreshes data for a SINGLE widget.  Supports &#x60;?force_refresh&#x3D;true&#x60; to bypass cache, optional &#x60;natural_text&#x60; and &#x60;processor&#x60; (either as query params or inside &#x60;WidgetRefreshRequest&#x60;), and optional global filter parameters.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Optional authorization header for forwarding.     accept_language (str | None): Preferred response language header.     force_refresh (bool): Whether to bypass query cache.     natural_text (str | None): Optional user-entered natural text or SQL query.     processor (str | None): Optional processor override (&#x60;\&#39;SQL\&#39;&#x60;, &#x60;\&#39;ollama:&lt;model&gt;\&#39;&#x60;, or &#x60;\&#39;&lt;provider&gt;:&lt;model&gt;\&#39;&#x60;).     refresh_request (WidgetRefreshRequest | None): Optional strongly typed widget refresh request body.  Returns:     dict[UUID, WidgetCachePayload]: Dictionary mapping widget ID to query execution payload.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/refresh
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param forceRefresh OpenAPI request argument `forceRefresh` (`boolean`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param naturalText OpenAPI request argument `naturalText` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param processor OpenAPI request argument `processor` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param authorization OpenAPI request argument `authorization` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param widgetRefreshRequest OpenAPI request argument `widgetRefreshRequest` (`WidgetRefreshRequest`) passed to `refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(
    dashboardId: string,
    widgetId: string,
    forceRefresh?: boolean,
    naturalText?: string,
    processor?: string,
    token?: string,
    authorization?: string,
    acceptLanguage?: string,
    widgetRefreshRequest?: WidgetRefreshRequest,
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
      'force_refresh',
      forceRefresh,
      QueryParamStyle.Form,
      true,
    );
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'natural_text',
      naturalText,
      QueryParamStyle.Form,
      true,
    );
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'processor',
      processor,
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
    localVarHeaders = this.setHeaderIfPresent(localVarHeaders, 'authorization', authorization);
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/widgets/${this.configuration.encodeParam({ name: 'widgetId', value: widgetId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/refresh`;

    return this.executeRequest<Record<string, WidgetExecutionPayload>>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: widgetRefreshRequest,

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
