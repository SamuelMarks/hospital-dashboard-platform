/**
 * @fileoverview Unit tests for browser and in-memory storage utilities (`storage.utils.ts`).
 */

import { createMemoryStorage, getSafeStorage, safeStorage } from './storage.utils';
import { describe, expect, it } from 'vitest';

describe('storage.utils', () => {
  it('should support full in-memory Storage round-trips', () => {
    const mem = createMemoryStorage();
    expect(mem.getItem('unknown')).toBeNull();
    mem.setItem('a', 'valA');
    expect(mem.getItem('a')).toBe('valA');
    expect(mem.length).toBe(1);
    expect(mem.key(0)).toBe('a');
    expect(mem.key(99)).toBeNull();

    mem.removeItem('a');
    expect(mem.getItem('a')).toBeNull();
    expect(mem.length).toBe(0);

    mem.setItem('b', 'valB');
    mem.clear();
    expect(mem.length).toBe(0);
    expect(mem.getItem('b')).toBeNull();
  });

  it('should perform browser round-trips via getSafeStorage and fall back on SecurityError or QuotaExceededError', () => {
    const storage = getSafeStorage();
    storage.setItem('pulse_probe_key', 'probe_val');
    expect(storage.getItem('pulse_probe_key')).toBe('probe_val');
    storage.removeItem('pulse_probe_key');
    expect(storage.getItem('pulse_probe_key')).toBeNull();

    const originalLocalStorage = window.localStorage;
    try {
      // Simulate SecurityError when accessing window.localStorage getter
      Object.defineProperty(window, 'localStorage', {
        get: () => {
          throw new DOMException('Blocked by sandbox policy', 'SecurityError');
        },
        configurable: true,
      });

      const securityFallback = getSafeStorage();
      securityFallback.setItem('fallback_k', '123');
      expect(securityFallback.getItem('fallback_k')).toBe('123');
      securityFallback.removeItem('fallback_k');
      expect(securityFallback.getItem('fallback_k')).toBeNull();

      // Simulate QuotaExceededError during setItem probe
      Object.defineProperty(window, 'localStorage', {
        value: {
          getItem: () => null,
          setItem: () => {
            throw new DOMException('Storage quota exceeded', 'QuotaExceededError');
          },
          removeItem: () => undefined,
          clear: () => undefined,
          key: () => null,
          length: 0,
        } satisfies Storage,
        configurable: true,
      });

      const quotaFallback = getSafeStorage();
      quotaFallback.setItem('quota_k', 'recovered');
      expect(quotaFallback.getItem('quota_k')).toBe('recovered');
      quotaFallback.clear();
      expect(quotaFallback.length).toBe(0);
    } finally {
      Object.defineProperty(window, 'localStorage', {
        value: originalLocalStorage,
        configurable: true,
      });
    }
  });

  it('should persist and clear entries through the exported safeStorage singleton', () => {
    safeStorage.setItem('singleton_k', 'v1');
    expect(safeStorage.getItem('singleton_k')).toBe('v1');
    safeStorage.removeItem('singleton_k');
    expect(safeStorage.getItem('singleton_k')).toBeNull();
  });
});
