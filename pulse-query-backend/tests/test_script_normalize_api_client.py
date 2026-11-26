"""Unit tests for root `scripts/normalize_api_client.py` Mustache template sync & `Result`-based verifier."""

from __future__ import annotations

from pathlib import Path
import runpy
import sys

import pytest

REPO_ROOT = Path(__file__).resolve().parents[2]
ROOT_SCRIPTS = REPO_ROOT / "scripts"
if str(ROOT_SCRIPTS) not in sys.path:
  sys.path.insert(0, str(ROOT_SCRIPTS))

import normalize_api_client  # noqa: E402


def test_sync_and_verify_real_workspace_clients() -> None:
  """Verifies `main()` and `run_cli_entrypoint()` succeed against the real workspace clients."""
  assert normalize_api_client.main() == normalize_api_client.Ok(None)
  assert normalize_api_client.run_cli_entrypoint() == 0
  with pytest.raises(SystemExit) as exc_info:
    runpy.run_path(str(REPO_ROOT / "scripts" / "normalize_api_client.py"), run_name="__main__")
  assert exc_info.value.code == 0


def test_sync_angular_runtime_templates_and_invariants(
  tmp_path: Path,
  capsys: pytest.CaptureFixture[str],
) -> None:
  """
  Tests missing directories, `git_push.sh` removal, `.openapi-generator-ignore` updates,

  and `Result` (`Ok` / `Err`) invariant branches for Angular `@Service()` and KMP `!!` checks.

  Args:
      tmp_path (Path): Temporary directory provided by pytest.
      capsys (pytest.CaptureFixture[str]): Standard output/error capture fixture.
  """
  nl = chr(10)

  # Non-existent directories return Ok(None)
  assert normalize_api_client.sync_angular_runtime_templates(
    tmp_path / "missing-ng", tmp_path / "missing-tpl"
  ) == normalize_api_client.Ok(None)
  assert normalize_api_client.verify_angular_client_invariants(tmp_path / "missing-ng") == normalize_api_client.Ok(None)
  assert normalize_api_client.verify_kmp_client_invariants(tmp_path / "missing-kmp") == normalize_api_client.Ok(None)

  # Existing client without api/ or .openapi-generator-ignore, and empty templates dir
  client_dir = tmp_path / "ng-client"
  tpl_dir = tmp_path / "templates"
  client_dir.mkdir()
  tpl_dir.mkdir()
  assert normalize_api_client.sync_angular_runtime_templates(client_dir, tpl_dir) == normalize_api_client.Ok(None)
  assert normalize_api_client.verify_angular_client_invariants(client_dir) == normalize_api_client.Ok(None)

  # Populate a template, legacy api.module.ts, index.ts, git_push.sh, and .openapi-generator-ignore
  (tpl_dir / "param.mustache").write_text(f"/** @fileoverview Param. */{nl}export {{}};{nl}", encoding="utf-8")
  (client_dir / "api.module.ts").write_text(f"export class ApiModule {{}}{nl}", encoding="utf-8")
  (client_dir / "index.ts").write_text(
    f"export * from './provide-api';{nl}export * from './api.module';{nl}", encoding="utf-8"
  )
  (client_dir / "git_push.sh").write_text(f"#!/bin/sh{nl}", encoding="utf-8")
  (client_dir / ".openapi-generator-ignore").write_text(f"README.md{nl}", encoding="utf-8")

  assert normalize_api_client.sync_angular_runtime_templates(client_dir, tpl_dir) == normalize_api_client.Ok(None)
  assert (client_dir / "param.ts").exists()
  assert not (client_dir / "api.module.ts").exists()
  assert "api.module" not in (client_dir / "index.ts").read_text(encoding="utf-8")
  assert not (client_dir / "git_push.sh").exists()
  assert "git_push.sh" in (client_dir / ".openapi-generator-ignore").read_text(encoding="utf-8")

  # Second call exercises idempotent .openapi-generator-ignore branch
  assert normalize_api_client.sync_angular_runtime_templates(client_dir, tpl_dir) == normalize_api_client.Ok(None)

  # Forbidden api.module.ts invariant check
  (client_dir / "api.module.ts").write_text(f"export class ApiModule {{}}{nl}", encoding="utf-8")
  ng_mod_err = normalize_api_client.verify_angular_client_invariants(client_dir)
  assert isinstance(ng_mod_err, normalize_api_client.Err)
  assert "@NgModule is forbidden" in ng_mod_err.error
  (client_dir / "api.module.ts").unlink()

  # Angular invariant checks: valid @Service(), missing @Service(), and forbidden constructor(
  api_dir = client_dir / "api"
  api_dir.mkdir()
  model_dir = client_dir / "model"
  model_dir.mkdir()

  # Verify enrich_angular_generated_jsdoc replaces Property `x`. and Parameter `x`. stubs
  (model_dir / "clean.ts").write_text(f"/** @fileoverview Clean. */{nl}export interface Clean {{}}{nl}", encoding="utf-8")
  (model_dir / "with_attrs.ts").write_text(
    f"/**{nl} * Row.{nl} * Attributes: unit (str): Ward unit name. beds (int): Bed count.{nl} */{nl}"
    f"export interface WithAttrs {{{nl}  /** Property `unit`. */{nl}  unit: string;{nl}"
    f"  /** Property `other`. */{nl}  other: number;{nl}}}{nl}",
    encoding="utf-8",
  )
  (model_dir / "no_attrs.ts").write_text(
    f"/** Plain schema. */{nl}export type NoIntf = {{{nl}  /** Property `flag`. */{nl}  flag: boolean;{nl}}};{nl}",
    encoding="utf-8",
  )
  (api_dir / "doc.service.ts").write_text(
    f"@Service(){nl}export class DocService extends BaseService {{{nl}"
    f"  /**{nl}   * @endpoint GET /api/v1/items/{{id}}{nl}   * @param id Parameter `id`.{nl}"
    f"   * @param options.transferCache Optional transferCache.{nl}"
    f"   * @returns Observable emitting the API response.{nl}   */{nl}"
    f"  getItem(id: string): void {{ if (!id) {{ throw new Error('missing'); }} }}{nl}}}{nl}",
    encoding="utf-8",
  )
  normalize_api_client.enrich_angular_generated_jsdoc(client_dir)
  enriched_model = (model_dir / "with_attrs.ts").read_text(encoding="utf-8")
  assert "Ward unit name." in enriched_model
  assert "Serialized `other` field of `WithAttrs` schema." in enriched_model
  assert "Property `" not in (model_dir / "no_attrs.ts").read_text(encoding="utf-8")
  enriched_svc = (api_dir / "doc.service.ts").read_text(encoding="utf-8")
  assert "Request `id` argument for `GET /api/v1/items/{id}`." in enriched_svc
  assert "@throws {Error}" in enriched_svc
  assert "Parameter `" not in enriched_svc

  svc_file = api_dir / "sample.service.ts"
  svc_file.write_text(f"@Service(){nl}export class SampleService extends BaseService {{}}{nl}", encoding="utf-8")
  assert normalize_api_client.verify_angular_client_invariants(client_dir) == normalize_api_client.Ok(None)

  svc_file.write_text(f"export class SampleService extends BaseService {{}}{nl}", encoding="utf-8")
  missing_svc_err = normalize_api_client.verify_angular_client_invariants(client_dir)
  assert isinstance(missing_svc_err, normalize_api_client.Err)
  assert "missing @Service" in missing_svc_err.error
  assert (
    normalize_api_client.run_cli_entrypoint(
      client_dir=client_dir, kmp_dir=tmp_path / "missing-kmp", templates_dir=tpl_dir
    )
    == 1
  )
  assert "missing @Service" in capsys.readouterr().err

  svc_file.write_text(
    f"@Service(){nl}export class SampleService extends BaseService {{ constructor() {{ super(); }} }}{nl}",
    encoding="utf-8",
  )
  ctor_err = normalize_api_client.verify_angular_client_invariants(client_dir)
  assert isinstance(ctor_err, normalize_api_client.Err)
  assert "without constructor" in ctor_err.error

  svc_file.write_text(f"@Service(){nl}export class SampleService extends BaseService {{}}{nl}", encoding="utf-8")

  # KMP invariant checks: clean file vs forbidden !! vs forbidden HttpResponse< in apis/
  kmp_dir = tmp_path / "kmp"
  kmp_apis_dir = kmp_dir / "apis"
  kmp_apis_dir.mkdir(parents=True)
  kt_file = kmp_apis_dir / "SampleApi.kt"
  kt_file.write_text(
    f"package sample{nl}class SampleApi {{ suspend fun ok(): Result<Unit> = TODO() }}{nl}", encoding="utf-8"
  )
  assert normalize_api_client.verify_kmp_client_invariants(kmp_dir) == normalize_api_client.Ok(None)
  assert normalize_api_client.main(
    client_dir=client_dir, kmp_dir=kmp_dir, templates_dir=tpl_dir
  ) == normalize_api_client.Ok(None)

  kt_file.write_text(
    f"package sample{nl}class SampleApi {{ suspend fun bad(): HttpResponse<Unit> = TODO() }}{nl}", encoding="utf-8"
  )
  http_err = normalize_api_client.verify_kmp_client_invariants(kmp_dir)
  assert isinstance(http_err, normalize_api_client.Err)
  assert "must return Result<T>" in http_err.error
  assert normalize_api_client.main(client_dir=client_dir, kmp_dir=kmp_dir, templates_dir=tpl_dir) == http_err

  kt_file.write_text(f"package sample{nl}val bad = x!!{nl}", encoding="utf-8")
  bang_err = normalize_api_client.verify_kmp_client_invariants(kmp_dir)
  assert isinstance(bang_err, normalize_api_client.Err)
  assert "forbidden non-null" in bang_err.error

  kt_file.write_text(f"package sample{nl}val bad: kotlin.Any = 1{nl}", encoding="utf-8")
  any_err = normalize_api_client.verify_kmp_client_invariants(kmp_dir)
  assert isinstance(any_err, normalize_api_client.Err)
  assert "kotlin.Any" in any_err.error


def test_kmp_codec_synthesis_ts_normalization_and_contract_generator(tmp_path: Path) -> None:
  """
  Exercises KMP `JsonObjectSerializer` synthesis, TS `Array<T>` / union normalization,

  HTTP contract spec generation, and `generate_kmp_contract_tests` edge branches on temporary fixtures.

  Args:
      tmp_path (Path): Temporary directory provided by pytest.
  """
  import generate_kmp_contract_tests

  nl = chr(10)
  ng_dir = tmp_path / "ng"
  ng_model = ng_dir / "model"
  ng_api = ng_dir / "api"
  ng_model.mkdir(parents=True)
  ng_api.mkdir(parents=True)

  # Cover SPECIAL_NG_UNION_MODELS + Array<A | B> + unused import pruning + STRICTLY_TYPED_NG_MODEL_FILES error
  normalize_api_client.enrich_angular_generated_jsdoc(tmp_path / "empty-ng-dir")
  empty_api_ng = tmp_path / "empty-api-ng"
  (empty_api_ng / "api").mkdir(parents=True)
  normalize_api_client.enrich_angular_generated_jsdoc(empty_api_ng)

  (ng_model / "sql-scalar.ts").write_text("export interface SqlScalar {}", encoding="utf-8")
  (ng_model / "models.ts").write_text("export * from './sql-scalar';", encoding="utf-8")
  (ng_model / "bare_comment.ts").write_text("/** Header note. */\n", encoding="utf-8")
  (ng_model / "nested_arr.ts").write_text(
    f"import {{ UsedType, UnusedType }} from './other';{nl}"
    f"import {{ TotallyUnused }} from './unused';{nl}"
    f"export interface NestedArr {{{nl}"
    f"  items: Array<Array<string | number>>;{nl}"
    f"  tags: Array<UsedType>;{nl}"
    f"  dict: {{ [key: string]: number; }};{nl}"
    f"  loose: {{ [key: string]: any; }};{nl}"
    f"}}{nl}",
    encoding="utf-8",
  )
  # Service with no class, service with no ops, and service with real ops (with & without httpHeaderAccept)
  (ng_api / "empty.service.ts").write_text("export const x = 1;", encoding="utf-8")
  no_dec_err = normalize_api_client.verify_angular_client_invariants(ng_dir)
  assert isinstance(no_dec_err, normalize_api_client.Err)
  (ng_api / "empty.service.ts").write_text("@Service()\nexport const x = 1;", encoding="utf-8")
  (ng_api / "noops.service.ts").write_text(
    "@Service()\nexport class NoOpsService extends BaseService {}", encoding="utf-8"
  )
  (ng_api / "ops.service.ts").write_text(
    f"@Service(){nl}"
    f"export class OpsService extends BaseService {{{nl}"
    f"  public listItems({nl}"
    f"    // comment line inside signature{nl}"
    f"    limit?: number,{nl}"
    f"    reqId: string,{nl}"
    f"    observe: 'body' | 'events' | 'response' = 'body',{nl}"
    f"    reportProgress = false,{nl}"
    f"    options?: {{ context?: HttpContext; transferCache?: boolean }},{nl}"
    f"  ): Observable<unknown> {{{nl}"
    f"    return this.executeRequest(this.httpClient, 'get', 'http://localhost/items', {{}});{nl}"
    f"  }}{nl}"
    f"}}{nl}",
    encoding="utf-8",
  )
  normalize_api_client.enrich_angular_generated_jsdoc(ng_dir)
  assert "((string | number)[])[]" in (ng_model / "nested_arr.ts").read_text(encoding="utf-8")
  assert "UnusedType" not in (ng_model / "nested_arr.ts").read_text(encoding="utf-8")
  assert "TotallyUnused" not in (ng_model / "nested_arr.ts").read_text(encoding="utf-8")
  assert "export {};" in (ng_model / "bare_comment.ts").read_text(encoding="utf-8")
  assert (ng_api / "api-services.spec.ts").exists()
  # Idempotent second call when spec already matches
  normalize_api_client.enrich_angular_generated_jsdoc(ng_dir)

  (ng_api / "ctor.service.ts").write_text(
    "@Service()\nexport class BadCtorService { constructor() {} }\n", encoding="utf-8"
  )
  ctor_err = normalize_api_client.verify_angular_client_invariants(ng_dir)
  assert isinstance(ctor_err, normalize_api_client.Err)
  (ng_api / "ctor.service.ts").unlink()

  (ng_model / "widget-response.ts").write_text("export type X = Record<string, unknown>;", encoding="utf-8")
  strict_err = normalize_api_client.verify_angular_client_invariants(ng_dir)
  assert isinstance(strict_err, normalize_api_client.Err)

  # Fresh KMP overlays + model codec synthesis (obsolete file, AnyOf*, Instant, double int default, nested enum, DashboardsApi)
  kmp_tpl = tmp_path / "kmp-tpl"
  (kmp_tpl / "overlays" / "infrastructure").mkdir(parents=True)
  (kmp_tpl / "overlays" / "models").mkdir(parents=True)
  (kmp_tpl / "overlays" / "infrastructure" / "Inf.kt").write_text("/** Inf. */\npackage inf\n", encoding="utf-8")
  (kmp_tpl / "overlays" / "models" / "SqlScalar.kt").write_text("/** Scalar. */\npackage m\n", encoding="utf-8")

  kmp_dir = tmp_path / "kmp-gen"
  (kmp_dir / "infrastructure").mkdir(parents=True)
  models_dir = kmp_dir / "models"
  apis_dir = kmp_dir / "apis"
  models_dir.mkdir(parents=True)
  apis_dir.mkdir(parents=True)
  (models_dir / "SqlWidgetConfig.kt").write_text("old", encoding="utf-8")
  (models_dir / "AnyOfFoo.kt").write_text("old", encoding="utf-8")

  # Model with Instant, Double integer-literal default, (0.0).toDouble(), JsonObject, JsonPrimitive, List, Map, nested enum
  (models_dir / "AdminCustomModel.kt").write_text(
    f"/**{nl} * Doc.{nl} * Attributes:{nl} *     ts (str): Timestamp.{nl} */{nl}"
    f"package io.healthplatform.pulsequery.api.models{nl}"
    f"import io.healthplatform.pulsequery.api.models.AnyOfLessThanGreaterThan{nl}"
    f"import io.healthplatform.pulsequery.api.models.JsonPrimitive{nl}"
    f"import kotlinx.serialization.*{nl}import kotlinx.serialization.descriptors.*{nl}import kotlinx.serialization.encoding.*{nl}"
    f"@Serializable{nl}"
    f"data class AdminCustomModel({nl}"
    f"    /** Serialized `ts` field of [AdminCustomModel]. */{nl}"
    f'    @SerialName(value = "ts") @Required val ts: kotlin.time.Instant,{nl}'
    f"    /** Optional `ratio` field of [AdminCustomModel]. */{nl}"
    f'    @SerialName(value = "ratio") val ratio: kotlin.Double? = 5,{nl}'
    f'    @SerialName(value = "zero_d") val zeroD: kotlin.Double? = (0.0).toDouble(),{nl}'
    f'    @SerialName(value = "obj") val obj: kotlinx.serialization.json.JsonObject? = null,{nl}'
    f'    @SerialName(value = "elem") val elem: AnyOfLessThanGreaterThan? = null,{nl}'
    f'    @SerialName(value = "prim") val prim: JsonPrimitive? = null,{nl}'
    f'    @SerialName(value = "items") val items: kotlin.collections.List<kotlin.Int>? = null,{nl}'
    f'    @SerialName(value = "meta") val meta: kotlin.collections.Map<kotlin.String, kotlin.Any>? = null,{nl}'
    f'    @SerialName(value = "mode") val mode: AdminCustomModel.Mode? = Mode.FAST{nl}'
    f") : kotlin.collections.HashMap<String, kotlin.Any>() {{{nl}"
    f"    @Serializable{nl}"
    f"    enum class Mode(val value: kotlin.String) {{{nl}"
    f'        @SerialName(value = "FAST") FAST("FAST");{nl}'
    f"    }}{nl}"
    f"}}{nl}",
    encoding="utf-8",
  )
  # Model with unparseable line inside data class ctor (returns None in _parse_all_optional_kmp_fields)
  (models_dir / "WeirdCtor.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}@Serializable{nl}data class WeirdCtor({nl}    val raw: Int{nl}) {{{nl}}}{nl}",
    encoding="utf-8",
  )
  # Model missing default on non-@Required prop
  (models_dir / "NoReqNoDef.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}@Serializable{nl}data class NoReqNoDef({nl}"
    f'    @SerialName(value = "x") val x: kotlin.String{nl}){nl}',
    encoding="utf-8",
  )
  # WidgetCreateSql parent strip
  (models_dir / "WidgetCreateSql.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}@Serializable{nl}data class WidgetCreateSql({nl}"
    f'    @SerialName(value = "title") @Required val title: kotlin.String{nl}) : WidgetIn() {{{nl}}}{nl}',
    encoding="utf-8",
  )
  # Uppercase top-level enum + empty enum
  (models_dir / "UpperEnum.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}enum class UpperEnum(val value: kotlin.String) {{{nl}"
    f'    @SerialName(value = "SQL") SQL("SQL");{nl}'
    f"    companion object {{ fun decode(d: Any?): UpperEnum? = null; fun encode(d: UpperEnum?): String? = null }}{nl}}}{nl}",
    encoding="utf-8",
  )
  (models_dir / "EmptyEnum.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}enum class EmptyEnum(val value: kotlin.String) {{{nl}}}{nl}",
    encoding="utf-8",
  )
  # Plain all-optional model without body braces + pre-imported model + unclosed data class + typealias file
  (models_dir / "AllOptPlain.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}"
    f"import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer{nl}"
    f"import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter{nl}"
    f"import io.healthplatform.pulsequery.api.infrastructure.optField{nl}"
    f"import kotlinx.serialization.builtins.nullable{nl}"
    f"import kotlinx.serialization.builtins.serializer{nl}"
    f"import kotlinx.serialization.json.Json{nl}"
    f"import kotlinx.serialization.json.JsonObject{nl}"
    f"@Serializable{nl}"
    f"data class AllOptPlain({nl}"
    f'    @SerialName(value = "sci") val sci: kotlin.Double? = 1e-4{nl}'
    f"){nl}",
    encoding="utf-8",
  )
  (models_dir / "Unclosed.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}@Serializable{nl}data class Unclosed({nl}",
    encoding="utf-8",
  )
  (models_dir / "AliasOnly.kt").write_text(
    f"package io.healthplatform.pulsequery.api.models{nl}typealias AliasOnly = kotlin.String{nl}",
    encoding="utf-8",
  )
  (apis_dir / "DashboardsApi.kt").write_text(
    f"package io.healthplatform.pulsequery.api.apis{nl}class DashboardsApi {{{nl}"
    f"    open suspend fun exportDashboardApiV1DashboardsDashboardIdExportGet(id: String): Result<kotlin.Any> = TODO(){nl}"
    f"    open suspend fun exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(id: String, opt: SqlScalar? = null): Result<kotlin.Any> = TODO(){nl}"
    f"    open suspend fun tsEndpoint(ts: kotlin.time.Instant, m: kotlin.collections.Map<String, Int>, ex: WidgetExecutionPayload): Result<Unit> = TODO(){nl}"
    f"    open suspend fun ping(): Result<Unit> = TODO(){nl}"
    f"}}{nl}",
    encoding="utf-8",
  )
  (apis_dir / "EmptyApi.kt").write_text(
    "package io.healthplatform.pulsequery.api.apis\nclass EmptyApi {}\n", encoding="utf-8"
  )

  assert normalize_api_client.sync_kmp_runtime_and_models(kmp_dir, kmp_tpl) == normalize_api_client.Ok(None)
  # Second idempotent sync when apis/*.kt already normalized
  assert normalize_api_client.sync_kmp_runtime_and_models(kmp_dir, kmp_tpl) == normalize_api_client.Ok(None)
  custom_kt = (models_dir / "AdminCustomModel.kt").read_text(encoding="utf-8")
  assert "DEFAULT_RATIO = 5.0" in custom_kt
  assert "@OptIn(kotlin.time.ExperimentalTime::class)" in custom_kt
  dash_kt = (apis_dir / "DashboardsApi.kt").read_text(encoding="utf-8")
  assert "Result<kotlin.String>" in dash_kt
  assert "Result<kotlin.ByteArray>" in dash_kt

  # Missing dir guard and legacy Part* cleanup in generate_kmp_contract_suites
  jvm_test_dir = tmp_path / "jvmTestApi"
  generate_kmp_contract_tests.generate_kmp_contract_suites(tmp_path / "nope", jvm_test_dir)
  jvm_test_dir.mkdir()
  (jvm_test_dir / "ApiModelsCoveragePart1Test.kt").write_text("legacy", encoding="utf-8")
  generate_kmp_contract_tests.generate_kmp_contract_suites(models_dir, jvm_test_dir)
  assert not (jvm_test_dir / "ApiModelsCoveragePart1Test.kt").exists()
  assert (jvm_test_dir / "ApiAllEndpointsContractTest.kt").exists()
  # Idempotent second run + models_dir without sibling apis/
  generate_kmp_contract_tests.generate_kmp_contract_suites(models_dir, jvm_test_dir)
  solo_models = tmp_path / "solo" / "models"
  solo_models.mkdir(parents=True)
  assert normalize_api_client.sync_kmp_runtime_and_models(tmp_path / "solo", kmp_tpl) == normalize_api_client.Ok(None)
  solo_jvm = tmp_path / "soloJvm"
  solo_jvm.mkdir()
  generate_kmp_contract_tests.generate_kmp_contract_suites(solo_models, solo_jvm)

  sample_imports = [
    "import kotlin.test.Test",
    "import kotlinx.serialization.json.Json",
    "import io.ktor.client.HttpClient as KtorHttpClient",
    "import java.util.UUID",
    "import io.healthplatform.pulsequery.api.infrastructure.ApiClient",
  ]
  assert sorted(sample_imports, key=generate_kmp_contract_tests._kotlin_import_sort_key) == [
    "import io.healthplatform.pulsequery.api.infrastructure.ApiClient",
    "import kotlinx.serialization.json.Json",
    "import java.util.UUID",
    "import kotlin.test.Test",
    "import io.ktor.client.HttpClient as KtorHttpClient",
  ]
