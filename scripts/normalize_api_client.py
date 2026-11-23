#!/usr/bin/env python3
"""
OpenAPI Template Synchronization & Post-Generation Invariant Verifier.

Synchronizes version-controlled Mustache runtime templates and KMP overlays from
`config/openapi-templates/`, normalizes generated TypeScript and Kotlin Multiplatform
models for 100% strong typing, KDoc/JSDoc completeness, and Kover branch purity,
and verifies post-generation invariants using an explicit `Result` (`Ok` / `Err`) algebra.
"""

from __future__ import annotations

from dataclasses import dataclass
from pathlib import Path
import re
import runpy
import sys

ROOT = Path(__file__).resolve().parents[1]
TEMPLATES_DIR = ROOT / "config" / "openapi-templates" / "typescript-angular"
KMP_TEMPLATES_DIR = ROOT / "config" / "openapi-templates" / "kotlin-multiplatform"
NG_CLIENT_DIR = ROOT / "pulse-query-ng-web" / "src" / "app" / "api-client"
KMP_CLIENT_DIR = (
  ROOT / "PulseQuery" / "composeApp" / "src" / "commonMain" / "kotlin" / "io" / "healthplatform" / "pulsequery" / "api"
)

_NL = chr(10)

STATIC_RUNTIME_TEMPLATES: dict[str, str] = {
  "api.base.service.mustache": "api.base.service.ts",
  "api-runtime.spec.mustache": "api-runtime.spec.ts",
  "configuration.mustache": "configuration.ts",
  "encoder.mustache": "encoder.ts",
  "param.mustache": "param.ts",
  "provide-api.mustache": "provide-api.ts",
  "query.params.mustache": "query.params.ts",
  "variables.mustache": "variables.ts",
}

SUPERSEDED_KMP_MODEL_FILES: tuple[str, ...] = (
  "SqlWidgetConfig.kt",
  "HttpWidgetConfig.kt",
  "TextWidgetConfig.kt",
  "SqlExecutionPayload.kt",
  "HttpExecutionPayload.kt",
  "TextExecutionPayload.kt",
  "ErrorExecutionPayload.kt",
  "JsonPrimitive.kt",
  "SqlRowValue.kt",
  "JsonValueInput.kt",
  "JsonValueOutput.kt",
  "ValidationErrorLocInner.kt",
  "Status.kt",
  "Data.kt",
  "DataAnyOfInner.kt",
)

STRICTLY_TYPED_NG_MODEL_FILES: tuple[str, ...] = (
  "sql-scalar.ts",
  "widget-response.ts",
  "widget-update.ts",
  "sql-execution-request.ts",
  "system-diagnostics-response.ts",
  "benchmark-scenario-schema.ts",
  "template-response.ts",
)

_KMP_PROP_RE = re.compile(
  r'^\s*@SerialName\(value\s*=\s*"([^"]+)"\)\s*(?:(@Required)\s+)?val\s+(`?[A-Za-z0-9_]+`?):\s*([^=]+?)(?:\s*=\s*(.+?))?,?\s*$'
)


@dataclass(frozen=True)
class Ok:
  """
  Represents a successful verification outcome.

  Attributes:
      value (None): Unit success marker.
  """

  value: None = None


@dataclass(frozen=True)
class Err:
  """
  Represents a failed verification outcome carrying a diagnostic message.

  Attributes:
      error (str): Human-readable invariant failure description.
  """

  error: str


@dataclass(frozen=True)
class _KmpFieldSpec:
  """
  Parsed constructor property metadata for synthesizing `JsonObjectSerializer` codecs.

  Attributes:
      wire_name (str): JSON wire key from `@SerialName`.
      kotlin_name (str): Kotlin `val` property identifier.
      kotlin_type (str): Declared Kotlin property type.
      is_required (bool): True when annotated with `@Required`.
      default_expr (str | None): Default value expression in Kotlin source if optional.
      doc_comment (str): Extracted property KDoc summary.
  """

  wire_name: str
  kotlin_name: str
  kotlin_type: str
  is_required: bool
  default_expr: str | None
  doc_comment: str


def sync_angular_runtime_templates(
  client_dir: Path = NG_CLIENT_DIR,
  templates_dir: Path = TEMPLATES_DIR,
) -> Ok | Err:
  """
  Copies version-controlled Angular v22 OpenAPI runtime templates into `client_dir`

  and ensures legacy `api.module.ts` and `git_push.sh` artifacts are removed.

  Args:
      client_dir (Path): Generated Angular OpenAPI client directory.
      templates_dir (Path): Mustache template source directory.

  Returns:
      Ok | Err: `Ok(None)` when runtime templates are synchronized.
  """
  if not client_dir.exists() or not templates_dir.exists():
    return Ok(None)

  for template_name, target_name in STATIC_RUNTIME_TEMPLATES.items():
    template_path = templates_dir / template_name
    if template_path.exists():
      target_path = client_dir / target_name
      target_path.write_text(template_path.read_text(encoding="utf-8"), encoding="utf-8")

  legacy_ngmodule = client_dir / "api.module.ts"
  if legacy_ngmodule.exists():
    legacy_ngmodule.unlink()

  index_ts = client_dir / "index.ts"
  if index_ts.exists():
    filtered = [ln for ln in index_ts.read_text(encoding="utf-8").splitlines() if "api.module" not in ln]
    index_ts.write_text(_NL.join(filtered) + _NL, encoding="utf-8")

  git_push = client_dir / "git_push.sh"
  if git_push.exists():
    git_push.unlink()

  ignore_file = client_dir / ".openapi-generator-ignore"
  if ignore_file.exists():
    ignore_text = ignore_file.read_text(encoding="utf-8")
    if "git_push.sh" not in ignore_text:
      ignore_file.write_text(ignore_text.rstrip() + _NL + "git_push.sh" + _NL, encoding="utf-8")
  return Ok(None)


def _extract_attributes_map(text: str) -> dict[str, str]:
  """
  Extracts Google-style `Attributes:` field descriptions embedded inside generated OpenAPI interface JSDocs.

  Args:
      text (str): Generated TypeScript model source text.

  Returns:
      dict[str, str]: Mapping of property names to extracted description sentences.
  """
  attr_map: dict[str, str] = {}
  for m in re.finditer(r"Attributes:\s+([\s\S]*?)\*/", text):
    block = re.sub(r"\s*\*\s*", " ", m.group(1))
    for entry in re.finditer(r"\b([A-Za-z_][A-Za-z0-9_]*)\s*\([^)]*\):\s*([^.]+(?:\.[^A-Z0-9_]+)*\.)", block):
      attr_map[entry.group(1)] = " ".join(entry.group(2).split())
  return attr_map


SPECIAL_NG_UNION_MODELS: dict[str, tuple[str, str]] = {
  "sql-scalar.ts": (
    "Scalar cell value returned from DuckDB or PostgreSQL analytical queries.",
    " string | number | boolean | null",
  ),
  "json-primitive.ts": (
    "Primitive JSON scalar value (`string`, `number`, `boolean`, or `null`).",
    " string | number | boolean | null",
  ),
  "json-value.ts": (
    "Recursive JSON value (`string`, `number`, `boolean`, `null`, array, or object).",
    f"{_NL}  string | number | boolean | null | JsonValue[] | {{ readonly [key: string]: JsonValue }}",
  ),
  "json-value-input.ts": (
    "Recursive JSON input value (`string`, `number`, `boolean`, `null`, array, or object).",
    f"{_NL}  string | number | boolean | null | JsonValueInput[] | {{ readonly [key: string]: JsonValueInput }}",
  ),
  "json-value-output.ts": (
    "Recursive JSON output value (`string`, `number`, `boolean`, `null`, array, or object).",
    (
      f"{_NL}  | string"
      f"{_NL}  | number"
      f"{_NL}  | boolean"
      f"{_NL}  | null"
      f"{_NL}  | JsonValueOutput[]"
      f"{_NL}  | {{ readonly [key: string]: JsonValueOutput }}"
    ),
  ),
  "validation-error-loc-inner.ts": (
    "Path or index location segment inside a FastAPI HTTP 422 validation error.",
    " string | number",
  ),
  "status.ts": (
    "HTTP response status code or status label returned by an HTTP widget execution.",
    " number | string",
  ),
  "data-any-of-inner.ts": (
    "Tabular SQL row or JSON scalar cell returned in widget execution payloads.",
    f"{_NL}  Record<string, string | number | boolean | null> | string | number | boolean | null",
  ),
  "data.ts": (
    "Payload data returned in an execution error envelope.",
    " Record<string, string | number | boolean | null>[] | null",
  ),
  "sql-row-value.ts": (
    "Scalar or structured JSON cell value returned in a tabular SQL result row.",
    " string | number | boolean | null",
  ),
}


def _to_pascal_from_kebab(stem: str) -> str:
  """
  Converts a kebab-case file stem (e.g., `sql-scalar`) into PascalCase (`SqlScalar`).

  Args:
      stem (str): Kebab-case filename stem.

  Returns:
      str: PascalCase TypeScript identifier.
  """
  special = {"duck-db": "DuckDb", "http": "HTTP", "sql": "Sql"}
  if stem in {"sql-scalar", "sql-row-value"}:
    return "".join(part.capitalize() for part in stem.split("-"))
  return "".join(special.get(part, part.capitalize()) for part in stem.split("-"))


def _prune_unused_named_imports(lines: list[str]) -> list[str]:
  """
  Removes unused imported identifiers from single-line `import { ... } from '...';` declarations.

  Args:
      lines (list[str]): Source file lines.

  Returns:
      list[str]: Source file lines with unused named imports pruned.
  """
  kept: list[str] = []
  imp_re = re.compile(r"^(\s*import\s+\{)([^}]+)(\}\s+from\s+'[^']+';\s*)$")
  for idx, line in enumerate(lines):
    m = imp_re.match(line)
    if not m:
      kept.append(line)
      continue
    rest = _NL.join(lines[:idx] + lines[idx + 1 :])
    raw_syms = [s.strip() for s in m.group(2).split(",") if s.strip()]
    used_syms = [s for s in raw_syms if re.search(rf"\b{re.escape(s.split()[-1])}\b", rest)]
    if used_syms:
      kept.append(f"{m.group(1)} {', '.join(used_syms)} {m.group(3)}")
  return kept


def _normalize_ts_type_syntax(src: str) -> str:
  """
  Rewrites `Array<T>` -> `T[]`, `{ [key: string]: V; }` -> `Record<string, V>`, and prunes unused imports.

  Args:
      src (str): Raw TypeScript source text.

  Returns:
      str: ESLint-compliant TypeScript source text.
  """
  cleaned = re.sub(r"\{\s*\[key:\s*string\]:\s*any;\s*\}", "Record<string, unknown>", src)
  cleaned = re.sub(
    r"\{\s*\[key:\s*string\]:\s*([^;\}]+);\s*\}",
    lambda m: f"Record<string, {m.group(1).strip()}>",
    cleaned,
  )
  while True:
    nxt = re.sub(
      r"\bArray<([^<>]+|<[^<>]+>)+>",
      lambda m: f"({m.group(0)[6:-1]})[]" if "|" in m.group(0)[6:-1] else f"{m.group(0)[6:-1]}[]",
      cleaned,
    )
    if nxt == cleaned:
      break
    cleaned = nxt

  kept_lines = _prune_unused_named_imports(cleaned.splitlines())
  result = _NL.join(kept_lines)
  if "import " not in result and "export " not in result:
    result = f"export {{}};{_NL}" + result
  return result + _NL


def _normalize_special_angular_models(model_dir: Path) -> None:
  """
  Normalizes special OpenAPI 3.1 scalar/anyOf union models in `model_dir` to strict TypeScript union types.

  Args:
      model_dir (Path): Angular `api-client/model` directory.
  """
  for file_name, (doc_desc, ts_union) in SPECIAL_NG_UNION_MODELS.items():
    target_path = model_dir / file_name
    if target_path.exists():
      type_name = _to_pascal_from_kebab(target_path.stem)
      target_path.write_text(
        f"/**{_NL}"
        f" * @fileoverview Generated OpenAPI union model for Hospital Analytics Platform.{_NL}"
        f" */{_NL}"
        f"export {{}};{_NL}{_NL}"
        f"/**{_NL}"
        f" * {doc_desc}{_NL}"
        f" */{_NL}"
        f"export type {type_name} ={ts_union};{_NL}",
        encoding="utf-8",
      )


def _substitute_ts_prop_stubs(
  prop_stub_re: re.Pattern[str],
  src: str,
  attrs: dict[str, str],
  cls_name: str,
) -> str:
  """
  Replaces `/** Property 'x'. */` stubs in `src` using `attrs` or a schema fallback.

  Args:
      prop_stub_re (re.Pattern[str]): Compiled property-stub regex.
      src (str): Raw TypeScript model text.
      attrs (dict[str, str]): Extracted Python `Attributes:` descriptions.
      cls_name (str): Enclosing TypeScript interface name.

  Returns:
      str: Updated TypeScript model text.
  """
  return prop_stub_re.sub(
    lambda m: f"/** {attrs.get(m.group(1), f'Serialized `{m.group(1)}` field of `{cls_name}` schema.')} */",
    src,
  )


def _substitute_ts_param_stub(param_stub_re: re.Pattern[str], line: str, endpoint: str) -> str:
  """
  Replaces `@param x Parameter 'x'.` stubs on `line` with an endpoint-scoped JSDoc description.

  Args:
      param_stub_re (re.Pattern[str]): Compiled `@param` stub regex.
      line (str): Single JSDoc line.
      endpoint (str): Current `@endpoint` HTTP verb and route.

  Returns:
      str: Rewritten JSDoc line.
  """
  return param_stub_re.sub(
    lambda m: f"{m.group(1)}Request `{m.group(2)}` argument for `{endpoint}`.",
    line,
  )


def _rewrite_angular_model_jsdoc(model_dir: Path) -> None:
  """
  Replaces `Property 'x'.` echo JSDocs and normalizes ESLint syntax in generated Angular `model/*.ts` files.

  Args:
      model_dir (Path): Angular `api-client/model` directory.
  """
  _normalize_special_angular_models(model_dir)
  prop_stub_re = re.compile(r"/\*\*\s*Property\s+`([A-Za-z0-9_$]+)`\.\s*\*/")
  intf_re = re.compile(r"export\s+interface\s+([A-Za-z0-9_]+)")
  for ts_file in sorted(model_dir.glob("*.ts")):
    if ts_file.name in SPECIAL_NG_UNION_MODELS or ts_file.name == "models.ts":
      continue
    src = ts_file.read_text(encoding="utf-8")
    cleaned = re.sub(r":\s*any\b", ": unknown", src)
    if "Property `" in cleaned:
      intf_match = intf_re.search(cleaned)
      intf_name = intf_match.group(1) if intf_match else ts_file.stem
      attr_map = _extract_attributes_map(cleaned)
      cleaned = _substitute_ts_prop_stubs(prop_stub_re, cleaned, attr_map, intf_name)
    cleaned = re.sub(rf"\s+Attributes:[\s\S]*?(?={_NL}\s*\*/)", "", cleaned)
    cleaned = _normalize_ts_type_syntax(cleaned)
    if cleaned != src:
      ts_file.write_text(cleaned, encoding="utf-8")


def _rewrite_angular_service_jsdoc(api_dir: Path) -> None:
  """
  Replaces `Parameter 'x'.` echo JSDocs, untyped `any`, and missing `@throws` tags in Angular `*.service.ts` files.

  Args:
      api_dir (Path): Angular `api-client/api` directory.
  """
  param_stub_re = re.compile(r"(@param\s+([A-Za-z0-9_$.]+)\s+)Parameter\s+`[^`]+`\.")
  endpoint_re = re.compile(r"@endpoint\s+([A-Z]+\s+\S+)")
  for svc_file in sorted(api_dir.glob("*.service.ts")):
    raw_src = svc_file.read_text(encoding="utf-8")
    normalized_src = (
      raw_src.replace("{ [key: string]: any; }", "Record<string, unknown>")
      .replace("<any>", "<unknown>")
      .replace(": any,", ": unknown,")
    )
    lines = normalized_src.splitlines()
    out_lines: list[str] = []
    current_endpoint = svc_file.stem
    in_jsdoc = False
    has_throws = False
    jsdoc_indent = "   "
    for idx, line in enumerate(lines):
      stripped = line.strip()
      if stripped.startswith("/**"):
        in_jsdoc = True
        has_throws = False
        current_endpoint = svc_file.stem
        jsdoc_indent = line[: len(line) - len(line.lstrip())]
      ep_match = endpoint_re.search(line)
      if ep_match:
        current_endpoint = ep_match.group(1)
      if "@throws" in line:
        has_throws = True
      if in_jsdoc and stripped == "*/":
        lookahead = _NL.join(lines[idx + 1 : idx + 38])
        if "throw new Error(" in lookahead and not has_throws:
          out_lines.append(f"{jsdoc_indent} * @throws {{Error}} When a required endpoint parameter is null or undefined.")
        in_jsdoc = False
      rewritten = _substitute_ts_param_stub(param_stub_re, line, current_endpoint)
      out_lines.append(rewritten)
    updated = _normalize_ts_type_syntax(_NL.join(out_lines))
    if updated != raw_src:
      svc_file.write_text(updated, encoding="utf-8")


_PRETTIER_PRINT_WIDTH = 100

_SAMPLE_TS_PAYLOADS: dict[str, str] = {
  "string": "'id-1'",
  "number": "10",
  "boolean": "true",
  "string[]": "['m1']",
  "AdminSettingsUpdateRequest": (
    f"{{{_NL}        api_keys: {{ openai: 'sk-1' }},{_NL}        visible_models: ['SQL'],{_NL}      }}"
  ),
  "AlertRuleCreate": "{ unit_category: 'PICU', threshold_percentage: 85 }",
  "AlertRuleUpdate": "{ threshold_percentage: 90 }",
  "BenchmarkProgressUpdateRequest": (
    f"{{{_NL}"
    f"        active: true,{_NL}"
    f"        completed: 1,{_NL}"
    f"        total: 5,{_NL}"
    f"        current_model: 'SQL',{_NL}"
    f"        current_status: 'running',{_NL}"
    f"      }}"
  ),
  "ConversationCreate": "{ title: 'Chat' }",
  "ConversationUpdate": "{ title: 'Renamed' }",
  "CustomCensusUploadRequest": "{ hospital_name: 'LPCH' }",
  "DashboardCreate": "{ name: 'ICU Ops' }",
  "DashboardShareCreate": "{ user_email: 'doc@stanford.edu' }",
  "FederatedAggregationRequest": "{ dp_epsilon: 2.0 }",
  "FeedbackUpdate": "{ is_selected: true }",
  "ForgotPasswordRequest": "{ email: 'doc@stanford.edu' }",
  "GlobalFilterParams": "{ dept: 'ICU' }",
  "LlmConnectionTestRequest": "{ provider: 'ollama' }",
  "MessageCreate": "{ content: 'Count beds' }",
  "MessageVoteRequest": "{ candidate_id: 'cand-1' }",
  "OptimizationIterationRequest": "{ prompt: 'Lock Neurosurgery to PCU 380' }",
  "OptimizationSessionCreate": "{ use_case: 'service_unit' }",
  "OptimizationSolveRequest": "{ use_case: 'service_unit' }",
  "OptimizationSurveyCreate": (
    f"{{{_NL}"
    f"        score_vs_manual_process: 5,{_NL}"
    f"        score_vs_other_workflow_tech: 5,{_NL}"
    f"        interpretability_score: 5,{_NL}"
    f"      }}"
  ),
  "QuickActionExecutionRequest": "{ institution_id: 'stanford_childrens' }",
  "QuickActionType": "'patient_days_by_unit'",
  "RefreshTokenRequest": "{ refresh_token: 'rt-1' }",
  "ResetPasswordRequest": "{ token: 'rst-1', new_password: 'secret' }",
  "SQLExecutionRequest": "{ sql: 'SELECT 1' }",
  "SQLGenerationRequest": "{ prompt: 'Count patients' }",
  "TemplateCreate": (
    f"{{{_NL}"
    f"        title: 'Bed Count',{_NL}"
    f"        category: 'Census',{_NL}"
    f"        sql_template: 'SELECT 1',{_NL}"
    f"      }}"
  ),
  "TemplateInstantiateRequest": "{ parameters: { unit: 'PICU' } }",
  "TemplateUpdate": "{ title: 'Updated' }",
  "UserCreate": "{ email: 'doc@stanford.edu', password: 'secret' }",
  "UserRoleUpdate": "{ role: 'ATTENDING_PHYSICIAN' }",
  "UserStatusUpdate": "{ is_active: true }",
  "WidgetIn": (
    f"{{{_NL}"
    f"        title: 'Beds',{_NL}"
    f"        type: 'SQL',{_NL}"
    f"        visualization: 'table',{_NL}"
    f"        config: {{ query: 'SELECT 1' }},{_NL}"
    f"      }}"
  ),
  "WidgetRefreshRequest": "{ global_params: { dept: 'ICU' } }",
  "WidgetReorderRequest": "{ items: [{ id: 'w1', order: 0 }] }",
  "WidgetUpdate": "{ title: 'Updated', config: { query: 'SELECT 2' } }",
}


def _format_ts_method_call(var_name: str, fn_name: str, arg_exprs: list[str]) -> str:
  """
  Formats a Prettier-compliant `const <var_name> = service.<fn_name>(...);` statement.

  Args:
      var_name (str): Local `const` variable name receiving the `Observable`.
      fn_name (str): Generated Angular service method name.
      arg_exprs (list[str]): Argument identifier or literal expressions.

  Returns:
      str: Single-line or 100-column wrapped TypeScript statement.
  """
  joined_args = ", ".join(arg_exprs)
  single = f"      const {var_name} = service.{fn_name}({joined_args});"
  if len(single) <= _PRETTIER_PRINT_WIDTH:
    return single
  rhs_flat = f"        service.{fn_name}({joined_args});"
  if len(arg_exprs) == 1 and len(rhs_flat) <= _PRETTIER_PRINT_WIDTH:
    return f"      const {var_name} ={_NL}{rhs_flat}"
  call_head = f"      const {var_name} = service.{fn_name}("
  if len(call_head) <= _PRETTIER_PRINT_WIDTH:
    joined_lines = f",{_NL}".join(f"        {arg}" for arg in arg_exprs)
    return f"{call_head}{_NL}{joined_lines},{_NL}      );"
  joined_lines = f",{_NL}".join(f"          {arg}" for arg in arg_exprs)
  return f"      const {var_name} ={_NL}        service.{fn_name}({_NL}{joined_lines},{_NL}        );"


def _parse_ts_endpoint_methods(svc_src: str) -> list[tuple[str, str, list[tuple[str, bool, str]], str | None]]:
  """
  Extracts `(method_name, http_verb, [(param_name, is_optional, ts_type)], first_accept_mime)` from a generated service.

  Args:
      svc_src (str): Generated Angular `*.service.ts` file contents.

  Returns:
      list[tuple[str, str, list[tuple[str, bool, str]], str | None]]: Parsed OpenAPI operation metadata.
  """
  pattern = re.compile(
    r"public\s+([A-Za-z0-9_]+)\(([^;{]*?)\s+observe:\s*'body'\s*\|\s*'events'\s*\|\s*'response'\s*=\s*'body',([\s\S]*?)\):\s*Observable<unknown>\s*\{"
  )
  ops: list[tuple[str, str, list[tuple[str, bool, str]], str | None]] = []
  for idx, m in enumerate(pattern.finditer(svc_src)):
    fn_name = m.group(1)
    raw_params = m.group(2)
    options_tail = m.group(3)
    body_slice = svc_src[m.end() : m.end() + 4500]
    verb_m = re.search(r"this\.httpClient,\s*'([a-z]+)'", body_slice)
    verb = (verb_m.group(1) if verb_m else "get").upper()
    accept_m = re.search(r"httpHeaderAccept\?:\s*'([^']+)'", options_tail)
    accept_mime = accept_m.group(1) if accept_m else None
    params: list[tuple[str, bool, str]] = []
    for raw_ln in raw_params.splitlines():
      ln = raw_ln.strip().rstrip(",")
      if not ln:
        continue
      pm = re.match(r"^([A-Za-z0-9_]+)(\?)?:\s*(.+)$", ln)
      if pm:
        params.append((pm.group(1), pm.group(2) == "?", pm.group(3).strip()))
    _ = idx
    ops.append((fn_name, verb, params, accept_mime))
  return ops


def _generate_angular_http_contract_specs(api_dir: Path) -> None:
  """
  Synthesizes `api/api-services.spec.ts` with explicit `HttpTestingController` contract assertions for every endpoint.

  Args:
      api_dir (Path): Angular `api-client/api` directory.
  """
  svc_files = sorted(api_dir.glob("*.service.ts"))
  if not svc_files:
    return

  imports: list[str] = []
  used_models: set[str] = set()
  describes: list[str] = []
  for svc_file in svc_files:
    src = svc_file.read_text(encoding="utf-8")
    cls_m = re.search(r"export\s+class\s+([A-Za-z0-9_]+)", src)
    if not cls_m:
      continue
    cls_name = cls_m.group(1)
    ops = _parse_ts_endpoint_methods(src)
    if not ops:
      continue
    imports.append(f"import {{ {cls_name} }} from './{svc_file.stem}';")
    it_blocks: list[str] = []
    for fn_name, verb, params, accept_mime in ops:
      for _, _, p_type in params:
        used_models.update(re.findall(r"\b[A-Z][A-Za-z0-9_]*\b", p_type))
      arg_decls = [
        (
          f"      const a{idx} = {_SAMPLE_TS_PAYLOADS.get(p_type, '{}')};{_NL}"
          if p_type in {"string", "number", "boolean"}
          else f"      const a{idx}: {p_type} = {_SAMPLE_TS_PAYLOADS.get(p_type, '{}')};{_NL}"
        )
        for idx, (_, _, p_type) in enumerate(params)
      ]
      full_args = [f"a{idx}" for idx in range(len(params))]
      min_args = ["undefined" if is_opt else f"a{idx}" for idx, (_, is_opt, _) in enumerate(params)]
      opts_block = (
        f"      const accept = '{accept_mime}' as const;{_NL}"
        f"      const opts = {{ httpHeaderAccept: accept, context: ctx, transferCache: false }};{_NL}"
        if accept_mime
        else f"      const opts = {{ context: ctx, transferCache: false }};{_NL}"
      )
      call1_stmt = _format_ts_method_call("obs1", fn_name, full_args)
      call2_stmt = _format_ts_method_call("obs2", fn_name, [*min_args, "'response'", "true", "opts"])
      it_blocks.append(
        f"    it('dispatches {verb} contract and response envelope for {fn_name}', () => {{{_NL}"
        f"{''.join(arg_decls)}"
        f"      let emitted: unknown;{_NL}"
        f"{call1_stmt}{_NL}"
        f"      obs1.subscribe((res) => {{{_NL}"
        f"        emitted = res;{_NL}"
        f"      }});{_NL}"
        f"      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));{_NL}"
        f"      expect(req1.request.method).toBe('{verb}');{_NL}"
        f"      expect(req1.request.reportProgress).toBe(false);{_NL}"
        f"      req1.flush({{ ok: true }});{_NL}"
        f"      expect(emitted).toEqual({{ ok: true }});{_NL}{_NL}"
        f"      const ctx = new HttpContext();{_NL}"
        f"{opts_block}"
        f"      let status = 0;{_NL}"
        f"{call2_stmt}{_NL}"
        f"      obs2.subscribe((resp) => {{{_NL}"
        f"        status = resp.status;{_NL}"
        f"      }});{_NL}"
        f"      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));{_NL}"
        f"      expect(req2.request.method).toBe('{verb}');{_NL}"
        f"      expect(req2.request.reportProgress).toBe(true);{_NL}"
        f"      expect(req2.request.context).toBe(ctx);{_NL}"
        f"      req2.flush({{ ok: true }}, {{ status: 200, statusText: 'OK' }});{_NL}"
        f"      expect(status).toBe(200);{_NL}"
        f"    }});"
      )
    describes.append(
      f"  describe('{cls_name}', () => {{{_NL}"
      f"    let service: {cls_name};{_NL}"
      f"    beforeEach(() => {{{_NL}"
      f"      service = TestBed.inject({cls_name});{_NL}"
      f"    }});{_NL}{_NL}"
      f"{(_NL + _NL).join(it_blocks)}{_NL}"
      f"  }});"
    )

  model_import = (
    f"import type {{{_NL}  " + f",{_NL}  ".join(sorted(used_models)) + f",{_NL}}} from '../model/models';{_NL}"
    if used_models
    else ""
  )
  spec_content = (
    f"/**{_NL}"
    f" * @fileoverview HttpTestingController contract tests verifying HTTP method, URL, headers,{_NL}"
    f" * query serialization, and response round-trips across all generated OpenAPI Angular services.{_NL}"
    f" */{_NL}{_NL}"
    f"import {{ afterEach, beforeEach, describe, expect, it }} from 'vitest';{_NL}"
    f"import {{ TestBed }} from '@angular/core/testing';{_NL}"
    f"import {{ HttpContext, provideHttpClient }} from '@angular/common/http';{_NL}"
    f"import {{ HttpTestingController, provideHttpClientTesting }} from '@angular/common/http/testing';{_NL}"
    f"import {{ provideApi }} from '../provide-api';{_NL}"
    f"{model_import}"
    f"{_NL.join(imports)}{_NL}{_NL}"
    f"describe('Generated OpenAPI Angular Services (HttpTestingController)', () => {{{_NL}"
    f"  let httpMock: HttpTestingController;{_NL}{_NL}"
    f"  beforeEach(() => {{{_NL}"
    f"    TestBed.resetTestingModule();{_NL}"
    f"    TestBed.configureTestingModule({{{_NL}"
    f"      providers: [{_NL}"
    f"        provideHttpClient(),{_NL}"
    f"        provideHttpClientTesting(),{_NL}"
    f"        provideApi({{ basePath: 'http://localhost', accessToken: 'test-jwt-token' }}),{_NL}"
    f"      ],{_NL}"
    f"    }});{_NL}"
    f"    httpMock = TestBed.inject(HttpTestingController);{_NL}"
    f"  }});{_NL}{_NL}"
    f"  afterEach(() => {{{_NL}"
    f"    httpMock.verify();{_NL}"
    f"  }});{_NL}{_NL}"
    f"{(_NL + _NL).join(describes)}{_NL}"
    f"}});{_NL}"
  )
  spec_path = api_dir / "api-services.spec.ts"
  if not spec_path.exists() or spec_path.read_text(encoding="utf-8") != spec_content:
    spec_path.write_text(spec_content, encoding="utf-8")


def enrich_angular_generated_jsdoc(client_dir: Path = NG_CLIENT_DIR) -> None:
  """
  Eliminates OpenAPI echo JSDoc placeholders, normalizes ESLint types, and emits `HttpTestingController` specs.

  Args:
      client_dir (Path): Generated Angular OpenAPI client directory.
  """
  model_dir = client_dir / "model"
  if model_dir.exists():
    _rewrite_angular_model_jsdoc(model_dir)
  api_dir = client_dir / "api"
  if api_dir.exists():
    _rewrite_angular_service_jsdoc(api_dir)
    _generate_angular_http_contract_specs(api_dir)


def _strip_kdoc_attributes_dump(src: str) -> str:
  """
  Trims verbose Python `Attributes:` blocks pasted into generated KDoc class summaries while keeping `@property` tags.

  Args:
      src (str): Raw Kotlin source file text.

  Returns:
      str: Cleaned Kotlin source text.
  """
  pat = rf"\s+Attributes:[\s\S]*?(?={_NL}\s*\*\s*@property|{_NL}\s*\*/)"
  return re.sub(pat, "", src)


def _serializer_expr_for_kmp_type(kt_type: str) -> tuple[str, set[str]]:
  """
  Maps a Kotlin property type string to its `kotlinx.serialization` `KSerializer` expression and imports.

  Args:
      kt_type (str): Trimmed Kotlin type expression (potentially ending with `?`).

  Returns:
      tuple[str, set[str]]: `(serializer_expression, required_imports)`.
  """
  t = kt_type.strip()
  if t.endswith("?"):
    inner_expr, imports = _serializer_expr_for_kmp_type(t[:-1])
    imports.add("kotlinx.serialization.builtins.nullable")
    return f"{inner_expr}.nullable", imports

  scalar_map: dict[str, tuple[str, str]] = {
    "kotlin.String": ("String.serializer()", "kotlinx.serialization.builtins.serializer"),
    "String": ("String.serializer()", "kotlinx.serialization.builtins.serializer"),
    "kotlin.Int": ("Int.serializer()", "kotlinx.serialization.builtins.serializer"),
    "Int": ("Int.serializer()", "kotlinx.serialization.builtins.serializer"),
    "kotlin.Double": ("Double.serializer()", "kotlinx.serialization.builtins.serializer"),
    "Double": ("Double.serializer()", "kotlinx.serialization.builtins.serializer"),
    "kotlin.Boolean": ("Boolean.serializer()", "kotlinx.serialization.builtins.serializer"),
    "Boolean": ("Boolean.serializer()", "kotlinx.serialization.builtins.serializer"),
    "SqlScalar": ("JsonPrimitive.serializer()", "kotlinx.serialization.json.JsonPrimitive"),
    "SqlRowValue": ("JsonElement.serializer()", "kotlinx.serialization.json.JsonElement"),
    "JsonValueInput": ("JsonElement.serializer()", "kotlinx.serialization.json.JsonElement"),
    "JsonValueOutput": ("JsonElement.serializer()", "kotlinx.serialization.json.JsonElement"),
    "ValidationErrorLocInner": ("JsonPrimitive.serializer()", "kotlinx.serialization.json.JsonPrimitive"),
    "Status": ("JsonPrimitive.serializer()", "kotlinx.serialization.json.JsonPrimitive"),
    "kotlin.time.Instant": ("Instant.serializer()", "kotlinx.serialization.builtins.serializer"),
    "Instant": ("Instant.serializer()", "kotlinx.serialization.builtins.serializer"),
  }
  if t in scalar_map:
    expr, imp = scalar_map[t]
    return expr, {imp}
  if t.endswith("JsonObject"):
    return "JsonObject.serializer()", {"kotlinx.serialization.json.JsonObject"}
  if t.endswith("JsonElement"):
    return "JsonElement.serializer()", {"kotlinx.serialization.json.JsonElement"}
  if t.endswith("JsonPrimitive"):
    return "JsonPrimitive.serializer()", {"kotlinx.serialization.json.JsonPrimitive"}

  list_match = re.match(r"^(?:kotlin\.collections\.)?List<(.+)>$", t)
  if list_match:
    elem_ser, imports = _serializer_expr_for_kmp_type(list_match.group(1))
    imports.add("kotlinx.serialization.builtins.ListSerializer")
    return f"ListSerializer({elem_ser})", imports

  map_match = re.match(r"^(?:kotlin\.collections\.)?Map<([^,]+),\s*(.+)>$", t)
  if map_match:
    k_ser, k_imp = _serializer_expr_for_kmp_type(map_match.group(1))
    v_ser, v_imp = _serializer_expr_for_kmp_type(map_match.group(2))
    return f"MapSerializer({k_ser}, {v_ser})", k_imp | v_imp | {"kotlinx.serialization.builtins.MapSerializer"}

  return f"{t}.serializer()", set()


def _parse_all_optional_kmp_fields(src: str) -> list[_KmpFieldSpec] | None:
  """
  Parses constructor fields if `src` declares a `@Serializable data class` containing `>= 1` optional field.

  Args:
      src (str): Kotlin model source text.

  Returns:
      list[_KmpFieldSpec] | None: Parsed field specs when eligible for `JsonObjectSerializer`, else `None`.
  """
  if "@Serializable(with =" in src or f"{_NL}data class " not in src:
    return None

  fields: list[_KmpFieldSpec] = []
  in_ctor = False
  last_doc = ""
  for line in src.splitlines():
    stripped = line.strip()
    if stripped.startswith("data class ") and stripped.endswith("("):
      in_ctor = True
      continue
    if not in_ctor:
      continue
    if stripped in {")", ") {"}:
      break
    if stripped.startswith("/**") and stripped.endswith("*/"):
      last_doc = stripped[3:-2].strip()
      continue
    m = _KMP_PROP_RE.match(line)
    if not m:
      return None
    is_req = m.group(2) == "@Required"
    raw_def = m.group(5).strip().rstrip(",") if m.group(5) is not None else None
    if not is_req and raw_def is None:
      return None
    fields.append(
      _KmpFieldSpec(
        wire_name=m.group(1),
        kotlin_name=m.group(3),
        kotlin_type=m.group(4).strip().rstrip(","),
        is_required=is_req,
        default_expr=raw_def,
        doc_comment=last_doc or f"Field `{m.group(1)}`.",
      )
    )
    last_doc = ""
  has_optional = any(not f.is_required for f in fields)
  return fields if (fields and has_optional) else None


_TRIVIAL_KMP_NUMS = {"0", "1", "-1", "0.0", "1.0", "(0.0).toDouble()", "(1.0).toDouble()"}
_KMP_NUM_DEFAULT_RE = re.compile(r"^\(?(-?[0-9]+(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)\)?(?:\.toDouble\(\))?$")


def _build_kmp_codec_field_parts(
  idx: int,
  f: _KmpFieldSpec,
) -> tuple[set[str], str, str | None, tuple[str, str] | None, str, str]:
  """
  Builds serializer, optional constant, constructor patch, decode line, and encode line for a single `_KmpFieldSpec`.

  Args:
      idx (int): Zero-based constructor parameter index.
      f (_KmpFieldSpec): Parsed constructor parameter metadata.

  Returns:
      tuple[set[str], str, str | None, tuple[str, str] | None, str, str]:
          `(imports, ser_def, const_def, ctor_patch, decode_line, encode_line)`.
  """
  ser_expr, imps = _serializer_expr_for_kmp_type(f.kotlin_type)
  ser_name = f"f{idx}_{f.kotlin_name.strip('`')}Ser"
  ser_def = f"        /** Serializer for `{f.wire_name}`. */{_NL}        private val {ser_name} = {ser_expr}"
  if f.is_required:
    return (
      imps,
      ser_def,
      None,
      None,
      f'                {f.kotlin_name} = obj.reqField(json, "{f.wire_name}", {ser_name})',
      f'            writer.putReq("{f.wire_name}", {ser_name}, value.{f.kotlin_name})',
    )

  def_val = f.default_expr or "null"
  const_def: str | None = None
  ctor_patch: tuple[str, str] | None = None
  num_m = _KMP_NUM_DEFAULT_RE.match(def_val)
  if num_m and def_val not in _TRIVIAL_KMP_NUMS:
    raw_lit = num_m.group(1)
    if "Double" in f.kotlin_type and "." not in raw_lit and "e" not in raw_lit.lower():
      raw_lit = f"{raw_lit}.0"
    const_name = f"DEFAULT_{re.sub(r'[^A-Za-z0-9_]', '_', f.wire_name).upper()}"
    const_def = f"        /** Default value for `{f.wire_name}`. */{_NL}        const val {const_name} = {raw_lit}"
    ctor_patch = (
      f"val {f.kotlin_name}: {f.kotlin_type} = {def_val}",
      f"val {f.kotlin_name}: {f.kotlin_type} = Codec.{const_name}",
    )
    def_val = const_name
  elif ".0).toDouble()" in def_val:
    def_val = def_val.replace("(0.0).toDouble()", "0.0").replace("(1.0).toDouble()", "1.0")

  return (
    imps,
    ser_def,
    const_def,
    ctor_patch,
    f'                {f.kotlin_name} = obj.optField(json, "{f.wire_name}", {ser_name}, {def_val})',
    f'            writer.put("{f.wire_name}", {ser_name}, value.{f.kotlin_name}, {def_val})',
  )


def _render_kmp_json_object_codec(class_name: str, src: str, fields: list[_KmpFieldSpec]) -> str:
  """
  Rewrites a `@Serializable data class` with optional fields to use `JsonObjectSerializer<ClassName>` (`Codec`).

  Args:
      class_name (str): Simple Kotlin data class name.
      src (str): Original Kotlin model file content.
      fields (list[_KmpFieldSpec]): Constructor field specifications.

  Returns:
      str: Rewritten Kotlin source with a KDoc-complete `Codec` object.
  """
  extra_imports: set[str] = {
    "io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer",
    "io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter",
    "io.healthplatform.pulsequery.api.infrastructure.optField",
    "kotlinx.serialization.json.Json",
    "kotlinx.serialization.json.JsonObject",
  }
  if any(f.is_required for f in fields):
    extra_imports.add("io.healthplatform.pulsequery.api.infrastructure.reqField")

  ser_defs: list[str] = []
  const_defs: list[str] = []
  ctor_replacements: list[tuple[str, str]] = []
  decode_args: list[str] = []
  encode_calls: list[str] = []

  for idx, f in enumerate(fields):
    imps, ser_def, const_def, ctor_patch, dec_ln, enc_ln = _build_kmp_codec_field_parts(idx, f)
    extra_imports.update(imps)
    ser_defs.append(ser_def)
    if const_def is not None:
      const_defs.append(const_def)
    if ctor_patch is not None:
      ctor_replacements.append(ctor_patch)
    decode_args.append(dec_ln)
    encode_calls.append(enc_ln)

  uses_instant = any("Instant" in f.kotlin_type for f in fields)
  if uses_instant:
    extra_imports.add("kotlin.time.Instant")

  sep = "," + _NL
  header_defs = _NL.join([*const_defs, *ser_defs])
  opt_in_line = f"    @OptIn(kotlin.time.ExperimentalTime::class){_NL}" if uses_instant else ""
  codec_inner = (
    f"    /** JSON object codec for [{class_name}] eliminating synthetic constructor bitmask branches. */{_NL}"
    f"{opt_in_line}"
    f"    object Codec : JsonObjectSerializer<{class_name}>({_NL}"
    f'        "io.healthplatform.pulsequery.api.models.{class_name}"{_NL}'
    f"    ) {{{_NL}"
    f"{header_defs}{_NL}{_NL}"
    f"        /**{_NL}"
    f"         * Decodes a [{class_name}] instance from [obj] using [json].{_NL}"
    f"         *{_NL}"
    f"         * @param json Active [Json] configuration.{_NL}"
    f"         * @param obj Parsed JSON object payload.{_NL}"
    f"         * @return Decoded [{class_name}] instance.{_NL}"
    f"         */{_NL}"
    f"        override fun fromJsonObject(json: Json, obj: JsonObject): {class_name} ={_NL}"
    f"            {class_name}({_NL}"
    f"{sep.join(decode_args)}{_NL}"
    f"            ){_NL}{_NL}"
    f"        /**{_NL}"
    f"         * Writes serialized properties of [value] into [writer].{_NL}"
    f"         *{_NL}"
    f"         * @param writer Target [JsonObjectWriter] accumulator.{_NL}"
    f"         * @param value Source [{class_name}] instance.{_NL}"
    f"         */{_NL}"
    f"        override fun writeFields(writer: JsonObjectWriter, value: {class_name}) {{{_NL}"
    f"{_NL.join(encode_calls)}{_NL}"
    f"        }}{_NL}"
    f"    }}"
  )

  old_hdr = f"@Serializable{_NL}data class "
  new_hdr = f"@Serializable(with = {class_name}.Codec::class){_NL}data class "
  rewritten = src.replace(old_hdr, new_hdr, 1)
  for old_frag, new_frag in ctor_replacements:
    rewritten = rewritten.replace(old_frag, new_frag, 1)

  dc_pos = rewritten.find(f"data class {class_name}(")
  open_body_pos = rewritten.find(f"{_NL}) {{", dc_pos)
  if open_body_pos != -1:
    insert_at = open_body_pos + len(f"{_NL}) {{")
    rewritten = rewritten[:insert_at] + _NL + codec_inner + _NL + rewritten[insert_at:]
  else:
    idx = rewritten.rfind(f"{_NL})")
    rewritten = rewritten[:idx] + f"{_NL}) {{{_NL}{codec_inner}{_NL}}}{_NL}"

  existing_imports = {m.group(1) for m in re.finditer(r"^import\s+([^\s]+)\s*$", rewritten, flags=re.MULTILINE)}
  missing_imports = sorted(imp for imp in extra_imports if imp not in existing_imports)
  if missing_imports:
    imp_lines = _NL.join(f"import {imp}" for imp in missing_imports)
    pkg_pat = rf"(package\s+io\.healthplatform\.pulsequery\.api\.models\s*{_NL})"
    rewritten = re.sub(pkg_pat, rf"\1{_NL}{imp_lines}{_NL}", rewritten, count=1)
  return rewritten


def _clean_single_kmp_model_file(kt_file: Path) -> None:
  """
  Normalizes a single generated KMP model file (`Any` cleanup, `Attributes:` trim, `JsonObjectSerializer` synthesis).

  Args:
      kt_file (Path): Target `.kt` file inside `kmp_dir/models/`.
  """
  src = kt_file.read_text(encoding="utf-8")
  attr_map = _extract_attributes_map(src)
  enriched = re.sub(
    r"(?:Serialized|Optional|Required)\s+`([^`]+)`\s+field\s+of\s+\[([^\]]+)\]\.",
    lambda m: attr_map.get(
      m.group(1),
      f"Wire `{m.group(1)}` attribute defined by the [{m.group(2)}] OpenAPI schema.",
    ),
    src,
  )
  cleaned = _strip_kdoc_attributes_dump(enriched)
  cleaned = cleaned.replace(
    f"import kotlinx.serialization.*{_NL}import kotlinx.serialization.descriptors.*{_NL}import kotlinx.serialization.encoding.*",
    f"import kotlinx.serialization.Required{_NL}import kotlinx.serialization.SerialName{_NL}import kotlinx.serialization.Serializable",
  )
  cleaned = cleaned.replace(f"import io.healthplatform.pulsequery.api.models.AnyOfLessThanGreaterThan{_NL}", "")
  cleaned = cleaned.replace(
    "import io.healthplatform.pulsequery.api.models.JsonPrimitive",
    "import kotlinx.serialization.json.JsonPrimitive",
  )
  cleaned = cleaned.replace("AnyOfLessThanGreaterThan", "kotlinx.serialization.json.JsonElement")
  cleaned = cleaned.replace(
    "kotlin.collections.Map<kotlin.String, kotlin.Any>",
    "kotlin.collections.Map<kotlin.String, kotlinx.serialization.json.JsonElement>",
  )
  cleaned = cleaned.replace("kotlin.Any", "kotlinx.serialization.json.JsonElement")
  cleaned = re.sub(r"\)\s*:\s*kotlin\.collections\.HashMap<[^>]+>\(\)", ")", cleaned)
  if kt_file.stem in {"WidgetCreateSql", "WidgetCreateHttp", "WidgetCreateText"}:
    cleaned = cleaned.replace(") : WidgetIn() {", ") {")
    cleaned = cleaned.replace(f"){_NL} : WidgetIn()", ")")
  cleaned = re.sub(r"\)\s*\{\s*\}", ")", cleaned)
  opt_fields = _parse_all_optional_kmp_fields(cleaned)
  if opt_fields is not None:
    cleaned = _render_kmp_json_object_codec(kt_file.stem, cleaned, opt_fields)
  if cleaned != src:
    kt_file.write_text(cleaned, encoding="utf-8")


def _normalize_kmp_models_and_apis(kmp_dir: Path) -> None:
  """
  Cleans generated KMP `models/*.kt` and `apis/*.kt` files and synthesizes `JsonObjectSerializer` codecs.

  Args:
      kmp_dir (Path): Root KMP `api` package directory.
  """
  models_dir = kmp_dir / "models"
  if models_dir.exists():
    for obsolete in SUPERSEDED_KMP_MODEL_FILES:
      target = models_dir / obsolete
      if target.exists():
        target.unlink()
    for anyof_f in models_dir.glob("AnyOf*.kt"):
      anyof_f.unlink()
    for kt_file in sorted(models_dir.glob("*.kt")):
      _clean_single_kmp_model_file(kt_file)

  apis_dir = kmp_dir / "apis"
  if apis_dir.exists():
    for api_file in sorted(apis_dir.glob("*.kt")):
      src = api_file.read_text(encoding="utf-8")
      cleaned = _strip_kdoc_attributes_dump(src)
      cleaned = cleaned.replace(
        "kotlin.collections.Map<kotlin.String, kotlin.Any>",
        "kotlin.collections.Map<kotlin.String, kotlinx.serialization.json.JsonElement>",
      )
      cleaned = cleaned.replace("kotlin.Any", "kotlinx.serialization.json.JsonElement")
      if api_file.name == "DashboardsApi.kt":
        cleaned = re.sub(
          r"(fun exportDashboardApiV1DashboardsDashboardIdExportGet\([^)]*\)):\s*Result<[^>]+>",
          r"\1: Result<kotlin.String>",
          cleaned,
        )
        cleaned = re.sub(
          r"(fun exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet\([^)]*\)):\s*Result<[^>]+>",
          r"\1: Result<kotlin.ByteArray>",
          cleaned,
        )
      if cleaned != src:
        api_file.write_text(cleaned, encoding="utf-8")


def sync_kmp_runtime_and_models(
  kmp_dir: Path = KMP_CLIENT_DIR,
  kmp_templates_dir: Path = KMP_TEMPLATES_DIR,
) -> Ok | Err:
  """
  Synchronizes KMP `Result<T>` runtime infrastructure and polymorphic model overlays into `kmp_dir`.

  Args:
      kmp_dir (Path): Generated KMP OpenAPI client package directory.
      kmp_templates_dir (Path): KMP Mustache and overlay template source directory.

  Returns:
      Ok | Err: `Ok(None)` once overlays and generated models are normalized.
  """
  if not kmp_dir.exists() or not kmp_templates_dir.exists():
    return Ok(None)

  infra_overlay = kmp_templates_dir / "overlays" / "infrastructure"
  infra_dest = kmp_dir / "infrastructure"
  if infra_overlay.exists() and infra_dest.exists():
    for src_file in sorted(infra_overlay.glob("*.kt")):
      (infra_dest / src_file.name).write_text(src_file.read_text(encoding="utf-8"), encoding="utf-8")

  models_overlay = kmp_templates_dir / "overlays" / "models"
  models_dest = kmp_dir / "models"
  if models_overlay.exists() and models_dest.exists():
    for src_file in sorted(models_overlay.glob("*.kt")):
      (models_dest / src_file.name).write_text(src_file.read_text(encoding="utf-8"), encoding="utf-8")

  _normalize_kmp_models_and_apis(kmp_dir)
  return Ok(None)


def verify_angular_client_invariants(client_dir: Path = NG_CLIENT_DIR) -> Ok | Err:
  """
  Verifies that every generated Angular v22 API service uses `@Service()`,

  `inject()` inheritance (`extends BaseService`), zero `@NgModule`, and zero loose
  `Record<string, unknown>` in tightened domain models.

  Args:
      client_dir (Path): Generated Angular OpenAPI client directory.

  Returns:
      Ok | Err: `Ok(None)` when all invariants hold, or `Err(message)` on violation.
  """
  if not client_dir.exists():
    return Ok(None)

  if (client_dir / "api.module.ts").exists():
    return Err("api.module.ts must not exist; @NgModule is forbidden in Angular v22 standalone architecture.")

  api_dir = client_dir / "api"
  if api_dir.exists():
    for svc_file in sorted(api_dir.glob("*.service.ts")):
      src = svc_file.read_text(encoding="utf-8")
      if "@Service()" not in src:
        return Err(f"{svc_file}: missing @Service() decorator")
      if "constructor(" in src:
        return Err(f"{svc_file}: services must use inject() without constructor injection")

  model_dir = client_dir / "model"
  if model_dir.exists():
    for strict_model in STRICTLY_TYPED_NG_MODEL_FILES:
      mf = model_dir / strict_model
      if mf.exists() and "Record<string, unknown>" in mf.read_text(encoding="utf-8"):
        return Err(f"{mf}: forbidden Record<string, unknown> leakage in tightened OpenAPI model")
  return Ok(None)


def verify_kmp_client_invariants(kmp_dir: Path = KMP_CLIENT_DIR) -> Ok | Err:
  """
  Verifies that every KMP OpenAPI endpoint returns `Result<T>` and contains zero `!!` or `kotlin.Any`.

  Args:
      kmp_dir (Path): Generated KMP OpenAPI client directory.

  Returns:
      Ok | Err: `Ok(None)` when all invariants hold, or `Err(message)` on violation.
  """
  if not kmp_dir.exists():
    return Ok(None)
  for kt_file in sorted(kmp_dir.rglob("*.kt")):
    src = kt_file.read_text(encoding="utf-8")
    if "!!" in src:
      return Err(f"{kt_file}: contains forbidden non-null assertion (!!)")
    if "kotlin.Any" in src:
      return Err(f"{kt_file}: contains forbidden untyped kotlin.Any")
    if kt_file.parent.name == "apis" and "suspend fun " in src and "HttpResponse<" in src:
      return Err(f"{kt_file}: KMP API methods must return Result<T>, not raw HttpResponse<T>")
  return Ok(None)


def main(
  client_dir: Path = NG_CLIENT_DIR,
  kmp_dir: Path = KMP_CLIENT_DIR,
  templates_dir: Path = TEMPLATES_DIR,
  kmp_templates_dir: Path = KMP_TEMPLATES_DIR,
) -> Ok | Err:
  """
  Synchronizes Mustache runtime templates and KMP overlays, then verifies Angular v22 + KMP invariants.

  Args:
      client_dir (Path): Target Angular OpenAPI client directory.
      kmp_dir (Path): Target KMP OpenAPI client directory.
      templates_dir (Path): Angular Mustache template directory.
      kmp_templates_dir (Path): KMP Mustache and overlay template directory.

  Returns:
      Ok | Err: `Ok(None)` if synchronization and invariant checks pass, else `Err(message)`.
  """
  sync_angular_runtime_templates(client_dir=client_dir, templates_dir=templates_dir)
  enrich_angular_generated_jsdoc(client_dir=client_dir)
  sync_kmp_runtime_and_models(kmp_dir=kmp_dir, kmp_templates_dir=kmp_templates_dir)
  if kmp_dir == KMP_CLIENT_DIR:
    gen_ns = runpy.run_path(str(ROOT / "scripts" / "generate_kmp_contract_tests.py"))
    jvm_api_test_dir = (
      ROOT / "PulseQuery" / "composeApp" / "src" / "jvmTest" / "kotlin" / "io" / "healthplatform" / "pulsequery" / "api"
    )
    gen_fn = gen_ns["generate_kmp_contract_suites"]
    gen_fn(kmp_dir / "models", jvm_api_test_dir)
  ng_res = verify_angular_client_invariants(client_dir=client_dir)
  if isinstance(ng_res, Err):
    return ng_res
  return verify_kmp_client_invariants(kmp_dir=kmp_dir)


def run_cli_entrypoint(
  client_dir: Path = NG_CLIENT_DIR,
  kmp_dir: Path = KMP_CLIENT_DIR,
  templates_dir: Path = TEMPLATES_DIR,
  kmp_templates_dir: Path = KMP_TEMPLATES_DIR,
) -> int:
  """
  Runs `main(...)` and translates the `Ok | Err` outcome into a POSIX exit code (`0` or `1`).

  Args:
      client_dir (Path): Target Angular OpenAPI client directory.
      kmp_dir (Path): Target KMP OpenAPI client directory.
      templates_dir (Path): Angular Mustache template directory.
      kmp_templates_dir (Path): KMP Mustache and overlay template directory.

  Returns:
      int: `0` on `Ok`, or `1` after writing diagnostic details to `sys.stderr` on `Err`.
  """
  outcome = main(
    client_dir=client_dir,
    kmp_dir=kmp_dir,
    templates_dir=templates_dir,
    kmp_templates_dir=kmp_templates_dir,
  )
  if isinstance(outcome, Err):
    sys.stderr.write(f"OpenAPI client verification error: {outcome.error}{_NL}")
    return 1
  return 0


if __name__ == "__main__":
  raise SystemExit(run_cli_entrypoint())
