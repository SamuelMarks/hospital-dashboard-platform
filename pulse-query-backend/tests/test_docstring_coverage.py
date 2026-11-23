"""
AST Docstring, Test-Quality & Kotlin Multiplatform `Result` Verification Suite.

Verifies:
1. 100% module, class, function, method, and structured Google-style `Args:`, `Returns:`,
   `Yields:`, and `Raises:` docstring coverage across Python backend, scripts, migrations, and test suites.
2. 100% Kotlin file/declaration KDoc + strict `Result` error-handling invariants (zero `throw` outside
   `CancellationException` propagation, zero `require`/`check`/`error`/`!!`/`.getOrThrow`, zero raw `runCatching`,
   and compiler `-Xreturn-value-checker=check` enforcement).
3. Zero tautological, zero-assertion, self-equality, mock-echo-only, or broad HTTP status-code range
   assertions across Python AST, Angular TypeScript, and Kotlin Multiplatform test suites.
4. 100% Compose Multiplatform i18n resource parity (`en`, `es`, `fr`).
"""

from __future__ import annotations

import ast
import inspect
from pathlib import Path
import re
import xml.etree.ElementTree as ET

BACKEND_ROOT = Path(__file__).resolve().parents[1]
REPO_ROOT = BACKEND_ROOT.parent
APP_DIR = BACKEND_ROOT / "src" / "app"
SCRIPTS_DIR = BACKEND_ROOT / "scripts"
ALEMBIC_DIR = BACKEND_ROOT / "alembic"
ROOT_SCRIPTS_DIR = REPO_ROOT / "scripts"
KMP_SRC_DIR = REPO_ROOT / "PulseQuery" / "composeApp" / "src"
KMP_BUILD_GRADLE = REPO_ROOT / "PulseQuery" / "composeApp" / "build.gradle.kts"
WEB_APP_DIR = REPO_ROOT / "pulse-query-ng-web" / "src" / "app"
BACKEND_TESTS_DIR = BACKEND_ROOT / "tests"

_KT_DECL_RE = re.compile(
  r"^(?:(?:public|internal|private|protected|override|open|abstract|suspend|inline|data|sealed|value|enum|actual|expect|operator|infix|tailrec|external|final)\s+)*(?:fun|class|interface|object|typealias)\b"
)

_TS_SELF_EQ_RE = re.compile(r"\bexpect\(\s*([A-Za-z_$][\w$.]*)\s*\)\.(?:toBe|toEqual|toStrictEqual)\(\s*\1\s*\)")
_KT_SELF_EQ_RE = re.compile(r"\bassertEquals\(\s*([A-Za-z_][\w.]*)\s*,\s*\1\s*\)")

_GOOGLE_SECTION_RE = re.compile(r"^(Args|Arguments|Returns|Yields|Raises|Attributes|Note|Notes|Example|Examples):\s*$")
_GOOGLE_ARG_ENTRY_RE = re.compile(r"^\*{0,2}([A-Za-z_]\w*)(?:\s*\(.*\))?\s*:(?:\s*(.*))?$")


def _strip_kotlin_comments_and_strings(source: str) -> str:
  """
  Removes block comments, line comments, raw triple-quoted strings, and standard string literals.

  Prevents static token checks from matching KDoc prose or string constants.

  Args:
      source (str): Raw Kotlin source text.

  Returns:
      str: Sanitized Kotlin code with comments and string contents blanked.
  """
  no_block_comments = re.sub(r"/\*[\s\S]*?\*/", "", source)
  no_line_comments = "\x20".join(line.split("//", 1)[0] for line in no_block_comments.splitlines())
  no_raw_strings = re.sub(r'"""[\s\S]*?"""', '""""""', no_line_comments)
  esc = chr(92)
  str_pat = f'"(?:{esc}{esc}.|[^{esc}{esc}"])*"'
  return re.sub(str_pat, '""', no_raw_strings)


def _split_google_sections(raw_doc: str) -> dict[str, list[str]]:
  """
  Splits a dedented Google-style docstring into top-level named section line lists.

  Args:
      raw_doc (str): Raw docstring extracted via `ast.get_docstring`.

  Returns:
      dict[str, list[str]]: Mapping of Google section header names to body lines.
  """
  cleaned = inspect.cleandoc(raw_doc)
  sections: dict[str, list[str]] = {}
  current: str | None = None
  for line in cleaned.splitlines():
    stripped = line.strip()
    indent = len(line) - len(line.lstrip(" "))
    match = _GOOGLE_SECTION_RE.match(stripped)
    if match and indent == 0:
      current = match.group(1)
      sections.setdefault(current, [])
      continue
    if current is not None:
      if stripped and indent == 0:
        current = None
      else:
        sections[current].append(line)
  return sections


def _parse_google_args_block(arg_lines: list[str]) -> dict[str, str]:
  """
  Parses indented parameter entries and multi-line descriptions from a Google `Args:` section.

  Args:
      arg_lines (list[str]): Raw lines belonging to the `Args:` block.

  Returns:
      dict[str, str]: Mapping of parameter identifier (without leading `*`) to combined description text.
  """
  args_map: dict[str, str] = {}
  entry_indent: int | None = None
  current_arg: str | None = None
  for line in arg_lines:
    stripped = line.strip()
    if not stripped:
      continue
    indent = len(line) - len(line.lstrip(" "))
    if entry_indent is None or indent <= entry_indent:
      match = _GOOGLE_ARG_ENTRY_RE.match(stripped)
      if match:
        entry_indent = indent
        current_arg = match.group(1)
        args_map[current_arg] = (match.group(2) or "").strip()
        continue
    if current_arg is not None and entry_indent is not None and indent > entry_indent:
      args_map[current_arg] = f"{args_map[current_arg]} {stripped}".strip()
  return args_map


def _is_direct_generator(node: ast.FunctionDef | ast.AsyncFunctionDef) -> bool:
  """
  Determines whether `node` directly yields values (excluding nested functions, classes, or lambdas).

  Args:
      node (ast.FunctionDef | ast.AsyncFunctionDef): Function or async function AST node.

  Returns:
      bool: `True` if `node`'s own body contains `yield` or `yield from`.
  """
  stack: list[ast.AST] = list(node.body)
  while stack:
    current = stack.pop()
    if isinstance(current, (ast.FunctionDef, ast.AsyncFunctionDef, ast.ClassDef, ast.Lambda)):
      continue
    if isinstance(current, (ast.Yield, ast.YieldFrom)):
      return True
    stack.extend(ast.iter_child_nodes(current))
  return False


def _try_has_uncaught_raise(stmt: ast.Try) -> bool:
  """
  Checks whether an `ast.Try` block contains an uncaught `raise` in handlers, `orelse`, `finalbody`, or bare `try`.

  Args:
      stmt (ast.Try): Try statement AST node.

  Returns:
      bool: `True` when `stmt` can propagate an uncaught `raise`.
  """
  if any(_has_uncaught_raise(handler.body) for handler in stmt.handlers):
    return True
  if _has_uncaught_raise(stmt.orelse) or _has_uncaught_raise(stmt.finalbody):
    return True
  return not stmt.handlers and _has_uncaught_raise(stmt.body)


def _has_uncaught_raise(stmts: list[ast.stmt]) -> bool:
  """
  Checks whether `stmts` contains an uncaught `raise` statement outside nested definitions.

  Args:
      stmts (list[ast.stmt]): Statement list from a function body or control-flow branch.

  Returns:
      bool: `True` when at least one uncaught `ast.Raise` exists in `stmts`.
  """
  for stmt in stmts:
    if isinstance(stmt, (ast.FunctionDef, ast.AsyncFunctionDef, ast.ClassDef)):
      continue
    if isinstance(stmt, ast.Raise):
      return True
    if isinstance(stmt, ast.Try) and _try_has_uncaught_raise(stmt):
      return True
    if isinstance(stmt, (ast.If, ast.For, ast.AsyncFor, ast.While, ast.With, ast.AsyncWith)) and (
      _has_uncaught_raise(stmt.body)
      or (isinstance(stmt, (ast.If, ast.For, ast.AsyncFor, ast.While)) and _has_uncaught_raise(stmt.orelse))
    ):
      return True
  return False


def _collect_function_param_names(node: ast.FunctionDef | ast.AsyncFunctionDef) -> list[str]:
  """
  Extracts all non-receiver (`self`/`cls`) parameter names from a function AST signature.

  Args:
      node (ast.FunctionDef | ast.AsyncFunctionDef): Function or method AST node.

  Returns:
      list[str]: Ordered list of parameter identifiers requiring `Args:` documentation.
  """
  raw_args = [a.arg for a in node.args.posonlyargs + node.args.args + node.args.kwonlyargs]
  if node.args.vararg:
    raw_args.append(node.args.vararg.arg)
  if node.args.kwarg:
    raw_args.append(node.args.kwarg.arg)
  return [name for name in raw_args if name not in ("self", "cls")]


def _collect_missing_arg_docs(
  node: ast.FunctionDef | ast.AsyncFunctionDef,
  doc: str,
  rel: Path,
) -> list[str]:
  """
  Validates structured Google-style `Args:`, `Returns:`, `Yields:`, and `Raises:` sections for `node`.

  Args:
      node (ast.FunctionDef | ast.AsyncFunctionDef): Function or method AST node.
      doc (str): Extracted docstring text.
      rel (Path): Relative path of the Python file.

  Returns:
      list[str]: Missing parameter, return, yield, or exception docstring diagnostics.
  """
  sections = _split_google_sections(doc)
  args_map = _parse_google_args_block(sections.get("Args", []))
  missing = [
    f"{rel}:{node.lineno} {node.name}: missing arg '{arg_name}' in Args: section"
    for arg_name in _collect_function_param_names(node)
    if not args_map.get(arg_name)
  ]

  has_non_none_return = node.returns is not None and not (
    isinstance(node.returns, ast.Constant) and node.returns.value is None
  )
  if _is_direct_generator(node):
    if not any(line.strip() for line in sections.get("Yields", [])):
      missing.append(f"{rel}:{node.lineno} {node.name}: missing Yields: section in docstring")
  elif has_non_none_return and not any(line.strip() for line in sections.get("Returns", [])):
    missing.append(f"{rel}:{node.lineno} {node.name}: missing Returns: section in docstring")

  if _has_uncaught_raise(node.body) and not any(line.strip() for line in sections.get("Raises", [])):
    missing.append(f"{rel}:{node.lineno} {node.name}: missing Raises: section in docstring")
  return missing


def _check_kotlin_main_file(kt_file: Path) -> list[str]:
  """
  Verifies declaration KDocs and enforces strict `Result` error-handling rules across Kotlin `*Main` files.

  Forbids raw `runCatching`, `.getOrThrow(`, `require(...)`, `check(...)`, `error(...)`, and `throw `
  statements (except `throw cancellation` preserving coroutine `CancellationException`).

  Args:
      kt_file (Path): Kotlin source file path under a `*Main` source set.

  Returns:
      list[str]: List of KDoc or `Result` safety violation messages.
  """
  rel = kt_file.relative_to(REPO_ROOT)
  text = kt_file.read_text(encoding="utf-8")
  sanitized = _strip_kotlin_comments_and_strings(text)
  errors: list[str] = []

  if re.search(r"\brunCatching\s*\{", sanitized):
    errors.append(f"{rel}: raw runCatching found in Main source set; use runCatchingPulse")
  if ".getOrThrow(" in sanitized:
    errors.append(f"{rel}: forbidden getOrThrow() found in Main source set; use Result")
  no_enum_entry_error = re.sub(r"@SerialName\([^)]*\)\s+error\s*\(", "@SerialName() enumEntry(", sanitized)
  if re.search(r"(?<![.\w])(?:require|check|error)\s*\(", no_enum_entry_error):
    errors.append(f"{rel}: forbidden require()/check()/error() found in Main source set; return Result.failure")
  for throw_match in re.finditer(r"\bthrow\s+([A-Za-z_][\w.]*)", sanitized):
    thrown_expr = throw_match.group(1)
    if thrown_expr != "cancellation":
      errors.append(f"{rel}: forbidden `throw {thrown_expr}` in Main source set; only `throw cancellation` allowed")

  nl = chr(10)
  lines = text.splitlines()
  for idx, line in enumerate(lines):
    s = line.strip()
    if not s.startswith(("//", "*", "/*")) and _KT_DECL_RE.match(s):
      window = nl.join(lines[max(0, idx - 25) : idx])
      if "*/" not in window:
        errors.append(f"{rel}:{idx + 1}: missing KDoc on '{s[:50]}'")
  return errors


def _extract_mock_return_vars(fn_node: ast.FunctionDef | ast.AsyncFunctionDef) -> dict[str, str]:
  """
  Maps variable names assigned `MagicMock(return_value=...)` / `AsyncMock(return_value=...)` to their dumped AST values.

  Args:
      fn_node (ast.FunctionDef | ast.AsyncFunctionDef): Test function AST node.

  Returns:
      dict[str, str]: Mapping of mock variable identifier to `ast.dump(return_value)`.
  """
  mock_vars: dict[str, str] = {}
  for sub in ast.walk(fn_node):
    if (
      isinstance(sub, ast.Assign)
      and len(sub.targets) == 1
      and isinstance(sub.targets[0], ast.Name)
      and isinstance(sub.value, ast.Call)
      and isinstance(sub.value.func, ast.Name)
      and sub.value.func.id in {"MagicMock", "AsyncMock", "Mock"}
    ):
      for kw in sub.value.keywords:
        if kw.arg == "return_value":
          mock_vars[sub.targets[0].id] = ast.dump(kw.value)
  return mock_vars


def _inspect_assert_node(assert_node: ast.Assert, fn_name: str, rel: Path) -> list[str]:
  """
  Inspects a single `ast.Assert` node for constant tautologies, self-equality, and broad status-code checks.

  Args:
      assert_node (ast.Assert): Assert AST node.
      fn_name (str): Enclosing test function name.
      rel (Path): Relative file path.

  Returns:
      list[str]: Violations found on `assert_node`.
  """
  if isinstance(assert_node.test, ast.Constant) and bool(assert_node.test.value) is True:
    return [f"{rel}:{assert_node.lineno} {fn_name}: tautological constant assertion"]
  if not isinstance(assert_node.test, ast.Compare) or len(assert_node.test.ops) != 1:
    return []
  op = assert_node.test.ops[0]
  right = assert_node.test.comparators[0]
  if isinstance(op, (ast.Eq, ast.Is)) and ast.dump(assert_node.test.left) == ast.dump(right):
    return [f"{rel}:{assert_node.lineno} {fn_name}: self-equality assertion"]
  if (
    isinstance(op, ast.In)
    and isinstance(assert_node.test.left, ast.Attribute)
    and assert_node.test.left.attr == "status_code"
    and isinstance(right, (ast.Tuple, ast.List, ast.Set))
  ):
    codes = [el.value for el in right.elts if isinstance(el, ast.Constant) and isinstance(el.value, int)]
    if any(200 <= c < 300 for c in codes) and any(c >= 400 for c in codes):
      return [f"{rel}:{assert_node.lineno} {fn_name}: broad status_code range mixes 2xx and 4xx/5xx {codes}"]
  return []


def _is_assertion_call(call_node: ast.Call, helper_has_assert: dict[str, bool]) -> bool:
  """
  Returns True when `call_node` invokes a pytest/mock assertion or an asserting helper function.

  Args:
      call_node (ast.Call): Call AST node.
      helper_has_assert (dict[str, bool]): Map of module-local helper names to whether they assert.

  Returns:
      bool: True if `call_node` performs an assertion.
  """
  fn = call_node.func
  if isinstance(fn, ast.Attribute) and (fn.attr in {"raises", "warns", "fail"} or fn.attr.startswith("assert")):
    return True
  return isinstance(fn, ast.Name) and (
    helper_has_assert.get(fn.id, False) or fn.id.startswith(("assert", "verify", "check"))
  )


def _is_mock_echo_assert(assert_node: ast.Assert, mock_return_vars: dict[str, str]) -> bool:
  """
  Returns True if `assert_node` solely compares `mock_var(...) == configured_return_value`.

  Args:
      assert_node (ast.Assert): Assert AST node.
      mock_return_vars (dict[str, str]): Tracked mock return values keyed by variable name.

  Returns:
      bool: True when `assert_node` only echoes a mock's configured literal.
  """
  return (
    isinstance(assert_node.test, ast.Compare)
    and len(assert_node.test.ops) == 1
    and isinstance(assert_node.test.ops[0], ast.Eq)
    and isinstance(assert_node.test.left, ast.Call)
    and isinstance(assert_node.test.left.func, ast.Name)
    and assert_node.test.left.func.id in mock_return_vars
    and ast.dump(assert_node.test.comparators[0]) == mock_return_vars[assert_node.test.left.func.id]
  )


def _analyze_python_test_function_ast(
  fn_node: ast.FunctionDef | ast.AsyncFunctionDef,
  rel: Path,
  helper_has_assert: dict[str, bool],
) -> list[str]:
  """
  Performs static AST analysis on a single Python `test_*` function.

  Detects zero-assertion tests, constant tautologies, self-equality assertions,
  mock-echo-only assertions, and broad HTTP status-code checks mixing `2xx` and `4xx`/`5xx`.

  Args:
      fn_node (ast.FunctionDef | ast.AsyncFunctionDef): Parsed Python `test_*` function AST node.
      rel (Path): Relative file path for diagnostics.
      helper_has_assert (dict[str, bool]): Map of module-local helper names to whether they assert.

  Returns:
      list[str]: Detected test-quality violation strings for `fn_node`.
  """
  issues: list[str] = []
  has_assertion = False
  mock_return_vars = _extract_mock_return_vars(fn_node)
  non_mock_calls = 0
  assert_nodes: list[ast.Assert] = []

  for sub in ast.walk(fn_node):
    if isinstance(sub, ast.Assert):
      has_assertion = True
      assert_nodes.append(sub)
      issues.extend(_inspect_assert_node(sub, fn_node.name, rel))
    elif isinstance(sub, ast.Call):
      if _is_assertion_call(sub, helper_has_assert):
        has_assertion = True
      elif not (isinstance(sub.func, ast.Name) and sub.func.id in {"MagicMock", "AsyncMock", "Mock", *mock_return_vars}):
        non_mock_calls += 1

  if not has_assertion:
    issues.append(f"{rel}:{fn_node.lineno} {fn_node.name}: test contains zero assertions")
  if (
    mock_return_vars
    and assert_nodes
    and non_mock_calls == 0
    and all(_is_mock_echo_assert(a, mock_return_vars) for a in assert_nodes)
  ):
    issues.append(f"{rel}:{fn_node.lineno} {fn_node.name}: mock-echo-only assertion without domain call")
  return issues


def analyze_python_test_module_ast(source: str, rel: Path) -> list[str]:
  """
  Parses `source` into a Python AST and runs `_analyze_python_test_function_ast` across all `test_*` functions.

  Args:
      source (str): Raw Python test module source code.
      rel (Path): Relative path used in diagnostic messages.

  Returns:
      list[str]: All detected tautological / zero-assertion / mock-echo / broad-status issues.
  """
  tree = ast.parse(source, filename=str(rel))
  helper_has_assert: dict[str, bool] = {}
  for node in tree.body:
    if isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef)) and not node.name.startswith("test_"):
      helper_has_assert[node.name] = any(
        isinstance(sub, ast.Assert)
        or (
          isinstance(sub, ast.Call)
          and isinstance(sub.func, ast.Attribute)
          and (sub.func.attr in {"raises", "warns", "fail"} or sub.func.attr.startswith("assert"))
        )
        for sub in ast.walk(node)
      )

  violations: list[str] = []
  for parent in ast.walk(tree):
    if isinstance(parent, (ast.Module, ast.ClassDef)):
      for fn_node in parent.body:
        if isinstance(fn_node, (ast.FunctionDef, ast.AsyncFunctionDef)) and fn_node.name.startswith("test_"):
          violations.extend(_analyze_python_test_function_ast(fn_node, rel, helper_has_assert))
  return violations


def _collect_class_attribute_specs(cls_node: ast.ClassDef) -> tuple[list[tuple[str, ast.expr | None]], bool]:
  """
  Extracts public class attribute, dataclass, TypedDict, Enum, and Pydantic field declarations.

  Args:
      cls_node (ast.ClassDef): Parsed class AST node.

  Returns:
      tuple[list[tuple[str, ast.expr | None]], bool]: `(list_of_(attr_name, value_expr), is_pydantic_schema_model)`.
  """
  bases_str = [ast.unparse(b) for b in cls_node.bases]
  is_enum = any("Enum" in b for b in bases_str)
  is_typed_dict = any("TypedDict" in b for b in bases_str)
  is_protocol = any("Protocol" in b for b in bases_str)
  is_exception = any("Error" in b or "Exception" in b for b in bases_str)
  is_schema_model = bool(cls_node.bases) and not (is_enum or is_typed_dict or is_protocol or is_exception)

  specs: list[tuple[str, ast.expr | None]] = []
  for stmt in cls_node.body:
    if isinstance(stmt, ast.AnnAssign) and isinstance(stmt.target, ast.Name):
      attr_name = stmt.target.id
      if attr_name.startswith("_") or attr_name in {
        "model_config",
        "__tablename__",
        "__table_args__",
        "__mapper_args__",
      }:
        continue
      if ast.unparse(stmt.annotation).startswith("ClassVar"):
        continue
      specs.append((attr_name, stmt.value))
    elif is_enum and isinstance(stmt, ast.Assign):
      specs.extend((t.id, stmt.value) for t in stmt.targets if isinstance(t, ast.Name) and not t.id.startswith("_"))
  return specs, is_schema_model


def _has_nonempty_field_description(value_expr: ast.expr | None) -> bool:
  """
  Returns True if `value_expr` is a `Field(..., description=...)` call with a non-empty description.

  Args:
      value_expr (ast.expr | None): Default value expression assigned to a Pydantic field.

  Returns:
      bool: True if `Field(..., description=...)` is present and non-empty.
  """
  if not isinstance(value_expr, ast.Call) or not ast.unparse(value_expr.func).endswith("Field"):
    return False
  return any(
    kw.arg == "description" and (not isinstance(kw.value, ast.Constant) or bool(str(kw.value.value).strip()))
    for kw in value_expr.keywords
  )


def _collect_missing_class_attr_docs(cls_node: ast.ClassDef, class_doc: str, rel: Path) -> list[str]:
  """
  Verifies that every declared attribute/enum member on `cls_node` is documented in `Attributes:`

  and that every Pydantic schema field in `src/app/schemas/` carries `Field(..., description=...)`.

  Args:
      cls_node (ast.ClassDef): Parsed class AST node.
      class_doc (str): Extracted class docstring.
      rel (Path): Relative file path for diagnostics.

  Returns:
      list[str]: Missing `Attributes:` or `Field(description=...)` violation messages.
  """
  attr_specs, is_schema_model = _collect_class_attribute_specs(cls_node)
  if not attr_specs:
    return []

  sections = _split_google_sections(class_doc)
  documented_attrs = _parse_google_args_block(sections.get("Attributes", []))
  in_schemas_pkg = rel.as_posix().startswith("pulse-query-backend/src/app/schemas/")

  issues: list[str] = []
  for attr_name, val_expr in attr_specs:
    if not documented_attrs.get(attr_name):
      issues.append(f"{rel}:{cls_node.lineno} {cls_node.name}: missing '{attr_name}' entry in Attributes: section")
    if in_schemas_pkg and is_schema_model and not _has_nonempty_field_description(val_expr):
      issues.append(
        f"{rel}:{cls_node.lineno} {cls_node.name}.{attr_name}: missing Field(..., description=...) in app/schemas/"
      )
  return issues


def _verify_google_docstring_parser_invariants() -> None:
  """
  Self-tests `_collect_missing_arg_docs` and `_collect_missing_class_attr_docs` against

  naive substring false-positives, missing `Yields:`, missing `Raises:`, and missing `Attributes:`.
  """
  nl = chr(10)
  sample_src = (
    f"def query(db: int) -> int:{nl}"
    f'  """Queries DuckDB without structured sections."""{nl}'
    f"  return db{nl}"
    f"def gen():{nl}"
    f'  """Generator using wrong section.{nl}{nl}  Returns:{nl}      int: Item.{nl}  """{nl}'
    f"  yield 1{nl}"
    f"def raiser() -> None:{nl}"
    f'  """Raises without Raises section."""{nl}'
    f"  raise ValueError('bad'){nl}"
    f"class SampleModel(BaseModel):{nl}"
    f'  """Model missing Attributes and Field description."""{nl}'
    f"  count: int = 0{nl}"
  )
  sample_tree = ast.parse(sample_src)
  fn_query = sample_tree.body[0]
  fn_gen = sample_tree.body[1]
  fn_raiser = sample_tree.body[2]
  cls_sample = sample_tree.body[3]
  assert isinstance(fn_query, ast.FunctionDef)
  assert isinstance(fn_gen, ast.FunctionDef)
  assert isinstance(fn_raiser, ast.FunctionDef)
  assert isinstance(cls_sample, ast.ClassDef)

  q_err = _collect_missing_arg_docs(fn_query, ast.get_docstring(fn_query) or "", Path("sample.py"))
  assert len(q_err) == 2
  g_err = _collect_missing_arg_docs(fn_gen, ast.get_docstring(fn_gen) or "", Path("sample.py"))
  assert any("Yields:" in item for item in g_err)
  r_err = _collect_missing_arg_docs(fn_raiser, ast.get_docstring(fn_raiser) or "", Path("sample.py"))
  assert any("Raises:" in item for item in r_err)
  c_err = _collect_missing_class_attr_docs(
    cls_sample,
    ast.get_docstring(cls_sample) or "",
    Path("pulse-query-backend/src/app/schemas/sample.py"),
  )
  assert len(c_err) == 2


def _check_python_file_docstrings(py_file: Path) -> list[str]:
  """
  Parses `py_file` and collects any missing module, class, function, `Attributes:`, or section docstrings.

  Args:
      py_file (Path): Python source or test file path.

  Returns:
      list[str]: Diagnostic strings for missing docstrings or Google-style sections in `py_file`.
  """
  rel = py_file.relative_to(REPO_ROOT)
  tree = ast.parse(py_file.read_text(encoding="utf-8"), filename=str(rel))
  missing_docs: list[str] = []
  if not ast.get_docstring(tree):
    missing_docs.append(f"{rel}: missing module docstring")

  for parent in ast.walk(tree):
    if isinstance(parent, ast.ClassDef):
      class_doc = ast.get_docstring(parent)
      if not class_doc or not class_doc.strip():
        missing_docs.append(f"{rel}:{parent.lineno} {parent.name}: missing docstring")
      else:
        missing_docs.extend(_collect_missing_class_attr_docs(parent, class_doc, rel))
    if not isinstance(parent, (ast.Module, ast.ClassDef, ast.FunctionDef, ast.AsyncFunctionDef)):
      continue
    for node in parent.body:
      if isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef)):
        fn_doc = ast.get_docstring(node)
        if not fn_doc or not fn_doc.strip():
          missing_docs.append(f"{rel}:{node.lineno} {node.name}: missing docstring")
        else:
          missing_docs.extend(_collect_missing_arg_docs(node, fn_doc, rel))
  return missing_docs


def test_all_python_modules_classes_and_functions_have_docstrings() -> None:
  """
  Parses every Python file in `src/app`, `scripts`, `alembic`, root `scripts`, and `tests`

  and asserts 100% module, class, function, method, `Args:`, `Returns:`, `Yields:`, and `Raises:` coverage.
  """
  _verify_google_docstring_parser_invariants()

  py_files = sorted(
    list(APP_DIR.rglob("*.py"))
    + list(SCRIPTS_DIR.rglob("*.py"))
    + list(ALEMBIC_DIR.rglob("*.py"))
    + list(ROOT_SCRIPTS_DIR.glob("*.py"))
    + list(BACKEND_TESTS_DIR.rglob("*.py"))
  )
  assert len(py_files) > 150

  missing_docs: list[str] = []
  for py_file in py_files:
    missing_docs.extend(_check_python_file_docstrings(py_file))

  assert missing_docs == [], f"Found undocumented symbols or structured sections: {missing_docs}"


def _collect_kdoc_stub_violations(kt_file: Path, text: str) -> list[str]:
  """
  Scans `text` of `kt_file` for forbidden mechanical echo KDoc stub patterns.

  Args:
      kt_file (Path): Kotlin source file under inspection.
      text (str): Full raw file contents.

  Returns:
      list[str]: Diagnostic violation strings for any matched stub patterns.
  """
  if kt_file.name == "ComposeI18nAndKDocVerificationTest.kt":
    return []
  kdoc_stub_patterns: tuple[tuple[str, re.Pattern[str]], ...] = (
    ("echo-property-stub", re.compile(r"/\*\*\s+[A-Z][^*\n]{0,60}\s+property\.\s+\*/")),
    ("at-property-value-stub", re.compile(r"@property\s+\w+\s+`?\w+`?\s+property\s+value\.")),
    ("executes-fn-stub", re.compile(r"/\*\*\s+Executes\s+[a-z0-9_ ]+\.\s+\*/")),
    ("resulting-return-stub", re.compile(r"@return\s+Resulting\s+[^\n]+\s+value\.")),
    ("echo-param-input-stub", re.compile(r"@param\s+\w+\s+[A-Z][A-Za-z0-9_ ]*\s+input\.")),
    ("openapi-field-stub", re.compile(r"(?:Serialized|Optional|Required)\s+`[^`]+`\s+field\s+of\s+\[")),
  )
  rel = kt_file.relative_to(REPO_ROOT)
  return [
    f"{rel}: forbidden mechanical KDoc stub [{rule_id}]: {m.group(0)}"
    for rule_id, rx in kdoc_stub_patterns
    for m in [rx.search(text)]
    if m is not None
  ]


def test_kotlin_kdoc_and_result_invariants() -> None:
  """
  Verifies 100% Kotlin file/declaration KDoc across `*Main` and `*Test`, `MODULE.md` package docs,

  Dokka `failOnWarning.set(true)`, and strict `Result` error-handling invariants.
  """
  gradle_text = KMP_BUILD_GRADLE.read_text(encoding="utf-8")
  assert "-Xreturn-value-checker=check" in gradle_text
  assert "allWarningsAsErrors.set(true)" in gradle_text
  assert "failOnWarning.set(true)" in gradle_text
  assert "reportUndocumented.set(true)" in gradle_text

  module_md = (KMP_SRC_DIR.parent / "MODULE.md").read_text(encoding="utf-8")
  documented_pkgs = set(re.findall(r"^#\s+Package\s+(\S+)", module_md, re.M))
  all_main_pkgs = {
    m.group(1)
    for kt in KMP_SRC_DIR.rglob("*.kt")
    if "Main/" in kt.as_posix()
    for m in [re.search(r"^package\s+(\S+)", kt.read_text(encoding="utf-8"), re.M)]
    if m is not None
  }
  assert all_main_pkgs <= documented_pkgs

  kt_files = sorted(KMP_SRC_DIR.rglob("*.kt"))
  assert len(kt_files) >= 270
  nl = chr(10)
  violations: list[str] = []
  for kt_file in kt_files:
    rel = kt_file.relative_to(REPO_ROOT)
    text = kt_file.read_text(encoding="utf-8")
    if not text.lstrip().startswith("/**"):
      violations.append(f"{rel}: missing file-level KDoc header")
    violations.extend(_collect_kdoc_stub_violations(kt_file, text))
    sanitized = _strip_kotlin_comments_and_strings(text)
    if "!!" in sanitized:
      violations.append(f"{rel}: forbidden non-null assertion operator (!!) found")
    if "Test" not in str(rel):
      violations.extend(_check_kotlin_main_file(kt_file))
    else:
      lines = text.splitlines()
      for idx, line in enumerate(lines):
        s = line.strip()
        if not s.startswith(("//", "*", "/*")) and _KT_DECL_RE.match(s):
          window = nl.join(lines[max(0, idx - 25) : idx])
          if "*/" not in window:
            violations.append(f"{rel}:{idx + 1}: missing KDoc on test declaration '{s[:50]}'")
  assert violations == [], f"Kotlin KDoc / Result invariants violated: {violations}"


def _skip_string_or_comment(src: str, idx: int) -> int:
  """
  Advances `idx` past a string literal or `//` / `/* */` comment when present at `src[idx]`.

  Args:
      src (str): Full source text.
      idx (int): Current character index.

  Returns:
      int: Updated index after skipping any string or comment, or `idx` if neither starts here.
  """
  nl = chr(10)
  bs = chr(92)
  length = len(src)
  ch = src[idx]
  if ch in ('"', "'", "`"):
    idx += 1
    while idx < length and src[idx] != ch:
      idx += 2 if src[idx] == bs else 1
    return idx + 1
  if ch == "/" and idx + 1 < length and src[idx + 1] == "/":
    end_nl = src.find(nl, idx + 2)
    return length if end_nl == -1 else end_nl + 1
  if ch == "/" and idx + 1 < length and src[idx + 1] == "*":
    end_blk = src.find("*/", idx + 2)
    return length if end_blk == -1 else end_blk + 2
  return idx


def _extract_balanced_brace_block(src: str, open_brace_idx: int) -> str:
  """
  Extracts a balanced `{ ... }` block starting at `open_brace_idx` while skipping strings and comments.

  Args:
      src (str): Full TypeScript or Kotlin source text.
      open_brace_idx (int): Index of the opening `{` character.

  Returns:
      str: Balanced block substring starting at `open_brace_idx`.
  """
  depth = 0
  idx = open_brace_idx
  length = len(src)
  while idx < length:
    next_idx = _skip_string_or_comment(src, idx)
    if next_idx > idx:
      idx = next_idx
      continue
    if src[idx] == "{":
      depth += 1
    elif src[idx] == "}":
      depth -= 1
      if depth == 0:
        return src[open_brace_idx : idx + 1]
    idx += 1
  return src[open_brace_idx:]


_TS_IT_BLOCK_RE = re.compile(
  r"\b(?:it|test)\s*\(\s*(['\"`])(.*?)\1\s*,\s*(?:async\s*)?(?:\([^)]*\)|[A-Za-z0-9_$]+)\s*=>\s*\{"
)
_TS_ASYNC_SELF_COUNT_RE = re.compile(r"expect\(\s*([A-Za-z0-9_$.]+)\s*\)\.toHaveCount\(\s*await\s+\1\.count\(\)")
_TS_SPY_DECL_RE = re.compile(r"\b(?:const|let)\s+([A-Za-z0-9_$]+)\s*=\s*vi\.spyOn\(")
_KT_TEST_FN_RE = re.compile(r"@Test\b[\s\S]*?\bfun\s+([A-Za-z0-9_`]+)\s*\([^)]*\)")
_KT_ASSERT_CALL_RE = re.compile(
  r"\b(?:assert[A-Za-z0-9_]*|expect[A-Za-z0-9_]*|check[A-Za-z0-9_]*|verify[A-Za-z0-9_]*|onNode[A-Za-z0-9_]*|onAllNodes[A-Za-z0-9_]*|failsWith)\b"
)


def analyze_typescript_spec_source(spec_text: str, rel_ts: str) -> list[str]:
  """
  Analyzes a TypeScript `.spec.ts` file for literal tautologies, self-equality,

  async self-count tautologies (`expect(x).toHaveCount(await x.count())`), per-`it(...)`
  zero-assertion blocks, and `vi.spyOn(...)` spies without assertion or stubbing usage.

  Args:
      spec_text (str): Raw TypeScript spec file text.
      rel_ts (str): Relative file path for diagnostics.

  Returns:
      list[str]: Diagnostic violation messages.
  """
  nl = chr(10)
  issues: list[str] = []
  if "expect(true).toBe(true)" in spec_text or "expect(false).toBe(false)" in spec_text:
    issues.append(f"{rel_ts}: tautological literal expect")
  if _TS_SELF_EQ_RE.search(spec_text):
    issues.append(f"{rel_ts}: self-equality expect(x).toBe(x)")
  if _TS_ASYNC_SELF_COUNT_RE.search(spec_text):
    issues.append(f"{rel_ts}: async self-count tautology expect(x).toHaveCount(await x.count())")
  if "expect(" not in spec_text:
    issues.append(f"{rel_ts}: spec file contains zero expect() assertions")

  for match in _TS_IT_BLOCK_RE.finditer(spec_text):
    body = _extract_balanced_brace_block(spec_text, match.end() - 1)
    line_no = spec_text.count(nl, 0, match.start()) + 1
    has_assertion = (
      "expect(" in body or "checkAxeAccessibility(" in body or "assert" in body.lower() or "verify" in body.lower()
    )
    if not has_assertion:
      issues.append(f"{rel_ts}:{line_no} '{match.group(2)}': zero expect() assertions in test block")

    for spy_match in _TS_SPY_DECL_RE.finditer(body):
      spy_name = spy_match.group(1)
      spy_used = (
        f"expect({spy_name})" in body
        or f"{spy_name}.mock" in body
        or "mockReturnValue" in body
        or "mockImplementation" in body
        or "mockResolvedValue" in body
        or "mockRejectedValue" in body
      )
      if not spy_used:
        issues.append(f"{rel_ts}:{line_no}: spy '{spy_name}' created via vi.spyOn without assertion")
  return issues


def analyze_kotlin_test_source(kt_text: str, rel_kt: str) -> list[str]:
  """
  Analyzes a Kotlin `*Test.kt` file for literal tautologies, self-equality,

  and `@Test` functions containing zero assertion calls.

  Args:
      kt_text (str): Raw Kotlin test source text.
      rel_kt (str): Relative file path for diagnostics.

  Returns:
      list[str]: Diagnostic violation messages.
  """
  nl = chr(10)
  issues: list[str] = []
  if re.search(r"\bassertTrue\(\s*true\s*\)|\bassertFalse\(\s*false\s*\)", kt_text):
    issues.append(f"{rel_kt}: tautological literal assertTrue/assertFalse")
  if _KT_SELF_EQ_RE.search(kt_text):
    issues.append(f"{rel_kt}: self-equality assertEquals(x, x)")

  for match in _KT_TEST_FN_RE.finditer(kt_text):
    open_brace = kt_text.find("{", match.end())
    if open_brace == -1:
      continue
    body = _extract_balanced_brace_block(kt_text, open_brace)
    if not _KT_ASSERT_CALL_RE.search(body):
      line_no = kt_text.count(nl, 0, match.start()) + 1
      issues.append(f"{rel_kt}:{line_no} {match.group(1)}: @Test function has zero assertions")
  return issues


def test_zero_tautological_assertions_across_all_test_suites() -> None:
  """
  Runs the AST static analyzer (`analyze_python_test_module_ast`) across all test suites.

  Also executes per-test structural analyzers across Angular/Playwright TypeScript specs and
  Kotlin Multiplatform `*Test.kt` suites, verifying detection on synthetic bad inputs first.
  """
  nl = chr(10)
  bs = chr(92)
  bad_sample = (
    f"from unittest.mock import MagicMock{nl}"
    f"def test_empty(): pass{nl}"
    f"def test_self_eq():{nl}  x = 1{nl}  assert x == x{nl}"
    f"def test_mock_echo():{nl}  m = MagicMock(return_value=42){nl}  assert m() == 42{nl}"
    f"def test_broad_status(res):{nl}  assert res.status_code in (200, 400, 500){nl}"
  )
  detected = analyze_python_test_module_ast(bad_sample, Path("synthetic_bad_test.py"))
  assert len(detected) == 4

  bad_ts = (
    f"// line comment{nl}/* block comment */{nl}"
    f"it('empty block', () => {{ const s = 'a{bs}'b'; void s; }});{nl}"
    f"it('bad spy and count', async () => {{{nl}"
    f"  const sp = vi.spyOn(obj, 'fn');{nl}"
    f"  expect(true).toBe(true);{nl}"
    f"  expect(val).toBe(val);{nl}"
    f"  await expect(rows).toHaveCount(await rows.count());{nl}"
    f"}});{nl}"
  )
  ts_detected = analyze_typescript_spec_source(bad_ts, "synthetic.spec.ts")
  assert len(ts_detected) == 5
  assert any("zero expect()" in d for d in analyze_typescript_spec_source("const x = 1;", "no_exp.spec.ts"))
  assert _extract_balanced_brace_block("{ unclosed", 0) == "{ unclosed"

  bad_kt = (
    f"@Test fun testEmpty() {{ val x = 1 }}{nl}"
    f"@Test fun testTaut() {{ assertTrue(true); assertEquals(a, a) }}{nl}"
    f"@Test fun testNoBrace() = Unit{nl}"
  )
  kt_detected = analyze_kotlin_test_source(bad_kt, "SyntheticTest.kt")
  assert len(kt_detected) == 3

  violations: list[str] = []
  for py_test in sorted(BACKEND_TESTS_DIR.glob("test_*.py")):
    rel = py_test.relative_to(REPO_ROOT)
    violations.extend(analyze_python_test_module_ast(py_test.read_text(encoding="utf-8"), rel))

  all_ts_specs = sorted(list(WEB_APP_DIR.rglob("*.spec.ts")) + list((REPO_ROOT / "e2e" / "specs").glob("*.spec.ts")))
  for ts_spec in all_ts_specs:
    violations.extend(
      analyze_typescript_spec_source(
        ts_spec.read_text(encoding="utf-8"),
        str(ts_spec.relative_to(REPO_ROOT)),
      )
    )

  for kt_test in sorted(KMP_SRC_DIR.rglob("*Test.kt")):
    violations.extend(
      analyze_kotlin_test_source(
        kt_test.read_text(encoding="utf-8"),
        str(kt_test.relative_to(REPO_ROOT)),
      )
    )

  assert violations == [], f"Tautological or zero-assertion tests found: {violations}"


def test_kotlin_i18n_strings_xml_parity() -> None:
  """
  Verifies 100% `<string>` and `<plurals>` key parity across English (`values/strings.xml`),

  Spanish (`values-es/strings.xml`), and French (`values-fr/strings.xml`) Compose resources.
  """
  res_dir = KMP_SRC_DIR / "commonMain" / "composeResources"
  en_root = ET.parse(res_dir / "values" / "strings.xml").getroot()
  es_root = ET.parse(res_dir / "values-es" / "strings.xml").getroot()
  fr_root = ET.parse(res_dir / "values-fr" / "strings.xml").getroot()

  en_strings = {el.attrib["name"] for el in en_root.findall("string")}
  es_strings = {el.attrib["name"] for el in es_root.findall("string")}
  fr_strings = {el.attrib["name"] for el in fr_root.findall("string")}

  en_plurals = {el.attrib["name"] for el in en_root.findall("plurals")}
  es_plurals = {el.attrib["name"] for el in es_root.findall("plurals")}
  fr_plurals = {el.attrib["name"] for el in fr_root.findall("plurals")}

  assert en_strings == es_strings, f"ES string mismatch: {en_strings ^ es_strings}"
  assert en_strings == fr_strings, f"FR string mismatch: {en_strings ^ fr_strings}"
  assert en_plurals == es_plurals, f"ES plurals mismatch: {en_plurals ^ es_plurals}"
  assert en_plurals == fr_plurals, f"FR plurals mismatch: {en_plurals ^ fr_plurals}"
