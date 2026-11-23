/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ExperimentJobResponse } from '../model/experiment-job-response';
import { ExperimentResponse } from '../model/experiment-response';
import { FeedbackUpdate } from '../model/feedback-update';
import { LlmConnectionTestRequest } from '../model/llm-connection-test-request';
import { LlmHealthSummaryResponse } from '../model/llm-health-summary-response';
import { LlmProviderHealthResponse } from '../model/llm-provider-health-response';
import { ModelInfo } from '../model/model-info';
import { SQLExecutionRequest } from '../model/sql-execution-request';
import { SQLExecutionResponse } from '../model/sql-execution-response';
import { SQLGenerationRequest } from '../model/sql-generation-request';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `AiService`.
 */
@Service()
export class AiService extends BaseService {
  /**
   * Create Sql Generation Job
   * Dispatches an asynchronous Multi-LLM Arena SQL generation job persisted in PostgreSQL and  returns a &#x60;\&#39;pending\&#39;&#x60; &#x60;ExperimentJobResponse&#x60; for polling via &#x60;/api/v1/ai/generate/jobs/{job_id}&#x60; or &#x60;/api/v1/ai/experiments/{job_id}&#x60;.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session for persisting the &#x60;ExperimentJob&#x60; row.  Returns:     ExperimentJobResponse: Job record with &#x60;job_id&#x60; and &#x60;status&#x3D;\&#39;pending\&#39;&#x60;.
   * @endpoint post /api/v1/ai/generate/jobs
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `createSqlGenerationJobApiV1AiGenerateJobsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public createSqlGenerationJobApiV1AiGenerateJobsPost(
    sQLGenerationRequest: SQLGenerationRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ExperimentJobResponse>;
  /**
   * Create Sql Generation Job
   * Dispatches an asynchronous Multi-LLM Arena SQL generation job persisted in PostgreSQL and  returns a &#x60;\&#39;pending\&#39;&#x60; &#x60;ExperimentJobResponse&#x60; for polling via &#x60;/api/v1/ai/generate/jobs/{job_id}&#x60; or &#x60;/api/v1/ai/experiments/{job_id}&#x60;.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session for persisting the &#x60;ExperimentJob&#x60; row.  Returns:     ExperimentJobResponse: Job record with &#x60;job_id&#x60; and &#x60;status&#x3D;\&#39;pending\&#39;&#x60;.
   * @endpoint post /api/v1/ai/generate/jobs
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `createSqlGenerationJobApiV1AiGenerateJobsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public createSqlGenerationJobApiV1AiGenerateJobsPost(
    sQLGenerationRequest: SQLGenerationRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ExperimentJobResponse>>;
  /**
   * Create Sql Generation Job
   * Dispatches an asynchronous Multi-LLM Arena SQL generation job persisted in PostgreSQL and  returns a &#x60;\&#39;pending\&#39;&#x60; &#x60;ExperimentJobResponse&#x60; for polling via &#x60;/api/v1/ai/generate/jobs/{job_id}&#x60; or &#x60;/api/v1/ai/experiments/{job_id}&#x60;.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session for persisting the &#x60;ExperimentJob&#x60; row.  Returns:     ExperimentJobResponse: Job record with &#x60;job_id&#x60; and &#x60;status&#x3D;\&#39;pending\&#39;&#x60;.
   * @endpoint post /api/v1/ai/generate/jobs
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `createSqlGenerationJobApiV1AiGenerateJobsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public createSqlGenerationJobApiV1AiGenerateJobsPost(
    sQLGenerationRequest: SQLGenerationRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ExperimentJobResponse>>;
  /**
   * Create Sql Generation Job
   * Dispatches an asynchronous Multi-LLM Arena SQL generation job persisted in PostgreSQL and  returns a &#x60;\&#39;pending\&#39;&#x60; &#x60;ExperimentJobResponse&#x60; for polling via &#x60;/api/v1/ai/generate/jobs/{job_id}&#x60; or &#x60;/api/v1/ai/experiments/{job_id}&#x60;.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session for persisting the &#x60;ExperimentJob&#x60; row.  Returns:     ExperimentJobResponse: Job record with &#x60;job_id&#x60; and &#x60;status&#x3D;\&#39;pending\&#39;&#x60;.
   * @endpoint post /api/v1/ai/generate/jobs
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `createSqlGenerationJobApiV1AiGenerateJobsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public createSqlGenerationJobApiV1AiGenerateJobsPost(
    sQLGenerationRequest: SQLGenerationRequest,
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
    const localVarPath = `/api/v1/ai/generate/jobs`;

    return this.executeRequest<ExperimentJobResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: sQLGenerationRequest,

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
   * Execute Sql Preview
   * Executes SQL (read-only) and returns a small preview result.  Intended for Arena candidate comparison in the UI.  Args:     request (SQLExecutionRequest): SQL query and optional global filter parameters.     current_user (User): Authenticated user session.     olap_conn (duckdb.DuckDBPyConnection | None): Optional pre-opened DuckDB connection.  Returns:     SQLExecutionResponse: Tabular rows, column names, or error details.
   * @endpoint post /api/v1/ai/execute
   * @param sQLExecutionRequest OpenAPI request argument `sQLExecutionRequest` (`SQLExecutionRequest`) passed to `executeSqlPreviewApiV1AiExecutePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public executeSqlPreviewApiV1AiExecutePost(
    sQLExecutionRequest: SQLExecutionRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<SQLExecutionResponse>;
  /**
   * Execute Sql Preview
   * Executes SQL (read-only) and returns a small preview result.  Intended for Arena candidate comparison in the UI.  Args:     request (SQLExecutionRequest): SQL query and optional global filter parameters.     current_user (User): Authenticated user session.     olap_conn (duckdb.DuckDBPyConnection | None): Optional pre-opened DuckDB connection.  Returns:     SQLExecutionResponse: Tabular rows, column names, or error details.
   * @endpoint post /api/v1/ai/execute
   * @param sQLExecutionRequest OpenAPI request argument `sQLExecutionRequest` (`SQLExecutionRequest`) passed to `executeSqlPreviewApiV1AiExecutePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public executeSqlPreviewApiV1AiExecutePost(
    sQLExecutionRequest: SQLExecutionRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<SQLExecutionResponse>>;
  /**
   * Execute Sql Preview
   * Executes SQL (read-only) and returns a small preview result.  Intended for Arena candidate comparison in the UI.  Args:     request (SQLExecutionRequest): SQL query and optional global filter parameters.     current_user (User): Authenticated user session.     olap_conn (duckdb.DuckDBPyConnection | None): Optional pre-opened DuckDB connection.  Returns:     SQLExecutionResponse: Tabular rows, column names, or error details.
   * @endpoint post /api/v1/ai/execute
   * @param sQLExecutionRequest OpenAPI request argument `sQLExecutionRequest` (`SQLExecutionRequest`) passed to `executeSqlPreviewApiV1AiExecutePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public executeSqlPreviewApiV1AiExecutePost(
    sQLExecutionRequest: SQLExecutionRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<SQLExecutionResponse>>;
  /**
   * Execute Sql Preview
   * Executes SQL (read-only) and returns a small preview result.  Intended for Arena candidate comparison in the UI.  Args:     request (SQLExecutionRequest): SQL query and optional global filter parameters.     current_user (User): Authenticated user session.     olap_conn (duckdb.DuckDBPyConnection | None): Optional pre-opened DuckDB connection.  Returns:     SQLExecutionResponse: Tabular rows, column names, or error details.
   * @endpoint post /api/v1/ai/execute
   * @param sQLExecutionRequest OpenAPI request argument `sQLExecutionRequest` (`SQLExecutionRequest`) passed to `executeSqlPreviewApiV1AiExecutePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public executeSqlPreviewApiV1AiExecutePost(
    sQLExecutionRequest: SQLExecutionRequest,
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
    const localVarPath = `/api/v1/ai/execute`;

    return this.executeRequest<SQLExecutionResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: sQLExecutionRequest,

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
   * Generate Sql Comparison
   * Generates SQL using the Multi-LLM Arena.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Database session for logging.  Returns:     ExperimentResponse: Object containing experiment ID and list of candidate SQLs.
   * @endpoint post /api/v1/ai/generate
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `generateSqlComparisonApiV1AiGeneratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public generateSqlComparisonApiV1AiGeneratePost(
    sQLGenerationRequest: SQLGenerationRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ExperimentResponse>;
  /**
   * Generate Sql Comparison
   * Generates SQL using the Multi-LLM Arena.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Database session for logging.  Returns:     ExperimentResponse: Object containing experiment ID and list of candidate SQLs.
   * @endpoint post /api/v1/ai/generate
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `generateSqlComparisonApiV1AiGeneratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public generateSqlComparisonApiV1AiGeneratePost(
    sQLGenerationRequest: SQLGenerationRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ExperimentResponse>>;
  /**
   * Generate Sql Comparison
   * Generates SQL using the Multi-LLM Arena.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Database session for logging.  Returns:     ExperimentResponse: Object containing experiment ID and list of candidate SQLs.
   * @endpoint post /api/v1/ai/generate
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `generateSqlComparisonApiV1AiGeneratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public generateSqlComparisonApiV1AiGeneratePost(
    sQLGenerationRequest: SQLGenerationRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ExperimentResponse>>;
  /**
   * Generate Sql Comparison
   * Generates SQL using the Multi-LLM Arena.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Database session for logging.  Returns:     ExperimentResponse: Object containing experiment ID and list of candidate SQLs.
   * @endpoint post /api/v1/ai/generate
   * @param sQLGenerationRequest OpenAPI request argument `sQLGenerationRequest` (`SQLGenerationRequest`) passed to `generateSqlComparisonApiV1AiGeneratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public generateSqlComparisonApiV1AiGeneratePost(
    sQLGenerationRequest: SQLGenerationRequest,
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
    const localVarPath = `/api/v1/ai/generate`;

    return this.executeRequest<ExperimentResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: sQLGenerationRequest,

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
   * Get Experiment Job
   * Polls an asynchronous Multi-LLM Arena experiment job by &#x60;job_id&#x60; from PostgreSQL across Uvicorn workers.  Args:     job_id (UUID): Target Arena experiment job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/experiments/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getExperimentJobApiV1AiExperimentsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getExperimentJobApiV1AiExperimentsJobIdGet(
    jobId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ExperimentJobResponse>;
  /**
   * Get Experiment Job
   * Polls an asynchronous Multi-LLM Arena experiment job by &#x60;job_id&#x60; from PostgreSQL across Uvicorn workers.  Args:     job_id (UUID): Target Arena experiment job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/experiments/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getExperimentJobApiV1AiExperimentsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getExperimentJobApiV1AiExperimentsJobIdGet(
    jobId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ExperimentJobResponse>>;
  /**
   * Get Experiment Job
   * Polls an asynchronous Multi-LLM Arena experiment job by &#x60;job_id&#x60; from PostgreSQL across Uvicorn workers.  Args:     job_id (UUID): Target Arena experiment job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/experiments/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getExperimentJobApiV1AiExperimentsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getExperimentJobApiV1AiExperimentsJobIdGet(
    jobId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ExperimentJobResponse>>;
  /**
   * Get Experiment Job
   * Polls an asynchronous Multi-LLM Arena experiment job by &#x60;job_id&#x60; from PostgreSQL across Uvicorn workers.  Args:     job_id (UUID): Target Arena experiment job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/experiments/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getExperimentJobApiV1AiExperimentsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getExperimentJobApiV1AiExperimentsJobIdGet(
    jobId: string,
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
    const localVarPath = `/api/v1/ai/experiments/${this.configuration.encodeParam({ name: 'jobId', value: jobId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<ExperimentJobResponse>(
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
   * Get Llm Health
   * Probes connection validity across all configured LLM models (&#x60;any-llm&#x60;, Ollama, &#x60;gemma-4-sql&#x60;, Gemini)  and verifies read-only DuckDB analytical readiness.  Args:     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.     run_smoke_test (bool): Whether to run a 1-token smoke completion against each model.  Returns:     LlmHealthSummaryResponse: Aggregated connection status and per-provider telemetry.
   * @endpoint get /api/v1/ai/health
   * @param runSmokeTest OpenAPI request argument `runSmokeTest` (`boolean`) passed to `getLlmHealthApiV1AiHealthGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getLlmHealthApiV1AiHealthGet(
    runSmokeTest?: boolean,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<LlmHealthSummaryResponse>;
  /**
   * Get Llm Health
   * Probes connection validity across all configured LLM models (&#x60;any-llm&#x60;, Ollama, &#x60;gemma-4-sql&#x60;, Gemini)  and verifies read-only DuckDB analytical readiness.  Args:     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.     run_smoke_test (bool): Whether to run a 1-token smoke completion against each model.  Returns:     LlmHealthSummaryResponse: Aggregated connection status and per-provider telemetry.
   * @endpoint get /api/v1/ai/health
   * @param runSmokeTest OpenAPI request argument `runSmokeTest` (`boolean`) passed to `getLlmHealthApiV1AiHealthGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getLlmHealthApiV1AiHealthGet(
    runSmokeTest?: boolean,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<LlmHealthSummaryResponse>>;
  /**
   * Get Llm Health
   * Probes connection validity across all configured LLM models (&#x60;any-llm&#x60;, Ollama, &#x60;gemma-4-sql&#x60;, Gemini)  and verifies read-only DuckDB analytical readiness.  Args:     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.     run_smoke_test (bool): Whether to run a 1-token smoke completion against each model.  Returns:     LlmHealthSummaryResponse: Aggregated connection status and per-provider telemetry.
   * @endpoint get /api/v1/ai/health
   * @param runSmokeTest OpenAPI request argument `runSmokeTest` (`boolean`) passed to `getLlmHealthApiV1AiHealthGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getLlmHealthApiV1AiHealthGet(
    runSmokeTest?: boolean,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<LlmHealthSummaryResponse>>;
  /**
   * Get Llm Health
   * Probes connection validity across all configured LLM models (&#x60;any-llm&#x60;, Ollama, &#x60;gemma-4-sql&#x60;, Gemini)  and verifies read-only DuckDB analytical readiness.  Args:     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.     run_smoke_test (bool): Whether to run a 1-token smoke completion against each model.  Returns:     LlmHealthSummaryResponse: Aggregated connection status and per-provider telemetry.
   * @endpoint get /api/v1/ai/health
   * @param runSmokeTest OpenAPI request argument `runSmokeTest` (`boolean`) passed to `getLlmHealthApiV1AiHealthGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getLlmHealthApiV1AiHealthGet(
    runSmokeTest?: boolean,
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
      'run_smoke_test',
      runSmokeTest,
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
    const localVarPath = `/api/v1/ai/health`;

    return this.executeRequest<LlmHealthSummaryResponse>(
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
   * Get Sql Generation Job
   * Polls the PostgreSQL-persisted status of an asynchronous Multi-LLM Arena SQL generation job  until &#x60;status&#x60; transitions from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (returning the &#x60;experiment&#x60; record).  Args:     job_id (UUID): Target Arena generation job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/generate/jobs/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getSqlGenerationJobApiV1AiGenerateJobsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(
    jobId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ExperimentJobResponse>;
  /**
   * Get Sql Generation Job
   * Polls the PostgreSQL-persisted status of an asynchronous Multi-LLM Arena SQL generation job  until &#x60;status&#x60; transitions from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (returning the &#x60;experiment&#x60; record).  Args:     job_id (UUID): Target Arena generation job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/generate/jobs/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getSqlGenerationJobApiV1AiGenerateJobsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(
    jobId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ExperimentJobResponse>>;
  /**
   * Get Sql Generation Job
   * Polls the PostgreSQL-persisted status of an asynchronous Multi-LLM Arena SQL generation job  until &#x60;status&#x60; transitions from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (returning the &#x60;experiment&#x60; record).  Args:     job_id (UUID): Target Arena generation job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/generate/jobs/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getSqlGenerationJobApiV1AiGenerateJobsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(
    jobId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ExperimentJobResponse>>;
  /**
   * Get Sql Generation Job
   * Polls the PostgreSQL-persisted status of an asynchronous Multi-LLM Arena SQL generation job  until &#x60;status&#x60; transitions from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (returning the &#x60;experiment&#x60; record).  Args:     job_id (UUID): Target Arena generation job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
   * @endpoint get /api/v1/ai/generate/jobs/${this.configuration.encodeParam({name: "jobId", value: jobId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param jobId OpenAPI request argument `jobId` (`string`) passed to `getSqlGenerationJobApiV1AiGenerateJobsJobIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(
    jobId: string,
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
    const localVarPath = `/api/v1/ai/generate/jobs/${this.configuration.encodeParam({ name: 'jobId', value: jobId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<ExperimentJobResponse>(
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
   * List Available Models
   * Returns the list of currently configured LLMs and processors available for the Arena or Widgets.  Args:     current_user (User | None): Optional authenticated user session.     db (AsyncSession): Active database session.     show_all (bool): Whether to bypass admin model visibility and availability filtering.     include_sql (bool): Whether to include the &#x60;\&#39;SQL\&#39;&#x60; (&#x60;SQL [no model]&#x60;) processor option.     discover_ollama (bool): Whether to dynamically query Ollama &#x60;/api/tags&#x60; for local models.  Returns:     list[ModelInfo]: List of configured LLM combatants and/or SQL processor.
   * @endpoint get /api/v1/ai/models
   * @param showAll OpenAPI request argument `showAll` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param includeSql OpenAPI request argument `includeSql` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param discoverOllama OpenAPI request argument `discoverOllama` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listAvailableModelsApiV1AiModelsGet(
    showAll?: boolean,
    includeSql?: boolean,
    discoverOllama?: boolean,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ModelInfo[]>;
  /**
   * List Available Models
   * Returns the list of currently configured LLMs and processors available for the Arena or Widgets.  Args:     current_user (User | None): Optional authenticated user session.     db (AsyncSession): Active database session.     show_all (bool): Whether to bypass admin model visibility and availability filtering.     include_sql (bool): Whether to include the &#x60;\&#39;SQL\&#39;&#x60; (&#x60;SQL [no model]&#x60;) processor option.     discover_ollama (bool): Whether to dynamically query Ollama &#x60;/api/tags&#x60; for local models.  Returns:     list[ModelInfo]: List of configured LLM combatants and/or SQL processor.
   * @endpoint get /api/v1/ai/models
   * @param showAll OpenAPI request argument `showAll` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param includeSql OpenAPI request argument `includeSql` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param discoverOllama OpenAPI request argument `discoverOllama` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listAvailableModelsApiV1AiModelsGet(
    showAll?: boolean,
    includeSql?: boolean,
    discoverOllama?: boolean,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ModelInfo[]>>;
  /**
   * List Available Models
   * Returns the list of currently configured LLMs and processors available for the Arena or Widgets.  Args:     current_user (User | None): Optional authenticated user session.     db (AsyncSession): Active database session.     show_all (bool): Whether to bypass admin model visibility and availability filtering.     include_sql (bool): Whether to include the &#x60;\&#39;SQL\&#39;&#x60; (&#x60;SQL [no model]&#x60;) processor option.     discover_ollama (bool): Whether to dynamically query Ollama &#x60;/api/tags&#x60; for local models.  Returns:     list[ModelInfo]: List of configured LLM combatants and/or SQL processor.
   * @endpoint get /api/v1/ai/models
   * @param showAll OpenAPI request argument `showAll` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param includeSql OpenAPI request argument `includeSql` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param discoverOllama OpenAPI request argument `discoverOllama` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listAvailableModelsApiV1AiModelsGet(
    showAll?: boolean,
    includeSql?: boolean,
    discoverOllama?: boolean,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ModelInfo[]>>;
  /**
   * List Available Models
   * Returns the list of currently configured LLMs and processors available for the Arena or Widgets.  Args:     current_user (User | None): Optional authenticated user session.     db (AsyncSession): Active database session.     show_all (bool): Whether to bypass admin model visibility and availability filtering.     include_sql (bool): Whether to include the &#x60;\&#39;SQL\&#39;&#x60; (&#x60;SQL [no model]&#x60;) processor option.     discover_ollama (bool): Whether to dynamically query Ollama &#x60;/api/tags&#x60; for local models.  Returns:     list[ModelInfo]: List of configured LLM combatants and/or SQL processor.
   * @endpoint get /api/v1/ai/models
   * @param showAll OpenAPI request argument `showAll` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param includeSql OpenAPI request argument `includeSql` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param discoverOllama OpenAPI request argument `discoverOllama` (`boolean`) passed to `listAvailableModelsApiV1AiModelsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listAvailableModelsApiV1AiModelsGet(
    showAll?: boolean,
    includeSql?: boolean,
    discoverOllama?: boolean,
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
      'show_all',
      showAll,
      QueryParamStyle.Form,
      true,
    );
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'include_sql',
      includeSql,
      QueryParamStyle.Form,
      true,
    );
    localVarQueryParameters = this.addToHttpParams(
      localVarQueryParameters,
      'discover_ollama',
      discoverOllama,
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
    const localVarPath = `/api/v1/ai/models`;

    return this.executeRequest<ModelInfo[]>(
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
   * Verify Model Connection
   * Verifies connection validity and optional 1-token smoke inference for a specific LLM model or provider.  Args:     request (LlmConnectionTestRequest): Provider and model verification parameters.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     LlmProviderHealthResponse: Detailed connection status, latency, and remediation guidance.
   * @endpoint post /api/v1/ai/models/verify
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `verifyModelConnectionApiV1AiModelsVerifyPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public verifyModelConnectionApiV1AiModelsVerifyPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<LlmProviderHealthResponse>;
  /**
   * Verify Model Connection
   * Verifies connection validity and optional 1-token smoke inference for a specific LLM model or provider.  Args:     request (LlmConnectionTestRequest): Provider and model verification parameters.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     LlmProviderHealthResponse: Detailed connection status, latency, and remediation guidance.
   * @endpoint post /api/v1/ai/models/verify
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `verifyModelConnectionApiV1AiModelsVerifyPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public verifyModelConnectionApiV1AiModelsVerifyPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<LlmProviderHealthResponse>>;
  /**
   * Verify Model Connection
   * Verifies connection validity and optional 1-token smoke inference for a specific LLM model or provider.  Args:     request (LlmConnectionTestRequest): Provider and model verification parameters.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     LlmProviderHealthResponse: Detailed connection status, latency, and remediation guidance.
   * @endpoint post /api/v1/ai/models/verify
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `verifyModelConnectionApiV1AiModelsVerifyPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public verifyModelConnectionApiV1AiModelsVerifyPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<LlmProviderHealthResponse>>;
  /**
   * Verify Model Connection
   * Verifies connection validity and optional 1-token smoke inference for a specific LLM model or provider.  Args:     request (LlmConnectionTestRequest): Provider and model verification parameters.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     LlmProviderHealthResponse: Detailed connection status, latency, and remediation guidance.
   * @endpoint post /api/v1/ai/models/verify
   * @param llmConnectionTestRequest OpenAPI request argument `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to `verifyModelConnectionApiV1AiModelsVerifyPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public verifyModelConnectionApiV1AiModelsVerifyPost(
    llmConnectionTestRequest: LlmConnectionTestRequest,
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
    const localVarPath = `/api/v1/ai/models/verify`;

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
   * Vote Experiment Candidate
   * Records a user vote and optional execution telemetry for an Arena &#x60;ModelCandidate&#x60;.  Args:     experiment_id (UUID): Target experiment UUID.     candidate_id (UUID): Winning candidate UUID.     payload (FeedbackUpdate): Selection flag and optional execution telemetry.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     ExperimentResponse: Updated experiment state with selected candidate reflected.
   * @endpoint post /api/v1/ai/experiments/${this.configuration.encodeParam({name: "experimentId", value: experimentId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/candidates/${this.configuration.encodeParam({name: "candidateId", value: candidateId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param experimentId OpenAPI request argument `experimentId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param candidateId OpenAPI request argument `candidateId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param feedbackUpdate OpenAPI request argument `feedbackUpdate` (`FeedbackUpdate`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(
    experimentId: string,
    candidateId: string,
    feedbackUpdate: FeedbackUpdate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ExperimentResponse>;
  /**
   * Vote Experiment Candidate
   * Records a user vote and optional execution telemetry for an Arena &#x60;ModelCandidate&#x60;.  Args:     experiment_id (UUID): Target experiment UUID.     candidate_id (UUID): Winning candidate UUID.     payload (FeedbackUpdate): Selection flag and optional execution telemetry.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     ExperimentResponse: Updated experiment state with selected candidate reflected.
   * @endpoint post /api/v1/ai/experiments/${this.configuration.encodeParam({name: "experimentId", value: experimentId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/candidates/${this.configuration.encodeParam({name: "candidateId", value: candidateId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param experimentId OpenAPI request argument `experimentId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param candidateId OpenAPI request argument `candidateId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param feedbackUpdate OpenAPI request argument `feedbackUpdate` (`FeedbackUpdate`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(
    experimentId: string,
    candidateId: string,
    feedbackUpdate: FeedbackUpdate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ExperimentResponse>>;
  /**
   * Vote Experiment Candidate
   * Records a user vote and optional execution telemetry for an Arena &#x60;ModelCandidate&#x60;.  Args:     experiment_id (UUID): Target experiment UUID.     candidate_id (UUID): Winning candidate UUID.     payload (FeedbackUpdate): Selection flag and optional execution telemetry.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     ExperimentResponse: Updated experiment state with selected candidate reflected.
   * @endpoint post /api/v1/ai/experiments/${this.configuration.encodeParam({name: "experimentId", value: experimentId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/candidates/${this.configuration.encodeParam({name: "candidateId", value: candidateId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param experimentId OpenAPI request argument `experimentId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param candidateId OpenAPI request argument `candidateId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param feedbackUpdate OpenAPI request argument `feedbackUpdate` (`FeedbackUpdate`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(
    experimentId: string,
    candidateId: string,
    feedbackUpdate: FeedbackUpdate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ExperimentResponse>>;
  /**
   * Vote Experiment Candidate
   * Records a user vote and optional execution telemetry for an Arena &#x60;ModelCandidate&#x60;.  Args:     experiment_id (UUID): Target experiment UUID.     candidate_id (UUID): Winning candidate UUID.     payload (FeedbackUpdate): Selection flag and optional execution telemetry.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     ExperimentResponse: Updated experiment state with selected candidate reflected.
   * @endpoint post /api/v1/ai/experiments/${this.configuration.encodeParam({name: "experimentId", value: experimentId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/candidates/${this.configuration.encodeParam({name: "candidateId", value: candidateId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param experimentId OpenAPI request argument `experimentId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param candidateId OpenAPI request argument `candidateId` (`string`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param feedbackUpdate OpenAPI request argument `feedbackUpdate` (`FeedbackUpdate`) passed to `voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(
    experimentId: string,
    candidateId: string,
    feedbackUpdate: FeedbackUpdate,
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
    const localVarPath = `/api/v1/ai/experiments/${this.configuration.encodeParam({ name: 'experimentId', value: experimentId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/candidates/${this.configuration.encodeParam({ name: 'candidateId', value: candidateId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/vote`;

    return this.executeRequest<ExperimentResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: feedbackUpdate,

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
