/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';

import { AlertRuleCreate } from '../model/alert-rule-create';
import { AlertRuleResponse } from '../model/alert-rule-response';
import { AlertRuleUpdate } from '../model/alert-rule-update';

import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service.
 */
@Service()
export class AlertRulesService extends BaseService {
  /**
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules/
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AlertRuleResponse>;
  /**
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules/
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AlertRuleResponse>>;
  /**
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules/
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AlertRuleResponse>>;
  /**
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules/
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    if (alertRuleCreate === null || alertRuleCreate === undefined) {
      throw new Error(
        'Required parameter alertRuleCreate was null or undefined when calling createAlertRuleApiV1AnalyticsAlertRulesPost.',
      );
    }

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

    // to determine the Content-Type header
    const consumes: string[] = ['application/json'];
    const httpContentTypeSelected: string | undefined =
      this.configuration.selectHeaderContentType(consumes);
    if (httpContentTypeSelected !== undefined) {
      localVarHeaders = localVarHeaders.set('Content-Type', httpContentTypeSelected);
    }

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

    const localVarPath = `/api/v1/analytics/alert-rules/`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<AlertRuleResponse>(
      this.httpClient,
      'post',
      `${basePath}${localVarPath}`,
      {
        context: localVarHttpContext,
        body: alertRuleCreate,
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
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost_1(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AlertRuleResponse>;
  /**
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost_1(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AlertRuleResponse>>;
  /**
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost_1(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AlertRuleResponse>>;
  /**
   * Create Alert Rule
   * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
   * @endpoint post /api/v1/analytics/alert-rules
   * @param alertRuleCreate Parameter `alertRuleCreate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public createAlertRuleApiV1AnalyticsAlertRulesPost_1(
    alertRuleCreate: AlertRuleCreate,
    token?: string,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    if (alertRuleCreate === null || alertRuleCreate === undefined) {
      throw new Error(
        'Required parameter alertRuleCreate was null or undefined when calling createAlertRuleApiV1AnalyticsAlertRulesPost_1.',
      );
    }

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

    // to determine the Content-Type header
    const consumes: string[] = ['application/json'];
    const httpContentTypeSelected: string | undefined =
      this.configuration.selectHeaderContentType(consumes);
    if (httpContentTypeSelected !== undefined) {
      localVarHeaders = localVarHeaders.set('Content-Type', httpContentTypeSelected);
    }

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

    const localVarPath = `/api/v1/analytics/alert-rules`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<AlertRuleResponse>(
      this.httpClient,
      'post',
      `${basePath}${localVarPath}`,
      {
        context: localVarHttpContext,
        body: alertRuleCreate,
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
   * Delete Alert Rule
   * Deletes an existing clinical alert rule by UUID.  Args:     rule_id (UUID): Unique alert rule identifier to remove.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint delete /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(
    ruleId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Delete Alert Rule
   * Deletes an existing clinical alert rule by UUID.  Args:     rule_id (UUID): Unique alert rule identifier to remove.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint delete /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(
    ruleId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Delete Alert Rule
   * Deletes an existing clinical alert rule by UUID.  Args:     rule_id (UUID): Unique alert rule identifier to remove.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint delete /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(
    ruleId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Delete Alert Rule
   * Deletes an existing clinical alert rule by UUID.  Args:     rule_id (UUID): Unique alert rule identifier to remove.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint delete /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(
    ruleId: string,
    token?: string,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    if (ruleId === null || ruleId === undefined) {
      throw new Error(
        'Required parameter ruleId was null or undefined when calling deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete.',
      );
    }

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

    const localVarPath = `/api/v1/analytics/alert-rules/${this.configuration.encodeParam({ name: 'ruleId', value: ruleId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<unknown>(this.httpClient, 'delete', `${basePath}${localVarPath}`, {
      context: localVarHttpContext,
      params: localVarQueryParameters.toHttpParams(),
      responseType: responseType_,
      ...(withCredentials ? { withCredentials } : {}),
      headers: localVarHeaders,
      observe: observe,
      transferCache: localVarTransferCache,
      reportProgress: reportProgress,
    });
  }

  /**
   * Get Alert Rule
   * Retrieves a single clinical alert rule by its UUID.  Args:     rule_id (UUID): Unique alert rule identifier.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The requested alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint get /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(
    ruleId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AlertRuleResponse>;
  /**
   * Get Alert Rule
   * Retrieves a single clinical alert rule by its UUID.  Args:     rule_id (UUID): Unique alert rule identifier.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The requested alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint get /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(
    ruleId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AlertRuleResponse>>;
  /**
   * Get Alert Rule
   * Retrieves a single clinical alert rule by its UUID.  Args:     rule_id (UUID): Unique alert rule identifier.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The requested alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint get /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(
    ruleId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AlertRuleResponse>>;
  /**
   * Get Alert Rule
   * Retrieves a single clinical alert rule by its UUID.  Args:     rule_id (UUID): Unique alert rule identifier.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The requested alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint get /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(
    ruleId: string,
    token?: string,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    if (ruleId === null || ruleId === undefined) {
      throw new Error(
        'Required parameter ruleId was null or undefined when calling getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet.',
      );
    }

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

    const localVarPath = `/api/v1/analytics/alert-rules/${this.configuration.encodeParam({ name: 'ruleId', value: ruleId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<AlertRuleResponse>(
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
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AlertRuleResponse[]>;
  /**
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AlertRuleResponse[]>>;
  /**
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AlertRuleResponse[]>>;
  /**
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet(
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

    const localVarPath = `/api/v1/analytics/alert-rules/`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<AlertRuleResponse[]>(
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
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet_2(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AlertRuleResponse[]>;
  /**
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet_2(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AlertRuleResponse[]>>;
  /**
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet_2(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AlertRuleResponse[]>>;
  /**
   * List Alert Rules
   * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
   * @endpoint get /api/v1/analytics/alert-rules
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public listAlertRulesApiV1AnalyticsAlertRulesGet_2(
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

    const localVarPath = `/api/v1/analytics/alert-rules`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<AlertRuleResponse[]>(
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
   * Update Alert Rule
   * Updates an existing clinical alert rule with partial attribute modifications.  Args:     rule_id (UUID): Unique alert rule identifier.     request (AlertRuleUpdate): Attributes to update.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The updated alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint put /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param alertRuleUpdate Parameter `alertRuleUpdate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(
    ruleId: string,
    alertRuleUpdate: AlertRuleUpdate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AlertRuleResponse>;
  /**
   * Update Alert Rule
   * Updates an existing clinical alert rule with partial attribute modifications.  Args:     rule_id (UUID): Unique alert rule identifier.     request (AlertRuleUpdate): Attributes to update.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The updated alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint put /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param alertRuleUpdate Parameter `alertRuleUpdate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(
    ruleId: string,
    alertRuleUpdate: AlertRuleUpdate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AlertRuleResponse>>;
  /**
   * Update Alert Rule
   * Updates an existing clinical alert rule with partial attribute modifications.  Args:     rule_id (UUID): Unique alert rule identifier.     request (AlertRuleUpdate): Attributes to update.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The updated alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint put /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param alertRuleUpdate Parameter `alertRuleUpdate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
   */
  public updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(
    ruleId: string,
    alertRuleUpdate: AlertRuleUpdate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AlertRuleResponse>>;
  /**
   * Update Alert Rule
   * Updates an existing clinical alert rule with partial attribute modifications.  Args:     rule_id (UUID): Unique alert rule identifier.     request (AlertRuleUpdate): Attributes to update.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The updated alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
   * @endpoint put /api/v1/analytics/alert-rules/{rule_id}
   * @param ruleId Parameter `ruleId`.
   * @param alertRuleUpdate Parameter `alertRuleUpdate`.
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
   */
  public updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(
    ruleId: string,
    alertRuleUpdate: AlertRuleUpdate,
    token?: string,
    observe: 'body' | 'events' | 'response' = 'body',
    reportProgress = false,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown> {
    if (ruleId === null || ruleId === undefined) {
      throw new Error(
        'Required parameter ruleId was null or undefined when calling updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut.',
      );
    }
    if (alertRuleUpdate === null || alertRuleUpdate === undefined) {
      throw new Error(
        'Required parameter alertRuleUpdate was null or undefined when calling updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut.',
      );
    }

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

    // to determine the Content-Type header
    const consumes: string[] = ['application/json'];
    const httpContentTypeSelected: string | undefined =
      this.configuration.selectHeaderContentType(consumes);
    if (httpContentTypeSelected !== undefined) {
      localVarHeaders = localVarHeaders.set('Content-Type', httpContentTypeSelected);
    }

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

    const localVarPath = `/api/v1/analytics/alert-rules/${this.configuration.encodeParam({ name: 'ruleId', value: ruleId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<AlertRuleResponse>(
      this.httpClient,
      'put',
      `${basePath}${localVarPath}`,
      {
        context: localVarHttpContext,
        body: alertRuleUpdate,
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
