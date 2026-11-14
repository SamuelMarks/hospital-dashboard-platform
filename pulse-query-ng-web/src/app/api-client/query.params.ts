/**
 * @fileoverview OpenAPI query parameter builder supporting form, deepObject, and delimited styles
 * without constructor parameters (`OpenApiHttpParams.withOptions(...)`).
 */
import { HttpParams, HttpParameterCodec } from '@angular/common/http';
import { CustomHttpParameterCodec, IdentityHttpParameterCodec } from './encoder';

/**
 * Serialization options controlling multi-value query parameter expansion.
 */
export interface ParamOptions {
  /** Whether arrays/objects expand into repeated `key=val` pairs (`true`) or delimiter-joined values (`false`). */
  explode?: boolean;
  /** Delimiter character used when `explode` is `false`. */
  delimiter?: ',' | ' ' | '|';
}

/**
 * Supported OpenAPI query parameter serialization styles.
 */
export enum QueryParamStyle {
  /** JSON-encoded query parameter value. */
  Json = 'json',
  /** Standard RFC 6570 form-style query parameter (`?a=1&b=2`). */
  Form = 'form',
  /** Space-delimited array/object values. */
  SpaceDelimited = 'spaceDelimited',
  /** Pipe-delimited array/object values. */
  PipeDelimited = 'pipeDelimited',
  /** Bracketed nested object keys (`filter[status]=open`). */
  DeepObject = 'deepObject',
}

/**
 * Internal entry storing accumulated string values and resolved serialization options for a query key.
 */
interface ParamEntry {
  /** Collected string values for the query parameter. */
  values: string[];
  /** Resolved `explode` and `delimiter` options. */
  options: Required<ParamOptions>;
}

/**
 * Mutable builder for OpenAPI query parameters supporting per-parameter explode and delimiter options.
 */
export class OpenApiHttpParams {
  /** Internal map of parameter keys to values and serialization options. */
  private params = new Map<string, ParamEntry>();
  /** Default serialization options applied when not overridden per parameter. */
  private defaults: Required<ParamOptions> = {
    explode: true,
    delimiter: ',',
  };
  /** Codec used to percent-encode keys and values. */
  private encoder: HttpParameterCodec = new CustomHttpParameterCodec();

  /**
   * Factory creating an `OpenApiHttpParams` builder configured with an optional codec and defaults.
   *
   * @param encoder - Optional parameter codec.
   * @param defaults - Optional default `explode` and `delimiter` settings.
   * @returns Configured `OpenApiHttpParams` builder instance.
   */
  public static withOptions(
    encoder?: HttpParameterCodec,
    defaults?: ParamOptions,
  ): OpenApiHttpParams {
    const instance = new OpenApiHttpParams();
    if (encoder) {
      instance.encoder = encoder;
    }
    instance.defaults = {
      explode: defaults?.explode ?? true,
      delimiter: defaults?.delimiter ?? ',',
    };
    return instance;
  }

  /**
   * Merges optional per-parameter options with the instance defaults.
   *
   * @param local - Optional per-parameter overrides.
   * @returns Fully populated `Required<ParamOptions>`.
   */
  private resolveOptions(local?: ParamOptions): Required<ParamOptions> {
    return {
      explode: local?.explode ?? this.defaults.explode,
      delimiter: local?.delimiter ?? this.defaults.delimiter,
    };
  }

  /**
   * Replaces a parameter's values and optional serialization options.
   *
   * @param key - Query parameter name.
   * @param values - Single string value or array of string values.
   * @param options - Optional `explode` and `delimiter` overrides.
   * @returns This `OpenApiHttpParams` instance for chaining.
   */
  set(key: string, values: string | string[], options?: ParamOptions): this {
    const opts = this.resolveOptions(options);
    const arr = Array.isArray(values) ? values.slice() : [values];
    this.params.set(key, { values: arr, options: opts });
    return this;
  }

  /**
   * Appends a single string value to an existing or new query parameter entry.
   *
   * @param key - Query parameter name.
   * @param value - String value to append.
   * @param options - Optional `explode` and `delimiter` overrides.
   * @returns This `OpenApiHttpParams` instance for chaining.
   */
  append(key: string, value: string, options?: ParamOptions): this {
    const entry = this.params.get(key);
    if (!entry) {
      return this.set(key, value, options);
    }
    entry.values.push(value);
    if (options) {
      entry.options = this.resolveOptions(options);
    }
    return this;
  }

  /**
   * Serializes all accumulated parameters into an encoded URL query string (without leading `?`).
   *
   * @returns Encoded query string.
   */
  toString(): string {
    const records = this.toRecord();
    const parts: string[] = [];

    for (const [encodedKey, val] of Object.entries(records)) {
      if (Array.isArray(val)) {
        for (const v of val) {
          parts.push(`${encodedKey}=${v}`);
        }
      } else {
        parts.push(`${encodedKey}=${val}`);
      }
    }

    return parts.join('&');
  }

  /**
   * Converts accumulated parameters into a map of encoded keys to encoded string(s).
   *
   * @returns Map of encoded parameter keys to encoded values.
   */
  toRecord(): Record<string, string | string[]> {
    const out: Record<string, string | string[]> = {};

    for (const [rawKey, { values, options }] of this.params.entries()) {
      const encodedKey = this.encoder.encodeKey(rawKey);

      if (options.explode) {
        out[encodedKey] = values.map((v) => this.encoder.encodeValue(v));
      } else {
        const joined = values.map((v) => this.encoder.encodeValue(v)).join(options.delimiter);
        out[encodedKey] = joined;
      }
    }

    return out;
  }

  /**
   * Materializes the accumulated parameters as an Angular `HttpParams` instance using an identity codec
   * so pre-encoded delimiters and keys are preserved verbatim.
   *
   * @returns Populated Angular `HttpParams` instance.
   */
  toHttpParams(): HttpParams {
    const record = this.toRecord();
    let httpParams = new HttpParams({ encoder: new IdentityHttpParameterCodec() });

    for (const [key, val] of Object.entries(record)) {
      if (Array.isArray(val)) {
        for (const v of val) {
          httpParams = httpParams.append(key, v);
        }
      } else {
        httpParams = httpParams.set(key, val);
      }
    }

    return httpParams;
  }
}

/**
 * Flattens an object's key-value pairs into a single delimiter-joined query parameter on `httpParams`.
 *
 * @param httpParams - Target `OpenApiHttpParams` builder.
 * @param parameterName - Query parameter key.
 * @param item - Object record whose entries should be serialized.
 * @param delimiter - Delimiter separating keys and values.
 * @returns Updated `OpenApiHttpParams` builder.
 */
export function concatHttpParamsObject(
  httpParams: OpenApiHttpParams,
  parameterName: string,
  item: Record<string, unknown>,
  delimiter: ',' | ' ' | '|',
): OpenApiHttpParams {
  let keyAndValues: string[] = [];

  for (const [key, value] of Object.entries(item)) {
    keyAndValues.push(key);
    if (Array.isArray(value)) {
      keyAndValues = keyAndValues.concat(value.map(convertToString));
    } else {
      keyAndValues.push(convertToString(value));
    }
  }

  return httpParams.set(parameterName, keyAndValues, { explode: false, delimiter });
}

/**
 * Converts an arbitrary query value into its canonical string representation.
 *
 * @param value - Value to stringify.
 * @returns ISO-8601 string for `Date` instances, or `String(value)` otherwise.
 */
function convertToString(value: unknown): string {
  if (value instanceof Date) {
    return value.toISOString();
  } else {
    return String(value);
  }
}
