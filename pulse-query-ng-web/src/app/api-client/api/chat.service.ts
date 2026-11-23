/**
 * @fileoverview Generated OpenAPI Angular service for Hospital Analytics Platform.
 */

import { Service } from '@angular/core';
import { HttpResponse, HttpEvent, HttpContext } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ConversationCreate } from '../model/conversation-create';
import { ConversationDetail } from '../model/conversation-detail';
import { ConversationResponse } from '../model/conversation-response';
import { ConversationUpdate } from '../model/conversation-update';
import { MessageCreate } from '../model/message-create';
import { MessageResponse } from '../model/message-response';
import { MessageVoteRequest } from '../model/message-vote-request';
import { BaseService } from '../api.base.service';
import { OpenApiHttpParams, QueryParamStyle } from '../query.params';

/**
 * Injectable OpenAPI client service for `ChatService`.
 */
@Service()
export class ChatService extends BaseService {
  /**
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/chat/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ChatPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public createConversationApiV1ChatPost(
    conversationCreate: ConversationCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ConversationDetail>;
  /**
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/chat/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ChatPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public createConversationApiV1ChatPost(
    conversationCreate: ConversationCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ConversationDetail>>;
  /**
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/chat/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ChatPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public createConversationApiV1ChatPost(
    conversationCreate: ConversationCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ConversationDetail>>;
  /**
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/chat/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ChatPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public createConversationApiV1ChatPost(
    conversationCreate: ConversationCreate,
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
    const localVarPath = `/api/v1/chat/`;

    return this.executeRequest<ConversationDetail>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: conversationCreate,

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
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/conversations/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ConversationsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public createConversationApiV1ConversationsPost(
    conversationCreate: ConversationCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ConversationDetail>;
  /**
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/conversations/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ConversationsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public createConversationApiV1ConversationsPost(
    conversationCreate: ConversationCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ConversationDetail>>;
  /**
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/conversations/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ConversationsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public createConversationApiV1ConversationsPost(
    conversationCreate: ConversationCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ConversationDetail>>;
  /**
   * Create Conversation
   * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
   * @endpoint post /api/v1/conversations/
   * @param conversationCreate OpenAPI request argument `conversationCreate` (`ConversationCreate`) passed to `createConversationApiV1ConversationsPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public createConversationApiV1ConversationsPost(
    conversationCreate: ConversationCreate,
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
    const localVarPath = `/api/v1/conversations/`;

    return this.executeRequest<ConversationDetail>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: conversationCreate,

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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ChatConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public deleteConversationApiV1ChatConversationIdDelete(
    conversationId: string,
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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ChatConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public deleteConversationApiV1ChatConversationIdDelete(
    conversationId: string,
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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ChatConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public deleteConversationApiV1ChatConversationIdDelete(
    conversationId: string,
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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ChatConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public deleteConversationApiV1ChatConversationIdDelete(
    conversationId: string,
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
    const localVarPath = `/api/v1/chat/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ConversationsConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public deleteConversationApiV1ConversationsConversationIdDelete(
    conversationId: string,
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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ConversationsConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public deleteConversationApiV1ConversationsConversationIdDelete(
    conversationId: string,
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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ConversationsConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public deleteConversationApiV1ConversationsConversationIdDelete(
    conversationId: string,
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
   * Delete Conversation
   * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
   * @endpoint delete /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `deleteConversationApiV1ConversationsConversationIdDelete`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public deleteConversationApiV1ConversationsConversationIdDelete(
    conversationId: string,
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
    const localVarPath = `/api/v1/conversations/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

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
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getMessageApiV1ChatConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse>;
  /**
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getMessageApiV1ChatConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse>>;
  /**
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getMessageApiV1ChatConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse>>;
  /**
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ChatConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getMessageApiV1ChatConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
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
    const localVarPath = `/api/v1/chat/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages/${this.configuration.encodeParam({ name: 'messageId', value: messageId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<MessageResponse>(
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
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse>;
  /**
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse>>;
  /**
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse>>;
  /**
   * Get Message
   * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;\&#39;pending\&#39;&#x60; to &#x60;\&#39;complete\&#39;&#x60; (or &#x60;\&#39;failed\&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `getMessageApiV1ConversationsConversationIdMessagesMessageIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(
    conversationId: string,
    messageId: string,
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
    const localVarPath = `/api/v1/conversations/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages/${this.configuration.encodeParam({ name: 'messageId', value: messageId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<MessageResponse>(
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
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ChatConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getMessagesApiV1ChatConversationIdMessagesGet(
    conversationId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse[]>;
  /**
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ChatConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getMessagesApiV1ChatConversationIdMessagesGet(
    conversationId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse[]>>;
  /**
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ChatConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getMessagesApiV1ChatConversationIdMessagesGet(
    conversationId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse[]>>;
  /**
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ChatConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getMessagesApiV1ChatConversationIdMessagesGet(
    conversationId: string,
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
    const localVarPath = `/api/v1/chat/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages`;

    return this.executeRequest<MessageResponse[]>(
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
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ConversationsConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public getMessagesApiV1ConversationsConversationIdMessagesGet(
    conversationId: string,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse[]>;
  /**
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ConversationsConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public getMessagesApiV1ConversationsConversationIdMessagesGet(
    conversationId: string,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse[]>>;
  /**
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ConversationsConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public getMessagesApiV1ConversationsConversationIdMessagesGet(
    conversationId: string,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse[]>>;
  /**
   * Get Messages
   * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
   * @endpoint get /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `getMessagesApiV1ConversationsConversationIdMessagesGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public getMessagesApiV1ConversationsConversationIdMessagesGet(
    conversationId: string,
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
    const localVarPath = `/api/v1/conversations/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages`;

    return this.executeRequest<MessageResponse[]>(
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
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/chat/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listConversationsApiV1ChatGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ConversationResponse[]>;
  /**
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/chat/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listConversationsApiV1ChatGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ConversationResponse[]>>;
  /**
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/chat/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listConversationsApiV1ChatGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ConversationResponse[]>>;
  /**
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/chat/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ChatGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listConversationsApiV1ChatGet(
    limit?: number,
    offset?: number,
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
    const localVarPath = `/api/v1/chat/`;

    return this.executeRequest<ConversationResponse[]>(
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
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/conversations/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public listConversationsApiV1ConversationsGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ConversationResponse[]>;
  /**
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/conversations/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public listConversationsApiV1ConversationsGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ConversationResponse[]>>;
  /**
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/conversations/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public listConversationsApiV1ConversationsGet(
    limit?: number,
    offset?: number,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ConversationResponse[]>>;
  /**
   * List Conversations
   * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
   * @endpoint get /api/v1/conversations/
   * @param limit OpenAPI request argument `limit` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param offset OpenAPI request argument `offset` (`number`) passed to `listConversationsApiV1ConversationsGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public listConversationsApiV1ConversationsGet(
    limit?: number,
    offset?: number,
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
    const localVarPath = `/api/v1/conversations/`;

    return this.executeRequest<ConversationResponse[]>(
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
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public sendMessageApiV1ChatConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse>;
  /**
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public sendMessageApiV1ChatConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse>>;
  /**
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public sendMessageApiV1ChatConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse>>;
  /**
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ChatConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public sendMessageApiV1ChatConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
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
    const localVarPath = `/api/v1/chat/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages`;

    return this.executeRequest<MessageResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: messageCreate,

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
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public sendMessageApiV1ConversationsConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse>;
  /**
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public sendMessageApiV1ConversationsConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse>>;
  /**
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public sendMessageApiV1ConversationsConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse>>;
  /**
   * Send Message
   * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param messageCreate OpenAPI request argument `messageCreate` (`MessageCreate`) passed to `sendMessageApiV1ConversationsConversationIdMessagesPost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public sendMessageApiV1ConversationsConversationIdMessagesPost(
    conversationId: string,
    messageCreate: MessageCreate,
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
    const localVarPath = `/api/v1/conversations/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages`;

    return this.executeRequest<MessageResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: messageCreate,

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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/chat/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public streamConversationTokensApiV1ChatStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/chat/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public streamConversationTokensApiV1ChatStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/chat/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public streamConversationTokensApiV1ChatStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/chat/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ChatStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public streamConversationTokensApiV1ChatStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
      'model_id',
      modelId,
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
    const localVarPath = `/api/v1/chat/stream/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/conversations/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public streamConversationTokensApiV1ConversationsStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/conversations/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public streamConversationTokensApiV1ConversationsStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/conversations/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public streamConversationTokensApiV1ConversationsStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
   * Stream Conversation Tokens
   * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
   * @endpoint get /api/v1/conversations/stream/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param modelId OpenAPI request argument `modelId` (`string`) passed to `streamConversationTokensApiV1ConversationsStreamConversationIdGet`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public streamConversationTokensApiV1ConversationsStreamConversationIdGet(
    conversationId: string,
    modelId?: string,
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
      'model_id',
      modelId,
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
    const localVarPath = `/api/v1/conversations/stream/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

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
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public updateConversationApiV1ChatConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ConversationResponse>;
  /**
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public updateConversationApiV1ChatConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ConversationResponse>>;
  /**
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public updateConversationApiV1ChatConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ConversationResponse>>;
  /**
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ChatConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public updateConversationApiV1ChatConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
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
    const localVarPath = `/api/v1/chat/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<ConversationResponse>(
      this.httpClient,
      'put',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: conversationUpdate,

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
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public updateConversationApiV1ConversationsConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<ConversationResponse>;
  /**
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public updateConversationApiV1ConversationsConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<ConversationResponse>>;
  /**
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public updateConversationApiV1ConversationsConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<ConversationResponse>>;
  /**
   * Update Conversation
   * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
   * @endpoint put /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param conversationUpdate OpenAPI request argument `conversationUpdate` (`ConversationUpdate`) passed to `updateConversationApiV1ConversationsConversationIdPut`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public updateConversationApiV1ConversationsConversationIdPut(
    conversationId: string,
    conversationUpdate: ConversationUpdate,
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
    const localVarPath = `/api/v1/conversations/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}`;

    return this.executeRequest<ConversationResponse>(
      this.httpClient,
      'put',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: conversationUpdate,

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
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse>;
  /**
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse>>;
  /**
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse>>;
  /**
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/chat/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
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
    const localVarPath = `/api/v1/chat/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages/${this.configuration.encodeParam({ name: 'messageId', value: messageId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/vote`;

    return this.executeRequest<MessageResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: messageVoteRequest,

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
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the API response body.
   */
  public voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
    token?: string,
    observe?: 'body',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<MessageResponse>;
  /**
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting the full Angular `HttpResponse`.
   */
  public voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
    token?: string,
    observe?: 'response',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpResponse<MessageResponse>>;
  /**
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @returns Observable emitting Angular `HttpEvent` progress updates.
   */
  public voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
    token?: string,
    observe?: 'events',
    reportProgress?: boolean,
    options?: {
      httpHeaderAccept?: 'application/json';
      context?: HttpContext;
      transferCache?: boolean;
    },
  ): Observable<HttpEvent<MessageResponse>>;
  /**
   * Vote Candidate
   * Records a user\&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
   * @endpoint post /api/v1/conversations/${this.configuration.encodeParam({name: "conversationId", value: conversationId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/messages/${this.configuration.encodeParam({name: "messageId", value: messageId, in: "path", style: "simple", explode: false, dataType: "string", dataFormat: "uuid"})}/vote
   * @param conversationId OpenAPI request argument `conversationId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageId OpenAPI request argument `messageId` (`string`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param messageVoteRequest OpenAPI request argument `messageVoteRequest` (`MessageVoteRequest`) passed to `voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost`.
   * @param token JWT token query parameter for stream/export upgrades
   * @param observe set whether or not to return the data Observable as the body, response or events. defaults to returning the body.
   * @param reportProgress flag to report request and response progress.
   * @param options additional options
   * @param options.httpHeaderAccept Optional httpHeaderAccept request override.
   * @param options.context Optional context request override.
   * @param options.transferCache Optional transferCache request override.
   * @returns Observable emitting the requested response payload, `HttpResponse`, or `HttpEvent`.
   */
  public voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
    conversationId: string,
    messageId: string,
    messageVoteRequest: MessageVoteRequest,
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
    const localVarPath = `/api/v1/conversations/${this.configuration.encodeParam({ name: 'conversationId', value: conversationId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/messages/${this.configuration.encodeParam({ name: 'messageId', value: messageId, in: 'path', style: 'simple', explode: false, dataType: 'string', dataFormat: 'uuid' })}/vote`;

    return this.executeRequest<MessageResponse>(
      this.httpClient,
      'post',
      `${this.configuration.basePath}${localVarPath}`,
      {
        body: messageVoteRequest,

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
