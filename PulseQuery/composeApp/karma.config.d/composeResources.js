/**
 * @fileoverview Karma server configuration serving Compose Multiplatform `.cvr` string bundles
 * and configuring Mocha test timeouts during `jsBrowserTest` and `wasmJsBrowserTest`.
 */
const path = require("path");

const isWasm = config.basePath.includes(path.sep + "wasm" + path.sep);
const target = isWasm ? "wasmJs" : "js";
const resDir = path.resolve(
  config.basePath,
  "../../../../composeApp/build/processedResources",
  target,
  "main"
);

const normalizedResDir = resDir.split(path.sep).join("/");
const slashPrefix = normalizedResDir.startsWith("/") ? "" : "/";

config.set({
  browserNoActivityTimeout: 120000,
  browserDisconnectTimeout: 30000,
  client: {
    ...(config.client || {}),
    mocha: {
      ...((config.client && config.client.mocha) || {}),
      timeout: 60000,
    },
  },
  files: [
    ...config.files,
    {
      pattern: path.join(resDir, "**/*"),
      watched: false,
      included: false,
      served: true,
      nocache: false,
    },
  ],
  proxies: {
    ...config.proxies,
    "/composeResources/":
      "/absolute" + slashPrefix + normalizedResDir + "/composeResources/",
  },
});
