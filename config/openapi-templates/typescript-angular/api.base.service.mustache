/**
 * @fileoverview Base class for generated OpenAPI Angular services, providing strongly typed
 * HTTP parameter serialization and `HttpClient.request` overload dispatch via `inject()` without `any`.
 */
import { inject } from '@angular/core';
import {
  HttpClient,
  HttpContext,
  HttpEvent,
  HttpHeaders,
  HttpParameterCodec,
  HttpParams,
  HttpResponse,
} from '@angular/common/http';
import { Observable } from 'rxjs';
import { CustomHttpParameterCodec } from './encoder';
import { Configuration } from './configuration';
import { OpenApiHttpParams, QueryParamStyle, concatHttpParamsObject } from './query.params';
import { BASE_PATH } from './variables';

/**
 * Strongly typed request options accepted by `BaseService.executeRequest`.
 */
export interface ApiRequestOptions {
  /** Optional request payload serialized according to the endpoint's content type. */
  body?: unknown;
  /** HTTP headers sent with the request. */
  headers?: HttpHeaders;
  /** Angular `HttpContext` carrying per-request metadata tokens. */
  context?: HttpContext;
  /** Serialized query parameters (`HttpParams` or key-value map). */
  params?: HttpParams;
  /** Observation target (`'body'`, `'response'`, or `'events'`). */
  observe?: 'body' | 'response' | 'events';
  /** Whether upload/download progress events should be emitted. */
  reportProgress?: boolean;
  /** Expected response body decoding mode (`'json'`, `'text'`, or `'blob'`). */
  responseType?: 'json' | 'text' | 'blob';
  /** Whether cross-site credentials/cookies should be sent. */
  withCredentials?: boolean | undefined;
  /** Angular SSR transfer-cache policy. */
  transferCache?: boolean | { includeHeaders?: string[] };
}

/**
 * Strongly typed union of all concrete response payloads emitted by `BaseService.executeRequest`.
 */
export type ApiResponseStream<T> =
  | Observable<T>
  | Observable<string>
  | Observable<Blob>
  | Observable<HttpResponse<T>>
  | Observable<HttpResponse<string>>
  | Observable<HttpResponse<Blob>>
  | Observable<HttpEvent<T>>
  | Observable<HttpEvent<string>>
  | Observable<HttpEvent<Blob>>;

/**
 * Runtime type guard verifying that `val` is a non-null, non-array, non-`Date` key-value record.
 *
 * @param val - Candidate value to narrow.
 * @returns True when `val` is a plain key-value object record.
 */
export function isPlainObjectRecord(val: unknown): val is Readonly<Record<string, unknown>> {
  return typeof val === 'object' && val !== null && !Array.isArray(val) && !(val instanceof Date);
}

/**
 * Shared base class for all generated OpenAPI Angular HTTP services using field `inject()` without constructor parameters.
 */
export class BaseService {
  /** Angular `HttpClient` resolved from the active dependency injector. */
  protected readonly httpClient: HttpClient = inject(HttpClient);
  /** Optional `BASE_PATH` token resolved from the active dependency injector. */
  private readonly injectedBasePath: string | string[] | null = inject(BASE_PATH, {
    optional: true,
  });
  /** Fallback base URL when none is provided via DI or `Configuration`. */
  protected basePath = 'http://localhost';
  /** Default HTTP headers included on outgoing requests. */
  public defaultHeaders = new HttpHeaders();
  /** Root-provided `Configuration` singleton resolved from the active dependency injector. */
  public configuration: Configuration = this.resolveConfiguration(inject(Configuration));
  /** Parameter codec used for query/form serialization. */
  public encoder: HttpParameterCodec = this.configuration.encoder || new CustomHttpParameterCodec();

  /**
   * Normalizes `config.basePath` from the optional `BASE_PATH` DI token when unset.
   *
   * @param config - Injected `Configuration` instance.
   * @returns Normalized `Configuration` instance with a guaranteed string `basePath`.
   */
  private resolveConfiguration(config: Configuration): Configuration {
    if (typeof config.basePath !== 'string') {
      const candidate = Array.isArray(this.injectedBasePath)
        ? this.injectedBasePath[0]
        : this.injectedBasePath;
      config.basePath = typeof candidate === 'string' ? candidate : this.basePath;
    }
    return config;
  }

  /**
   * Checks whether the endpoint accepts `multipart/form-data` payloads.
   *
   * @param consumes - List of accepted MIME types for the operation.
   * @returns True when `multipart/form-data` is supported.
   */
  protected canConsumeForm(consumes: string[]): boolean {
    return consumes.indexOf('multipart/form-data') !== -1;
  }

  /**
   * Appends a primitive form parameter onto either `FormData` (returning `formParams`)
   * or immutable `HttpParams` (returning the newly created `HttpParams` instance).
   *
   * @param formParams - Target `HttpParams` or `FormData` container.
   * @param key - Form field name.
   * @param value - Primitive value to append as string.
   * @returns Updated `HttpParams` or mutated `FormData`.
   */
  protected appendFormParam(
    formParams: HttpParams | FormData,
    key: string,
    value: string | number | boolean,
  ): HttpParams | FormData {
    if (formParams instanceof HttpParams) {
      return formParams.append(key, String(value));
    }
    formParams.append(key, String(value));
    return formParams;
  }

  /**
   * Appends a primitive form parameter when `value` is defined, returning `formParams` unchanged otherwise.
   *
   * @param formParams - Target `HttpParams` or `FormData` container.
   * @param key - Form field name.
   * @param value - Optional primitive value.
   * @returns Updated `HttpParams` or `FormData` container.
   */
  protected appendOptionalFormParam(
    formParams: HttpParams | FormData,
    key: string,
    value: string | number | boolean | null | undefined,
  ): HttpParams | FormData {
    if (value === undefined || value === null) {
      return formParams;
    }
    return this.appendFormParam(formParams, key, value);
  }

  /**
   * Allocates a `FormData` container when `consumes` supports `multipart/form-data`, or `HttpParams` otherwise.
   *
   * @param consumes - Accepted request MIME types for the operation.
   * @returns Empty `FormData` or `HttpParams` instance bound to `this.encoder`.
   */
  protected createFormContainer(consumes: string[]): HttpParams | FormData {
    return this.canConsumeForm(consumes)
      ? new FormData()
      : new HttpParams({ encoder: this.encoder });
  }

  /**
   * Sets an HTTP request header when `value` is non-nullish, returning `headers` unchanged otherwise.
   *
   * @param headers - Current immutable `HttpHeaders` accumulator.
   * @param name - HTTP header name.
   * @param value - Optional header value.
   * @returns Updated `HttpHeaders` instance.
   */
  protected setHeaderIfPresent(
    headers: HttpHeaders,
    name: string,
    value: string | number | boolean | null | undefined,
  ): HttpHeaders {
    if (value === undefined || value === null) {
      return headers;
    }
    return headers.set(name, String(value));
  }

  /**
   * Attaches `Accept` and (for non-form operations) `Content-Type` headers selected from `this.configuration`.
   *
   * @param headers - Current immutable `HttpHeaders` accumulator.
   * @param acceptHeader - Selected `Accept` MIME type, if any.
   * @param consumes - Declared request `consumes` MIME types.
   * @param isForm - True when the endpoint transmits URL-encoded or multipart form parameters.
   * @returns Updated `HttpHeaders` instance.
   */
  protected setAcceptAndContentTypeHeaders(
    headers: HttpHeaders,
    acceptHeader: string | undefined,
    consumes: string[],
    isForm: boolean,
  ): HttpHeaders {
    let next = acceptHeader !== undefined ? headers.set('Accept', acceptHeader) : headers;
    if (!isForm && consumes.length > 0) {
      const contentType = this.configuration.selectHeaderContentType(consumes);
      if (contentType !== undefined) {
        next = next.set('Content-Type', contentType);
      }
    }
    return next;
  }

  /**
   * Maps a negotiated `Accept` MIME type string to Angular `HttpClient`'s `'text' | 'json' | 'blob'` responseType.
   *
   * @param acceptHeader - Negotiated `Accept` header value, or `undefined`.
   * @returns `'text'`, `'json'`, or `'blob'`.
   */
  protected resolveResponseType(acceptHeader: string | undefined): 'text' | 'json' | 'blob' {
    if (!acceptHeader) {
      return 'json';
    }
    if (acceptHeader.startsWith('text')) {
      return 'text';
    }
    if (this.configuration.isJsonMime(acceptHeader)) {
      return 'json';
    }
    return 'blob';
  }

  /**
   * Dispatches a JSON body request returning strongly typed `Observable<T>`.
   *
   * @param httpClient - Angular `HttpClient` instance.
   * @param method - HTTP verb (`'get'`, `'post'`, `'put'`, `'delete'`, `'patch'`).
   * @param url - Fully qualified endpoint URL.
   * @param options - Request options observing `'body'` as `'json'`.
   * @returns Observable emitting the deserialized JSON response body `T`.
   */
  protected executeRequest<T>(
    httpClient: HttpClient,
    method: string,
    url: string,
    options: ApiRequestOptions & { observe?: 'body'; responseType?: 'json' },
  ): Observable<T>;
  /**
   * Dispatches a JSON response request returning `Observable<HttpResponse<T>>`.
   *
   * @param httpClient - Angular `HttpClient` instance.
   * @param method - HTTP verb.
   * @param url - Fully qualified endpoint URL.
   * @param options - Request options observing `'response'` as `'json'`.
   * @returns Observable emitting the full `HttpResponse<T>`.
   */
  protected executeRequest<T>(
    httpClient: HttpClient,
    method: string,
    url: string,
    options: ApiRequestOptions & { observe: 'response'; responseType?: 'json' },
  ): Observable<HttpResponse<T>>;
  /**
   * Dispatches a JSON events request returning `Observable<HttpEvent<T>>`.
   *
   * @param httpClient - Angular `HttpClient` instance.
   * @param method - HTTP verb.
   * @param url - Fully qualified endpoint URL.
   * @param options - Request options observing `'events'` as `'json'`.
   * @returns Observable emitting `HttpEvent<T>` progress and response updates.
   */
  protected executeRequest<T>(
    httpClient: HttpClient,
    method: string,
    url: string,
    options: ApiRequestOptions & { observe: 'events'; responseType?: 'json' },
  ): Observable<HttpEvent<T>>;
  /**
   * Dispatches an HTTP request across arbitrary `observe` and `responseType` combinations.
   *
   * @param httpClient - Angular `HttpClient` instance.
   * @param method - HTTP verb.
   * @param url - Fully qualified endpoint URL.
   * @param options - Typed request options.
   * @returns Strongly typed `ApiResponseStream<T>` without `unknown` union leakage.
   */
  protected executeRequest<T>(
    httpClient: HttpClient,
    method: string,
    url: string,
    options: ApiRequestOptions,
  ): ApiResponseStream<T>;
  /**
   * Dispatches an HTTP request through Angular's strongly typed `HttpClient.request` overloads
   * without using `any` or unsafe type assertions.
   *
   * @param httpClient - Angular `HttpClient` instance.
   * @param method - HTTP verb (`'get'`, `'post'`, `'put'`, `'delete'`, `'patch'`).
   * @param url - Fully qualified endpoint URL.
   * @param options - Typed request options (`observe`, `responseType`, `headers`, `params`, `body`).
   * @returns Concrete `ApiResponseStream<T>` matching `observe` and `responseType`.
   */
  protected executeRequest<T>(
    httpClient: HttpClient,
    method: string,
    url: string,
    options: ApiRequestOptions,
  ): ApiResponseStream<T> {
    const shared = {
      ...(options.body !== undefined ? { body: options.body } : {}),
      ...(options.headers !== undefined ? { headers: options.headers } : {}),
      ...(options.context !== undefined ? { context: options.context } : {}),
      ...(options.params !== undefined ? { params: options.params } : {}),
      ...(options.reportProgress !== undefined ? { reportProgress: options.reportProgress } : {}),
      ...(options.withCredentials ? { withCredentials: true } : {}),
      ...(options.transferCache !== undefined ? { transferCache: options.transferCache } : {}),
    };
    const obs = options.observe ?? 'body';
    const respType = options.responseType ?? 'json';

    if (obs === 'response') {
      if (respType === 'text') {
        return httpClient.request(method, url, {
          ...shared,
          observe: 'response',
          responseType: 'text',
        });
      }
      if (respType === 'blob') {
        return httpClient.request(method, url, {
          ...shared,
          observe: 'response',
          responseType: 'blob',
        });
      }
      return httpClient.request<T>(method, url, {
        ...shared,
        observe: 'response',
        responseType: 'json',
      });
    }

    if (obs === 'events') {
      if (respType === 'text') {
        return httpClient.request(method, url, {
          ...shared,
          observe: 'events',
          responseType: 'text',
        });
      }
      if (respType === 'blob') {
        return httpClient.request(method, url, {
          ...shared,
          observe: 'events',
          responseType: 'blob',
        });
      }
      return httpClient.request<T>(method, url, {
        ...shared,
        observe: 'events',
        responseType: 'json',
      });
    }

    if (respType === 'text') {
      return httpClient.request(method, url, {
        ...shared,
        observe: 'body',
        responseType: 'text',
      });
    }
    if (respType === 'blob') {
      return httpClient.request(method, url, {
        ...shared,
        observe: 'body',
        responseType: 'blob',
      });
    }
    return httpClient.request<T>(method, url, {
      ...shared,
      observe: 'body',
      responseType: 'json',
    });
  }

  /**
   * Serializes a query parameter value onto `httpParams` according to its OpenAPI style and explode flag.
   *
   * @param httpParams - Current `OpenApiHttpParams` accumulator.
   * @param key - Query parameter name.
   * @param value - Value to serialize (primitive, array, `Date`, or plain object).
   * @param paramStyle - OpenAPI query serialization style.
   * @param explode - Whether arrays/objects should expand into repeated parameters.
   * @returns Updated `OpenApiHttpParams` instance.
   * @throws {Error} When `paramStyle` is `QueryParamStyle.DeepObject` and `value` is not a plain object record.
   */
  protected addToHttpParams(
    httpParams: OpenApiHttpParams,
    key: string,
    value: unknown,
    paramStyle: QueryParamStyle,
    explode: boolean,
  ): OpenApiHttpParams {
    if (value === null || value === undefined) {
      return httpParams;
    }

    if (paramStyle === QueryParamStyle.DeepObject) {
      if (!isPlainObjectRecord(value)) {
        throw Error(`An object must be provided for key ${key} as it is a deep object`);
      }
      return Object.entries(value).reduce(
        (hp, [k, v]) => this.addToHttpParams(hp, `${key}[${k}]`, v, QueryParamStyle.Form, true),
        httpParams,
      );
    } else if (paramStyle === QueryParamStyle.Json) {
      return httpParams.append(key, JSON.stringify(value));
    } else {
      if (value instanceof Date) {
        return httpParams.append(key, value.toISOString());
      } else if (Array.isArray(value)) {
        if (paramStyle === QueryParamStyle.Form) {
          return httpParams.set(key, value.map(String), { explode: explode, delimiter: ',' });
        } else if (paramStyle === QueryParamStyle.SpaceDelimited) {
          return httpParams.set(key, value.map(String), { explode: explode, delimiter: ' ' });
        } else {
          return httpParams.set(key, value.map(String), { explode: explode, delimiter: '|' });
        }
      } else if (isPlainObjectRecord(value)) {
        if (paramStyle === QueryParamStyle.Form) {
          if (explode) {
            Object.entries(value).forEach(([k, v]) => {
              httpParams = this.addToHttpParams(httpParams, k, v, QueryParamStyle.Form, explode);
            });
            return httpParams;
          } else {
            return concatHttpParamsObject(httpParams, key, value, ',');
          }
        } else if (paramStyle === QueryParamStyle.SpaceDelimited) {
          return concatHttpParamsObject(httpParams, key, value, ' ');
        } else {
          return concatHttpParamsObject(httpParams, key, value, '|');
        }
      } else {
        return httpParams.append(key, String(value));
      }
    }
  }
}
