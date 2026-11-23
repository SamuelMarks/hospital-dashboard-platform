/**
 * @fileoverview Generated OpenAPI union model for Hospital Analytics Platform.
 */
export {};

/**
 * Recursive JSON output value (`string`, `number`, `boolean`, `null`, array, or object).
 */
export type JsonValueOutput =
  | string
  | number
  | boolean
  | null
  | JsonValueOutput[]
  | { readonly [key: string]: JsonValueOutput };
