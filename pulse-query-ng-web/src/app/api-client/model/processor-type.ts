/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Generated OpenAPI model `ProcessorType`.
 */
export const ProcessorType = {
  /** Enumerated value `'SQL'`. */
  Sql: 'SQL',
  /** Enumerated value `'OLLAMA'`. */
  Ollama: 'OLLAMA',
  /** Enumerated value `'ANY_LLM'`. */
  AnyLlm: 'ANY_LLM',
  /** Enumerated value `'GEMMA_4_SQL'`. */
  Gemma4Sql: 'GEMMA_4_SQL',
  /** Enumerated value `'GEMINI'`. */
  Gemini: 'GEMINI',
} as const;

/**
 * Union type of supported `ProcessorType` literal values.
 */
export type ProcessorType = (typeof ProcessorType)[keyof typeof ProcessorType];
