/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ForgotPasswordRequest } from '../model/forgot-password-request';
import { PasswordResetResponse } from '../model/password-reset-response';
import { RefreshTokenRequest } from '../model/refresh-token-request';
import { ResetPasswordRequest } from '../model/reset-password-request';
import { Token } from '../model/token';
import { UserCreate } from '../model/user-create';
import { UserResponse } from '../model/user-response';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `AuthService`.
 */
@Service()
export class AuthService extends BaseService {
  /**
   * Forgot Password
   * Generates a secure password reset token and dispatches reset instructions.  Args:     payload (ForgotPasswordRequest): Email address of requesting user.     db (AsyncSession): PostgreSQL async database session.     email_service (EmailNotificationService): Transactional email service dependency.  Returns:     PasswordResetResponse: Confirmation message (reset token omitted from response).
   * @endpoint post /api/v1/auth/forgot-password
   * @param forgotPasswordRequest OpenAPI request argument `forgotPasswordRequest` (`ForgotPasswordRequest`) passed to `forgotPasswordApiV1AuthForgotPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public forgotPasswordApiV1AuthForgotPasswordPost(
    forgotPasswordRequest: ForgotPasswordRequest,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<PasswordResetResponse>;
  /**
   * Forgot Password
   * Generates a secure password reset token and dispatches reset instructions.  Args:     payload (ForgotPasswordRequest): Email address of requesting user.     db (AsyncSession): PostgreSQL async database session.     email_service (EmailNotificationService): Transactional email service dependency.  Returns:     PasswordResetResponse: Confirmation message (reset token omitted from response).
   * @endpoint post /api/v1/auth/forgot-password
   * @param forgotPasswordRequest OpenAPI request argument `forgotPasswordRequest` (`ForgotPasswordRequest`) passed to `forgotPasswordApiV1AuthForgotPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public forgotPasswordApiV1AuthForgotPasswordPost(
    forgotPasswordRequest: ForgotPasswordRequest,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<PasswordResetResponse>>;
  /**
   * Forgot Password
   * Generates a secure password reset token and dispatches reset instructions.  Args:     payload (ForgotPasswordRequest): Email address of requesting user.     db (AsyncSession): PostgreSQL async database session.     email_service (EmailNotificationService): Transactional email service dependency.  Returns:     PasswordResetResponse: Confirmation message (reset token omitted from response).
   * @endpoint post /api/v1/auth/forgot-password
   * @param forgotPasswordRequest OpenAPI request argument `forgotPasswordRequest` (`ForgotPasswordRequest`) passed to `forgotPasswordApiV1AuthForgotPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public forgotPasswordApiV1AuthForgotPasswordPost(
    forgotPasswordRequest: ForgotPasswordRequest,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<PasswordResetResponse>>;
  /**
   * Forgot Password
   * Generates a secure password reset token and dispatches reset instructions.  Args:     payload (ForgotPasswordRequest): Email address of requesting user.     db (AsyncSession): PostgreSQL async database session.     email_service (EmailNotificationService): Transactional email service dependency.  Returns:     PasswordResetResponse: Confirmation message (reset token omitted from response).
   * @endpoint post /api/v1/auth/forgot-password
   * @param forgotPasswordRequest OpenAPI request argument `forgotPasswordRequest` (`ForgotPasswordRequest`) passed to `forgotPasswordApiV1AuthForgotPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public forgotPasswordApiV1AuthForgotPasswordPost(
    forgotPasswordRequest: ForgotPasswordRequest,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/auth/forgot-password`;

    return this.executeRequest<PasswordResetResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: forgotPasswordRequest,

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
  /**
   * Login Access Token
   * OAuth2 compatible token login issuing an access token and setting an &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for setting the &#x60;HttpOnly&#x60; refresh cookie.     form_data (OAuth2PasswordRequestForm): Login credentials (&#x60;username&#x3D;email&#x60;).     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     Token: Access and refresh tokens.
   * @endpoint post /api/v1/auth/login
   * @param username OpenAPI request argument `username` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param password OpenAPI request argument `password` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param grantType OpenAPI request argument `grantType` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param scope OpenAPI request argument `scope` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientId OpenAPI request argument `clientId` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientSecret OpenAPI request argument `clientSecret` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public loginAccessTokenApiV1AuthLoginPost(
    username: string,
    password: string,
    acceptLanguage?: string,
    grantType?: string,
    scope?: string,
    clientId?: string,
    clientSecret?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<Token>;
  /**
   * Login Access Token
   * OAuth2 compatible token login issuing an access token and setting an &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for setting the &#x60;HttpOnly&#x60; refresh cookie.     form_data (OAuth2PasswordRequestForm): Login credentials (&#x60;username&#x3D;email&#x60;).     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     Token: Access and refresh tokens.
   * @endpoint post /api/v1/auth/login
   * @param username OpenAPI request argument `username` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param password OpenAPI request argument `password` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param grantType OpenAPI request argument `grantType` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param scope OpenAPI request argument `scope` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientId OpenAPI request argument `clientId` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientSecret OpenAPI request argument `clientSecret` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public loginAccessTokenApiV1AuthLoginPost(
    username: string,
    password: string,
    acceptLanguage?: string,
    grantType?: string,
    scope?: string,
    clientId?: string,
    clientSecret?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<Token>>;
  /**
   * Login Access Token
   * OAuth2 compatible token login issuing an access token and setting an &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for setting the &#x60;HttpOnly&#x60; refresh cookie.     form_data (OAuth2PasswordRequestForm): Login credentials (&#x60;username&#x3D;email&#x60;).     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     Token: Access and refresh tokens.
   * @endpoint post /api/v1/auth/login
   * @param username OpenAPI request argument `username` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param password OpenAPI request argument `password` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param grantType OpenAPI request argument `grantType` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param scope OpenAPI request argument `scope` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientId OpenAPI request argument `clientId` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientSecret OpenAPI request argument `clientSecret` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public loginAccessTokenApiV1AuthLoginPost(
    username: string,
    password: string,
    acceptLanguage?: string,
    grantType?: string,
    scope?: string,
    clientId?: string,
    clientSecret?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<Token>>;
  /**
   * Login Access Token
   * OAuth2 compatible token login issuing an access token and setting an &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for setting the &#x60;HttpOnly&#x60; refresh cookie.     form_data (OAuth2PasswordRequestForm): Login credentials (&#x60;username&#x3D;email&#x60;).     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     Token: Access and refresh tokens.
   * @endpoint post /api/v1/auth/login
   * @param username OpenAPI request argument `username` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param password OpenAPI request argument `password` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param grantType OpenAPI request argument `grantType` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param scope OpenAPI request argument `scope` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientId OpenAPI request argument `clientId` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param clientSecret OpenAPI request argument `clientSecret` (`string`) passed to `loginAccessTokenApiV1AuthLoginPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public loginAccessTokenApiV1AuthLoginPost(
    username: string,
    password: string,
    acceptLanguage?: string,
    grantType?: string,
    scope?: string,
    clientId?: string,
    clientSecret?: string,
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
    localVarHeaders = this.setHeaderIfPresent(localVarHeaders, 'Accept-Language', acceptLanguage);
    localVarHeaders = this.setAcceptAndContentTypeHeaders(
      localVarHeaders,
      localVarHttpHeaderAcceptSelected,
      ['application/x-www-form-urlencoded'],
      true,
    );
    let localVarFormParams = this.createFormContainer(['application/x-www-form-urlencoded']);
    localVarFormParams = this.appendOptionalFormParam(localVarFormParams, 'grant_type', grantType);
    localVarFormParams = this.appendOptionalFormParam(localVarFormParams, 'username', username);
    localVarFormParams = this.appendOptionalFormParam(localVarFormParams, 'password', password);
    localVarFormParams = this.appendOptionalFormParam(localVarFormParams, 'scope', scope);
    localVarFormParams = this.appendOptionalFormParam(localVarFormParams, 'client_id', clientId);
    localVarFormParams = this.appendOptionalFormParam(
      localVarFormParams,
      'client_secret',
      clientSecret,
    );
    const localVarPath = `/api/v1/auth/login`;

    return this.executeRequest<Token>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: localVarFormParams,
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
  /**
   * Read Users Me
   * Fetches the current logged in user profile.  Args:     current_user (User): Authenticated user.  Returns:     User: Current user model instance.
   * @endpoint get /api/v1/auth/me
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public readUsersMeApiV1AuthMeGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<UserResponse>;
  /**
   * Read Users Me
   * Fetches the current logged in user profile.  Args:     current_user (User): Authenticated user.  Returns:     User: Current user model instance.
   * @endpoint get /api/v1/auth/me
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public readUsersMeApiV1AuthMeGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<UserResponse>>;
  /**
   * Read Users Me
   * Fetches the current logged in user profile.  Args:     current_user (User): Authenticated user.  Returns:     User: Current user model instance.
   * @endpoint get /api/v1/auth/me
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public readUsersMeApiV1AuthMeGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<UserResponse>>;
  /**
   * Read Users Me
   * Fetches the current logged in user profile.  Args:     current_user (User): Authenticated user.  Returns:     User: Current user model instance.
   * @endpoint get /api/v1/auth/me
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public readUsersMeApiV1AuthMeGet(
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
    const localVarPath = `/api/v1/auth/me`;

    return this.executeRequest<UserResponse>(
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
   * Refresh Access Token
   * Rotates an active refresh token supplied via &#x60;HttpOnly&#x60; cookie (or native client JSON body)  and issues a new access token and rotated &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for rotating the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native mobile/desktop clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.  Returns:     Token: New rotated access and refresh tokens.
   * @endpoint post /api/v1/auth/refresh
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public refreshAccessTokenApiV1AuthRefreshPost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<Token>;
  /**
   * Refresh Access Token
   * Rotates an active refresh token supplied via &#x60;HttpOnly&#x60; cookie (or native client JSON body)  and issues a new access token and rotated &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for rotating the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native mobile/desktop clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.  Returns:     Token: New rotated access and refresh tokens.
   * @endpoint post /api/v1/auth/refresh
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public refreshAccessTokenApiV1AuthRefreshPost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<Token>>;
  /**
   * Refresh Access Token
   * Rotates an active refresh token supplied via &#x60;HttpOnly&#x60; cookie (or native client JSON body)  and issues a new access token and rotated &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for rotating the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native mobile/desktop clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.  Returns:     Token: New rotated access and refresh tokens.
   * @endpoint post /api/v1/auth/refresh
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public refreshAccessTokenApiV1AuthRefreshPost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<Token>>;
  /**
   * Refresh Access Token
   * Rotates an active refresh token supplied via &#x60;HttpOnly&#x60; cookie (or native client JSON body)  and issues a new access token and rotated &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for rotating the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native mobile/desktop clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.  Returns:     Token: New rotated access and refresh tokens.
   * @endpoint post /api/v1/auth/refresh
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `refreshAccessTokenApiV1AuthRefreshPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public refreshAccessTokenApiV1AuthRefreshPost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/auth/refresh`;

    return this.executeRequest<Token>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: refreshTokenRequest,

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
  /**
   * Register User
   * Registers a new user in the system and provisions their default dashboard.  Args:     user_in (UserCreate): The payload containing email and password.     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     User: The newly created user object.
   * @endpoint post /api/v1/auth/register
   * @param userCreate OpenAPI request argument `userCreate` (`UserCreate`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public registerUserApiV1AuthRegisterPost(
    userCreate: UserCreate,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<UserResponse>;
  /**
   * Register User
   * Registers a new user in the system and provisions their default dashboard.  Args:     user_in (UserCreate): The payload containing email and password.     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     User: The newly created user object.
   * @endpoint post /api/v1/auth/register
   * @param userCreate OpenAPI request argument `userCreate` (`UserCreate`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public registerUserApiV1AuthRegisterPost(
    userCreate: UserCreate,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<UserResponse>>;
  /**
   * Register User
   * Registers a new user in the system and provisions their default dashboard.  Args:     user_in (UserCreate): The payload containing email and password.     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     User: The newly created user object.
   * @endpoint post /api/v1/auth/register
   * @param userCreate OpenAPI request argument `userCreate` (`UserCreate`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public registerUserApiV1AuthRegisterPost(
    userCreate: UserCreate,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<UserResponse>>;
  /**
   * Register User
   * Registers a new user in the system and provisions their default dashboard.  Args:     user_in (UserCreate): The payload containing email and password.     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     User: The newly created user object.
   * @endpoint post /api/v1/auth/register
   * @param userCreate OpenAPI request argument `userCreate` (`UserCreate`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `registerUserApiV1AuthRegisterPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public registerUserApiV1AuthRegisterPost(
    userCreate: UserCreate,
    acceptLanguage?: string,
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
    localVarHeaders = this.setHeaderIfPresent(localVarHeaders, 'Accept-Language', acceptLanguage);
    localVarHeaders = this.setAcceptAndContentTypeHeaders(
      localVarHeaders,
      localVarHttpHeaderAcceptSelected,
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/auth/register`;

    return this.executeRequest<UserResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: userCreate,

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
  /**
   * Reset Password
   * Resets user account password and revokes existing sessions.  Args:     payload (ResetPasswordRequest): Reset token and new password.     db (AsyncSession): PostgreSQL async database session.  Returns:     PasswordResetResponse: Success confirmation message.
   * @endpoint post /api/v1/auth/reset-password
   * @param resetPasswordRequest OpenAPI request argument `resetPasswordRequest` (`ResetPasswordRequest`) passed to `resetPasswordApiV1AuthResetPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public resetPasswordApiV1AuthResetPasswordPost(
    resetPasswordRequest: ResetPasswordRequest,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<PasswordResetResponse>;
  /**
   * Reset Password
   * Resets user account password and revokes existing sessions.  Args:     payload (ResetPasswordRequest): Reset token and new password.     db (AsyncSession): PostgreSQL async database session.  Returns:     PasswordResetResponse: Success confirmation message.
   * @endpoint post /api/v1/auth/reset-password
   * @param resetPasswordRequest OpenAPI request argument `resetPasswordRequest` (`ResetPasswordRequest`) passed to `resetPasswordApiV1AuthResetPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public resetPasswordApiV1AuthResetPasswordPost(
    resetPasswordRequest: ResetPasswordRequest,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<PasswordResetResponse>>;
  /**
   * Reset Password
   * Resets user account password and revokes existing sessions.  Args:     payload (ResetPasswordRequest): Reset token and new password.     db (AsyncSession): PostgreSQL async database session.  Returns:     PasswordResetResponse: Success confirmation message.
   * @endpoint post /api/v1/auth/reset-password
   * @param resetPasswordRequest OpenAPI request argument `resetPasswordRequest` (`ResetPasswordRequest`) passed to `resetPasswordApiV1AuthResetPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public resetPasswordApiV1AuthResetPasswordPost(
    resetPasswordRequest: ResetPasswordRequest,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<PasswordResetResponse>>;
  /**
   * Reset Password
   * Resets user account password and revokes existing sessions.  Args:     payload (ResetPasswordRequest): Reset token and new password.     db (AsyncSession): PostgreSQL async database session.  Returns:     PasswordResetResponse: Success confirmation message.
   * @endpoint post /api/v1/auth/reset-password
   * @param resetPasswordRequest OpenAPI request argument `resetPasswordRequest` (`ResetPasswordRequest`) passed to `resetPasswordApiV1AuthResetPasswordPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public resetPasswordApiV1AuthResetPasswordPost(
    resetPasswordRequest: ResetPasswordRequest,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/auth/reset-password`;

    return this.executeRequest<PasswordResetResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: resetPasswordRequest,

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
  /**
   * Revoke Session
   * Revokes an active refresh token session from cookie or JSON body and clears the &#x60;HttpOnly&#x60; cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for expiring the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.
   * @endpoint post /api/v1/auth/revoke
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public revokeSessionApiV1AuthRevokePost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Revoke Session
   * Revokes an active refresh token session from cookie or JSON body and clears the &#x60;HttpOnly&#x60; cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for expiring the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.
   * @endpoint post /api/v1/auth/revoke
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public revokeSessionApiV1AuthRevokePost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Revoke Session
   * Revokes an active refresh token session from cookie or JSON body and clears the &#x60;HttpOnly&#x60; cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for expiring the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.
   * @endpoint post /api/v1/auth/revoke
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public revokeSessionApiV1AuthRevokePost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Revoke Session
   * Revokes an active refresh token session from cookie or JSON body and clears the &#x60;HttpOnly&#x60; cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for expiring the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.
   * @endpoint post /api/v1/auth/revoke
   * @param pulseRefreshToken OpenAPI request argument `pulseRefreshToken` (`string`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param refreshTokenRequest OpenAPI request argument `refreshTokenRequest` (`RefreshTokenRequest`) passed to `revokeSessionApiV1AuthRevokePost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public revokeSessionApiV1AuthRevokePost(
    pulseRefreshToken?: string,
    refreshTokenRequest?: RefreshTokenRequest,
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
      ['application/json'],
      false,
    );
    const localVarPath = `/api/v1/auth/revoke`;

    return this.executeRequest<unknown>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: refreshTokenRequest,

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
