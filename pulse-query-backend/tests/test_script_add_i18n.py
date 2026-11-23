"""Unit tests for root `scripts/add_i18n.py` HTMLParser-backed Angular i18n utility."""

from __future__ import annotations

import importlib.util
from pathlib import Path
import sys

ROOT_SCRIPT = Path(__file__).resolve().parents[2] / "scripts" / "add_i18n.py"
spec = importlib.util.spec_from_file_location("root_add_i18n", ROOT_SCRIPT)
assert spec is not None
assert spec.loader is not None
add_i18n = importlib.util.module_from_spec(spec)
sys.modules["root_add_i18n"] = add_i18n
spec.loader.exec_module(add_i18n)


def test_process_html_handles_static_text_interpolations_icons_entities_and_comments() -> None:
  """Verifies `process_html` localizes static text while skipping pure interpolations and `<mat-icon>` wrappers."""
  raw = (
    '<!-- hdr --><div placeholder="Enter name" [title]="dyn">'
    "<p>Hello &amp; &#160; <span>World</span></p>"
    "<td><b>{{ row.col }}</b></td>"
    "<td><b>Static Nested</b></td>"
    "<button><mat-icon>leaderboard</mat-icon><span>Compendium</span></button>"
    "<span><unclosed>Text</span></stray><br/></div>"
  )
  processed = add_i18n.process_html(raw)
  assert "<!-- hdr -->" in processed
  assert 'i18n-placeholder placeholder="Enter name"' in processed
  assert '[title]="dyn"' in processed
  assert "<p i18n>Hello &amp; &#160; <span>World</span></p>" in processed
  # Pure interpolation cell is NOT marked i18n, while nested static text cell IS marked i18n
  assert "<td><b>{{ row.col }}</b></td>" in processed
  assert "<td i18n><b>Static Nested</b></td>" in processed
  # Button wrapping <mat-icon> is NOT marked i18n; inner <span> IS marked i18n
  assert "<button><mat-icon>leaderboard</mat-icon><span i18n>Compendium</span></button>" in processed
  assert "</stray>" in processed
  assert "<br/>" in processed


def test_main_scans_html_files_and_handles_missing_directory(tmp_path: Path) -> None:
  """
  Verifies `main` updates all eligible `.html` files (including `login.component.html`) and handles missing dirs.

  Args:
      tmp_path (Path): Isolated temporary pytest directory.
  """
  assert add_i18n.main(tmp_path / "nonexistent") == 0

  app_dir = tmp_path / "app"
  app_dir.mkdir(parents=True)

  login_file = app_dir / "login.component.html"
  login_file.write_text("<h1>Sign In</h1>", encoding="utf-8")

  interp_only = app_dir / "cell.component.html"
  interp_only.write_text("<span>{{ value }}</span>", encoding="utf-8")

  already_file = app_dir / "already.component.html"
  already_file.write_text('<h2 i18n i18n-title title="Tip">Already</h2>', encoding="utf-8")

  updated = add_i18n.main(app_dir)
  assert updated == 1
  assert login_file.read_text(encoding="utf-8") == "<h1 i18n>Sign In</h1>"
  assert interp_only.read_text(encoding="utf-8") == "<span>{{ value }}</span>"
  assert already_file.read_text(encoding="utf-8") == '<h2 i18n i18n-title title="Tip">Already</h2>'
