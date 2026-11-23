/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Request model for generating SQL from natural language.
 */
export interface SQLGenerationRequest {
  /** Natural-language clinical question to translate into DuckDB SQL. */
  prompt: string;
}
