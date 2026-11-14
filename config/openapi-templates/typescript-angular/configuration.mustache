/**
 * @fileoverview Runtime configuration and credential management for the OpenAPI Angular client,
 * decorated with `@Service()` and constructed via `Configuration.fromParams(...)` without constructor parameters.
 */
import { Service } from '@angular/core';
import { HttpHeaders, HttpParams, HttpParameterCodec } from '@angular/common/http';
import { Param } from './param';

/**
 * Initialization parameters for constructing or configuring an OpenAPI `Configuration` instance.
 */
export interface ConfigurationParameters {
  /** Optional map of API key header/query names to key values. */
  apiKeys?: Record<string, string>;
  /** Optional HTTP Basic authentication username. */
  username?: string;
  /** Optional HTTP Basic authentication password. */
  password?: string;
  /** Optional OAuth2 / Bearer token string or lazy getter callback. */
  accessToken?: string | (() => string);
  /** Base URL prepended to all generated endpoint paths. */
  basePath?: string;
  /** Whether cross-site requests should include credentials/cookies. */
  withCredentials?: boolean;
  /** Custom query and form parameter codec. */
  encoder?: HttpParameterCodec;
  /** Custom path parameter encoder function overriding `defaultEncodeParam`. */
  encodeParam?: (param: Param) => string;
  /** Map of security scheme names to credential values or lazy getter callbacks. */
  credentials?: Record<string, string | (() => string | undefined)>;
}

/**
 * Runtime configuration container holding base URLs, codecs, MIME negotiation helpers, and credentials.
 */
@Service()
export class Configuration {
  /** Optional map of API key header/query names to key values. */
  apiKeys?: Record<string, string>;
  /** Optional HTTP Basic authentication username. */
  username?: string;
  /** Optional HTTP Basic authentication password. */
  password?: string;
  /** Optional OAuth2 / Bearer token string or lazy getter callback. */
  accessToken?: string | (() => string);
  /** Base URL prepended to all generated endpoint paths. */
  basePath?: string;
  /** Whether cross-site requests should include credentials/cookies. */
  withCredentials?: boolean;
  /** Custom query and form parameter codec. */
  encoder?: HttpParameterCodec;
  /**
   * Path parameter encoder function.
   *
   * @param param - OpenAPI path parameter descriptor to encode.
   * @returns Percent-encoded path segment string.
   */
  encodeParam: (param: Param) => string = (param: Param): string => this.defaultEncodeParam(param);
  /** Map of security scheme names to credential values or getter callbacks. */
  credentials: Record<string, string | (() => string | undefined)> = {
    OAuth2PasswordBearer: (): string | undefined => {
      if (this.accessToken === undefined) {
        return undefined;
      }
      return typeof this.accessToken === 'function' ? this.accessToken() : this.accessToken;
    },
  };

  /**
   * Factory creating and populating a `Configuration` instance from `ConfigurationParameters`.
   *
   * @param configurationParameters - Optional initial configuration parameters.
   * @returns Configured `Configuration` instance.
   */
  public static fromParams(configurationParameters: ConfigurationParameters = {}): Configuration {
    return new Configuration().configure(configurationParameters);
  }

  /**
   * Applies `ConfigurationParameters` onto this `Configuration` instance.
   *
   * @param configurationParameters - Configuration options to merge.
   * @returns This `Configuration` instance for fluent chaining.
   */
  public configure(configurationParameters: ConfigurationParameters = {}): this {
    const {
      accessToken,
      apiKeys,
      basePath,
      credentials,
      encodeParam,
      encoder,
      password,
      username,
      withCredentials,
    } = configurationParameters;
    if (apiKeys) {
      this.apiKeys = apiKeys;
    }
    if (username !== undefined) {
      this.username = username;
    }
    if (password !== undefined) {
      this.password = password;
    }
    if (accessToken !== undefined) {
      this.accessToken = accessToken;
    }
    if (basePath !== undefined) {
      this.basePath = basePath;
    }
    if (withCredentials !== undefined) {
      this.withCredentials = withCredentials;
    }
    if (encoder) {
      this.encoder = encoder;
    }
    this.encodeParam = encodeParam ?? ((param: Param) => this.defaultEncodeParam(param));
    if (credentials) {
      this.credentials = credentials;
    }
    return this;
  }

  /**
   * Selects the preferred `Content-Type` header from a list of supported MIME types.
   * JSON MIME types are prioritized when available.
   *
   * @param contentTypes - Supported request `Content-Type` values.
   * @returns Selected `Content-Type` string, or `undefined` when `contentTypes` is empty.
   */
  public selectHeaderContentType(contentTypes: string[]): string | undefined {
    if (contentTypes.length === 0) {
      return undefined;
    }

    const type = contentTypes.find((x: string) => this.isJsonMime(x));
    if (type === undefined) {
      return contentTypes[0];
    }
    return type;
  }

  /**
   * Selects the preferred `Accept` header from a list of producible MIME types.
   * JSON MIME types are prioritized when available.
   *
   * @param accepts - Supported response `Accept` MIME types.
   * @returns Selected `Accept` string, or `undefined` when `accepts` is empty.
   */
  public selectHeaderAccept(accepts: string[]): string | undefined {
    if (accepts.length === 0) {
      return undefined;
    }

    const type = accepts.find((x: string) => this.isJsonMime(x));
    if (type === undefined) {
      return accepts[0];
    }
    return type;
  }

  /**
   * Checks whether the given MIME type is a JSON media type (`application/json` or `+json`).
   *
   * @param mime - MIME string to inspect.
   * @returns True if `mime` represents a JSON payload format.
   */
  public isJsonMime(mime: string): boolean {
    const jsonMime = /^(application\/json|[^;/\s]+\/[^;/\s]+[+]json)\s*(;.*)?$/i;
    return jsonMime.test(mime) || mime.toLowerCase() === 'application/json-patch+json';
  }

  /**
   * Resolves a credential string by security scheme key from `this.credentials`.
   *
   * @param key - OpenAPI security scheme identifier.
   * @returns Resolved credential value, or `undefined` when unconfigured.
   */
  public lookupCredential(key: string): string | undefined {
    const value = this.credentials[key];
    return typeof value === 'function' ? value() : value;
  }

  /**
   * Appends an authentication credential header onto `headers` if configured for `credentialKey`.
   *
   * @param credentialKey - Security scheme identifier in `this.credentials`.
   * @param headerName - Target HTTP header name (e.g., `'Authorization'`).
   * @param headers - Immutable `HttpHeaders` instance.
   * @param prefix - Optional value prefix (e.g., `'Bearer '`).
   * @returns Updated `HttpHeaders` instance.
   */
  public addCredentialToHeaders(
    credentialKey: string,
    headerName: string,
    headers: HttpHeaders,
    prefix?: string,
  ): HttpHeaders {
    const value = this.lookupCredential(credentialKey);
    return value ? headers.set(headerName, (prefix ?? '') + value) : headers;
  }

  /**
   * Appends an authentication credential query parameter onto `params` if configured for `credentialKey`.
   *
   * @param credentialKey - Security scheme identifier in `this.credentials`.
   * @param paramName - Query parameter name.
   * @param params - Immutable `HttpParams` instance.
   * @returns Updated `HttpParams` instance.
   */
  public addCredentialToQuery(
    credentialKey: string,
    paramName: string,
    params: HttpParams,
  ): HttpParams {
    const value = this.lookupCredential(credentialKey);
    return value ? params.set(paramName, value) : params;
  }

  /**
   * Percent-encodes a single path parameter according to its OpenAPI `dataFormat`.
   *
   * @param param - Path parameter descriptor and runtime value.
   * @returns URL-encoded path segment string.
   */
  private defaultEncodeParam(param: Param): string {
    const value =
      param.dataFormat === 'date-time' && param.value instanceof Date
        ? param.value.toISOString()
        : param.value;

    return encodeURIComponent(String(value));
  }
}
