/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TableInfo } from '../model/table-info';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `SchemaService`.
 */
@Service()
export class SchemaService extends BaseService {
  /**
   * Get Database Schema
   * Retrieves the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection in a background worker thread via &#x60;asyncio.to_thread&#x60;, preventing blocking of the main event loop.  Args:     current_user (User): Authenticated user (required for access).  Returns:     list[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getDatabaseSchemaApiV1SchemaGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<TableInfo[]>;
  /**
   * Get Database Schema
   * Retrieves the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection in a background worker thread via &#x60;asyncio.to_thread&#x60;, preventing blocking of the main event loop.  Args:     current_user (User): Authenticated user (required for access).  Returns:     list[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getDatabaseSchemaApiV1SchemaGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<TableInfo[]>>;
  /**
   * Get Database Schema
   * Retrieves the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection in a background worker thread via &#x60;asyncio.to_thread&#x60;, preventing blocking of the main event loop.  Args:     current_user (User): Authenticated user (required for access).  Returns:     list[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getDatabaseSchemaApiV1SchemaGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<TableInfo[]>>;
  /**
   * Get Database Schema
   * Retrieves the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection in a background worker thread via &#x60;asyncio.to_thread&#x60;, preventing blocking of the main event loop.  Args:     current_user (User): Authenticated user (required for access).  Returns:     list[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getDatabaseSchemaApiV1SchemaGet(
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
    const localVarPath = `/api/v1/schema/`;

    return this.executeRequest<TableInfo[]>(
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
