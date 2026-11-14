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
  withCredentials?: boolean;
  /** Angular SSR transfer-cache policy. */
  transferCache?: boolean | { includeHeaders?: string[] };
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
   * Dispatches an HTTP request through Angular's strongly typed `HttpClient.request` overloads
   * without using `any` or unsafe type assertions.
   *
   * @param httpClient - Angular `HttpClient` instance.
   * @param method - HTTP verb (`'get'`, `'post'`, `'put'`, `'delete'`, `'patch'`).
   * @param url - Fully qualified endpoint URL.
   * @param options - Typed request options (`observe`, `responseType`, `headers`, `params`, `body`).
   * @returns Observable emitting the requested body, `HttpResponse`, or `HttpEvent` stream.
   */
  protected executeRequest<T>(
    httpClient: HttpClient,
    method: string,
    url: string,
    options: ApiRequestOptions,
  ): Observable<T> | Observable<HttpResponse<T>> | Observable<HttpEvent<T>> | Observable<unknown> {
    const shared = {
      ...(options.body !== undefined ? { body: options.body } : {}),
      ...(options.headers !== undefined ? { headers: options.headers } : {}),
      ...(options.context !== undefined ? { context: options.context } : {}),
      ...(options.params !== undefined ? { params: options.params } : {}),
      ...(options.reportProgress !== undefined ? { reportProgress: options.reportProgress } : {}),
      ...(options.withCredentials !== undefined
        ? { withCredentials: options.withCredentials }
        : {}),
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
      if (typeof value !== 'object') {
        throw Error(`An object must be provided for key ${key} as it is a deep object`);
      }
      return Object.entries(value as Record<string, unknown>).reduce(
        (hp, [k, v]) => this.addToHttpParams(hp, `${key}[${k}]`, v, QueryParamStyle.Form, true),
        httpParams,
      );
    } else if (paramStyle === QueryParamStyle.Json) {
      return httpParams.append(key, JSON.stringify(value));
    } else {
      if (typeof value !== 'object') {
        return httpParams.append(key, String(value));
      } else if (value instanceof Date) {
        return httpParams.append(key, value.toISOString());
      } else if (Array.isArray(value)) {
        if (paramStyle === QueryParamStyle.Form) {
          return httpParams.set(key, value.map(String), { explode: explode, delimiter: ',' });
        } else if (paramStyle === QueryParamStyle.SpaceDelimited) {
          return httpParams.set(key, value.map(String), { explode: explode, delimiter: ' ' });
        } else {
          return httpParams.set(key, value.map(String), { explode: explode, delimiter: '|' });
        }
      } else {
        const recordValue = value as Record<string, unknown>;
        if (paramStyle === QueryParamStyle.Form) {
          if (explode) {
            Object.entries(recordValue).forEach(([k, v]) => {
              httpParams = this.addToHttpParams(httpParams, k, v, QueryParamStyle.Form, explode);
            });
            return httpParams;
          } else {
            return concatHttpParamsObject(httpParams, key, recordValue, ',');
          }
        } else if (paramStyle === QueryParamStyle.SpaceDelimited) {
          return concatHttpParamsObject(httpParams, key, recordValue, ' ');
        } else {
          return concatHttpParamsObject(httpParams, key, recordValue, '|');
        }
      }
    }
  }
}
