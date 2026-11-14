/**
 * @fileoverview OpenAPI parameter metadata types and serialization style definitions.
 */
export {};

/**
 * Standard parameter styles defined by the OpenAPI specification.
 */
export type StandardParamStyle =
  'matrix' | 'label' | 'form' | 'simple' | 'spaceDelimited' | 'pipeDelimited' | 'deepObject';

/**
 * Extended parameter styles including JSON serialization.
 */
export type ParamStyle = StandardParamStyle | 'json';

/**
 * Supported OpenAPI primitive and composite data types.
 */
export type DataType = 'number' | 'integer' | 'string' | 'boolean' | 'object' | 'array' | 'Date';

/**
 * Supported OpenAPI string/number format modifiers.
 */
export type DataFormat =
  | 'int32'
  | 'int64'
  | 'float'
  | 'double'
  | 'byte'
  | 'binary'
  | 'date'
  | 'date-time'
  | 'password'
  | 'uuid'
  | (string & {});

/**
 * Supported HTTP request parameter locations.
 */
export type ParamLocation = 'query' | 'header' | 'path' | 'cookie';

/**
 * Metadata and runtime value describing a single OpenAPI operation parameter.
 */
export interface Param {
  /** Parameter identifier in the OpenAPI schema. */
  name: string;
  /** Runtime value passed by the caller. */
  value: unknown;
  /** Location where the parameter is serialized (`path`, `query`, `header`, `cookie`). */
  in: ParamLocation;
  /** OpenAPI serialization style. */
  style: ParamStyle;
  /** Whether composite values should be exploded into separate key-value pairs. */
  explode: boolean;
  /** OpenAPI data type name. */
  dataType: DataType;
  /** Optional OpenAPI format modifier. */
  dataFormat: DataFormat | undefined;
}
