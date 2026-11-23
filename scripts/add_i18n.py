"""HTML-parser-backed Angular i18n attribute injection utility (`scripts/add_i18n.py`)."""

from __future__ import annotations

from dataclasses import dataclass, field
from html.parser import HTMLParser
from pathlib import Path
import re

DEFAULT_APP_DIR: Path = Path(__file__).resolve().parents[1] / "pulse-query-ng-web" / "src" / "app"

_TAGS_TO_LOCALIZE: frozenset[str] = frozenset(
  {
    "h1",
    "h2",
    "h3",
    "h4",
    "h5",
    "h6",
    "p",
    "span",
    "button",
    "a",
    "label",
    "mat-label",
    "mat-card-title",
    "mat-card-subtitle",
    "mat-error",
    "mat-chip",
    "th",
    "td",
    "mat-menu-item",
    "mat-option",
    "mat-step",
    "mat-panel-title",
    "mat-panel-description",
    "mat-hint",
    "mat-checkbox",
    "mat-radio-button",
    "mat-slide-toggle",
    "mat-tab",
  }
)

_TRANSLATABLE_ATTRS: tuple[str, ...] = ("placeholder", "aria-label", "title", "matTooltip")
_INTERPOLATION_RE = re.compile(r"\{\{.*?\}\}", flags=re.DOTALL)


@dataclass
class _HtmlNode:
  """
  Lightweight DOM tree node constructed by `_TemplateDomBuilder` to inspect inner text before emitting `i18n`.

  Attributes:
      kind (str): Node kind (`'root'`, `'element'`, `'selfclosing'`, or `'raw'`).
      tag (str): Lowercase HTML tag name for element nodes.
      raw_open (str): Verbatim opening tag source slice.
      raw_close (str): Verbatim closing tag source slice.
      attrs (list[tuple[str, str | None]]): Parsed HTML attribute name/value pairs.
      children (list[_HtmlNode]): Ordered child nodes.
  """

  kind: str
  tag: str = ""
  raw_open: str = ""
  raw_close: str = ""
  attrs: list[tuple[str, str | None]] = field(default_factory=list)
  children: list[_HtmlNode] = field(default_factory=list)


class _TemplateDomBuilder(HTMLParser):
  """HTMLParser subclass preserving exact template formatting while building a lightweight `_HtmlNode` tree."""

  def __init__(self) -> None:
    """Initializes `_TemplateDomBuilder` without converting character references."""
    super().__init__(convert_charrefs=False)
    self.root = _HtmlNode(kind="root")
    self._stack: list[_HtmlNode] = [self.root]

  def handle_starttag(self, tag: str, attrs: list[tuple[str, str | None]]) -> None:
    """
    Appends an opening element node onto the active parent and pushes it onto `_stack`.

    Args:
        tag (str): Lowercase HTML tag name.
        attrs (list[tuple[str, str | None]]): Parsed HTML attributes.
    """
    node = _HtmlNode(kind="element", tag=tag, raw_open=self.get_starttag_text() or f"<{tag}>", attrs=attrs)
    self._stack[-1].children.append(node)
    self._stack.append(node)

  def handle_startendtag(self, tag: str, attrs: list[tuple[str, str | None]]) -> None:
    """
    Appends a self-closing element node onto the active parent without pushing onto `_stack`.

    Args:
        tag (str): Lowercase HTML tag name.
        attrs (list[tuple[str, str | None]]): Parsed HTML attributes.
    """
    node = _HtmlNode(kind="selfclosing", tag=tag, raw_open=self.get_starttag_text() or f"<{tag}/>", attrs=attrs)
    self._stack[-1].children.append(node)

  def handle_endtag(self, tag: str) -> None:
    """
    Pops `_stack` back to the matching opening `tag` or emits an unmatched closing raw node.

    Args:
        tag (str): Lowercase closing HTML tag name.
    """
    for idx in range(len(self._stack) - 1, 0, -1):
      if self._stack[idx].tag == tag:
        for unclosed in range(len(self._stack) - 1, idx, -1):
          self._stack[unclosed].kind = "selfclosing"
        matched = self._stack[idx]
        matched.raw_close = f"</{tag}>"
        del self._stack[idx:]
        return
    self._stack[-1].children.append(_HtmlNode(kind="raw", raw_open=f"</{tag}>"))

  def handle_data(self, data: str) -> None:
    """
    Appends literal text data onto the active parent node.

    Args:
        data (str): Raw text segment.
    """
    self._stack[-1].children.append(_HtmlNode(kind="raw", raw_open=data))

  def handle_entityref(self, name: str) -> None:
    """
    Preserves named HTML entity references (`&amp;`, etc.) verbatim.

    Args:
        name (str): HTML entity identifier.
    """
    self._stack[-1].children.append(_HtmlNode(kind="raw", raw_open=f"&{name};"))

  def handle_charref(self, name: str) -> None:
    """
    Preserves numeric HTML character references (`&#160;`, etc.) verbatim.

    Args:
        name (str): Numeric character reference body.
    """
    self._stack[-1].children.append(_HtmlNode(kind="raw", raw_open=f"&#{name};"))

  def handle_comment(self, data: str) -> None:
    """
    Preserves HTML comments verbatim.

    Args:
        data (str): Comment body string.
    """
    self._stack[-1].children.append(_HtmlNode(kind="raw", raw_open=f"<!--{data}-->"))


def _has_translatable_static_text(node: _HtmlNode) -> bool:
  """
  Returns `True` when `node` contains alphabetic static text outside `{{ ... }}` interpolations and `<mat-icon>`.

  Args:
      node (_HtmlNode): Candidate element node.

  Returns:
      bool: `True` when static human-readable text exists inside `node`.
  """
  for child in node.children:
    if child.kind == "raw":
      stripped = _INTERPOLATION_RE.sub("", child.raw_open)
      if any(ch.isalpha() for ch in stripped):
        return True
    elif child.tag != "mat-icon" and _has_translatable_static_text(child):
      return True
  return False


def _contains_mat_icon_child(node: _HtmlNode) -> bool:
  """
  Checks whether `node` directly wraps a `<mat-icon>` element so `i18n` is placed on inner text spans instead.

  Args:
      node (_HtmlNode): Candidate element node.

  Returns:
      bool: `True` if any descendant element is `<mat-icon>`.
  """
  return any(child.tag == "mat-icon" or _contains_mat_icon_child(child) for child in node.children)


def _inject_attr_markers(raw_open: str, attrs: list[tuple[str, str | None]], add_i18n: bool) -> str:
  """
  Injects `i18n` and `i18n-<attr>` markers onto `raw_open` when missing.

  Args:
      raw_open (str): Original opening tag slice.
      attrs (list[tuple[str, str | None]]): Parsed tag attributes.
      add_i18n (bool): Whether element-level `i18n` should be added.

  Returns:
      str: Updated opening tag string.
  """
  attr_names = {k.lower() for k, _ in attrs}
  updated = raw_open
  for target_attr in _TRANSLATABLE_ATTRS:
    i18n_attr = f"i18n-{target_attr.lower()}"
    if i18n_attr not in attr_names:
      pattern = r"(?<!\[)\b(" + re.escape(target_attr) + r')="([^"]*[A-Za-z][^"]*)"'
      updated = re.sub(pattern, r'i18n-\1 \1="\2"', updated)

  if add_i18n and "i18n" not in attr_names:
    updated = re.sub(r"^<([A-Za-z0-9\-]+)", r"<\1 i18n", updated, count=1)
  return updated


def _serialize_node(node: _HtmlNode, ancestor_has_i18n: bool) -> str:
  """
  Serializes `node` and its descendants back into Angular HTML template text.

  Args:
      node (_HtmlNode): Node to serialize.
      ancestor_has_i18n (bool): Whether an enclosing ancestor already carries `i18n`.

  Returns:
      str: Serialized HTML fragment.
  """
  if node.kind == "root":
    return "".join(_serialize_node(ch, False) for ch in node.children)
  if node.kind == "raw":
    return node.raw_open

  attr_names = {k.lower() for k, _ in node.attrs}
  already_i18n = "i18n" in attr_names
  eligible = (
    node.kind == "element"
    and node.tag in _TAGS_TO_LOCALIZE
    and not already_i18n
    and not ancestor_has_i18n
    and not _contains_mat_icon_child(node)
    and _has_translatable_static_text(node)
  )
  open_str = _inject_attr_markers(node.raw_open, node.attrs, add_i18n=eligible)
  if node.kind == "selfclosing":
    return open_str
  next_ancestor = ancestor_has_i18n or already_i18n or eligible
  inner = "".join(_serialize_node(ch, next_ancestor) for ch in node.children)
  return f"{open_str}{inner}{node.raw_close}"


def process_html(content: str) -> str:
  """
  Parses `content` via `_TemplateDomBuilder` and injects `i18n` / `i18n-*` attributes

  only on static human-translatable elements (skipping pure `{{ expr }}` and `<mat-icon>` wrappers).

  Args:
      content (str): Raw Angular HTML template string.

  Returns:
      str: Transformed Angular HTML template string.
  """
  builder = _TemplateDomBuilder()
  builder.feed(content)
  builder.close()
  return _serialize_node(builder.root, ancestor_has_i18n=False)


def main(target_dir: str | Path | None = None) -> int:
  """
  Scans `pulse-query-ng-web/src/app/**/*.html` (or `target_dir`) and applies `process_html` in-place.

  Args:
      target_dir (str | Path | None): Optional directory path override to scan for `.html` templates.

  Returns:
      int: Number of HTML files modified.
  """
  resolved_dir = Path(target_dir) if target_dir is not None else DEFAULT_APP_DIR
  if not resolved_dir.exists():
    return 0

  updated_count = 0
  for html_path in sorted(resolved_dir.rglob("*.html")):
    content = html_path.read_text(encoding="utf-8")
    new_content = process_html(content)
    if new_content != content:
      html_path.write_text(new_content, encoding="utf-8")
      updated_count += 1
  return updated_count


if __name__ == "__main__":
  main()
