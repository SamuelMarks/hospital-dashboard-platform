@echo off
:: # generate_client.cmd
::
:: ## Overview
:: Generates both the Angular TypeScript client and Kotlin Multiplatform (KMP)
:: client from the Backend OpenAPI schema on Windows.
::
:: ## Usage
:: generate_client.cmd

setlocal EnableDelayedExpansion
set "THIS_FILE=%~f0"

if defined STACK (
    echo "!STACK!" | findstr /I /C:":!THIS_FILE!:" >nul 2>&1
    if not errorlevel 1 (
        echo [STOP] processing "!THIS_FILE!" >&2
        exit /b 0
    )
)
set "STACK=%STACK%:!THIS_FILE!:"

set "SCRIPT_DIR=%~dp0"
if "%SCRIPT_DIR:~-1%"=="\" set "SCRIPT_DIR=%SCRIPT_DIR:~0,-1%"
if not defined LIBSCRIPT_ROOT_DIR (
    set "LIBSCRIPT_ROOT_DIR=%SCRIPT_DIR%"
)
set "BACKEND_DIR=%SCRIPT_DIR%\pulse-query-backend"
set "FRONTEND_DEST=%SCRIPT_DIR%\pulse-query-ng-web\src\app\api-client"
set "KMP_DEST=%SCRIPT_DIR%\PulseQuery\composeApp\src\commonMain\kotlin\io\healthplatform\pulsequery\api"
set "SCHEMA_FILE=%BACKEND_DIR%\openapi.json"
set "TMP_KMP_DIR=%SCRIPT_DIR%\.tmp_kmp_client_gen"

echo ==================================================
echo Starting Full-Stack Client Generation Process
echo ==================================================

echo.
echo Step 1: Extracting OpenAPI JSON from Backend...
pushd "%BACKEND_DIR%"
call uv run python scripts/extract_openapi.py --output "%SCHEMA_FILE%"
if errorlevel 1 (
    popd
    exit /b 1
)
popd

if not exist "%SCHEMA_FILE%" (
    echo Error: openapi.json was not generated. 1>&2
    exit /b 1
)

for %%T in ("WidgetConfig" "GlobalFilterParams" "EnvironmentChecksSchema" "ExpectedConstraintsPayload" "JsonSchemaDefinition" "ServiceUnitConstraint" "OptimizationSolutionPayload" "SystemHealthResponse" "SystemDiagnosticsResponse" "ReingestResponse" "DashboardShareResponse" "ExperimentJobResponse" "async_poll") do (
    findstr /C:%%T "%SCHEMA_FILE%" >nul
    if errorlevel 1 (
        echo Error: Schema is missing critical type %%T. 1>&2
        exit /b 1
    )
)

echo.
echo Step 2: Cleaning old Angular client files...
if exist "%FRONTEND_DEST%" rmdir /s /q "%FRONTEND_DEST%"
if not exist "%FRONTEND_DEST%" mkdir "%FRONTEND_DEST%"

echo.
echo Step 3: Generating Angular TypeScript Client...
call npx -y @openapitools/openapi-generator-cli generate -i "%SCHEMA_FILE%" -g typescript-angular -t "%SCRIPT_DIR%\config\openapi-templates\typescript-angular" -o "%FRONTEND_DEST%" --additional-properties=ngVersion=22.0.0,fileNaming=kebab-case --skip-validate-spec
if errorlevel 1 exit /b 1

if exist "%FRONTEND_DEST%\git_push.sh" del /f /q "%FRONTEND_DEST%\git_push.sh"

echo.
echo Step 4: Generating Kotlin Multiplatform (KMP) Client...
if exist "%TMP_KMP_DIR%" rmdir /s /q "%TMP_KMP_DIR%"
if not exist "%TMP_KMP_DIR%" mkdir "%TMP_KMP_DIR%"

call npx -y @openapitools/openapi-generator-cli generate -i "%SCHEMA_FILE%" -g kotlin --library multiplatform -t "%SCRIPT_DIR%\config\openapi-templates\kotlin-multiplatform" -o "%TMP_KMP_DIR%" --additional-properties=packageName=io.healthplatform.pulsequery.api,collectionType=list,dateLibrary=kotlinx-datetime --skip-validate-spec
if errorlevel 1 exit /b 1

if exist "%KMP_DEST%\apis" rmdir /s /q "%KMP_DEST%\apis"
if exist "%KMP_DEST%\models" rmdir /s /q "%KMP_DEST%\models"
if not exist "%KMP_DEST%\apis" mkdir "%KMP_DEST%\apis"
if not exist "%KMP_DEST%\models" mkdir "%KMP_DEST%\models"
if not exist "%KMP_DEST%\infrastructure" mkdir "%KMP_DEST%\infrastructure"

xcopy /E /I /Y "%TMP_KMP_DIR%\src\commonMain\kotlin\io\healthplatform\pulsequery\api\apis" "%KMP_DEST%\apis" >nul
xcopy /E /I /Y "%TMP_KMP_DIR%\src\commonMain\kotlin\io\healthplatform\pulsequery\api\models" "%KMP_DEST%\models" >nul
rmdir /s /q "%TMP_KMP_DIR%"

python "%SCRIPT_DIR%\scripts\normalize_api_client.py"
if errorlevel 1 exit /b 1

pushd "%SCRIPT_DIR%\PulseQuery"
call gradlew.bat --quiet ktlintFormat
if errorlevel 1 (
  popd
  exit /b 1
)
popd

echo.
echo ==================================================
echo Full-Stack Client Generation Complete^!
echo ==================================================
endlocal
