/**
 * @fileoverview Vitest runner configuration used by Angular CLI `@angular/build:unit-test`
 * for JSDOM execution, ESM dependency inlining, Closure `goog.getMsg` dead-branch folding,
 * and 100% per-file V8 coverage thresholds.
 */

import { transform } from 'esbuild';
import MagicString from 'magic-string';
import type { Plugin } from 'vite';
import { defineConfig } from 'vitest/config';
import { dirname, resolve } from 'path';
import { fileURLToPath } from 'url';

const __dirname = dirname(fileURLToPath(import.meta.url));

/**
 * Normalizes Angular v22 AOT unoptimized test bundles while preserving V8 source maps:
 * 1. Replaces unused zero-arg JIT `ctorParameters` `() => []` closures and `forwardRef(() => X)`
 *    wrappers emitted inside `ɵsetClassMetadata`.
 * 2. Folds dead `if (false) { goog.getMsg(...); }` Google Closure branches.
 *
 * @returns Vite post-transform plugin.
 */
function foldDeadClosureBranchesPlugin(): Plugin {
  return {
    name: 'fold-angular-closure-branches',
    enforce: 'post',
    async transform(code: string, id: string) {
      const hasMeta = code.includes('setClassMetadata');
      const hasGoogMsg = code.includes('goog.getMsg');
      const hasTwoWay = code.includes('twoWayBindingSet');
      if (!hasMeta && !hasGoogMsg && !hasTwoWay) {
        return null;
      }

      let currentCode = code;
      let magicMap: ReturnType<MagicString['generateMap']> | undefined;

      if (hasMeta || hasTwoWay) {
        const ms = new MagicString(currentCode);
        let mutated = false;

        const ctorRe = /,\s*\(\)\s*=>\s*\[\]\s*,/g;
        let m = ctorRe.exec(currentCode);
        while (m !== null) {
          ms.overwrite(m.index, m.index + m[0].length, ', null,');
          mutated = true;
          m = ctorRe.exec(currentCode);
        }

        const fwdRe = /\b[A-Za-z0-9_$]+\.forwardRef\(\s*\(\)\s*=>\s*([A-Za-z0-9_$]+)\s*\)/g;
        let fm = fwdRe.exec(currentCode);
        while (fm !== null) {
          ms.overwrite(fm.index, fm.index + fm[0].length, fm[1] ?? '');
          mutated = true;
          fm = fwdRe.exec(currentCode);
        }

        const twoWayRe =
          /([A-Za-z0-9_$\\.]*twoWayBindingSet\((?:[^()]|\([^()]*\))+\))\s*\|\|\s*\((?:[^()]|\([^()]*\))+\)/g;
        let twm = twoWayRe.exec(currentCode);
        while (twm !== null) {
          ms.overwrite(twm.index, twm.index + twm[0].length, twm[1] ?? '');
          mutated = true;
          twm = twoWayRe.exec(currentCode);
        }

        if (mutated) {
          currentCode = ms.toString();
          magicMap = ms.generateMap({ hires: true, source: id });
        }
      }

      if (!hasGoogMsg) {
        return magicMap ? { code: currentCode, map: magicMap } : null;
      }

      const res = await transform(currentCode, {
        loader: 'js',
        minifySyntax: true,
        sourcemap: true,
        sourcefile: id,
      });
      return { code: res.code, map: res.map };
    },
  };
}

export default defineConfig({
  plugins: [foldDeadClosureBranchesPlugin()],
  resolve: {
    alias: [
      {
        find: /^@material\/material-color-utilities$/,
        replacement: resolve(__dirname, 'node_modules/@material/material-color-utilities/index.js'),
      },
      {
        find: /^typescript$/,
        replacement: resolve(__dirname, 'node_modules/typescript/lib/typescript.js'),
      },
    ],
  },
  test: {
    globals: true,
    environment: 'jsdom',
    server: {
      deps: {
        inline: [/@material\/material-color-utilities/],
      },
    },
    coverage: {
      reportOnFailure: true,
      thresholds: {
        lines: 100,
        functions: 100,
        branches: 100,
        statements: 100,
        perFile: true,
      },
    },
  },
});
