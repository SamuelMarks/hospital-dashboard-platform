/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DashboardCreate } from '../model/dashboard-create';
import { DashboardResponse } from '../model/dashboard-response';
import { DashboardShareCreate } from '../model/dashboard-share-create';
import { DashboardShareResponse } from '../model/dashboard-share-response';
import { WidgetIn } from '../model/widget-in';
import { WidgetReorderRequest } from '../model/widget-reorder-request';
import { WidgetResponse } from '../model/widget-response';
import { WidgetUpdate } from '../model/widget-update';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `DashboardsService`.
 */
@Service()
export class DashboardsService extends BaseService {
  /**
   * Clone Dashboard
   * Creates a deep copy of an existing dashboard and all its widgets.  Args:     dashboard_id (UUID): The ID of the dashboard to clone.     current_user (User): Authenticated user.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Newly cloned dashboard.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/clone
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public cloneDashboardApiV1DashboardsDashboardIdClonePost(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardResponse>;
  /**
   * Clone Dashboard
   * Creates a deep copy of an existing dashboard and all its widgets.  Args:     dashboard_id (UUID): The ID of the dashboard to clone.     current_user (User): Authenticated user.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Newly cloned dashboard.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/clone
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public cloneDashboardApiV1DashboardsDashboardIdClonePost(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardResponse>>;
  /**
   * Clone Dashboard
   * Creates a deep copy of an existing dashboard and all its widgets.  Args:     dashboard_id (UUID): The ID of the dashboard to clone.     current_user (User): Authenticated user.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Newly cloned dashboard.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/clone
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public cloneDashboardApiV1DashboardsDashboardIdClonePost(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardResponse>>;
  /**
   * Clone Dashboard
   * Creates a deep copy of an existing dashboard and all its widgets.  Args:     dashboard_id (UUID): The ID of the dashboard to clone.     current_user (User): Authenticated user.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Newly cloned dashboard.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/clone
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `cloneDashboardApiV1DashboardsDashboardIdClonePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public cloneDashboardApiV1DashboardsDashboardIdClonePost(
    dashboardId: string,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/clone`;

    return this.executeRequest<DashboardResponse>(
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
  /**
   * Create Dashboard
   * Creates a new empty dashboard.  Args:     dashboard_in (DashboardCreate): Dashboard creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Newly created dashboard.
   * @endpoint post /api/v1/dashboards/
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `createDashboardApiV1DashboardsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public createDashboardApiV1DashboardsPost(
    dashboardCreate: DashboardCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardResponse>;
  /**
   * Create Dashboard
   * Creates a new empty dashboard.  Args:     dashboard_in (DashboardCreate): Dashboard creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Newly created dashboard.
   * @endpoint post /api/v1/dashboards/
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `createDashboardApiV1DashboardsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public createDashboardApiV1DashboardsPost(
    dashboardCreate: DashboardCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardResponse>>;
  /**
   * Create Dashboard
   * Creates a new empty dashboard.  Args:     dashboard_in (DashboardCreate): Dashboard creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Newly created dashboard.
   * @endpoint post /api/v1/dashboards/
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `createDashboardApiV1DashboardsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public createDashboardApiV1DashboardsPost(
    dashboardCreate: DashboardCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardResponse>>;
  /**
   * Create Dashboard
   * Creates a new empty dashboard.  Args:     dashboard_in (DashboardCreate): Dashboard creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Newly created dashboard.
   * @endpoint post /api/v1/dashboards/
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `createDashboardApiV1DashboardsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public createDashboardApiV1DashboardsPost(
    dashboardCreate: DashboardCreate,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/`;

    return this.executeRequest<DashboardResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: dashboardCreate,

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
   * Create Widget
   * Adds a widget to the dashboard with dry-run SQL validation.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_in (WidgetCreate): Polymorphic widget creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Created widget model.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param widgetIn OpenAPI request argument `widgetIn` (`WidgetIn`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public createWidgetApiV1DashboardsDashboardIdWidgetsPost(
    dashboardId: string,
    widgetIn: WidgetIn,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<WidgetResponse>;
  /**
   * Create Widget
   * Adds a widget to the dashboard with dry-run SQL validation.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_in (WidgetCreate): Polymorphic widget creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Created widget model.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param widgetIn OpenAPI request argument `widgetIn` (`WidgetIn`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public createWidgetApiV1DashboardsDashboardIdWidgetsPost(
    dashboardId: string,
    widgetIn: WidgetIn,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<WidgetResponse>>;
  /**
   * Create Widget
   * Adds a widget to the dashboard with dry-run SQL validation.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_in (WidgetCreate): Polymorphic widget creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Created widget model.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param widgetIn OpenAPI request argument `widgetIn` (`WidgetIn`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public createWidgetApiV1DashboardsDashboardIdWidgetsPost(
    dashboardId: string,
    widgetIn: WidgetIn,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<WidgetResponse>>;
  /**
   * Create Widget
   * Adds a widget to the dashboard with dry-run SQL validation.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_in (WidgetCreate): Polymorphic widget creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Created widget model.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param widgetIn OpenAPI request argument `widgetIn` (`WidgetIn`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `createWidgetApiV1DashboardsDashboardIdWidgetsPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public createWidgetApiV1DashboardsDashboardIdWidgetsPost(
    dashboardId: string,
    widgetIn: WidgetIn,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/widgets`;

    return this.executeRequest<WidgetResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: widgetIn,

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
   * Delete Dashboard
   * Deletes a dashboard (cascading to widgets and shares). Only the owner can delete.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated owner.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public deleteDashboardApiV1DashboardsDashboardIdDelete(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Delete Dashboard
   * Deletes a dashboard (cascading to widgets and shares). Only the owner can delete.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated owner.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public deleteDashboardApiV1DashboardsDashboardIdDelete(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Delete Dashboard
   * Deletes a dashboard (cascading to widgets and shares). Only the owner can delete.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated owner.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public deleteDashboardApiV1DashboardsDashboardIdDelete(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Delete Dashboard
   * Deletes a dashboard (cascading to widgets and shares). Only the owner can delete.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated owner.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardApiV1DashboardsDashboardIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public deleteDashboardApiV1DashboardsDashboardIdDelete(
    dashboardId: string,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<unknown>(
      this.httpClient,
      'delete',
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
   * Delete Dashboard Share
   * Revokes a dashboard share. Only the dashboard owner can revoke shares.  Args:     dashboard_id (UUID): Target dashboard ID.     share_id (UUID): Share ID to revoke.     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares/${this.configuration.encodeParam({name: "shareId", value: shareId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param shareId OpenAPI request argument `shareId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(
    dashboardId: string,
    shareId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Delete Dashboard Share
   * Revokes a dashboard share. Only the dashboard owner can revoke shares.  Args:     dashboard_id (UUID): Target dashboard ID.     share_id (UUID): Share ID to revoke.     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares/${this.configuration.encodeParam({name: "shareId", value: shareId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param shareId OpenAPI request argument `shareId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(
    dashboardId: string,
    shareId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Delete Dashboard Share
   * Revokes a dashboard share. Only the dashboard owner can revoke shares.  Args:     dashboard_id (UUID): Target dashboard ID.     share_id (UUID): Share ID to revoke.     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares/${this.configuration.encodeParam({name: "shareId", value: shareId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param shareId OpenAPI request argument `shareId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(
    dashboardId: string,
    shareId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Delete Dashboard Share
   * Revokes a dashboard share. Only the dashboard owner can revoke shares.  Args:     dashboard_id (UUID): Target dashboard ID.     share_id (UUID): Share ID to revoke.     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares/${this.configuration.encodeParam({name: "shareId", value: shareId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param shareId OpenAPI request argument `shareId` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(
    dashboardId: string,
    shareId: string,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/shares/${this.configuration.encodeParam({ name: 'shareId', value: shareId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<unknown>(
      this.httpClient,
      'delete',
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
   * Delete Widget
   * Deletes a widget from a dashboard.  Args:     widget_id (UUID): Target widget ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(
    widgetId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Delete Widget
   * Deletes a widget from a dashboard.  Args:     widget_id (UUID): Target widget ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(
    widgetId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Delete Widget
   * Deletes a widget from a dashboard.  Args:     widget_id (UUID): Target widget ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(
    widgetId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Delete Widget
   * Deletes a widget from a dashboard.  Args:     widget_id (UUID): Target widget ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
   * @endpoint delete /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(
    widgetId: string,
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
    const localVarPath = `/api/v1/dashboards/widgets/${this.configuration.encodeParam({ name: 'widgetId', value: widgetId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<unknown>(
      this.httpClient,
      'delete',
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
   * Export Dashboard
   * Exports dashboard layout, configuration, and data snapshot in JSON or CSV format.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: File download stream with appropriate media type.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public exportDashboardApiV1DashboardsDashboardIdExportGet(
    dashboardId: string,
    format?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Export Dashboard
   * Exports dashboard layout, configuration, and data snapshot in JSON or CSV format.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: File download stream with appropriate media type.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public exportDashboardApiV1DashboardsDashboardIdExportGet(
    dashboardId: string,
    format?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Export Dashboard
   * Exports dashboard layout, configuration, and data snapshot in JSON or CSV format.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: File download stream with appropriate media type.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public exportDashboardApiV1DashboardsDashboardIdExportGet(
    dashboardId: string,
    format?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Export Dashboard
   * Exports dashboard layout, configuration, and data snapshot in JSON or CSV format.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: File download stream with appropriate media type.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardApiV1DashboardsDashboardIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public exportDashboardApiV1DashboardsDashboardIdExportGet(
    dashboardId: string,
    format?: string,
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
      'format',
      format,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/export`;

    return this.executeRequest<unknown>(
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
   * Export Dashboard Pdf
   * Exports dashboard layout, clinical metadata, and data snapshot formatted as a PDF report.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Response: Binary stream formatted as an application/pdf document.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export/pdf
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Export Dashboard Pdf
   * Exports dashboard layout, clinical metadata, and data snapshot formatted as a PDF report.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Response: Binary stream formatted as an application/pdf document.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export/pdf
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Export Dashboard Pdf
   * Exports dashboard layout, clinical metadata, and data snapshot formatted as a PDF report.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Response: Binary stream formatted as an application/pdf document.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export/pdf
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Export Dashboard Pdf
   * Exports dashboard layout, clinical metadata, and data snapshot formatted as a PDF report.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Response: Binary stream formatted as an application/pdf document.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export/pdf
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(
    dashboardId: string,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/export/pdf`;

    return this.executeRequest<unknown>(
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
   * Export Widget
   * Exports an individual widget configuration and its analytical data snapshot.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting export.     db (AsyncSession): PostgreSQL async database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: Streaming file download with appropriate MIME type and Content-Disposition.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(
    dashboardId: string,
    widgetId: string,
    format?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Export Widget
   * Exports an individual widget configuration and its analytical data snapshot.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting export.     db (AsyncSession): PostgreSQL async database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: Streaming file download with appropriate MIME type and Content-Disposition.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(
    dashboardId: string,
    widgetId: string,
    format?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Export Widget
   * Exports an individual widget configuration and its analytical data snapshot.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting export.     db (AsyncSession): PostgreSQL async database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: Streaming file download with appropriate MIME type and Content-Disposition.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(
    dashboardId: string,
    widgetId: string,
    format?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Export Widget
   * Exports an individual widget configuration and its analytical data snapshot.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting export.     db (AsyncSession): PostgreSQL async database session.     format (str): Export format (\&#39;json\&#39; or \&#39;csv\&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: Streaming file download with appropriate MIME type and Content-Disposition.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/export
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param format OpenAPI request argument `format` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(
    dashboardId: string,
    widgetId: string,
    format?: string,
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
      'format',
      format,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/widgets/${this.configuration.encodeParam({ name: 'widgetId', value: widgetId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/export`;

    return this.executeRequest<unknown>(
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
   * Get Dashboard
   * Gets details for a specific dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Authorized dashboard model.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getDashboardApiV1DashboardsDashboardIdGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardResponse>;
  /**
   * Get Dashboard
   * Gets details for a specific dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Authorized dashboard model.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getDashboardApiV1DashboardsDashboardIdGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardResponse>>;
  /**
   * Get Dashboard
   * Gets details for a specific dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Authorized dashboard model.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getDashboardApiV1DashboardsDashboardIdGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardResponse>>;
  /**
   * Get Dashboard
   * Gets details for a specific dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Authorized dashboard model.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `getDashboardApiV1DashboardsDashboardIdGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getDashboardApiV1DashboardsDashboardIdGet(
    dashboardId: string,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<DashboardResponse>(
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
   * List Dashboard Shares
   * Lists all active shares on a dashboard. Accessible to owners and collaborators.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user with access.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     list[DashboardShareResponse]: List of active shares.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listDashboardSharesApiV1DashboardsDashboardIdSharesGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardShareResponse[]>;
  /**
   * List Dashboard Shares
   * Lists all active shares on a dashboard. Accessible to owners and collaborators.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user with access.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     list[DashboardShareResponse]: List of active shares.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listDashboardSharesApiV1DashboardsDashboardIdSharesGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardShareResponse[]>>;
  /**
   * List Dashboard Shares
   * Lists all active shares on a dashboard. Accessible to owners and collaborators.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user with access.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     list[DashboardShareResponse]: List of active shares.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listDashboardSharesApiV1DashboardsDashboardIdSharesGet(
    dashboardId: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardShareResponse[]>>;
  /**
   * List Dashboard Shares
   * Lists all active shares on a dashboard. Accessible to owners and collaborators.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user with access.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     list[DashboardShareResponse]: List of active shares.
   * @endpoint get /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listDashboardSharesApiV1DashboardsDashboardIdSharesGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listDashboardSharesApiV1DashboardsDashboardIdSharesGet(
    dashboardId: string,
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
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/shares`;

    return this.executeRequest<DashboardShareResponse[]>(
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
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listDashboardsApiV1DashboardsGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardResponse[]>;
  /**
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listDashboardsApiV1DashboardsGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardResponse[]>>;
  /**
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listDashboardsApiV1DashboardsGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardResponse[]>>;
  /**
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listDashboardsApiV1DashboardsGet(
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
    const localVarPath = `/api/v1/dashboards`;

    return this.executeRequest<DashboardResponse[]>(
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
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listDashboardsApiV1DashboardsGet_1(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardResponse[]>;
  /**
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listDashboardsApiV1DashboardsGet_1(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardResponse[]>>;
  /**
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listDashboardsApiV1DashboardsGet_1(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardResponse[]>>;
  /**
   * List Dashboards
   * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
   * @endpoint get /api/v1/dashboards/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listDashboardsApiV1DashboardsGet_1(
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
    const localVarPath = `/api/v1/dashboards/`;

    return this.executeRequest<DashboardResponse[]>(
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
   * Reorder Widgets
   * Bulk updates widget positions and groups for drag-and-drop persistence.  Args:     dashboard_id (UUID): Target dashboard ID.     request (WidgetReorderRequest): Bulk reorder items.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     dict[str, int]: Count of updated widgets.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/reorder
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param widgetReorderRequest OpenAPI request argument `widgetReorderRequest` (`WidgetReorderRequest`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public reorderWidgetsApiV1DashboardsDashboardIdReorderPost(
    dashboardId: string,
    widgetReorderRequest: WidgetReorderRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<Record<string, number>>;
  /**
   * Reorder Widgets
   * Bulk updates widget positions and groups for drag-and-drop persistence.  Args:     dashboard_id (UUID): Target dashboard ID.     request (WidgetReorderRequest): Bulk reorder items.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     dict[str, int]: Count of updated widgets.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/reorder
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param widgetReorderRequest OpenAPI request argument `widgetReorderRequest` (`WidgetReorderRequest`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public reorderWidgetsApiV1DashboardsDashboardIdReorderPost(
    dashboardId: string,
    widgetReorderRequest: WidgetReorderRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<Record<string, number>>>;
  /**
   * Reorder Widgets
   * Bulk updates widget positions and groups for drag-and-drop persistence.  Args:     dashboard_id (UUID): Target dashboard ID.     request (WidgetReorderRequest): Bulk reorder items.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     dict[str, int]: Count of updated widgets.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/reorder
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param widgetReorderRequest OpenAPI request argument `widgetReorderRequest` (`WidgetReorderRequest`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public reorderWidgetsApiV1DashboardsDashboardIdReorderPost(
    dashboardId: string,
    widgetReorderRequest: WidgetReorderRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<Record<string, number>>>;
  /**
   * Reorder Widgets
   * Bulk updates widget positions and groups for drag-and-drop persistence.  Args:     dashboard_id (UUID): Target dashboard ID.     request (WidgetReorderRequest): Bulk reorder items.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     dict[str, int]: Count of updated widgets.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/reorder
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param widgetReorderRequest OpenAPI request argument `widgetReorderRequest` (`WidgetReorderRequest`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `reorderWidgetsApiV1DashboardsDashboardIdReorderPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public reorderWidgetsApiV1DashboardsDashboardIdReorderPost(
    dashboardId: string,
    widgetReorderRequest: WidgetReorderRequest,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/reorder`;

    return this.executeRequest<Record<string, number>>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: widgetReorderRequest,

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
   * Restore Default Dashboard
   * Re-creates the standard \&#39;Hospital Command Center\&#39; dashboard.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Restored default dashboard.
   * @endpoint post /api/v1/dashboards/restore-defaults
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardResponse>;
  /**
   * Restore Default Dashboard
   * Re-creates the standard \&#39;Hospital Command Center\&#39; dashboard.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Restored default dashboard.
   * @endpoint post /api/v1/dashboards/restore-defaults
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardResponse>>;
  /**
   * Restore Default Dashboard
   * Re-creates the standard \&#39;Hospital Command Center\&#39; dashboard.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Restored default dashboard.
   * @endpoint post /api/v1/dashboards/restore-defaults
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardResponse>>;
  /**
   * Restore Default Dashboard
   * Re-creates the standard \&#39;Hospital Command Center\&#39; dashboard.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Restored default dashboard.
   * @endpoint post /api/v1/dashboards/restore-defaults
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(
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
    const localVarPath = `/api/v1/dashboards/restore-defaults`;

    return this.executeRequest<DashboardResponse>(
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
  /**
   * Share Dashboard
   * Shares a dashboard with another user by email. Only the dashboard owner can share.  Args:     dashboard_id (UUID): Target dashboard ID.     share_in (DashboardShareCreate): Email and permission level (\&#39;VIEW\&#39; or \&#39;EDIT\&#39;).     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     DashboardShareResponse: Details of created or updated share.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param dashboardShareCreate OpenAPI request argument `dashboardShareCreate` (`DashboardShareCreate`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public shareDashboardApiV1DashboardsDashboardIdSharesPost(
    dashboardId: string,
    dashboardShareCreate: DashboardShareCreate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardShareResponse>;
  /**
   * Share Dashboard
   * Shares a dashboard with another user by email. Only the dashboard owner can share.  Args:     dashboard_id (UUID): Target dashboard ID.     share_in (DashboardShareCreate): Email and permission level (\&#39;VIEW\&#39; or \&#39;EDIT\&#39;).     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     DashboardShareResponse: Details of created or updated share.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param dashboardShareCreate OpenAPI request argument `dashboardShareCreate` (`DashboardShareCreate`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public shareDashboardApiV1DashboardsDashboardIdSharesPost(
    dashboardId: string,
    dashboardShareCreate: DashboardShareCreate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardShareResponse>>;
  /**
   * Share Dashboard
   * Shares a dashboard with another user by email. Only the dashboard owner can share.  Args:     dashboard_id (UUID): Target dashboard ID.     share_in (DashboardShareCreate): Email and permission level (\&#39;VIEW\&#39; or \&#39;EDIT\&#39;).     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     DashboardShareResponse: Details of created or updated share.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param dashboardShareCreate OpenAPI request argument `dashboardShareCreate` (`DashboardShareCreate`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public shareDashboardApiV1DashboardsDashboardIdSharesPost(
    dashboardId: string,
    dashboardShareCreate: DashboardShareCreate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardShareResponse>>;
  /**
   * Share Dashboard
   * Shares a dashboard with another user by email. Only the dashboard owner can share.  Args:     dashboard_id (UUID): Target dashboard ID.     share_in (DashboardShareCreate): Email and permission level (\&#39;VIEW\&#39; or \&#39;EDIT\&#39;).     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     DashboardShareResponse: Details of created or updated share.
   * @endpoint post /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/shares
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param dashboardShareCreate OpenAPI request argument `dashboardShareCreate` (`DashboardShareCreate`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `shareDashboardApiV1DashboardsDashboardIdSharesPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public shareDashboardApiV1DashboardsDashboardIdSharesPost(
    dashboardId: string,
    dashboardShareCreate: DashboardShareCreate,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/shares`;

    return this.executeRequest<DashboardShareResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: dashboardShareCreate,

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
   * Update Dashboard
   * Renames an existing dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     dashboard_update (DashboardCreate): Updated name payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Updated dashboard model.
   * @endpoint put /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public updateDashboardApiV1DashboardsDashboardIdPut(
    dashboardId: string,
    dashboardCreate: DashboardCreate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<DashboardResponse>;
  /**
   * Update Dashboard
   * Renames an existing dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     dashboard_update (DashboardCreate): Updated name payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Updated dashboard model.
   * @endpoint put /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public updateDashboardApiV1DashboardsDashboardIdPut(
    dashboardId: string,
    dashboardCreate: DashboardCreate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<DashboardResponse>>;
  /**
   * Update Dashboard
   * Renames an existing dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     dashboard_update (DashboardCreate): Updated name payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Updated dashboard model.
   * @endpoint put /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public updateDashboardApiV1DashboardsDashboardIdPut(
    dashboardId: string,
    dashboardCreate: DashboardCreate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<DashboardResponse>>;
  /**
   * Update Dashboard
   * Renames an existing dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     dashboard_update (DashboardCreate): Updated name payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Updated dashboard model.
   * @endpoint put /api/v1/dashboards/${this.configuration.encodeParam({name: "dashboardId", value: dashboardId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param dashboardId OpenAPI request argument `dashboardId` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param dashboardCreate OpenAPI request argument `dashboardCreate` (`DashboardCreate`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateDashboardApiV1DashboardsDashboardIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public updateDashboardApiV1DashboardsDashboardIdPut(
    dashboardId: string,
    dashboardCreate: DashboardCreate,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/${this.configuration.encodeParam({ name: 'dashboardId', value: dashboardId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<DashboardResponse>(
      this.httpClient,
      'put',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: dashboardCreate,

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
   * Update Widget
   * Updates widget configuration (e.g., resize, change query) with dry-run SQL validation.  Args:     widget_id (UUID): Target widget ID.     widget_in (WidgetUpdate): Partial widget update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Updated widget model.
   * @endpoint put /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param widgetUpdate OpenAPI request argument `widgetUpdate` (`WidgetUpdate`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public updateWidgetApiV1DashboardsWidgetsWidgetIdPut(
    widgetId: string,
    widgetUpdate: WidgetUpdate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<WidgetResponse>;
  /**
   * Update Widget
   * Updates widget configuration (e.g., resize, change query) with dry-run SQL validation.  Args:     widget_id (UUID): Target widget ID.     widget_in (WidgetUpdate): Partial widget update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Updated widget model.
   * @endpoint put /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param widgetUpdate OpenAPI request argument `widgetUpdate` (`WidgetUpdate`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public updateWidgetApiV1DashboardsWidgetsWidgetIdPut(
    widgetId: string,
    widgetUpdate: WidgetUpdate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<WidgetResponse>>;
  /**
   * Update Widget
   * Updates widget configuration (e.g., resize, change query) with dry-run SQL validation.  Args:     widget_id (UUID): Target widget ID.     widget_in (WidgetUpdate): Partial widget update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Updated widget model.
   * @endpoint put /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param widgetUpdate OpenAPI request argument `widgetUpdate` (`WidgetUpdate`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public updateWidgetApiV1DashboardsWidgetsWidgetIdPut(
    widgetId: string,
    widgetUpdate: WidgetUpdate,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<WidgetResponse>>;
  /**
   * Update Widget
   * Updates widget configuration (e.g., resize, change query) with dry-run SQL validation.  Args:     widget_id (UUID): Target widget ID.     widget_in (WidgetUpdate): Partial widget update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Updated widget model.
   * @endpoint put /api/v1/dashboards/widgets/${this.configuration.encodeParam({name: "widgetId", value: widgetId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param widgetId OpenAPI request argument `widgetId` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param widgetUpdate OpenAPI request argument `widgetUpdate` (`WidgetUpdate`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateWidgetApiV1DashboardsWidgetsWidgetIdPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public updateWidgetApiV1DashboardsWidgetsWidgetIdPut(
    widgetId: string,
    widgetUpdate: WidgetUpdate,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/dashboards/widgets/${this.configuration.encodeParam({ name: 'widgetId', value: widgetId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<WidgetResponse>(
      this.httpClient,
      'put',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: widgetUpdate,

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
