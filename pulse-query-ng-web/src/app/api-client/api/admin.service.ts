/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AdminSettingsResponse } from '../model/admin-settings-response';
import { AdminSettingsUpdateRequest } from '../model/admin-settings-update-request';
import { LlmConnectionTestRequest } from '../model/llm-connection-test-request';
import { LlmProviderHealthResponse } from '../model/llm-provider-health-response';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `AdminService`.
 */
@Service()
export class AdminService extends BaseService {
  /**
   * Read Admin Settings
   * Get system-wide admin settings like API keys and visible models.  Args:     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Current admin settings state.
   * @endpoint get /api/v1/admin/settings
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `readAdminSettingsApiV1AdminSettingsGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public readAdminSettingsApiV1AdminSettingsGet(
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AdminSettingsResponse>;
  /**
   * Read Admin Settings
   * Get system-wide admin settings like API keys and visible models.  Args:     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Current admin settings state.
   * @endpoint get /api/v1/admin/settings
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `readAdminSettingsApiV1AdminSettingsGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public readAdminSettingsApiV1AdminSettingsGet(
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AdminSettingsResponse>>;
  /**
   * Read Admin Settings
   * Get system-wide admin settings like API keys and visible models.  Args:     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Current admin settings state.
   * @endpoint get /api/v1/admin/settings
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `readAdminSettingsApiV1AdminSettingsGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public readAdminSettingsApiV1AdminSettingsGet(
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AdminSettingsResponse>>;
  /**
   * Read Admin Settings
   * Get system-wide admin settings like API keys and visible models.  Args:     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Current admin settings state.
   * @endpoint get /api/v1/admin/settings
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `readAdminSettingsApiV1AdminSettingsGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public readAdminSettingsApiV1AdminSettingsGet(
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
    const localVarPath = `/api/v1/admin/settings`;

    return this.executeRequest<AdminSettingsResponse>(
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
   * Test Llm Connection
   * Tests connectivity and optional 1-token smoke inference for an LLM provider or model configuration.  Args:     request (LlmConnectionTestRequest): Provider, model, and optional override credentials.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     LlmProviderHealthResponse: Connection health status, latency, and remediation steps.
   * @endpoint post /api/v1/admin/llm/test-connection
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public testLlmConnectionApiV1AdminLlmTestConnectionPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<LlmProviderHealthResponse>;
  /**
   * Test Llm Connection
   * Tests connectivity and optional 1-token smoke inference for an LLM provider or model configuration.  Args:     request (LlmConnectionTestRequest): Provider, model, and optional override credentials.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     LlmProviderHealthResponse: Connection health status, latency, and remediation steps.
   * @endpoint post /api/v1/admin/llm/test-connection
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public testLlmConnectionApiV1AdminLlmTestConnectionPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<LlmProviderHealthResponse>>;
  /**
   * Test Llm Connection
   * Tests connectivity and optional 1-token smoke inference for an LLM provider or model configuration.  Args:     request (LlmConnectionTestRequest): Provider, model, and optional override credentials.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     LlmProviderHealthResponse: Connection health status, latency, and remediation steps.
   * @endpoint post /api/v1/admin/llm/test-connection
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public testLlmConnectionApiV1AdminLlmTestConnectionPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<LlmProviderHealthResponse>>;
  /**
   * Test Llm Connection
   * Tests connectivity and optional 1-token smoke inference for an LLM provider or model configuration.  Args:     request (LlmConnectionTestRequest): Provider, model, and optional override credentials.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     LlmProviderHealthResponse: Connection health status, latency, and remediation steps.
   * @endpoint post /api/v1/admin/llm/test-connection
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `testLlmConnectionApiV1AdminLlmTestConnectionPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public testLlmConnectionApiV1AdminLlmTestConnectionPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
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
    const localVarPath = `/api/v1/admin/llm/test-connection`;

    return this.executeRequest<LlmProviderHealthResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: llmConnectionTestRequest,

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
   * Write Admin Settings
   * Update system-wide admin settings like API keys and visible models.  Args:     request (AdminSettingsUpdateRequest): Updated admin settings payload.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Updated admin settings state.
   * @endpoint put /api/v1/admin/settings
   * @param adminSettingsUpdateRequest OpenAPI request argument `adminSettingsUpdateRequest` (`AdminSettingsUpdateRequest`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public writeAdminSettingsApiV1AdminSettingsPut(
    adminSettingsUpdateRequest: AdminSettingsUpdateRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<AdminSettingsResponse>;
  /**
   * Write Admin Settings
   * Update system-wide admin settings like API keys and visible models.  Args:     request (AdminSettingsUpdateRequest): Updated admin settings payload.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Updated admin settings state.
   * @endpoint put /api/v1/admin/settings
   * @param adminSettingsUpdateRequest OpenAPI request argument `adminSettingsUpdateRequest` (`AdminSettingsUpdateRequest`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public writeAdminSettingsApiV1AdminSettingsPut(
    adminSettingsUpdateRequest: AdminSettingsUpdateRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<AdminSettingsResponse>>;
  /**
   * Write Admin Settings
   * Update system-wide admin settings like API keys and visible models.  Args:     request (AdminSettingsUpdateRequest): Updated admin settings payload.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Updated admin settings state.
   * @endpoint put /api/v1/admin/settings
   * @param adminSettingsUpdateRequest OpenAPI request argument `adminSettingsUpdateRequest` (`AdminSettingsUpdateRequest`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public writeAdminSettingsApiV1AdminSettingsPut(
    adminSettingsUpdateRequest: AdminSettingsUpdateRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<AdminSettingsResponse>>;
  /**
   * Write Admin Settings
   * Update system-wide admin settings like API keys and visible models.  Args:     request (AdminSettingsUpdateRequest): Updated admin settings payload.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Updated admin settings state.
   * @endpoint put /api/v1/admin/settings
   * @param adminSettingsUpdateRequest OpenAPI request argument `adminSettingsUpdateRequest` (`AdminSettingsUpdateRequest`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `writeAdminSettingsApiV1AdminSettingsPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public writeAdminSettingsApiV1AdminSettingsPut(
    adminSettingsUpdateRequest: AdminSettingsUpdateRequest,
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
    const localVarPath = `/api/v1/admin/settings`;

    return this.executeRequest<AdminSettingsResponse>(
      this.httpClient,
      'put',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: adminSettingsUpdateRequest,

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
