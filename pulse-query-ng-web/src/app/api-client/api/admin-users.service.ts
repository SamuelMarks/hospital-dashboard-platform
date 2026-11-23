/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UserResponse } from '../model/user-response';
import { UserRoleUpdate } from '../model/user-role-update';
import { UserStatusUpdate } from '../model/user-status-update';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `AdminUsersService`.
 */
@Service()
export class AdminUsersService extends BaseService {
  /**
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listUsersApiV1AdminUsersGet(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<UserResponse[]>;
  /**
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listUsersApiV1AdminUsersGet(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<UserResponse[]>>;
  /**
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listUsersApiV1AdminUsersGet(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<UserResponse[]>>;
  /**
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listUsersApiV1AdminUsersGet(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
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
      'role',
      role,
      QueryParamStyle.Form,
      true,
    );
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'search',
      search,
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
    const localVarPath = `/api/v1/admin/users/`;

    return this.executeRequest<UserResponse[]>(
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
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listUsersApiV1AdminUsersGet_1(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<UserResponse[]>;
  /**
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listUsersApiV1AdminUsersGet_1(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<UserResponse[]>>;
  /**
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listUsersApiV1AdminUsersGet_1(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<UserResponse[]>>;
  /**
   * List Users
   * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
   * @endpoint get /api/v1/admin/users
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param role OpenAPI request argument `role` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param search OpenAPI request argument `search` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `listUsersApiV1AdminUsersGet_1`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listUsersApiV1AdminUsersGet_1(
    limit?: number,
    offset?: number,
    role?: string,
    search?: string,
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
      'role',
      role,
      QueryParamStyle.Form,
      true,
    );
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'search',
      search,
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
    const localVarPath = `/api/v1/admin/users`;

    return this.executeRequest<UserResponse[]>(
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
   * Update User Role
   * Updates the clinical or administrative role assignment for a target user.  Args:     user_id (UUID): Target user identifier.     payload (UserRoleUpdate): Desired new clinical role string.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if the role is invalid, 404 if the user is not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/role
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param userRoleUpdate OpenAPI request argument `userRoleUpdate` (`UserRoleUpdate`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public updateUserRoleApiV1AdminUsersUserIdRolePut(
    userId: string,
    userRoleUpdate: UserRoleUpdate,
    token?: string,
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
   * Update User Role
   * Updates the clinical or administrative role assignment for a target user.  Args:     user_id (UUID): Target user identifier.     payload (UserRoleUpdate): Desired new clinical role string.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if the role is invalid, 404 if the user is not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/role
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param userRoleUpdate OpenAPI request argument `userRoleUpdate` (`UserRoleUpdate`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public updateUserRoleApiV1AdminUsersUserIdRolePut(
    userId: string,
    userRoleUpdate: UserRoleUpdate,
    token?: string,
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
   * Update User Role
   * Updates the clinical or administrative role assignment for a target user.  Args:     user_id (UUID): Target user identifier.     payload (UserRoleUpdate): Desired new clinical role string.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if the role is invalid, 404 if the user is not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/role
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param userRoleUpdate OpenAPI request argument `userRoleUpdate` (`UserRoleUpdate`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public updateUserRoleApiV1AdminUsersUserIdRolePut(
    userId: string,
    userRoleUpdate: UserRoleUpdate,
    token?: string,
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
   * Update User Role
   * Updates the clinical or administrative role assignment for a target user.  Args:     user_id (UUID): Target user identifier.     payload (UserRoleUpdate): Desired new clinical role string.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if the role is invalid, 404 if the user is not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/role
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param userRoleUpdate OpenAPI request argument `userRoleUpdate` (`UserRoleUpdate`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserRoleApiV1AdminUsersUserIdRolePut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public updateUserRoleApiV1AdminUsersUserIdRolePut(
    userId: string,
    userRoleUpdate: UserRoleUpdate,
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
    const localVarPath = `/api/v1/admin/users/${this.configuration.encodeParam({ name: 'userId', value: userId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/role`;

    return this.executeRequest<UserResponse>(
      this.httpClient,
      'put',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: userRoleUpdate,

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
   * Update User Status
   * Activates or suspends a hospital user platform account.  Prevents administrators from suspending their own active account.  Args:     user_id (UUID): Target user identifier.     payload (UserStatusUpdate): New active flag state.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if administrator attempts self-suspension, 404 if not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/status
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param userStatusUpdate OpenAPI request argument `userStatusUpdate` (`UserStatusUpdate`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public updateUserStatusApiV1AdminUsersUserIdStatusPut(
    userId: string,
    userStatusUpdate: UserStatusUpdate,
    token?: string,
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
   * Update User Status
   * Activates or suspends a hospital user platform account.  Prevents administrators from suspending their own active account.  Args:     user_id (UUID): Target user identifier.     payload (UserStatusUpdate): New active flag state.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if administrator attempts self-suspension, 404 if not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/status
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param userStatusUpdate OpenAPI request argument `userStatusUpdate` (`UserStatusUpdate`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public updateUserStatusApiV1AdminUsersUserIdStatusPut(
    userId: string,
    userStatusUpdate: UserStatusUpdate,
    token?: string,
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
   * Update User Status
   * Activates or suspends a hospital user platform account.  Prevents administrators from suspending their own active account.  Args:     user_id (UUID): Target user identifier.     payload (UserStatusUpdate): New active flag state.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if administrator attempts self-suspension, 404 if not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/status
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param userStatusUpdate OpenAPI request argument `userStatusUpdate` (`UserStatusUpdate`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public updateUserStatusApiV1AdminUsersUserIdStatusPut(
    userId: string,
    userStatusUpdate: UserStatusUpdate,
    token?: string,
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
   * Update User Status
   * Activates or suspends a hospital user platform account.  Prevents administrators from suspending their own active account.  Args:     user_id (UUID): Target user identifier.     payload (UserStatusUpdate): New active flag state.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if administrator attempts self-suspension, 404 if not found.
   * @endpoint put /api/v1/admin/users/${this.configuration.encodeParam({name: "userId", value: userId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/status
   * @param userId OpenAPI request argument `userId` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param userStatusUpdate OpenAPI request argument `userStatusUpdate` (`UserStatusUpdate`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `updateUserStatusApiV1AdminUsersUserIdStatusPut`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public updateUserStatusApiV1AdminUsersUserIdStatusPut(
    userId: string,
    userStatusUpdate: UserStatusUpdate,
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
    const localVarPath = `/api/v1/admin/users/${this.configuration.encodeParam({ name: 'userId', value: userId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/status`;

    return this.executeRequest<UserResponse>(
      this.httpClient,
      'put',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: userStatusUpdate,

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
