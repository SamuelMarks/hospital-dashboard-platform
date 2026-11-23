#!/bin/sh
# ## Overview
# Generates both the Angular TypeScript client and Kotlin Multiplatform (KMP)
# client from the Backend OpenAPI schema using POSIX /bin/sh.
# ## Usage
# ./generate_client.sh

set -feu

if [ "${SCRIPT_NAME-}" ]; then
  THIS_FILE="${SCRIPT_NAME}"
elif [ "${BASH_SOURCE-}" ]; then
  THIS_FILE="${BASH_SOURCE}"
elif [ "${ZSH_VERSION-}" ]; then
  # shellcheck disable=SC2296
  THIS_FILE="${(%):-%x}"
else
  THIS_FILE="${0}"
fi

case "${STACK+x}" in
  *':'"${THIS_FILE}"':'*)
    printf '[STOP]     processing "%s"\n' "${THIS_FILE}" >&2
    if (return 0 2>/dev/null); then return; else exit 0; fi ;;
  *) printf '[CONTINUE] processing "%s"\n' "${THIS_FILE}" >&2 ;;
esac
export STACK="${STACK:-}${THIS_FILE}"':'
SCRIPT_DIR=$(CDPATH='' cd -- "$(dirname -- "${THIS_FILE}")" && pwd)
: "${LIBSCRIPT_ROOT_DIR:=$(d="$SCRIPT_DIR"; while [ ! -f "$d/libscript.sh" ]; do n="${d%/*}"; [ -z "$n" ] && n="/"; [ "$d" = "$n" ] && break; d="$n"; done; printf '%s\n' "$d")}"
BACKEND_DIR="${SCRIPT_DIR}/pulse-query-backend"
FRONTEND_DEST="${SCRIPT_DIR}/pulse-query-ng-web/src/app/api-client"
KMP_DEST="${SCRIPT_DIR}/PulseQuery/composeApp/src/commonMain/kotlin/io/healthplatform/pulsequery/api"
SCHEMA_FILE="${BACKEND_DIR}/openapi.json"
TMP_KMP_DIR="${SCRIPT_DIR}/.tmp_kmp_client_gen"

export UV_CACHE_DIR="${UV_CACHE_DIR:-/tmp/uv_cache}"
export UV_LINK_MODE="${UV_LINK_MODE:-copy}"
export npm_config_cache="${npm_config_cache:-/tmp/npm_cache}"

echo '=================================================='
echo 'Starting Full-Stack Client Generation Process'
echo '=================================================='

echo ''
echo 'Step 1: Extracting OpenAPI JSON from Backend...'
(
  cd "$BACKEND_DIR"
  uv run python scripts/extract_openapi.py --output "$SCHEMA_FILE"
)

if [ ! -f "$SCHEMA_FILE" ]; then
  echo 'Error: openapi.json was not generated.' >&2
  exit 1
fi

for critical_type in "WidgetConfig" "GlobalFilterParams" "EnvironmentChecksSchema" "ExpectedConstraintsPayload" "JsonSchemaDefinition" "ServiceUnitConstraint" "OptimizationSolutionPayload" "SystemHealthResponse" "SystemDiagnosticsResponse" "ReingestResponse" "DashboardShareResponse" "ExperimentJobResponse" "async_poll"; do
  if ! grep -q "$critical_type" "$SCHEMA_FILE"; then
    echo "Error: Schema is missing critical type '$critical_type'." >&2
    exit 1
  fi
done

echo ''
echo 'Step 2: Cleaning old Angular client files (preserving *.spec.ts)...'
if [ -d "$FRONTEND_DEST" ]; then
  find "$FRONTEND_DEST" -type f ! -name '*.spec.ts' -delete
fi
mkdir -p "$FRONTEND_DEST"

echo ''
echo 'Step 3: Generating Angular TypeScript Client...'
if ! command -v npx >/dev/null 2>&1; then
  echo "Error: 'npx' is not installed. Please install Node.js." >&2
  exit 1
fi

npx -y @openapitools/openapi-generator-cli generate -i "$SCHEMA_FILE" -g typescript-angular -t "$SCRIPT_DIR/config/openapi-templates/typescript-angular" -o "$FRONTEND_DEST" --additional-properties=ngVersion=22.0.0,fileNaming=kebab-case --skip-validate-spec

rm -f "$FRONTEND_DEST/git_push.sh"

echo ''
echo 'Step 4: Generating Kotlin Multiplatform (KMP) Client...'
rm -rf "$TMP_KMP_DIR"
mkdir -p "$TMP_KMP_DIR"

npx -y @openapitools/openapi-generator-cli generate -i "$SCHEMA_FILE" -g kotlin --library multiplatform -t "$SCRIPT_DIR/config/openapi-templates/kotlin-multiplatform" -o "$TMP_KMP_DIR" --additional-properties=packageName=io.healthplatform.pulsequery.api,collectionType=list,dateLibrary=kotlinx-datetime --skip-validate-spec

rm -rf "$KMP_DEST/apis" "$KMP_DEST/models"
mkdir -p "$KMP_DEST/apis" "$KMP_DEST/models" "$KMP_DEST/infrastructure"

cp -r "$TMP_KMP_DIR/src/commonMain/kotlin/io/healthplatform/pulsequery/api/apis/." "$KMP_DEST/apis/"
cp -r "$TMP_KMP_DIR/src/commonMain/kotlin/io/healthplatform/pulsequery/api/models/." "$KMP_DEST/models/"

rm -rf "$TMP_KMP_DIR"

echo ''
echo 'Step 5: Synchronizing runtime overlays & verifying OpenAPI invariants...'
if [ -x "$BACKEND_DIR/.venv/bin/python" ]; then
  "$BACKEND_DIR/.venv/bin/python" "$SCRIPT_DIR/scripts/normalize_api_client.py"
else
  python3 "$SCRIPT_DIR/scripts/normalize_api_client.py"
fi

echo ''
echo 'Step 6: Formatting generated Kotlin Multiplatform sources with KtLint...'
(
  cd "$SCRIPT_DIR/PulseQuery"
  ./gradlew --quiet ktlintFormat
)

echo ''
echo '=================================================='
echo 'Full-Stack Client Generation Complete!'
echo "OpenAPI Spec:   $SCHEMA_FILE"
echo "Angular Client: $FRONTEND_DEST"
echo "KMP Client:     $KMP_DEST"
echo '=================================================='
