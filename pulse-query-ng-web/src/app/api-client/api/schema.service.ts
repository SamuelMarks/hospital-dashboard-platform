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
 * Injectable OpenAPI client service.
 */
@Service()
export class SchemaService extends BaseService {
  /**
   * Get Database Schema
   * Retrieve the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection. It is synchronous to ensure FastAPI executes it in a threadpool, preventing blocking of the main event loop during database I/O.  Args:     current_user: Authenticated user (required for access).  Returns:     List[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Retrieve the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection. It is synchronous to ensure FastAPI executes it in a threadpool, preventing blocking of the main event loop during database I/O.  Args:     current_user: Authenticated user (required for access).  Returns:     List[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Retrieve the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection. It is synchronous to ensure FastAPI executes it in a threadpool, preventing blocking of the main event loop during database I/O.  Args:     current_user: Authenticated user (required for access).  Returns:     List[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response.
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
   * Retrieve the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection. It is synchronous to ensure FastAPI executes it in a threadpool, preventing blocking of the main event loop during database I/O.  Args:     current_user: Authenticated user (required for access).  Returns:     List[TableInfo]: A structured list of tables and their column definitions.
   * @endpoint get /api/v1/schema/
   * @param token JWT token query parameter for direct browser downloads
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the API response.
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

    const localVarPath = `/api/v1/schema/`;
    const { basePath, withCredentials } = this.configuration;
    return this.executeRequest<TableInfo[]>(this.httpClient, 'get', `${basePath}${localVarPath}`, {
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
}
