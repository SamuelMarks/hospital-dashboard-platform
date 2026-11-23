/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Generated OpenAPI model `LlmConnectionStatus`.
 */
export const LlmConnectionStatus = {
  /** Enumerated value `'connected'`. */
  Connected: 'connected',
  /** Enumerated value `'degraded'`. */
  Degraded: 'degraded',
  /** Enumerated value `'offline'`. */
  Offline: 'offline',
  /** Enumerated value `'unconfigured'`. */
  Unconfigured: 'unconfigured',
  /** Enumerated value `'auth_error'`. */
  AuthError: 'auth_error',
  /** Enumerated value `'crashed'`. */
  Crashed: 'crashed',
  /** Enumerated value `'error'`. */
  Error: 'error',
} as const;

/**
 * Union type of supported `LlmConnectionStatus` literal values.
 */
export type LlmConnectionStatus = (typeof LlmConnectionStatus)[keyof typeof LlmConnectionStatus];
