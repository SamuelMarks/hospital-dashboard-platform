/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CustomCensusCalibrationResponse } from '../model/custom-census-calibration-response';
import { CustomCensusUploadRequest } from '../model/custom-census-upload-request';
import { FederatedAggregationRequest } from '../model/federated-aggregation-request';
import { FederatedAggregationResponse } from '../model/federated-aggregation-response';
import { InstitutionProfileSchema } from '../model/institution-profile-schema';
import { ModelComparisonReportResponse } from '../model/model-comparison-report-response';
import { ModelCompendiumEntrySchema } from '../model/model-compendium-entry-schema';
import { OptimizationEvaluationSummaryResponse } from '../model/optimization-evaluation-summary-response';
import { OptimizationIterationRequest } from '../model/optimization-iteration-request';
import { OptimizationIterationResponse } from '../model/optimization-iteration-response';
import { OptimizationSessionCreate } from '../model/optimization-session-create';
import { OptimizationSessionResponse } from '../model/optimization-session-response';
import { OptimizationSolutionPayload } from '../model/optimization-solution-payload';
import { OptimizationSolveRequest } from '../model/optimization-solve-request';
import { OptimizationSurveyCreate } from '../model/optimization-survey-create';
import { OptimizationSurveyResponse } from '../model/optimization-survey-response';
import { QuickActionDefinitionSchema } from '../model/quick-action-definition-schema';
import { QuickActionExecutionRequest } from '../model/quick-action-execution-request';
import { QuickActionExecutionResponse } from '../model/quick-action-execution-response';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `OptimizationService`.
 */
@Service()
export class OptimizationService extends BaseService {
  /**
   * Create Optimization Session
   * Creates a new iterative Hospital Optimization session for Use Case 1, 2, or 3.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     payload (OptimizationSessionCreate): Session creation parameters.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Created session state with initial MPAX baseline solution.
   * @endpoint post /api/v1/optimization/sessions
   * @param optimizationSessionCreate OpenAPI request argument `optimizationSessionCreate` (`OptimizationSessionCreate`) passed to `createOptimizationSessionApiV1OptimizationSessionsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public createOptimizationSessionApiV1OptimizationSessionsPost(
    optimizationSessionCreate: OptimizationSessionCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<OptimizationSessionResponse>;
  /**
   * Create Optimization Session
   * Creates a new iterative Hospital Optimization session for Use Case 1, 2, or 3.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     payload (OptimizationSessionCreate): Session creation parameters.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Created session state with initial MPAX baseline solution.
   * @endpoint post /api/v1/optimization/sessions
   * @param optimizationSessionCreate OpenAPI request argument `optimizationSessionCreate` (`OptimizationSessionCreate`) passed to `createOptimizationSessionApiV1OptimizationSessionsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public createOptimizationSessionApiV1OptimizationSessionsPost(
    optimizationSessionCreate: OptimizationSessionCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<OptimizationSessionResponse>>;
  /**
   * Create Optimization Session
   * Creates a new iterative Hospital Optimization session for Use Case 1, 2, or 3.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     payload (OptimizationSessionCreate): Session creation parameters.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Created session state with initial MPAX baseline solution.
   * @endpoint post /api/v1/optimization/sessions
   * @param optimizationSessionCreate OpenAPI request argument `optimizationSessionCreate` (`OptimizationSessionCreate`) passed to `createOptimizationSessionApiV1OptimizationSessionsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public createOptimizationSessionApiV1OptimizationSessionsPost(
    optimizationSessionCreate: OptimizationSessionCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<OptimizationSessionResponse>>;
  /**
   * Create Optimization Session
   * Creates a new iterative Hospital Optimization session for Use Case 1, 2, or 3.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     payload (OptimizationSessionCreate): Session creation parameters.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Created session state with initial MPAX baseline solution.
   * @endpoint post /api/v1/optimization/sessions
   * @param optimizationSessionCreate OpenAPI request argument `optimizationSessionCreate` (`OptimizationSessionCreate`) passed to `createOptimizationSessionApiV1OptimizationSessionsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public createOptimizationSessionApiV1OptimizationSessionsPost(
    optimizationSessionCreate: OptimizationSessionCreate,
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
    const localVarPath = `/api/v1/optimization/sessions`;

    return this.executeRequest<OptimizationSessionResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: optimizationSessionCreate,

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
   * Delete Optimization Session
   * Deletes an iterative Hospital Optimization session owned by the authenticated user.  Args:     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     dict[str, str]: Deletion confirmation dictionary.
   * @endpoint delete /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(
    sessionId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<Record<string, string | null>>;
  /**
   * Delete Optimization Session
   * Deletes an iterative Hospital Optimization session owned by the authenticated user.  Args:     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     dict[str, str]: Deletion confirmation dictionary.
   * @endpoint delete /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(
    sessionId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<Record<string, string | null>>>;
  /**
   * Delete Optimization Session
   * Deletes an iterative Hospital Optimization session owned by the authenticated user.  Args:     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     dict[str, str]: Deletion confirmation dictionary.
   * @endpoint delete /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(
    sessionId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<Record<string, string | null>>>;
  /**
   * Delete Optimization Session
   * Deletes an iterative Hospital Optimization session owned by the authenticated user.  Args:     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     dict[str, str]: Deletion confirmation dictionary.
   * @endpoint delete /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(
    sessionId: string,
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
    const localVarPath = `/api/v1/optimization/sessions/${this.configuration.encodeParam({ name: 'sessionId', value: sessionId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: undefined })}`;

    return this.executeRequest<Record<string, string | null>>(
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
   * Execute Optimization Quick Action
   * Executes a deterministic Quick Action (&#x60;patient_days_by_unit&#x60;, &#x60;patient_days_by_service&#x60;,  &#x60;combined_analysis&#x60;, &#x60;summary_statistics&#x60;, &#x60;optimize_service_units&#x60;, &#x60;smooth_surgical_schedule&#x60;, or &#x60;optimize_nurse_staffing&#x60;).  Args:     action_id (str): Quick Action identifier.     request (QuickActionExecutionRequest): Institution and use-case request parameters.     current_user (User): Authenticated hospital user.  Returns:     QuickActionExecutionResponse: Tabular rows and optional solved MPAX payload.
   * @endpoint post /api/v1/optimization/quick-actions/${this.configuration.encodeParam({name: "actionId", value: actionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param actionId OpenAPI request argument `actionId` (`string`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param quickActionExecutionRequest OpenAPI request argument `quickActionExecutionRequest` (`QuickActionExecutionRequest`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(
    actionId: string,
    quickActionExecutionRequest: QuickActionExecutionRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<QuickActionExecutionResponse>;
  /**
   * Execute Optimization Quick Action
   * Executes a deterministic Quick Action (&#x60;patient_days_by_unit&#x60;, &#x60;patient_days_by_service&#x60;,  &#x60;combined_analysis&#x60;, &#x60;summary_statistics&#x60;, &#x60;optimize_service_units&#x60;, &#x60;smooth_surgical_schedule&#x60;, or &#x60;optimize_nurse_staffing&#x60;).  Args:     action_id (str): Quick Action identifier.     request (QuickActionExecutionRequest): Institution and use-case request parameters.     current_user (User): Authenticated hospital user.  Returns:     QuickActionExecutionResponse: Tabular rows and optional solved MPAX payload.
   * @endpoint post /api/v1/optimization/quick-actions/${this.configuration.encodeParam({name: "actionId", value: actionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param actionId OpenAPI request argument `actionId` (`string`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param quickActionExecutionRequest OpenAPI request argument `quickActionExecutionRequest` (`QuickActionExecutionRequest`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(
    actionId: string,
    quickActionExecutionRequest: QuickActionExecutionRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<QuickActionExecutionResponse>>;
  /**
   * Execute Optimization Quick Action
   * Executes a deterministic Quick Action (&#x60;patient_days_by_unit&#x60;, &#x60;patient_days_by_service&#x60;,  &#x60;combined_analysis&#x60;, &#x60;summary_statistics&#x60;, &#x60;optimize_service_units&#x60;, &#x60;smooth_surgical_schedule&#x60;, or &#x60;optimize_nurse_staffing&#x60;).  Args:     action_id (str): Quick Action identifier.     request (QuickActionExecutionRequest): Institution and use-case request parameters.     current_user (User): Authenticated hospital user.  Returns:     QuickActionExecutionResponse: Tabular rows and optional solved MPAX payload.
   * @endpoint post /api/v1/optimization/quick-actions/${this.configuration.encodeParam({name: "actionId", value: actionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param actionId OpenAPI request argument `actionId` (`string`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param quickActionExecutionRequest OpenAPI request argument `quickActionExecutionRequest` (`QuickActionExecutionRequest`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(
    actionId: string,
    quickActionExecutionRequest: QuickActionExecutionRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<QuickActionExecutionResponse>>;
  /**
   * Execute Optimization Quick Action
   * Executes a deterministic Quick Action (&#x60;patient_days_by_unit&#x60;, &#x60;patient_days_by_service&#x60;,  &#x60;combined_analysis&#x60;, &#x60;summary_statistics&#x60;, &#x60;optimize_service_units&#x60;, &#x60;smooth_surgical_schedule&#x60;, or &#x60;optimize_nurse_staffing&#x60;).  Args:     action_id (str): Quick Action identifier.     request (QuickActionExecutionRequest): Institution and use-case request parameters.     current_user (User): Authenticated hospital user.  Returns:     QuickActionExecutionResponse: Tabular rows and optional solved MPAX payload.
   * @endpoint post /api/v1/optimization/quick-actions/${this.configuration.encodeParam({name: "actionId", value: actionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param actionId OpenAPI request argument `actionId` (`string`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param quickActionExecutionRequest OpenAPI request argument `quickActionExecutionRequest` (`QuickActionExecutionRequest`) passed to `executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(
    actionId: string,
    quickActionExecutionRequest: QuickActionExecutionRequest,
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
    const localVarPath = `/api/v1/optimization/quick-actions/${this.configuration.encodeParam({ name: 'actionId', value: actionId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: undefined })}`;

    return this.executeRequest<QuickActionExecutionResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: quickActionExecutionRequest,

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
   * Get Federated Learning Status
   * Returns the default privacy-preserving Federated Averaging + Differential Privacy status  across all enabled partner hospital institutions (&#x60;stanford_childrens&#x60;, &#x60;chop&#x60;, &#x60;mgh&#x60;, etc.).  Args:     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Consensus non-PHI LOS priors and seasonal multipliers.
   * @endpoint get /api/v1/optimization/federated/status
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<FederatedAggregationResponse>;
  /**
   * Get Federated Learning Status
   * Returns the default privacy-preserving Federated Averaging + Differential Privacy status  across all enabled partner hospital institutions (&#x60;stanford_childrens&#x60;, &#x60;chop&#x60;, &#x60;mgh&#x60;, etc.).  Args:     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Consensus non-PHI LOS priors and seasonal multipliers.
   * @endpoint get /api/v1/optimization/federated/status
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<FederatedAggregationResponse>>;
  /**
   * Get Federated Learning Status
   * Returns the default privacy-preserving Federated Averaging + Differential Privacy status  across all enabled partner hospital institutions (&#x60;stanford_childrens&#x60;, &#x60;chop&#x60;, &#x60;mgh&#x60;, etc.).  Args:     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Consensus non-PHI LOS priors and seasonal multipliers.
   * @endpoint get /api/v1/optimization/federated/status
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<FederatedAggregationResponse>>;
  /**
   * Get Federated Learning Status
   * Returns the default privacy-preserving Federated Averaging + Differential Privacy status  across all enabled partner hospital institutions (&#x60;stanford_childrens&#x60;, &#x60;chop&#x60;, &#x60;mgh&#x60;, etc.).  Args:     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Consensus non-PHI LOS priors and seasonal multipliers.
   * @endpoint get /api/v1/optimization/federated/status
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(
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
    const localVarPath = `/api/v1/optimization/federated/status`;

    return this.executeRequest<FederatedAggregationResponse>(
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
   * Get Optimization Evaluation Summary
   * Returns aggregated quantitative (DES Expert Baseline gap) and qualitative (User Survey)  evaluation metrics across all hospital optimization sessions.  Args:     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationEvaluationSummaryResponse: Aggregated quantitative and qualitative metrics.
   * @endpoint get /api/v1/optimization/surveys/summary
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<OptimizationEvaluationSummaryResponse>;
  /**
   * Get Optimization Evaluation Summary
   * Returns aggregated quantitative (DES Expert Baseline gap) and qualitative (User Survey)  evaluation metrics across all hospital optimization sessions.  Args:     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationEvaluationSummaryResponse: Aggregated quantitative and qualitative metrics.
   * @endpoint get /api/v1/optimization/surveys/summary
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<OptimizationEvaluationSummaryResponse>>;
  /**
   * Get Optimization Evaluation Summary
   * Returns aggregated quantitative (DES Expert Baseline gap) and qualitative (User Survey)  evaluation metrics across all hospital optimization sessions.  Args:     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationEvaluationSummaryResponse: Aggregated quantitative and qualitative metrics.
   * @endpoint get /api/v1/optimization/surveys/summary
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<OptimizationEvaluationSummaryResponse>>;
  /**
   * Get Optimization Evaluation Summary
   * Returns aggregated quantitative (DES Expert Baseline gap) and qualitative (User Survey)  evaluation metrics across all hospital optimization sessions.  Args:     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationEvaluationSummaryResponse: Aggregated quantitative and qualitative metrics.
   * @endpoint get /api/v1/optimization/surveys/summary
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(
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
    const localVarPath = `/api/v1/optimization/surveys/summary`;

    return this.executeRequest<OptimizationEvaluationSummaryResponse>(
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
   * Get Optimization Institutions
   * Lists all partner hospital institution profiles and their operational baseline parameters.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[InstitutionProfileSchema]: Partner hospital profiles.
   * @endpoint get /api/v1/optimization/institutions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<InstitutionProfileSchema[]>;
  /**
   * Get Optimization Institutions
   * Lists all partner hospital institution profiles and their operational baseline parameters.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[InstitutionProfileSchema]: Partner hospital profiles.
   * @endpoint get /api/v1/optimization/institutions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<InstitutionProfileSchema[]>>;
  /**
   * Get Optimization Institutions
   * Lists all partner hospital institution profiles and their operational baseline parameters.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[InstitutionProfileSchema]: Partner hospital profiles.
   * @endpoint get /api/v1/optimization/institutions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<InstitutionProfileSchema[]>>;
  /**
   * Get Optimization Institutions
   * Lists all partner hospital institution profiles and their operational baseline parameters.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[InstitutionProfileSchema]: Partner hospital profiles.
   * @endpoint get /api/v1/optimization/institutions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(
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
    const localVarPath = `/api/v1/optimization/institutions`;

    return this.executeRequest<InstitutionProfileSchema[]>(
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
   * Get Optimization Model Comparison
   * Returns the reproducible model compendium benchmark comparison (Out-of-the-Box vs.  JAX/MaxText/TPU Fine-Tuned LLMs and LiteRT ODML) and TFRC TPU operational footprint.  Args:     current_user (User): Authenticated hospital user.  Returns:     ModelComparisonReportResponse: Ranked model benchmark dataset for reproducible charts.
   * @endpoint get /api/v1/optimization/benchmarks/comparison
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ModelComparisonReportResponse>;
  /**
   * Get Optimization Model Comparison
   * Returns the reproducible model compendium benchmark comparison (Out-of-the-Box vs.  JAX/MaxText/TPU Fine-Tuned LLMs and LiteRT ODML) and TFRC TPU operational footprint.  Args:     current_user (User): Authenticated hospital user.  Returns:     ModelComparisonReportResponse: Ranked model benchmark dataset for reproducible charts.
   * @endpoint get /api/v1/optimization/benchmarks/comparison
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ModelComparisonReportResponse>>;
  /**
   * Get Optimization Model Comparison
   * Returns the reproducible model compendium benchmark comparison (Out-of-the-Box vs.  JAX/MaxText/TPU Fine-Tuned LLMs and LiteRT ODML) and TFRC TPU operational footprint.  Args:     current_user (User): Authenticated hospital user.  Returns:     ModelComparisonReportResponse: Ranked model benchmark dataset for reproducible charts.
   * @endpoint get /api/v1/optimization/benchmarks/comparison
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ModelComparisonReportResponse>>;
  /**
   * Get Optimization Model Comparison
   * Returns the reproducible model compendium benchmark comparison (Out-of-the-Box vs.  JAX/MaxText/TPU Fine-Tuned LLMs and LiteRT ODML) and TFRC TPU operational footprint.  Args:     current_user (User): Authenticated hospital user.  Returns:     ModelComparisonReportResponse: Ranked model benchmark dataset for reproducible charts.
   * @endpoint get /api/v1/optimization/benchmarks/comparison
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(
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
    const localVarPath = `/api/v1/optimization/benchmarks/comparison`;

    return this.executeRequest<ModelComparisonReportResponse>(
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
   * Get Optimization Model Compendium
   * Lists the compendium of out-of-the-box, JAX/TPU fine-tuned, and LiteRT on-device models.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[ModelCompendiumEntrySchema]: Supported LLM and LiteRT models.
   * @endpoint get /api/v1/optimization/models
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getOptimizationModelCompendiumApiV1OptimizationModelsGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ModelCompendiumEntrySchema[]>;
  /**
   * Get Optimization Model Compendium
   * Lists the compendium of out-of-the-box, JAX/TPU fine-tuned, and LiteRT on-device models.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[ModelCompendiumEntrySchema]: Supported LLM and LiteRT models.
   * @endpoint get /api/v1/optimization/models
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getOptimizationModelCompendiumApiV1OptimizationModelsGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ModelCompendiumEntrySchema[]>>;
  /**
   * Get Optimization Model Compendium
   * Lists the compendium of out-of-the-box, JAX/TPU fine-tuned, and LiteRT on-device models.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[ModelCompendiumEntrySchema]: Supported LLM and LiteRT models.
   * @endpoint get /api/v1/optimization/models
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getOptimizationModelCompendiumApiV1OptimizationModelsGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ModelCompendiumEntrySchema[]>>;
  /**
   * Get Optimization Model Compendium
   * Lists the compendium of out-of-the-box, JAX/TPU fine-tuned, and LiteRT on-device models.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[ModelCompendiumEntrySchema]: Supported LLM and LiteRT models.
   * @endpoint get /api/v1/optimization/models
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getOptimizationModelCompendiumApiV1OptimizationModelsGet(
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
    const localVarPath = `/api/v1/optimization/models`;

    return this.executeRequest<ModelCompendiumEntrySchema[]>(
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
   * Get Optimization Quick Actions
   * Lists localized Quick Action buttons available in the Hospital Optimization Workspace.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     current_user (User): Authenticated hospital user.     use_case (str | None): Optional optimization use case filter.  Returns:     list[QuickActionDefinitionSchema]: Localized Quick Action button definitions.
   * @endpoint get /api/v1/optimization/quick-actions
   * @param useCase Optional use case filter
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(
    useCase?: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<QuickActionDefinitionSchema[]>;
  /**
   * Get Optimization Quick Actions
   * Lists localized Quick Action buttons available in the Hospital Optimization Workspace.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     current_user (User): Authenticated hospital user.     use_case (str | None): Optional optimization use case filter.  Returns:     list[QuickActionDefinitionSchema]: Localized Quick Action button definitions.
   * @endpoint get /api/v1/optimization/quick-actions
   * @param useCase Optional use case filter
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(
    useCase?: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<QuickActionDefinitionSchema[]>>;
  /**
   * Get Optimization Quick Actions
   * Lists localized Quick Action buttons available in the Hospital Optimization Workspace.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     current_user (User): Authenticated hospital user.     use_case (str | None): Optional optimization use case filter.  Returns:     list[QuickActionDefinitionSchema]: Localized Quick Action button definitions.
   * @endpoint get /api/v1/optimization/quick-actions
   * @param useCase Optional use case filter
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(
    useCase?: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<QuickActionDefinitionSchema[]>>;
  /**
   * Get Optimization Quick Actions
   * Lists localized Quick Action buttons available in the Hospital Optimization Workspace.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     current_user (User): Authenticated hospital user.     use_case (str | None): Optional optimization use case filter.  Returns:     list[QuickActionDefinitionSchema]: Localized Quick Action button definitions.
   * @endpoint get /api/v1/optimization/quick-actions
   * @param useCase Optional use case filter
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(
    useCase?: string,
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
      'use_case',
      useCase,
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
    const localVarPath = `/api/v1/optimization/quick-actions`;

    return this.executeRequest<QuickActionDefinitionSchema[]>(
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
   * Get Optimization Session
   * Retrieves a specific Hospital Optimization session and its iteration history.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Session state and chronological iteration history.
   * @endpoint get /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `getOptimizationSessionApiV1OptimizationSessionsSessionIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(
    sessionId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<OptimizationSessionResponse>;
  /**
   * Get Optimization Session
   * Retrieves a specific Hospital Optimization session and its iteration history.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Session state and chronological iteration history.
   * @endpoint get /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `getOptimizationSessionApiV1OptimizationSessionsSessionIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(
    sessionId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<OptimizationSessionResponse>>;
  /**
   * Get Optimization Session
   * Retrieves a specific Hospital Optimization session and its iteration history.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Session state and chronological iteration history.
   * @endpoint get /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `getOptimizationSessionApiV1OptimizationSessionsSessionIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(
    sessionId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<OptimizationSessionResponse>>;
  /**
   * Get Optimization Session
   * Retrieves a specific Hospital Optimization session and its iteration history.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Session state and chronological iteration history.
   * @endpoint get /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `getOptimizationSessionApiV1OptimizationSessionsSessionIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(
    sessionId: string,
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
    const localVarPath = `/api/v1/optimization/sessions/${this.configuration.encodeParam({ name: 'sessionId', value: sessionId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: undefined })}`;

    return this.executeRequest<OptimizationSessionResponse>(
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
   * Iterate Optimization Session
   * Submits a natural-language prompt or constraint update to an active optimization session,  solves the updated JAX/MPAX model, and returns the clinical explanation + DES comparison.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target optimization session UUID string.     request (OptimizationIterationRequest): Conversational turn request.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationIterationResponse: Completed turn with updated MPAX solution and explanation.
   * @endpoint post /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}/iterate
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param optimizationIterationRequest OpenAPI request argument `optimizationIterationRequest` (`OptimizationIterationRequest`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(
    sessionId: string,
    optimizationIterationRequest: OptimizationIterationRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<OptimizationIterationResponse>;
  /**
   * Iterate Optimization Session
   * Submits a natural-language prompt or constraint update to an active optimization session,  solves the updated JAX/MPAX model, and returns the clinical explanation + DES comparison.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target optimization session UUID string.     request (OptimizationIterationRequest): Conversational turn request.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationIterationResponse: Completed turn with updated MPAX solution and explanation.
   * @endpoint post /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}/iterate
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param optimizationIterationRequest OpenAPI request argument `optimizationIterationRequest` (`OptimizationIterationRequest`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(
    sessionId: string,
    optimizationIterationRequest: OptimizationIterationRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<OptimizationIterationResponse>>;
  /**
   * Iterate Optimization Session
   * Submits a natural-language prompt or constraint update to an active optimization session,  solves the updated JAX/MPAX model, and returns the clinical explanation + DES comparison.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target optimization session UUID string.     request (OptimizationIterationRequest): Conversational turn request.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationIterationResponse: Completed turn with updated MPAX solution and explanation.
   * @endpoint post /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}/iterate
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param optimizationIterationRequest OpenAPI request argument `optimizationIterationRequest` (`OptimizationIterationRequest`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(
    sessionId: string,
    optimizationIterationRequest: OptimizationIterationRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<OptimizationIterationResponse>>;
  /**
   * Iterate Optimization Session
   * Submits a natural-language prompt or constraint update to an active optimization session,  solves the updated JAX/MPAX model, and returns the clinical explanation + DES comparison.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target optimization session UUID string.     request (OptimizationIterationRequest): Conversational turn request.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationIterationResponse: Completed turn with updated MPAX solution and explanation.
   * @endpoint post /api/v1/optimization/sessions/${this.configuration.encodeParam({name: "sessionId", value: sessionId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: undefined})}/iterate
   * @param sessionId OpenAPI request argument `sessionId` (`string`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param optimizationIterationRequest OpenAPI request argument `optimizationIterationRequest` (`OptimizationIterationRequest`) passed to `iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(
    sessionId: string,
    optimizationIterationRequest: OptimizationIterationRequest,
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
    const localVarPath = `/api/v1/optimization/sessions/${this.configuration.encodeParam({ name: 'sessionId', value: sessionId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: undefined })}/iterate`;

    return this.executeRequest<OptimizationIterationResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: optimizationIterationRequest,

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
   * List Optimization Sessions
   * Lists all iterative Hospital Optimization sessions owned by the authenticated user.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     list[OptimizationSessionResponse]: User\&#39;s optimization sessions.
   * @endpoint get /api/v1/optimization/sessions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listOptimizationSessionsApiV1OptimizationSessionsGet(
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<OptimizationSessionResponse[]>;
  /**
   * List Optimization Sessions
   * Lists all iterative Hospital Optimization sessions owned by the authenticated user.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     list[OptimizationSessionResponse]: User\&#39;s optimization sessions.
   * @endpoint get /api/v1/optimization/sessions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listOptimizationSessionsApiV1OptimizationSessionsGet(
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<OptimizationSessionResponse[]>>;
  /**
   * List Optimization Sessions
   * Lists all iterative Hospital Optimization sessions owned by the authenticated user.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     list[OptimizationSessionResponse]: User\&#39;s optimization sessions.
   * @endpoint get /api/v1/optimization/sessions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listOptimizationSessionsApiV1OptimizationSessionsGet(
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<OptimizationSessionResponse[]>>;
  /**
   * List Optimization Sessions
   * Lists all iterative Hospital Optimization sessions owned by the authenticated user.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     list[OptimizationSessionResponse]: User\&#39;s optimization sessions.
   * @endpoint get /api/v1/optimization/sessions
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listOptimizationSessionsApiV1OptimizationSessionsGet(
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
    const localVarPath = `/api/v1/optimization/sessions`;

    return this.executeRequest<OptimizationSessionResponse[]>(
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
   * Run Federated Learning Round
   * Executes a parameterized privacy-preserving Federated Learning + Differential Privacy round.  Args:     request (FederatedAggregationRequest): Participating institution IDs and DP &#x60;(epsilon, delta)&#x60; parameters.     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Privacy-preserving consensus priors and node diagnostics.
   * @endpoint post /api/v1/optimization/federated/aggregate
   * @param federatedAggregationRequest OpenAPI request argument `federatedAggregationRequest` (`FederatedAggregationRequest`) passed to `runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(
    federatedAggregationRequest: FederatedAggregationRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<FederatedAggregationResponse>;
  /**
   * Run Federated Learning Round
   * Executes a parameterized privacy-preserving Federated Learning + Differential Privacy round.  Args:     request (FederatedAggregationRequest): Participating institution IDs and DP &#x60;(epsilon, delta)&#x60; parameters.     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Privacy-preserving consensus priors and node diagnostics.
   * @endpoint post /api/v1/optimization/federated/aggregate
   * @param federatedAggregationRequest OpenAPI request argument `federatedAggregationRequest` (`FederatedAggregationRequest`) passed to `runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(
    federatedAggregationRequest: FederatedAggregationRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<FederatedAggregationResponse>>;
  /**
   * Run Federated Learning Round
   * Executes a parameterized privacy-preserving Federated Learning + Differential Privacy round.  Args:     request (FederatedAggregationRequest): Participating institution IDs and DP &#x60;(epsilon, delta)&#x60; parameters.     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Privacy-preserving consensus priors and node diagnostics.
   * @endpoint post /api/v1/optimization/federated/aggregate
   * @param federatedAggregationRequest OpenAPI request argument `federatedAggregationRequest` (`FederatedAggregationRequest`) passed to `runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(
    federatedAggregationRequest: FederatedAggregationRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<FederatedAggregationResponse>>;
  /**
   * Run Federated Learning Round
   * Executes a parameterized privacy-preserving Federated Learning + Differential Privacy round.  Args:     request (FederatedAggregationRequest): Participating institution IDs and DP &#x60;(epsilon, delta)&#x60; parameters.     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Privacy-preserving consensus priors and node diagnostics.
   * @endpoint post /api/v1/optimization/federated/aggregate
   * @param federatedAggregationRequest OpenAPI request argument `federatedAggregationRequest` (`FederatedAggregationRequest`) passed to `runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(
    federatedAggregationRequest: FederatedAggregationRequest,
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
    const localVarPath = `/api/v1/optimization/federated/aggregate`;

    return this.executeRequest<FederatedAggregationResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: federatedAggregationRequest,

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
   * Solve Optimization Stateless
   * Solves Use Case 1, Use Case 2, or Use Case 3 statelessly in JAX/MPAX and evaluates  against the JAX Discrete Event Simulation (DES) expert baseline.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     request (OptimizationSolveRequest): Stateless optimization solve payload.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSolutionPayload: Solved assignments/schedule and DES baseline metrics.
   * @endpoint post /api/v1/optimization/solve
   * @param optimizationSolveRequest OpenAPI request argument `optimizationSolveRequest` (`OptimizationSolveRequest`) passed to `solveOptimizationStatelessApiV1OptimizationSolvePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public solveOptimizationStatelessApiV1OptimizationSolvePost(
    optimizationSolveRequest: OptimizationSolveRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<OptimizationSolutionPayload>;
  /**
   * Solve Optimization Stateless
   * Solves Use Case 1, Use Case 2, or Use Case 3 statelessly in JAX/MPAX and evaluates  against the JAX Discrete Event Simulation (DES) expert baseline.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     request (OptimizationSolveRequest): Stateless optimization solve payload.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSolutionPayload: Solved assignments/schedule and DES baseline metrics.
   * @endpoint post /api/v1/optimization/solve
   * @param optimizationSolveRequest OpenAPI request argument `optimizationSolveRequest` (`OptimizationSolveRequest`) passed to `solveOptimizationStatelessApiV1OptimizationSolvePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public solveOptimizationStatelessApiV1OptimizationSolvePost(
    optimizationSolveRequest: OptimizationSolveRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<OptimizationSolutionPayload>>;
  /**
   * Solve Optimization Stateless
   * Solves Use Case 1, Use Case 2, or Use Case 3 statelessly in JAX/MPAX and evaluates  against the JAX Discrete Event Simulation (DES) expert baseline.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     request (OptimizationSolveRequest): Stateless optimization solve payload.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSolutionPayload: Solved assignments/schedule and DES baseline metrics.
   * @endpoint post /api/v1/optimization/solve
   * @param optimizationSolveRequest OpenAPI request argument `optimizationSolveRequest` (`OptimizationSolveRequest`) passed to `solveOptimizationStatelessApiV1OptimizationSolvePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public solveOptimizationStatelessApiV1OptimizationSolvePost(
    optimizationSolveRequest: OptimizationSolveRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<OptimizationSolutionPayload>>;
  /**
   * Solve Optimization Stateless
   * Solves Use Case 1, Use Case 2, or Use Case 3 statelessly in JAX/MPAX and evaluates  against the JAX Discrete Event Simulation (DES) expert baseline.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     request (OptimizationSolveRequest): Stateless optimization solve payload.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSolutionPayload: Solved assignments/schedule and DES baseline metrics.
   * @endpoint post /api/v1/optimization/solve
   * @param optimizationSolveRequest OpenAPI request argument `optimizationSolveRequest` (`OptimizationSolveRequest`) passed to `solveOptimizationStatelessApiV1OptimizationSolvePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public solveOptimizationStatelessApiV1OptimizationSolvePost(
    optimizationSolveRequest: OptimizationSolveRequest,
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
    const localVarPath = `/api/v1/optimization/solve`;

    return this.executeRequest<OptimizationSolutionPayload>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: optimizationSolveRequest,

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
   * Submit Optimization Survey
   * Submits a qualitative and quantitative UX evaluation survey comparing the self-service  LLM-MPAX workflow against (A) the manual graduate-student email loop and (B) other hospital tech.  Args:     payload (OptimizationSurveyCreate): Survey submission payload.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSurveyResponse: Persisted survey record.
   * @endpoint post /api/v1/optimization/surveys
   * @param optimizationSurveyCreate OpenAPI request argument `optimizationSurveyCreate` (`OptimizationSurveyCreate`) passed to `submitOptimizationSurveyApiV1OptimizationSurveysPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public submitOptimizationSurveyApiV1OptimizationSurveysPost(
    optimizationSurveyCreate: OptimizationSurveyCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<OptimizationSurveyResponse>;
  /**
   * Submit Optimization Survey
   * Submits a qualitative and quantitative UX evaluation survey comparing the self-service  LLM-MPAX workflow against (A) the manual graduate-student email loop and (B) other hospital tech.  Args:     payload (OptimizationSurveyCreate): Survey submission payload.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSurveyResponse: Persisted survey record.
   * @endpoint post /api/v1/optimization/surveys
   * @param optimizationSurveyCreate OpenAPI request argument `optimizationSurveyCreate` (`OptimizationSurveyCreate`) passed to `submitOptimizationSurveyApiV1OptimizationSurveysPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public submitOptimizationSurveyApiV1OptimizationSurveysPost(
    optimizationSurveyCreate: OptimizationSurveyCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<OptimizationSurveyResponse>>;
  /**
   * Submit Optimization Survey
   * Submits a qualitative and quantitative UX evaluation survey comparing the self-service  LLM-MPAX workflow against (A) the manual graduate-student email loop and (B) other hospital tech.  Args:     payload (OptimizationSurveyCreate): Survey submission payload.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSurveyResponse: Persisted survey record.
   * @endpoint post /api/v1/optimization/surveys
   * @param optimizationSurveyCreate OpenAPI request argument `optimizationSurveyCreate` (`OptimizationSurveyCreate`) passed to `submitOptimizationSurveyApiV1OptimizationSurveysPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public submitOptimizationSurveyApiV1OptimizationSurveysPost(
    optimizationSurveyCreate: OptimizationSurveyCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<OptimizationSurveyResponse>>;
  /**
   * Submit Optimization Survey
   * Submits a qualitative and quantitative UX evaluation survey comparing the self-service  LLM-MPAX workflow against (A) the manual graduate-student email loop and (B) other hospital tech.  Args:     payload (OptimizationSurveyCreate): Survey submission payload.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSurveyResponse: Persisted survey record.
   * @endpoint post /api/v1/optimization/surveys
   * @param optimizationSurveyCreate OpenAPI request argument `optimizationSurveyCreate` (`OptimizationSurveyCreate`) passed to `submitOptimizationSurveyApiV1OptimizationSurveysPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public submitOptimizationSurveyApiV1OptimizationSurveysPost(
    optimizationSurveyCreate: OptimizationSurveyCreate,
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
    const localVarPath = `/api/v1/optimization/surveys`;

    return this.executeRequest<OptimizationSurveyResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: optimizationSurveyCreate,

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
   * Upload And Solve Custom Census
   * Screens a custom non-PHI hospital census CSV or row upload, calibrates local operational  parameters, estimates annual TPU discrete data points, and solves Use Case 1 in JAX/MPAX.  Args:     request (CustomCensusUploadRequest): Non-PHI CSV text or structured unit-by-service rows.     current_user (User): Authenticated hospital user.  Returns:     CustomCensusCalibrationResponse: Calibrated profile, TPU footprint, and MPAX solution.
   * @endpoint post /api/v1/optimization/custom-census
   * @param customCensusUploadRequest OpenAPI request argument `customCensusUploadRequest` (`CustomCensusUploadRequest`) passed to `uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(
    customCensusUploadRequest: CustomCensusUploadRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<CustomCensusCalibrationResponse>;
  /**
   * Upload And Solve Custom Census
   * Screens a custom non-PHI hospital census CSV or row upload, calibrates local operational  parameters, estimates annual TPU discrete data points, and solves Use Case 1 in JAX/MPAX.  Args:     request (CustomCensusUploadRequest): Non-PHI CSV text or structured unit-by-service rows.     current_user (User): Authenticated hospital user.  Returns:     CustomCensusCalibrationResponse: Calibrated profile, TPU footprint, and MPAX solution.
   * @endpoint post /api/v1/optimization/custom-census
   * @param customCensusUploadRequest OpenAPI request argument `customCensusUploadRequest` (`CustomCensusUploadRequest`) passed to `uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(
    customCensusUploadRequest: CustomCensusUploadRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<CustomCensusCalibrationResponse>>;
  /**
   * Upload And Solve Custom Census
   * Screens a custom non-PHI hospital census CSV or row upload, calibrates local operational  parameters, estimates annual TPU discrete data points, and solves Use Case 1 in JAX/MPAX.  Args:     request (CustomCensusUploadRequest): Non-PHI CSV text or structured unit-by-service rows.     current_user (User): Authenticated hospital user.  Returns:     CustomCensusCalibrationResponse: Calibrated profile, TPU footprint, and MPAX solution.
   * @endpoint post /api/v1/optimization/custom-census
   * @param customCensusUploadRequest OpenAPI request argument `customCensusUploadRequest` (`CustomCensusUploadRequest`) passed to `uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(
    customCensusUploadRequest: CustomCensusUploadRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<CustomCensusCalibrationResponse>>;
  /**
   * Upload And Solve Custom Census
   * Screens a custom non-PHI hospital census CSV or row upload, calibrates local operational  parameters, estimates annual TPU discrete data points, and solves Use Case 1 in JAX/MPAX.  Args:     request (CustomCensusUploadRequest): Non-PHI CSV text or structured unit-by-service rows.     current_user (User): Authenticated hospital user.  Returns:     CustomCensusCalibrationResponse: Calibrated profile, TPU footprint, and MPAX solution.
   * @endpoint post /api/v1/optimization/custom-census
   * @param customCensusUploadRequest OpenAPI request argument `customCensusUploadRequest` (`CustomCensusUploadRequest`) passed to `uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(
    customCensusUploadRequest: CustomCensusUploadRequest,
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
    const localVarPath = `/api/v1/optimization/custom-census`;

    return this.executeRequest<CustomCensusCalibrationResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: customCensusUploadRequest,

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
