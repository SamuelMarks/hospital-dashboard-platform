/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BenchmarkProgressUpdateRequest } from '../model/benchmark-progress-update-request';
import { BenchmarkScenarioSchema } from '../model/benchmark-scenario-schema';
import { BenchmarkTelemetryStateDict } from '../model/benchmark-telemetry-state-dict';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `BenchmarksService`.
 */
@Service()
export class BenchmarksService extends BaseService {
  /**
   * Get Optimization Benchmarks
   * Returns the gold-standard Hospital Operations Optimization benchmarks across  Use Case 1 (&#x60;service_unit&#x60;), Use Case 2 (&#x60;surgical_scheduling&#x60;), and Use Case 3 (&#x60;staffing_optimization&#x60;).  Returns:     list[BenchmarkScenarioSchema]: Parsed optimization benchmark scenario items.
   * @endpoint get /api/v1/benchmarks/optimization
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getOptimizationBenchmarksApiV1BenchmarksOptimizationGet(
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<BenchmarkScenarioSchema[]>;
  /**
   * Get Optimization Benchmarks
   * Returns the gold-standard Hospital Operations Optimization benchmarks across  Use Case 1 (&#x60;service_unit&#x60;), Use Case 2 (&#x60;surgical_scheduling&#x60;), and Use Case 3 (&#x60;staffing_optimization&#x60;).  Returns:     list[BenchmarkScenarioSchema]: Parsed optimization benchmark scenario items.
   * @endpoint get /api/v1/benchmarks/optimization
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getOptimizationBenchmarksApiV1BenchmarksOptimizationGet(
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<BenchmarkScenarioSchema[]>>;
  /**
   * Get Optimization Benchmarks
   * Returns the gold-standard Hospital Operations Optimization benchmarks across  Use Case 1 (&#x60;service_unit&#x60;), Use Case 2 (&#x60;surgical_scheduling&#x60;), and Use Case 3 (&#x60;staffing_optimization&#x60;).  Returns:     list[BenchmarkScenarioSchema]: Parsed optimization benchmark scenario items.
   * @endpoint get /api/v1/benchmarks/optimization
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getOptimizationBenchmarksApiV1BenchmarksOptimizationGet(
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<BenchmarkScenarioSchema[]>>;
  /**
   * Get Optimization Benchmarks
   * Returns the gold-standard Hospital Operations Optimization benchmarks across  Use Case 1 (&#x60;service_unit&#x60;), Use Case 2 (&#x60;surgical_scheduling&#x60;), and Use Case 3 (&#x60;staffing_optimization&#x60;).  Returns:     list[BenchmarkScenarioSchema]: Parsed optimization benchmark scenario items.
   * @endpoint get /api/v1/benchmarks/optimization
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getOptimizationBenchmarksApiV1BenchmarksOptimizationGet(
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
      [],
      false,
    );
    const localVarPath = `/api/v1/benchmarks/optimization`;

    return this.executeRequest<BenchmarkScenarioSchema[]>(
      this.httpClient,
      'get',
      `${this.configuration.basePath}${localVarPath}`,
      {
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
   * Get Sql Benchmarks
   * Returns the gold standard text-to-SQL benchmarks.  Returns:     list[BenchmarkScenarioSchema]: Parsed benchmark list from benchmark_gold.json.
   * @endpoint get /api/v1/benchmarks/sql
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getSqlBenchmarksApiV1BenchmarksSqlGet(
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<BenchmarkScenarioSchema[]>;
  /**
   * Get Sql Benchmarks
   * Returns the gold standard text-to-SQL benchmarks.  Returns:     list[BenchmarkScenarioSchema]: Parsed benchmark list from benchmark_gold.json.
   * @endpoint get /api/v1/benchmarks/sql
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getSqlBenchmarksApiV1BenchmarksSqlGet(
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<BenchmarkScenarioSchema[]>>;
  /**
   * Get Sql Benchmarks
   * Returns the gold standard text-to-SQL benchmarks.  Returns:     list[BenchmarkScenarioSchema]: Parsed benchmark list from benchmark_gold.json.
   * @endpoint get /api/v1/benchmarks/sql
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getSqlBenchmarksApiV1BenchmarksSqlGet(
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<BenchmarkScenarioSchema[]>>;
  /**
   * Get Sql Benchmarks
   * Returns the gold standard text-to-SQL benchmarks.  Returns:     list[BenchmarkScenarioSchema]: Parsed benchmark list from benchmark_gold.json.
   * @endpoint get /api/v1/benchmarks/sql
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getSqlBenchmarksApiV1BenchmarksSqlGet(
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
      [],
      false,
    );
    const localVarPath = `/api/v1/benchmarks/sql`;

    return this.executeRequest<BenchmarkScenarioSchema[]>(
      this.httpClient,
      'get',
      `${this.configuration.basePath}${localVarPath}`,
      {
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
   * Post Benchmark Progress
   * Updates the benchmark progress telemetry state (Admin only).  Args:     payload (BenchmarkProgressUpdateRequest): Telemetry progress fields.     current_user (User): Authenticated administrator.  Returns:     BenchmarkTelemetryStateDict: Updated telemetry state snapshot.
   * @endpoint post /api/v1/benchmarks/progress
   * @param benchmarkProgressUpdateRequest OpenAPI request argument `benchmarkProgressUpdateRequest` (`BenchmarkProgressUpdateRequest`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public postBenchmarkProgressApiV1BenchmarksProgressPost(
    benchmarkProgressUpdateRequest: BenchmarkProgressUpdateRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<BenchmarkTelemetryStateDict>;
  /**
   * Post Benchmark Progress
   * Updates the benchmark progress telemetry state (Admin only).  Args:     payload (BenchmarkProgressUpdateRequest): Telemetry progress fields.     current_user (User): Authenticated administrator.  Returns:     BenchmarkTelemetryStateDict: Updated telemetry state snapshot.
   * @endpoint post /api/v1/benchmarks/progress
   * @param benchmarkProgressUpdateRequest OpenAPI request argument `benchmarkProgressUpdateRequest` (`BenchmarkProgressUpdateRequest`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public postBenchmarkProgressApiV1BenchmarksProgressPost(
    benchmarkProgressUpdateRequest: BenchmarkProgressUpdateRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<BenchmarkTelemetryStateDict>>;
  /**
   * Post Benchmark Progress
   * Updates the benchmark progress telemetry state (Admin only).  Args:     payload (BenchmarkProgressUpdateRequest): Telemetry progress fields.     current_user (User): Authenticated administrator.  Returns:     BenchmarkTelemetryStateDict: Updated telemetry state snapshot.
   * @endpoint post /api/v1/benchmarks/progress
   * @param benchmarkProgressUpdateRequest OpenAPI request argument `benchmarkProgressUpdateRequest` (`BenchmarkProgressUpdateRequest`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public postBenchmarkProgressApiV1BenchmarksProgressPost(
    benchmarkProgressUpdateRequest: BenchmarkProgressUpdateRequest,
    token?: string,
    acceptLanguage?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<BenchmarkTelemetryStateDict>>;
  /**
   * Post Benchmark Progress
   * Updates the benchmark progress telemetry state (Admin only).  Args:     payload (BenchmarkProgressUpdateRequest): Telemetry progress fields.     current_user (User): Authenticated administrator.  Returns:     BenchmarkTelemetryStateDict: Updated telemetry state snapshot.
   * @endpoint post /api/v1/benchmarks/progress
   * @param benchmarkProgressUpdateRequest OpenAPI request argument `benchmarkProgressUpdateRequest` (`BenchmarkProgressUpdateRequest`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param acceptLanguage OpenAPI request argument `acceptLanguage` (`string`) passed to `postBenchmarkProgressApiV1BenchmarksProgressPost`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public postBenchmarkProgressApiV1BenchmarksProgressPost(
    benchmarkProgressUpdateRequest: BenchmarkProgressUpdateRequest,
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
    const localVarPath = `/api/v1/benchmarks/progress`;

    return this.executeRequest<BenchmarkTelemetryStateDict>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: benchmarkProgressUpdateRequest,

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
   * Stream Benchmark Progress
   * Server-Sent Events (SSE) endpoint providing real-time telemetry on active benchmark runs.  Args:     poll_interval_seconds (float): Optional delay after emitting a telemetry frame.  Returns:     StreamingResponse: SSE stream emitting live benchmark progress events.
   * @endpoint get /api/v1/benchmarks/progress
   * @param pollIntervalSeconds OpenAPI request argument `pollIntervalSeconds` (`number`) passed to `streamBenchmarkProgressApiV1BenchmarksProgressGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public streamBenchmarkProgressApiV1BenchmarksProgressGet(
    pollIntervalSeconds?: number,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<unknown>;
  /**
   * Stream Benchmark Progress
   * Server-Sent Events (SSE) endpoint providing real-time telemetry on active benchmark runs.  Args:     poll_interval_seconds (float): Optional delay after emitting a telemetry frame.  Returns:     StreamingResponse: SSE stream emitting live benchmark progress events.
   * @endpoint get /api/v1/benchmarks/progress
   * @param pollIntervalSeconds OpenAPI request argument `pollIntervalSeconds` (`number`) passed to `streamBenchmarkProgressApiV1BenchmarksProgressGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public streamBenchmarkProgressApiV1BenchmarksProgressGet(
    pollIntervalSeconds?: number,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<unknown>>;
  /**
   * Stream Benchmark Progress
   * Server-Sent Events (SSE) endpoint providing real-time telemetry on active benchmark runs.  Args:     poll_interval_seconds (float): Optional delay after emitting a telemetry frame.  Returns:     StreamingResponse: SSE stream emitting live benchmark progress events.
   * @endpoint get /api/v1/benchmarks/progress
   * @param pollIntervalSeconds OpenAPI request argument `pollIntervalSeconds` (`number`) passed to `streamBenchmarkProgressApiV1BenchmarksProgressGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public streamBenchmarkProgressApiV1BenchmarksProgressGet(
    pollIntervalSeconds?: number,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<unknown>>;
  /**
   * Stream Benchmark Progress
   * Server-Sent Events (SSE) endpoint providing real-time telemetry on active benchmark runs.  Args:     poll_interval_seconds (float): Optional delay after emitting a telemetry frame.  Returns:     StreamingResponse: SSE stream emitting live benchmark progress events.
   * @endpoint get /api/v1/benchmarks/progress
   * @param pollIntervalSeconds OpenAPI request argument `pollIntervalSeconds` (`number`) passed to `streamBenchmarkProgressApiV1BenchmarksProgressGet`.
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public streamBenchmarkProgressApiV1BenchmarksProgressGet(
    pollIntervalSeconds?: number,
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
      'poll_interval_seconds',
      pollIntervalSeconds,
      QueryParamStyle.Form,
      true,
    );
    const localVarHttpHeaderAcceptSelected: string | undefined =
      options?.httpHeaderAccept ?? this.configuration.selectHeaderAccept(['application/json']);
    let localVarHeaders = this.defaultHeaders;
    localVarHeaders = this.setAcceptAndContentTypeHeaders(
      localVarHeaders,
      localVarHttpHeaderAcceptSelected,
      [],
      false,
    );
    const localVarPath = `/api/v1/benchmarks/progress`;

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
}
