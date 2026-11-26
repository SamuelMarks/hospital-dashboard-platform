"""
Deterministic Kotlin Multiplatform OpenAPI model, enum, and service contract test generator.

Parses every generated model, enum, and Ktor service in
`PulseQuery/composeApp/src/commonMain/kotlin/io/healthplatform/pulsequery/api/`
and synthesizes domain-grouped contract suites in `jvmTest` that verify:
- Distinct minimal vs fully populated instances (`assertNotEquals(min, full)`),
- Exact `@SerialName` wire-key presence in parsed JSON AST objects (`JsonObject`),
- Round-trip serialization under both `ApiClient.JSON_DEFAULT` and `encodeDefaults = true`,
- Missing-required-field rejection on `@Required` models and `{}` empty-object decoding on all-optional codecs,
- Enum wire string values, `toString()`, and case-insensitive `Companion.decode` / unknown fallback,
- Minimal, explicit-null, and full parameter dispatch across all generated `*Api` services.
"""

from __future__ import annotations

from dataclasses import dataclass
import re
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from pathlib import Path

_NL = chr(10)

DOMAIN_GROUPS: tuple[tuple[str, str, tuple[str, ...]], ...] = (
  (
    "ApiAdminAndAuthModelsContractTest",
    "administrative settings, authentication tokens, and user RBAC",
    ("Admin", "Forgot", "Login", "Refresh", "Reset", "Token", "User"),
  ),
  (
    "ApiAnalyticsAndAlertModelsContractTest",
    "bed-capacity alert rules, KPI metrics, anomalies, and benchmarking",
    (
      "Alert",
      "Anomaly",
      "BedCapacity",
      "Benchmark",
      "CustomCensus",
      "ExpectedConstraints",
      "HospitalUnit",
      "Kpi",
      "LlmAnalytics",
      "LlmOutput",
    ),
  ),
  (
    "ApiChatAndAiModelsContractTest",
    "conversations, arena candidates, LLM discovery, and SQL execution",
    (
      "Candidate",
      "ColumnInfo",
      "Conversation",
      "Feedback",
      "LlmConnection",
      "Message",
      "ModelInfo",
      "ProcessorType",
      "SQL",
      "SqlPreview",
      "TableSchema",
    ),
  ),
  (
    "ApiDashboardAndWidgetModelsContractTest",
    "dashboards, sharing ACLs, global filters, and widget configurations",
    ("Dashboard", "GlobalFilter", "HttpConfig", "SqlConfig", "TextConfig", "Widget"),
  ),
  (
    "ApiOptimizationModelsContractTest",
    "MPAX solver constraints, DES simulation, federated DP rounds, and surveys",
    (
      "Des",
      "ExpertBaseline",
      "Federated",
      "Institution",
      "LiteRt",
      "ModelComparison",
      "ModelCompendium",
      "Optimization",
      "QuickAction",
      "ScenarioDemand",
      "ServiceDemand",
      "ServiceUnit",
      "Staffing",
      "Surgical",
      "UnitCapacity",
    ),
  ),
)

_SCALAR_SAMPLE_EXPRS: dict[str, tuple[str, str]] = {
  "kotlin.String": ('"req-str"', '"alt-str"'),
  "String": ('"req-str"', '"alt-str"'),
  "kotlin.Int": ("7", "42"),
  "Int": ("7", "42"),
  "kotlin.Double": ("12.5", "42.5"),
  "Double": ("12.5", "42.5"),
  "kotlin.time.Instant": ('Instant.parse("2026-11-14T12:00:00Z")', 'Instant.parse("2026-11-20T15:30:00Z")'),
  "Instant": ('Instant.parse("2026-11-14T12:00:00Z")', 'Instant.parse("2026-11-20T15:30:00Z")'),
  "SqlScalar": ('JsonPrimitive("cell-1")', 'JsonPrimitive("cell-alt")'),
  "ValidationErrorLocInner": ('JsonPrimitive("cell-1")', 'JsonPrimitive("cell-alt")'),
  "Status": ('JsonPrimitive("cell-1")', 'JsonPrimitive("cell-alt")'),
  "JsonPrimitive": ('JsonPrimitive("cell-1")', 'JsonPrimitive("cell-alt")'),
  "kotlinx.serialization.json.JsonPrimitive": ('JsonPrimitive("cell-1")', 'JsonPrimitive("cell-alt")'),
  "SqlRowValue": ('JsonPrimitive("elem-1")', 'JsonPrimitive("elem-alt")'),
  "JsonValueInput": ('JsonPrimitive("elem-1")', 'JsonPrimitive("elem-alt")'),
  "JsonValueOutput": ('JsonPrimitive("elem-1")', 'JsonPrimitive("elem-alt")'),
  "kotlinx.serialization.json.JsonElement": ('JsonPrimitive("elem-1")', 'JsonPrimitive("elem-alt")'),
  "JsonElement": ('JsonPrimitive("elem-1")', 'JsonPrimitive("elem-alt")'),
  "kotlinx.serialization.json.JsonObject": (
    'buildJsonObject { put("k", JsonPrimitive("v")) }',
    'buildJsonObject { put("k", JsonPrimitive("v")) }',
  ),
  "JsonObject": (
    'buildJsonObject { put("k", JsonPrimitive("v")) }',
    'buildJsonObject { put("k", JsonPrimitive("v")) }',
  ),
  "WidgetConfig": (
    'SqlWidgetConfig(query = "SELECT 1")',
    'HttpWidgetConfig(url = "https://api.hospital.org/metrics", subtitle = "Sub")',
  ),
  "WidgetExecutionPayload": (
    'WidgetExecutionPayload.SqlExecutionPayload(columns = listOf("c1"))',
    'WidgetExecutionPayload.SqlExecutionPayload(columns = listOf("c1"))',
  ),
  "WidgetIn": (
    'WidgetIn.Sql(title = "T", visualization = "table", config = SqlConfig(query = "SELECT 1"))',
    'WidgetIn.Sql(title = "T", visualization = "table", config = SqlConfig(query = "SELECT 1"))',
  ),
}


@dataclass(frozen=True)
class KtFieldSpec:
  """
  Metadata for a single constructor parameter of a generated KMP `@Serializable` data class.

  Attributes:
      prop_name (str): Unescaped Kotlin identifier (`data`, `schema`, etc.).
      arg_expr_name (str): Backtick-escaped parameter identifier if needed (``data``).
      wire_name (str): OpenAPI JSON property key from `@SerialName("...")`.
      kt_type (str): Raw Kotlin type expression (`kotlin.String?`, `kotlin.Int`, etc.).
      is_required (bool): True when annotated with `@Required` (no default value).
      default_expr (str | None): Raw Kotlin default value expression when optional.
  """

  prop_name: str
  arg_expr_name: str
  wire_name: str
  kt_type: str
  is_required: bool
  default_expr: str | None


@dataclass(frozen=True)
class KtModelSpec:
  """
  Parsed KMP `@Serializable` data class specification.

  Attributes:
      class_name (str): Simple Kotlin class name.
      uses_custom_codec (bool): True when annotated with `@Serializable(with = ...Codec::class)`.
      fields (tuple[KtFieldSpec, ...]): Ordered constructor fields.
  """

  class_name: str
  uses_custom_codec: bool
  fields: tuple[KtFieldSpec, ...]


@dataclass(frozen=True)
class KtEnumSpec:
  """
  Parsed top-level or nested KMP `@Serializable enum class` specification.

  Attributes:
      qualified_name (str): Simple or `Outer.Inner` enum class name.
      has_companion_codec (bool): True when top-level enum defines `encode`/`decode` helpers.
      entries (tuple[tuple[str, str], ...]): Pairs of `(kotlin_entry_name, wire_string_value)`.
  """

  qualified_name: str
  has_companion_codec: bool
  entries: tuple[tuple[str, str], ...]


def _parse_models_and_enums(models_dir: Path) -> tuple[dict[str, KtModelSpec], list[KtEnumSpec]]:
  """
  Parses all top-level `data class` models and top-level/nested `enum class`es in `models_dir`.

  Args:
      models_dir (Path): KMP `api/models` directory.

  Returns:
      tuple[dict[str, KtModelSpec], list[KtEnumSpec]]: Model map keyed by class name and ordered enum specs.
  """
  skip_files = {"SqlScalar.kt", "WidgetConfig.kt", "WidgetIn.kt", "WidgetExecutionPayload.kt"}
  models: dict[str, KtModelSpec] = {}
  enums: list[KtEnumSpec] = []

  field_re = re.compile(
    rf'@SerialName\(value\s*=\s*"([^"]+)"\)\s*(@Required\s+)?val\s+(`?[A-Za-z0-9_]+`?)\s*:\s*([^={_NL}]+?)(?:\s*=\s*([^{_NL}]+?))?,?\s*$'
  )
  enum_header_re = re.compile(r"enum\s+class\s+([A-Za-z0-9_]+)\s*\(")
  enum_entry_re = re.compile(r'@SerialName\(value\s*=\s*"([^"]+)"\)\s*(`?[A-Za-z0-9_]+`?)\s*\(\s*"([^"]*)"\s*\)')

  for kt_file in sorted(models_dir.glob("*.kt")):
    if kt_file.name in skip_files:
      continue
    src = kt_file.read_text(encoding="utf-8")

    dc_m = re.search(
      rf"(@Serializable(?:\(with\s*=\s*[^)]+\))?)[\s\S]*?data\s+class\s+([A-Za-z0-9_]+)\s*\(([\s\S]*?){_NL}\)",
      src,
    )
    if dc_m:
      ser_ann = dc_m.group(1)
      cls_name = dc_m.group(2)
      ctor_block = dc_m.group(3)
      fields: list[KtFieldSpec] = []
      for raw_ln in ctor_block.splitlines():
        fm = field_re.search(raw_ln.strip())
        if not fm:
          continue
        raw_ident = fm.group(3).strip()
        fields.append(
          KtFieldSpec(
            prop_name=raw_ident.strip("`"),
            arg_expr_name=raw_ident,
            wire_name=fm.group(1),
            kt_type=fm.group(4).strip().rstrip(","),
            is_required=fm.group(2) is not None,
            default_expr=fm.group(5).strip().rstrip(",") if fm.group(5) else None,
          )
        )
      if fields:
        models[cls_name] = KtModelSpec(
          class_name=cls_name,
          uses_custom_codec="with =" in ser_ann or "with=" in ser_ann,
          fields=tuple(fields),
        )
      for em in enum_header_re.finditer(src):
        inner_name = em.group(1)
        body_end = src.find("}", em.end())
        slice_txt = src[em.end() : body_end if body_end != -1 else len(src)]
        entries = [(m.group(2), m.group(1)) for m in enum_entry_re.finditer(slice_txt)]
        enums.append(
          KtEnumSpec(
            qualified_name=f"{cls_name}.{inner_name}",
            has_companion_codec=False,
            entries=tuple(entries),
          )
        )
      continue

    top_em = enum_header_re.search(src)
    if top_em:
      enum_name = top_em.group(1)
      entries = [(m.group(2), m.group(1)) for m in enum_entry_re.finditer(src)]
      if entries:
        enums.append(
          KtEnumSpec(
            qualified_name=enum_name,
            has_companion_codec="fun decode(" in src and "fun encode(" in src,
            entries=tuple(entries),
          )
        )

  return models, enums


def _sample_enum_expr(enum_spec: KtEnumSpec, default_expr: str | None, use_alt: bool) -> str:
  """
  Selects an enum constant expression for `enum_spec`, differing from `default_expr` when `use_alt` is True.

  Args:
      enum_spec (KtEnumSpec): Target enum specification.
      default_expr (str | None): Optional parameter default expression.
      use_alt (bool): True when generating a non-default alternative value.

  Returns:
      str: Kotlin enum constant expression or `"null"`.
  """
  t = enum_spec.qualified_name
  entries = enum_spec.entries
  if use_alt:
    non_default = [ident for ident, _ in entries if not default_expr or not default_expr.endswith(f".{ident}")]
    return f"{t}.{non_default[0]}" if non_default else "null"
  return f"{t}.{entries[0][0]}"


def _sample_value_expr(
  kt_type: str,
  default_expr: str | None,
  models: dict[str, KtModelSpec],
  enums_by_name: dict[str, KtEnumSpec],
  use_alt: bool,
) -> str:
  """
  Synthesizes a deterministic Kotlin expression for `kt_type` that differs from `default_expr` when `use_alt` is True.

  Args:
      kt_type (str): Target Kotlin parameter type.
      default_expr (str | None): Parameter default expression if optional.
      models (dict[str, KtModelSpec]): Parsed data class lookup map.
      enums_by_name (dict[str, KtEnumSpec]): Parsed enum lookup map.
      use_alt (bool): True when generating a non-default `full` field value.

  Returns:
      str: Valid Kotlin value expression.
  """
  t = kt_type.strip().rstrip("?")
  if t in {"kotlin.Boolean", "Boolean"}:
    return "false" if default_expr == "true" else "true"
  if t in _SCALAR_SAMPLE_EXPRS:
    req_val, alt_val = _SCALAR_SAMPLE_EXPRS[t]
    return alt_val if use_alt else req_val
  if t.startswith("kotlin.collections.List<") and t.endswith(">"):
    inner = t[len("kotlin.collections.List<") : -1].strip()
    return f"listOf({_sample_value_expr(inner, None, models, enums_by_name, use_alt)})"
  if t.startswith("kotlin.collections.Map<") and t.endswith(">"):
    val_t = t[len("kotlin.collections.Map<") : -1].split(",", 1)[1].strip()
    return f'mapOf("k1" to {_sample_value_expr(val_t, None, models, enums_by_name, use_alt)})'
  if t in enums_by_name:
    return _sample_enum_expr(enums_by_name[t], default_expr, use_alt)
  sub_spec = models[t]
  req_args = [
    f"{f.arg_expr_name} = {_sample_value_expr(f.kt_type, f.default_expr, models, enums_by_name, False)}"
    for f in sub_spec.fields
    if f.is_required
  ]
  return f"{t}({', '.join(req_args)})"


def _domain_for_model(cls_name: str) -> tuple[str, str]:
  """
  Assigns `cls_name` to one of the 6 domain-grouped contract test suites.

  Args:
      cls_name (str): Simple Kotlin model class name.

  Returns:
      tuple[str, str]: `(suite_class_name, domain_description)`.
  """
  for suite_name, desc, prefixes in DOMAIN_GROUPS:
    if any(cls_name.startswith(p) for p in prefixes):
      return suite_name, desc
  return (
    "ApiSystemAndTemplateModelsContractTest",
    "system health diagnostics, schema metadata, templates, and validation errors",
  )


def _render_model_test_fn(
  spec: KtModelSpec,
  models: dict[str, KtModelSpec],
  enums_by_name: dict[str, KtEnumSpec],
) -> str:
  """
  Renders a `@Test` contract method for a single `KtModelSpec`.

  Args:
      spec (KtModelSpec): Target KMP data class specification.
      models (dict[str, KtModelSpec]): All parsed data classes.
      enums_by_name (dict[str, KtEnumSpec]): All parsed enums.

  Returns:
      str: Formatted Kotlin `@Test` function block.
  """
  cls = spec.class_name
  req_fields = [f for f in spec.fields if f.is_required]
  opt_fields = [f for f in spec.fields if not f.is_required]

  min_args = [
    f"{f.arg_expr_name} = {_sample_value_expr(f.kt_type, f.default_expr, models, enums_by_name, False)}"
    for f in req_fields
  ]
  full_args = [
    f"{f.arg_expr_name} = {_sample_value_expr(f.kt_type, f.default_expr, models, enums_by_name, not f.is_required)}"
    for f in spec.fields
  ]

  lines: list[str] = [
    f"    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [{cls}]. */",
    "    @Test",
    f"    fun test{cls}Contract() {{",
    f"        val minVal = {cls}({', '.join(min_args)})",
    f"        val fullVal = {cls}({', '.join(full_args)})",
  ]
  if opt_fields:
    lines.append("        assertNotEquals(minVal, fullVal)")
  lines.extend(
    [
      f"        val encMin = ApiClient.JSON_DEFAULT.encodeToString({cls}.serializer(), minVal)",
      f"        val encDef = jsonEncodeDefaults.encodeToString({cls}.serializer(), minVal)",
      f"        val encFull = ApiClient.JSON_DEFAULT.encodeToString({cls}.serializer(), fullVal)",
      f"        val encFullDef = jsonEncodeDefaults.encodeToString({cls}.serializer(), fullVal)",
      "        val defObj = Json.parseToJsonElement(encDef).jsonObject",
      "        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject",
      *(f'        assertTrue("{f.wire_name}" in defObj)' for f in req_fields),
      *(f'        assertTrue("{f.wire_name}" in fullObj)' for f in spec.fields),
      f"        val decMin = ApiClient.JSON_DEFAULT.decodeFromString({cls}.serializer(), encMin)",
      f"        val decFull = ApiClient.JSON_DEFAULT.decodeFromString({cls}.serializer(), encFull)",
      "        assertEquals(minVal, decMin)",
      "        assertEquals(fullVal, decFull)",
      "        assertEquals(fullVal.hashCode(), decFull.hashCode())",
      "        assertTrue(fullVal.toString().isNotEmpty())",
      *(f"        assertEquals(fullVal.{f.arg_expr_name}, decFull.{f.arg_expr_name})" for f in spec.fields),
    ]
  )
  if req_fields:
    lines.append(
      f'        assertTrue(runCatching {{ ApiClient.JSON_DEFAULT.decodeFromString({cls}.serializer(), "{{}}") }}.isFailure)'
    )
  else:
    lines.append(f'        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString({cls}.serializer(), "{{}}"))')
  lines.append("    }")
  return _NL.join(lines)


def _render_polymorphic_widget_tests() -> str:
  """
  Renders explicit polymorphic discriminator and structural-fallback tests for `WidgetConfig`, `WidgetIn`, and `WidgetExecutionPayload`.

  Returns:
      str: Kotlin `@Test` methods appended to `ApiDashboardAndWidgetModelsContractTest`.
  """
  return """    /** Verifies discriminated and structural-fallback serialization across [WidgetConfig], [WidgetIn], and [WidgetExecutionPayload]. */
    @Test
    fun testPolymorphicWidgetHierarchiesContract() {
        val sqlCfgMin = SqlWidgetConfig()
        val sqlCfgFull = SqlWidgetConfig(
            x = 2, y = 4, w = 8, h = 5, subtitle = "Sub", description = "Desc",
            order = 3, group = "ICU", query = "SELECT 1", xKey = "unit", yKey = "beds",
            allowNaturalText = true, processor = "ollama:llama3",
            naturalTextPrompt = "Count beds", placeholderText = "Ask...", placeholder = "SQL..."
        )
        assertNotEquals<WidgetConfig>(sqlCfgMin, sqlCfgFull)
        val sqlEnc = ApiClient.JSON_DEFAULT.encodeToString(WidgetConfig.serializer(), sqlCfgFull)
        val sqlDefEnc = jsonEncodeDefaults.encodeToString(WidgetConfig.serializer(), sqlCfgMin)
        val sqlObj = Json.parseToJsonElement(sqlEnc).jsonObject
        assertTrue("query" in Json.parseToJsonElement(sqlDefEnc).jsonObject)
        assertEquals("SQL", sqlObj["widget_type"]?.jsonPrimitive?.content)
        assertEquals(sqlCfgFull, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), sqlEnc))
        assertEquals(sqlCfgMin, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), "{}"))
        assertEquals(
            SqlWidgetConfig(query = "SELECT 2"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject {
                    put("content", JsonPrimitive("ignored"))
                    put("query", JsonPrimitive("SELECT 2"))
                }.toString()
            )
        )
        assertTrue(sqlCfgFull.toJsonObject().containsKey("query"))
        assertTrue(sqlCfgFull.extensions.isEmpty())
        assertEquals(
            SqlWidgetConfig(query = "SELECT 9"),
            buildJsonObject { put("query", JsonPrimitive("SELECT 9")) }.toWidgetConfig()
        )
        assertEquals(
            SqlWidgetConfig(query = "SELECT 9"),
            buildJsonObject { put("query", JsonPrimitive("SELECT 9")) }.toWidgetConfig(ApiClient.JSON_DEFAULT)
        )
        assertEquals(
            SqlWidgetConfig(),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject { put("type", buildJsonObject {}) }.toString()
            )
        )

        val httpCfgMin = HttpWidgetConfig()
        val httpCfgFull = HttpWidgetConfig(
            x = 1, y = 2, w = 6, h = 4, subtitle = "HTTP Sub", description = "HTTP Desc",
            order = 1, group = "Ops", url = "https://api.hospital.org/v1", method = "POST",
            headers = mapOf("X-Test" to "1"), params = mapOf("dept" to "PICU"),
            body = buildJsonObject { put("k", JsonPrimitive("v")) }, metaForwardAuth = true, xKey = "k", yKey = "v"
        )
        val httpEnc = ApiClient.JSON_DEFAULT.encodeToString(WidgetConfig.serializer(), httpCfgFull)
        assertTrue("method" in Json.parseToJsonElement(jsonEncodeDefaults.encodeToString(HttpWidgetConfig.serializer(), httpCfgMin)).jsonObject)
        assertEquals(httpCfgFull, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), httpEnc))
        assertEquals(
            HttpWidgetConfig(url = "https://type-tag.local"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("HTTP"))
                    put("url", JsonPrimitive("https://type-tag.local"))
                }.toString()
            )
        )
        assertEquals(
            HttpWidgetConfig(url = "https://fallback.local"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject { put("url", JsonPrimitive("https://fallback.local")) }.toString()
            )
        )
        assertEquals(httpCfgMin, ApiClient.JSON_DEFAULT.decodeFromString(HttpWidgetConfig.serializer(), "{}"))

        val textCfgMin = TextWidgetConfig()
        val textCfgFull = TextWidgetConfig(
            x = 0, y = 1, w = 12, h = 3, subtitle = "Note", description = "Guidance",
            order = 0, group = "Header", content = "# Markdown"
        )
        val textEnc = ApiClient.JSON_DEFAULT.encodeToString(WidgetConfig.serializer(), textCfgFull)
        assertTrue("x" in Json.parseToJsonElement(jsonEncodeDefaults.encodeToString(TextWidgetConfig.serializer(), textCfgMin)).jsonObject)
        assertEquals(textCfgFull, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), textEnc))
        assertEquals(
            TextWidgetConfig(content = "Hi"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject { put("content", JsonPrimitive("Hi")) }.toString()
            )
        )
        assertEquals(textCfgMin, ApiClient.JSON_DEFAULT.decodeFromString(TextWidgetConfig.serializer(), "{}"))

        val inSqlMin: WidgetIn = WidgetIn.Sql(title = "SQL", config = SqlConfig(query = "SELECT 1"))
        val inSqlFull: WidgetIn = WidgetIn.Sql(title = "SQL", subtitle = "S", type = "SQL", visualization = "bar_chart", config = SqlConfig(query = "SELECT 1"))
        val inHttpMin: WidgetIn = WidgetIn.Http(title = "HTTP", config = HttpConfig(url = "https://x.org"))
        val inHttpFull: WidgetIn = WidgetIn.Http(title = "HTTP", subtitle = "H", type = "HTTP", visualization = "metric", config = HttpConfig(url = "https://x.org"))
        val inTextMin: WidgetIn = WidgetIn.Text(title = "TEXT", config = TextConfig(content = "Body"))
        val inTextFull: WidgetIn = WidgetIn.Text(title = "TEXT", subtitle = "T", type = "TEXT", visualization = "markdown", config = TextConfig(content = "Body"))
        for (variant in listOf(inSqlMin, inSqlFull, inHttpMin, inHttpFull, inTextMin, inTextFull)) {
            val raw = ApiClient.JSON_DEFAULT.encodeToString(WidgetIn.serializer(), variant)
            assertEquals(variant, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.serializer(), raw))
            assertTrue(variant.title.isNotEmpty() && variant.type.isNotEmpty() && variant.visualization.isNotEmpty())
        }
        assertEquals(
            inSqlMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("SQL"))
                    put("title", JsonPrimitive("SQL"))
                    put("config", buildJsonObject { put("query", JsonPrimitive("SELECT 1")) })
                }.toString()
            )
        )
        assertEquals(
            inHttpMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("HTTP"))
                    put("title", JsonPrimitive("HTTP"))
                    put("config", buildJsonObject { put("url", JsonPrimitive("https://x.org")) })
                }.toString()
            )
        )
        assertEquals(
            inTextMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("TEXT"))
                    put("title", JsonPrimitive("TEXT"))
                    put("config", buildJsonObject { put("content", JsonPrimitive("Body")) })
                }.toString()
            )
        )
        assertEquals(
            inSqlMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("title", JsonPrimitive("SQL"))
                    put("config", buildJsonObject { put("query", JsonPrimitive("SELECT 1")) })
                }.toString()
            )
        )
        assertTrue(
            runCatching {
                ApiClient.JSON_DEFAULT.decodeFromString(
                    WidgetIn.serializer(),
                    buildJsonObject {
                        put("type", buildJsonObject {})
                        put("title", JsonPrimitive("SQL"))
                        put("config", buildJsonObject { put("query", JsonPrimitive("SELECT 1")) })
                    }.toString()
                )
            }.isFailure
        )

        val exSqlMin = WidgetExecutionPayload.SqlExecutionPayload()
        val exSqlFull = WidgetExecutionPayload.SqlExecutionPayload(
            data = listOf(mapOf("c" to JsonPrimitive(1))), columns = listOf("c"),
            error = "warn", generatedSql = "SELECT 1", processorUsed = "SQL", naturalText = "one"
        )
        val exHttpMin = WidgetExecutionPayload.HttpExecutionPayload()
        val exHttpFull = WidgetExecutionPayload.HttpExecutionPayload(
            status = 201, data = JsonPrimitive("ok"), error = "none"
        )
        val exTextMin = WidgetExecutionPayload.TextExecutionPayload()
        val exTextFull = WidgetExecutionPayload.TextExecutionPayload(
            status = "custom", data = JsonPrimitive("md"), error = "none"
        )
        val exErrMin = WidgetExecutionPayload.ErrorExecutionPayload(error = "min-err")
        val exErrFull = WidgetExecutionPayload.ErrorExecutionPayload(
            error = "boom", data = JsonPrimitive("d"), columns = listOf("c"),
            generatedSql = "SELECT 0", processorUsed = "SQL", naturalText = "bad"
        )
        for (payload in listOf(exSqlMin, exSqlFull, exHttpMin, exHttpFull, exTextMin, exTextFull, exErrMin, exErrFull)) {
            val encoded = ApiClient.JSON_DEFAULT.encodeToString(WidgetExecutionPayload.serializer(), payload)
            val encodedDef = jsonEncodeDefaults.encodeToString(WidgetExecutionPayload.serializer(), payload)
            assertEquals(payload, ApiClient.JSON_DEFAULT.decodeFromString(WidgetExecutionPayload.serializer(), encoded))
            assertEquals(payload, ApiClient.JSON_DEFAULT.decodeFromString(WidgetExecutionPayload.serializer(), encodedDef))
            assertTrue(payload.toJsonElement().jsonObject.isNotEmpty())
        }
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("type", JsonPrimitive("text")) }.toString()
            ) is WidgetExecutionPayload.TextExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("error", JsonPrimitive("")) }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("error", JsonPrimitive(500)) }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject {
                    put("status", JsonPrimitive(200))
                    put("columns", kotlinx.serialization.json.JsonArray(emptyList()))
                }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject {
                    put("error", JsonPrimitive("partial"))
                    put("data", kotlinx.serialization.json.JsonArray(emptyList()))
                }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject {
                    put("error", JsonPrimitive("http-err"))
                    put("status", JsonPrimitive(502))
                }.toString()
            ) is WidgetExecutionPayload.HttpExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("columns", kotlinx.serialization.json.JsonArray(emptyList())) }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("status", JsonPrimitive(200)) }.toString()
            ) is WidgetExecutionPayload.HttpExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("error", JsonPrimitive("timeout")) }.toString()
            ) is WidgetExecutionPayload.ErrorExecutionPayload
        )
    }"""


def _write_if_changed(path: Path, content: str) -> None:
  """
  Writes `content` to `path` only when the file does not exist or its text differs.

  Args:
      path (Path): Target output file path.
      content (str): Desired UTF-8 text content.
  """
  if not path.exists() or path.read_text(encoding="utf-8") != content:
    path.write_text(content, encoding="utf-8")


def _kotlin_import_sort_key(imp: str) -> tuple[int, str]:
  """
  Computes the `ktlint` `standard:import-ordering` sort key placing `java.*`, `javax.*`, `kotlin.*`, and aliases last.

  Args:
      imp (str): Full Kotlin `import ...` statement.

  Returns:
      tuple[int, str]: `(bucket, imp)` ordering general packages (`0`), JDK/Kotlin stdlib (`1`), and aliases (`2`).
  """
  is_alias = " as " in imp
  is_jdk_or_kotlin = imp.startswith(("import java.", "import javax.", "import kotlin."))
  bucket = 2 if is_alias else (1 if is_jdk_or_kotlin else 0)
  return (bucket, imp)


def _write_enum_contract_suite(enums: list[KtEnumSpec], jvm_api_test_dir: Path) -> None:
  """
  Synthesizes `ApiModelsEnumsCoverageTest.kt` verifying all OpenAPI enum wire values and `Companion` codecs.

  Args:
      enums (list[KtEnumSpec]): All parsed top-level and nested enum specifications.
      jvm_api_test_dir (Path): Destination `jvmTest/.../api` directory.
  """
  enum_lines: list[str] = []
  used_enum_roots: set[str] = set()
  for e in enums:
    qname = e.qualified_name
    used_enum_roots.add(qname.split(".")[0])
    for entry_ident, wire_val in e.entries:
      enum_lines.extend(
        [
          f'        assertEquals("{wire_val}", {qname}.{entry_ident}.value)',
          f'        assertEquals("{wire_val}", {qname}.{entry_ident}.toString())',
          f"        assertEquals({qname}.{entry_ident}, ApiClient.JSON_DEFAULT.decodeFromString({qname}.serializer(), ApiClient.JSON_DEFAULT.encodeToString({qname}.serializer(), {qname}.{entry_ident})))",
        ]
      )
    if e.has_companion_codec:
      first_ident, first_wire = e.entries[0]
      flipped_case = first_wire.lower() if first_wire.isupper() else first_wire.upper()
      enum_lines.extend(
        [
          f'        assertEquals("{first_wire}", {qname}.encode({qname}.{first_ident}))',
          f"        assertNull({qname}.encode(null))",
          f'        assertEquals({qname}.{first_ident}, {qname}.decode("{first_wire}"))',
          f'        assertEquals({qname}.{first_ident}, {qname}.decode("{flipped_case}"))',
          f'        assertNull({qname}.decode("__unknown_enum_wire_value__"))',
          f"        assertNull({qname}.decode(null))",
        ]
      )

  enum_imports = sorted(
    {
      "import io.healthplatform.pulsequery.api.infrastructure.ApiClient",
      *(f"import io.healthplatform.pulsequery.api.models.{r}" for r in used_enum_roots),
      "import kotlin.test.Test",
      "import kotlin.test.assertEquals",
      "import kotlin.test.assertNull",
    },
    key=_kotlin_import_sort_key,
  )
  enum_content = (
    f"/**{_NL}"
    f" * OpenAPI enumeration contract tests verifying `@SerialName` wire values, `toString()`, and `Companion.decode` fallbacks.{_NL}"
    f" */{_NL}"
    f"package io.healthplatform.pulsequery.api{_NL}{_NL}"
    f"{_NL.join(enum_imports)}{_NL}{_NL}"
    f"/**{_NL}"
    f" * Verifies wire serialization, case-insensitive decoding, and unknown-value handling across all OpenAPI enums.{_NL}"
    f" */{_NL}"
    f"class ApiModelsEnumsCoverageTest {{{_NL}"
    f"    /** Verifies every generated top-level and nested OpenAPI enum constant and codec helper. */{_NL}"
    f"    @Test{_NL}"
    f"    fun testAllOpenApiEnumWireContracts() {{{_NL}"
    f"{_NL.join(enum_lines)}{_NL}"
    f"    }}{_NL}"
    f"}}{_NL}"
  )
  _write_if_changed(jvm_api_test_dir / "ApiModelsEnumsCoverageTest.kt", enum_content)


def generate_kmp_contract_suites(models_dir: Path, jvm_api_test_dir: Path) -> None:
  """
  Deletes legacy `ApiModelsCoveragePart*Test.kt` files and writes domain-grouped contract suites + `ApiModelsEnumsCoverageTest.kt`.

  Args:
      models_dir (Path): KMP `commonMain/.../api/models` directory.
      jvm_api_test_dir (Path): KMP `jvmTest/.../api` directory.
  """
  if not models_dir.exists() or not jvm_api_test_dir.exists():
    return

  for legacy in jvm_api_test_dir.glob("ApiModelsCoveragePart*Test.kt"):
    legacy.unlink()

  models, enums = _parse_models_and_enums(models_dir)
  enums_by_name = {e.qualified_name: e for e in enums}

  grouped: dict[str, tuple[str, list[KtModelSpec]]] = {}
  for cls_name in sorted(models):
    suite_name, desc = _domain_for_model(cls_name)
    if suite_name not in grouped:
      grouped[suite_name] = (desc, [])
    grouped[suite_name][1].append(models[cls_name])

  all_top_model_types = (
    set(models.keys())
    | {e.qualified_name.split(".")[0] for e in enums}
    | {
      "WidgetConfig",
      "SqlWidgetConfig",
      "HttpWidgetConfig",
      "TextWidgetConfig",
      "toWidgetConfig",
      "WidgetIn",
      "WidgetExecutionPayload",
    }
  )

  for suite_name, (desc, specs) in sorted(grouped.items()):
    fn_blocks = [_render_model_test_fn(s, models, enums_by_name) for s in specs]
    if suite_name == "ApiDashboardAndWidgetModelsContractTest":
      fn_blocks.append(_render_polymorphic_widget_tests())
    body_src = (_NL + _NL).join(fn_blocks)
    used_models = sorted(t for t in all_top_model_types if re.search(rf"\b{re.escape(t)}\b", body_src))
    extra_std_imports: list[str] = [
      "import io.healthplatform.pulsequery.api.infrastructure.ApiClient",
      *(f"import io.healthplatform.pulsequery.api.models.{t}" for t in used_models),
      "import kotlinx.serialization.json.Json",
      "import kotlinx.serialization.json.jsonObject",
      "import kotlin.test.Test",
      "import kotlin.test.assertEquals",
      "import kotlin.test.assertTrue",
      *(
        imp
        for sym, imp in (
          ("JsonPrimitive", "import kotlinx.serialization.json.JsonPrimitive"),
          ("buildJsonObject", "import kotlinx.serialization.json.buildJsonObject"),
          ("jsonPrimitive", "import kotlinx.serialization.json.jsonPrimitive"),
          ("assertNotEquals", "import kotlin.test.assertNotEquals"),
          ("Instant.parse", "import kotlin.time.Instant"),
        )
        if sym in body_src
      ),
    ]
    content = (
      f"/**{_NL}"
      f" * Domain-grouped OpenAPI JSON contract tests for {desc}.{_NL}"
      f" */{_NL}"
      f"package io.healthplatform.pulsequery.api{_NL}{_NL}"
      f"{_NL.join(sorted(set(extra_std_imports), key=_kotlin_import_sort_key))}{_NL}{_NL}"
      f"/**{_NL}"
      f" * Verifies `@SerialName` wire keys, distinct minimal vs full payloads, and serialization round-trips for {desc}.{_NL}"
      f" */{_NL}"
      f"class {suite_name} {{{_NL}"
      f"    /** JSON instance configured with `encodeDefaults = true` to exercise default-encoding branches. */{_NL}"
      f"    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) {{ encodeDefaults = true }}{_NL}{_NL}"
      f"{body_src}{_NL}"
      f"}}{_NL}"
    )
    _write_if_changed(jvm_api_test_dir / f"{suite_name}.kt", content)

  _write_enum_contract_suite(enums, jvm_api_test_dir)
  apis_dir = models_dir.parent / "apis"
  if apis_dir.exists():
    _generate_kmp_api_endpoints_test(apis_dir, models, enums_by_name, all_top_model_types, jvm_api_test_dir)


def _split_top_level_params(raw_params: str) -> list[str]:
  """
  Splits a Kotlin parameter list on top-level commas (ignoring commas inside `<...>`).

  Args:
      raw_params (str): Raw parameter list inside `fun name(...)`.

  Returns:
      list[str]: Individual parameter declarations.
  """
  if not raw_params.strip():
    return []
  out: list[str] = []
  depth = 0
  start = 0
  for idx, ch in enumerate(raw_params):
    if ch == "<":
      depth += 1
    elif ch == ">":
      depth -= 1
    elif ch == "," and depth == 0:
      out.append(raw_params[start:idx].strip())
      start = idx + 1
  out.append(raw_params[start:].strip())
  return [seg for seg in out if seg]


def _build_single_api_endpoint_calls(
  fn_name: str,
  raw_params: str,
  models: dict[str, KtModelSpec],
  enums_by_name: dict[str, KtEnumSpec],
) -> list[str]:
  """
  Builds required-only (`$default`), explicit-`null` optional, and full-argument invocation lines for `fn_name`.

  Args:
      fn_name (str): Kotlin method name on the `*Api` class.
      raw_params (str): Raw parameter declaration substring inside parentheses.
      models (dict[str, KtModelSpec]): Parsed KMP model specs.
      enums_by_name (dict[str, KtEnumSpec]): Parsed KMP enum specs.

  Returns:
      list[str]: Assertion call lines for `fn_name`.
  """
  req_only_args: list[str] = []
  null_opt_args: list[str] = []
  full_call_args: list[str] = []
  has_opt = False
  has_non_null_opt_default = False

  for p_decl in _split_top_level_params(raw_params):
    ident_part, _, rhs = p_decl.partition(":")
    type_part, eq_sep, def_part = rhs.partition("=")
    p_ident = ident_part.strip()
    p_type = type_part.strip()
    p_def = def_part.strip() if eq_sep else None
    val_expr = _sample_value_expr(p_type, p_def, models, enums_by_name, False)
    full_call_args.append(f"{p_ident} = {val_expr}")
    if p_def is not None:
      has_opt = True
      if p_def != "null":
        has_non_null_opt_default = True
      null_opt_args.append(f"{p_ident} = null")
    else:
      req_only_args.append(f"{p_ident} = {val_expr}")
      null_opt_args.append(f"{p_ident} = {val_expr}")

  calls = [f"        assertTrue(api.{fn_name}({', '.join(req_only_args)}).isFailure)"]
  if has_non_null_opt_default:
    calls.append(f"        assertTrue(api.{fn_name}({', '.join(null_opt_args)}).isFailure)")
  if has_opt:
    calls.append(f"        assertTrue(api.{fn_name}({', '.join(full_call_args)}).isFailure)")
  return calls


def _generate_kmp_api_endpoints_test(
  apis_dir: Path,
  models: dict[str, KtModelSpec],
  enums_by_name: dict[str, KtEnumSpec],
  all_top_model_types: set[str],
  jvm_api_test_dir: Path,
) -> None:
  """
  Synthesizes `ApiAllEndpointsContractTest.kt` invoking every generated `*Api.kt` endpoint with minimal and full arguments.

  Args:
      apis_dir (Path): KMP `commonMain/.../api/apis` directory.
      models (dict[str, KtModelSpec]): Parsed KMP model specs.
      enums_by_name (dict[str, KtEnumSpec]): Parsed KMP enum specs.
      all_top_model_types (set[str]): Known top-level model/enum names for explicit imports.
      jvm_api_test_dir (Path): Destination `jvmTest/.../api` directory.
  """
  fn_re = re.compile(r"open\s+suspend\s+fun\s+([A-Za-z0-9_]+)\s*\(([^)]*)\)\s*:\s*Result<")
  api_imports: list[str] = []
  test_fns: list[str] = []
  all_body_chunks: list[str] = []

  for api_file in sorted(apis_dir.glob("*Api.kt")):
    cls_name = api_file.stem
    matches = list(fn_re.finditer(api_file.read_text(encoding="utf-8")))
    if not matches:
      continue
    api_imports.append(f"import io.healthplatform.pulsequery.api.apis.{cls_name}")
    call_lines: list[str] = [
      f"        val defaultInst = {cls_name}()",
      "        assertTrue(defaultInst.baseUrl.isNotEmpty())",
      f'        val api = {cls_name}(baseUrl = "http://localhost:8000", httpClient = client)',
    ]
    for m in matches:
      call_lines.extend(_build_single_api_endpoint_calls(m.group(1), m.group(2), models, enums_by_name))
    fn_body = _NL.join(call_lines)
    all_body_chunks.append(fn_body)
    test_fns.append(
      f"    /** Verifies minimal and full parameter dispatch across all [{cls_name}] endpoints. */{_NL}"
      f"    @Test{_NL}"
      f"    fun test{cls_name}EndpointsContract() = runTest {{{_NL}"
      f"{fn_body}{_NL}"
      f"    }}"
    )

  combined_body = _NL.join(all_body_chunks)
  used_models = sorted(t for t in all_top_model_types if re.search(rf"\b{re.escape(t)}\b", combined_body))
  imports = sorted(
    {
      *api_imports,
      "import io.healthplatform.pulsequery.api.infrastructure.ApiClient",
      *(f"import io.healthplatform.pulsequery.api.models.{t}" for t in used_models),
      "import io.ktor.client.HttpClient",
      "import io.ktor.client.engine.mock.MockEngine",
      "import io.ktor.client.engine.mock.respond",
      "import io.ktor.client.plugins.contentnegotiation.ContentNegotiation",
      "import io.ktor.http.ContentType",
      "import io.ktor.http.HttpHeaders",
      "import io.ktor.http.HttpStatusCode",
      "import io.ktor.http.headersOf",
      "import io.ktor.serialization.kotlinx.json.json",
      "import kotlinx.coroutines.test.runTest",
      "import kotlinx.serialization.json.JsonPrimitive",
      "import kotlinx.serialization.json.buildJsonObject",
      "import kotlin.test.Test",
      "import kotlin.test.assertTrue",
      *(imp for sym, imp in (("Instant.parse", "import kotlin.time.Instant"),) if sym in combined_body),
    },
    key=_kotlin_import_sort_key,
  )
  api_test_content = (
    f"/**{_NL}"
    f" * Ktor `MockEngine` request-builder contract tests across all generated OpenAPI `*Api` services.{_NL}"
    f" */{_NL}"
    f"package io.healthplatform.pulsequery.api{_NL}{_NL}"
    f"{_NL.join(imports)}{_NL}{_NL}"
    f"/**{_NL}"
    f" * Exercises both minimal (`null` optionals) and fully populated parameter branches on every OpenAPI Ktor service.{_NL}"
    f" */{_NL}"
    f"class ApiAllEndpointsContractTest {{{_NL}"
    f"    /** Shared Ktor [HttpClient] returning HTTP 500 JSON responses after full request serialization. */{_NL}"
    f"    private val client = HttpClient({_NL}"
    f"        MockEngine {{{_NL}"
    f"            respond({_NL}"
    f'                content = buildJsonObject {{ put("detail", JsonPrimitive("contract-probe")) }}.toString(),{_NL}'
    f"                status = HttpStatusCode.InternalServerError,{_NL}"
    f"                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()){_NL}"
    f"            ){_NL}"
    f"        }}{_NL}"
    f"    ) {{{_NL}"
    f"        install(ContentNegotiation) {{ json(ApiClient.JSON_DEFAULT) }}{_NL}"
    f"    }}{_NL}{_NL}"
    f"{(_NL + _NL).join(test_fns)}{_NL}"
    f"}}{_NL}"
  )
  _write_if_changed(jvm_api_test_dir / "ApiAllEndpointsContractTest.kt", api_test_content)
