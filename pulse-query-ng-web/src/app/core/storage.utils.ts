/**
 * @fileoverview Safe browser storage abstraction with automatic in-memory fallback
 * for server-side rendering and restricted storage environments.
 */

/**
 * Class-backed in-memory `Storage` implementation satisfying the DOM `Storage` interface
 * without unsafe type assertions.
 */
class MemoryStorage implements Storage {
  /** Dynamic string-keyed index signature required by DOM `Storage`. */
  readonly [name: string]: unknown;
  /** Backing key-value store. */
  private store: Record<string, string> = {};

  /**
   * Number of key-value pairs currently stored.
   *
   * @returns Count of stored entries.
   */
  get length(): number {
    return Object.keys(this.store).length;
  }

  /**
   * Clears all stored keys.
   */
  clear(): void {
    this.store = {};
  }

  /**
   * Retrieves the value stored at `key`, or `null` when absent.
   *
   * @param key - Storage key string.
   * @returns Stored string value or `null`.
   */
  getItem(key: string): string | null {
    return this.store[key] || null;
  }

  /**
   * Returns the key name at `idx`, or `null` when out of bounds.
   *
   * @param idx - Zero-based key index.
   * @returns Key string or `null`.
   */
  key(idx: number): string | null {
    return Object.keys(this.store)[idx] || null;
  }

  /**
   * Removes `key` from the in-memory store.
   *
   * @param key - Storage key string to delete.
   */
  removeItem(key: string): void {
    delete this.store[key];
  }

  /**
   * Writes `value` at `key` in the in-memory store.
   *
   * @param key - Storage key string.
   * @param value - Value serialized via `.toString()`.
   */
  setItem(key: string, value: string): void {
    this.store[key] = value.toString();
  }
}

/**
 * Creates an in-memory `Storage` instance for SSR and restricted browser environments.
 *
 * @returns An in-memory `Storage` compliant instance.
 */
export function createMemoryStorage(): Storage {
  return new MemoryStorage();
}

/**
 * Resolves safe local storage with automatic fallback.
 *
 * @returns Available window storage or memory storage fallback.
 */
export function getSafeStorage(): Storage {
  try {
    if (typeof window !== 'undefined' && window.localStorage) {
      const probeKey = '__pulse_storage_probe__';
      window.localStorage.setItem(probeKey, '1');
      window.localStorage.removeItem(probeKey);
      return window.localStorage;
    }
  } catch {
    // Fallback on SecurityError or QuotaExceededError
  }
  return createMemoryStorage();
}

/** Safe storage utility instance. */
export const safeStorage = getSafeStorage();
