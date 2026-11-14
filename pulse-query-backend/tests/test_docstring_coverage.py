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
  is_protocol: bool = False,
) -> list[str]:
  """
  Validates structured Google-style `Args:`, `Returns:`, `Yields:`, and `Raises:` sections for `node`.

  Args:
      node (ast.FunctionDef | ast.AsyncFunctionDef): Function or method AST node.
      doc (str): Extracted docstring text.
      rel (Path): Relative path of the Python file.
      is_protocol (bool): Whether the enclosing class is a `typing.Protocol`.

  Returns:
      list[str]: Missing parameter, return, yield, or exception docstring diagnostics.
  """
  if is_protocol:
    return []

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
  if re.search(r"(?<![.\w])(?:require|check|error)\s*\(", sanitized):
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


def _verify_google_docstring_parser_invariants() -> None:
  """
  Self-tests `_collect_missing_arg_docs` against naive substring false-positives,

  missing `Yields:` on generators, and missing `Raises:` on uncaught exception raisers.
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
  )
  sample_tree = ast.parse(sample_src)
  fn_query = sample_tree.body[0]
  fn_gen = sample_tree.body[1]
  fn_raiser = sample_tree.body[2]
  assert isinstance(fn_query, ast.FunctionDef)
  assert isinstance(fn_gen, ast.FunctionDef)
  assert isinstance(fn_raiser, ast.FunctionDef)

  q_err = _collect_missing_arg_docs(fn_query, ast.get_docstring(fn_query) or "", Path("sample.py"))
  assert len(q_err) == 2
  g_err = _collect_missing_arg_docs(fn_gen, ast.get_docstring(fn_gen) or "", Path("sample.py"))
  assert any("Yields:" in item for item in g_err)
  r_err = _collect_missing_arg_docs(fn_raiser, ast.get_docstring(fn_raiser) or "", Path("sample.py"))
  assert any("Raises:" in item for item in r_err)


def _check_python_file_docstrings(py_file: Path) -> list[str]:
  """
  Parses `py_file` and collects any missing module, class, function, or structured section docstrings.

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
    if not isinstance(parent, (ast.Module, ast.ClassDef, ast.FunctionDef, ast.AsyncFunctionDef)):
      continue
    is_proto = isinstance(parent, ast.ClassDef) and any(
      (isinstance(b, ast.Name) and b.id == "Protocol") or (isinstance(b, ast.Attribute) and b.attr == "Protocol")
      for b in parent.bases
    )
    for node in parent.body:
      if isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef)):
        fn_doc = ast.get_docstring(node)
        if not fn_doc or not fn_doc.strip():
          missing_docs.append(f"{rel}:{node.lineno} {node.name}: missing docstring")
        else:
          missing_docs.extend(_collect_missing_arg_docs(node, fn_doc, rel, is_protocol=is_proto))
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
  common_pkgs = {
    m.group(1)
    for kt in (KMP_SRC_DIR / "commonMain" / "kotlin").rglob("*.kt")
    for m in [re.search(r"^package\s+(\S+)", kt.read_text(encoding="utf-8"), re.M)]
    if m is not None
  }
  assert common_pkgs <= documented_pkgs

  kt_files = sorted(KMP_SRC_DIR.rglob("*.kt"))
  assert len(kt_files) >= 270
  nl = chr(10)
  violations: list[str] = []
  for kt_file in kt_files:
    rel = kt_file.relative_to(REPO_ROOT)
    text = kt_file.read_text(encoding="utf-8")
    if not text.lstrip().startswith("/**"):
      violations.append(f"{rel}: missing file-level KDoc header")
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


def test_zero_tautological_assertions_across_all_test_suites() -> None:
  """
  Runs the AST static analyzer (`analyze_python_test_module_ast`) across all test suites.

  Also executes structural checks across Angular TypeScript and Kotlin Multiplatform test suites,
  and verifies the analyzer detects synthetic zero-assertion, self-equality, mock-echo, and broad-status samples.
  """
  nl = chr(10)
  bad_sample = (
    f"from unittest.mock import MagicMock{nl}"
    f"def test_empty(): pass{nl}"
    f"def test_self_eq():{nl}  x = 1{nl}  assert x == x{nl}"
    f"def test_mock_echo():{nl}  m = MagicMock(return_value=42){nl}  assert m() == 42{nl}"
    f"def test_broad_status(res):{nl}  assert res.status_code in (200, 400, 500){nl}"
  )
  detected = analyze_python_test_module_ast(bad_sample, Path("synthetic_bad_test.py"))
  assert len(detected) == 4

  violations: list[str] = []
  for py_test in sorted(BACKEND_TESTS_DIR.glob("test_*.py")):
    rel = py_test.relative_to(REPO_ROOT)
    violations.extend(analyze_python_test_module_ast(py_test.read_text(encoding="utf-8"), rel))

  for ts_spec in sorted(WEB_APP_DIR.rglob("*.spec.ts")):
    spec_text = ts_spec.read_text(encoding="utf-8")
    rel_ts = str(ts_spec.relative_to(REPO_ROOT))
    if "expect(true).toBe(true)" in spec_text or "expect(false).toBe(false)" in spec_text:
      violations.append(f"{rel_ts}: tautological literal expect")
    if _TS_SELF_EQ_RE.search(spec_text):
      violations.append(f"{rel_ts}: self-equality expect(x).toBe(x)")
    if "expect(" not in spec_text:
      violations.append(f"{rel_ts}: spec file contains zero expect() assertions")

  for kt_test in sorted(KMP_SRC_DIR.rglob("*Test.kt")):
    kt_text = kt_test.read_text(encoding="utf-8")
    rel_kt = str(kt_test.relative_to(REPO_ROOT))
    if re.search(r"\bassertTrue\(\s*true\s*\)|\bassertFalse\(\s*false\s*\)", kt_text):
      violations.append(f"{rel_kt}: tautological literal assertTrue/assertFalse")
    if _KT_SELF_EQ_RE.search(kt_text):
      violations.append(f"{rel_kt}: self-equality assertEquals(x, x)")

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
