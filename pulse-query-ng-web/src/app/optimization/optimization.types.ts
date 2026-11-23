/**
 * @fileoverview Domain types, canonical identifiers, LiteRT `.litertlm` binary header verification,
 * and runtime type guards for the Hospital Operations Optimization Workspace.
 */

import type {
  OptimizationUseCase as ApiOptimizationUseCase,
  QuickActionType as ApiQuickActionType,
} from '../api-client';

/** Canonical 10-byte `LITERTLM\x00\x01` magic header for Chrome/Android LiteRT INT4 artifacts. */
export const LITERT_MAGIC_BYTES: readonly number[] = [
  0x4c, 0x49, 0x54, 0x45, 0x52, 0x54, 0x4c, 0x4d, 0x00, 0x01,
];

/**
 * Verifies a Chrome WebGPU/Wasm `.litertlm` INT4 AWQ binary header and computes an FNV-1a digest.
 *
 * @param bytes - Raw `.litertlm` binary bytes.
 * @returns Validation status flag and hex digest string.
 */
export function verifyLitertHeaderBytes(bytes: Uint8Array): { valid: boolean; digestHex: string } {
  if (bytes.length < LITERT_MAGIC_BYTES.length + 6) {
    return { valid: false, digestHex: '00000000' };
  }
  for (let i = 0; i < LITERT_MAGIC_BYTES.length; i += 1) {
    if (bytes[i] !== LITERT_MAGIC_BYTES[i]) {
      return { valid: false, digestHex: '00000000' };
    }
  }
  let hash = 0x811c9dc5;
  for (const byteVal of bytes) {
    hash ^= byteVal;
    hash = Math.imul(hash, 0x01000193) >>> 0;
  }
  return { valid: true, digestHex: hash.toString(16).padStart(8, '0') };
}

/** Clinical optimization use case union type. */
export type OptimizationUseCase = ApiOptimizationUseCase;

/** One-click Quick Action identifier union type. */
export type QuickActionType = ApiQuickActionType;

/** Partner hospital institution identifier literal union matching backend `InstitutionId`. */
export type InstitutionId =
  | 'stanford_childrens'
  | 'stanford_health_care'
  | 'chop'
  | 'childrens_mercy_kc'
  | 'rady_childrens_ucsd'
  | 'ucsd_health'
  | 'mgh';

/** Ordered list of valid partner hospital `InstitutionId` values. */
export const KNOWN_INSTITUTION_IDS: readonly InstitutionId[] = [
  'stanford_childrens',
  'stanford_health_care',
  'chop',
  'childrens_mercy_kc',
  'rady_childrens_ucsd',
  'ucsd_health',
  'mgh',
];

/** Optimization Model Compendium or provider-scoped Arena model identifier union matching backend `ModelId`. */
export type OptimizationModelId =
  | 'gemini-2.5-pro'
  | 'medgemma-27b-text-it'
  | 'vaultgemma-9b'
  | 'gemma4:26b'
  | 'deepseek-r1'
  | 'llama-3.3-70b'
  | 'litert-medgemma-4b-int4'
  | `${string}:${string}`
  | `${string}/${string}`;

/** Ordered list of canonical Optimization Model Compendium identifiers. */
export const COMPENDIUM_MODEL_IDS: readonly OptimizationModelId[] = [
  'gemini-2.5-pro',
  'medgemma-27b-text-it',
  'vaultgemma-9b',
  'gemma4:26b',
  'deepseek-r1',
  'llama-3.3-70b',
  'litert-medgemma-4b-int4',
];

/**
 * Runtime type guard verifying whether a raw string is a valid `InstitutionId`.
 *
 * @param value - Candidate institution identifier string.
 * @returns True when `value` matches a configured partner hospital `InstitutionId`.
 */
export function isInstitutionId(value: string): value is InstitutionId {
  return KNOWN_INSTITUTION_IDS.some((id) => id === value);
}

/**
 * Normalizes a candidate institution string into a strongly typed `InstitutionId`.
 *
 * @param raw - Candidate institution identifier string.
 * @returns Validated `InstitutionId`, defaulting to `'stanford_childrens'`.
 */
export function toInstitutionId(raw: string): InstitutionId {
  const trimmed = raw.trim().toLowerCase();
  return isInstitutionId(trimmed) ? trimmed : 'stanford_childrens';
}

/**
 * Runtime type guard verifying whether a raw string is a valid `OptimizationModelId`.
 *
 * @param value - Candidate model identifier string.
 * @returns True when `value` matches a compendium model or `provider:model` / `provider/model` identifier.
 */
export function isOptimizationModelId(value: string): value is OptimizationModelId {
  return (
    COMPENDIUM_MODEL_IDS.some((id) => id === value) || value.includes(':') || value.includes('/')
  );
}

/**
 * Normalizes a candidate model string into a strongly typed `OptimizationModelId`.
 *
 * @param raw - Candidate model identifier string.
 * @returns Validated `OptimizationModelId`, defaulting to `'gemini-2.5-pro'`.
 */
export function toOptimizationModelId(raw: string): OptimizationModelId {
  const trimmed = raw.trim();
  return isOptimizationModelId(trimmed) ? trimmed : 'gemini-2.5-pro';
}

/**
 * Runtime type guard verifying whether a raw string is a valid `OptimizationUseCase`.
 *
 * @param value - Raw string value (e.g., from URL query parameters).
 * @returns True if `value` is `'service_unit'`, `'surgical_scheduling'`, or `'staffing_optimization'`.
 */
export function isOptimizationUseCase(
  value: string | null | undefined,
): value is OptimizationUseCase {
  return (
    value === 'service_unit' || value === 'surgical_scheduling' || value === 'staffing_optimization'
  );
}
