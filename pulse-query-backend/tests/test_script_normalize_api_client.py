"""Unit tests for root `scripts/normalize_api_client.py` Mustache template sync & verifier."""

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
  assert normalize_api_client.run_cli_entrypoint() == 0
  with pytest.raises(SystemExit) as exc_info:
    runpy.run_path(str(REPO_ROOT / "scripts" / "normalize_api_client.py"), run_name="__main__")
  assert exc_info.value.code == 0


def test_sync_angular_runtime_templates_and_invariants(tmp_path: Path) -> None:
  """
  Tests missing directories, `git_push.sh` removal, `.openapi-generator-ignore` updates,

  and invariant failure branches for Angular `@Service()` and KMP `!!` checks.

  Args:
      tmp_path (Path): Temporary directory provided by pytest.
  """
  nl = chr(10)

  # Non-existent directories return cleanly
  normalize_api_client.sync_angular_runtime_templates(tmp_path / "missing-ng", tmp_path / "missing-tpl")
  normalize_api_client.verify_angular_client_invariants(tmp_path / "missing-ng")
  normalize_api_client.verify_kmp_client_invariants(tmp_path / "missing-kmp")

  # Existing client without api/ or .openapi-generator-ignore, and empty templates dir
  client_dir = tmp_path / "ng-client"
  tpl_dir = tmp_path / "templates"
  client_dir.mkdir()
  tpl_dir.mkdir()
  normalize_api_client.sync_angular_runtime_templates(client_dir, tpl_dir)
  normalize_api_client.verify_angular_client_invariants(client_dir)

  # Populate a template, git_push.sh, and .openapi-generator-ignore
  (tpl_dir / "param.mustache").write_text(f"/** @fileoverview Param. */{nl}export {{}};{nl}", encoding="utf-8")
  (client_dir / "git_push.sh").write_text(f"#!/bin/sh{nl}", encoding="utf-8")
  (client_dir / ".openapi-generator-ignore").write_text(f"README.md{nl}", encoding="utf-8")

  normalize_api_client.sync_angular_runtime_templates(client_dir, tpl_dir)
  assert (client_dir / "param.ts").exists()
  assert not (client_dir / "git_push.sh").exists()
  assert "git_push.sh" in (client_dir / ".openapi-generator-ignore").read_text(encoding="utf-8")

  # Second call exercises idempotent .openapi-generator-ignore branch
  normalize_api_client.sync_angular_runtime_templates(client_dir, tpl_dir)

  # Angular invariant checks: valid @Service(), missing @Service(), and forbidden constructor(
  api_dir = client_dir / "api"
  api_dir.mkdir()
  svc_file = api_dir / "sample.service.ts"
  svc_file.write_text(f"@Service(){nl}export class SampleService extends BaseService {{}}{nl}", encoding="utf-8")
  normalize_api_client.verify_angular_client_invariants(client_dir)

  svc_file.write_text(f"export class SampleService extends BaseService {{}}{nl}", encoding="utf-8")
  with pytest.raises(normalize_api_client.OpenApiClientVerificationError, match="missing @Service"):
    normalize_api_client.verify_angular_client_invariants(client_dir)

  svc_file.write_text(
    f"@Service(){nl}export class SampleService extends BaseService {{ constructor() {{ super(); }} }}{nl}",
    encoding="utf-8",
  )
  with pytest.raises(normalize_api_client.OpenApiClientVerificationError, match="without constructor"):
    normalize_api_client.verify_angular_client_invariants(client_dir)

  # KMP invariant checks: clean file vs forbidden !! vs forbidden HttpResponse< in apis/
  kmp_dir = tmp_path / "kmp"
  kmp_apis_dir = kmp_dir / "apis"
  kmp_apis_dir.mkdir(parents=True)
  kt_file = kmp_apis_dir / "SampleApi.kt"
  kt_file.write_text(
    f"package sample{nl}class SampleApi {{ suspend fun ok(): Result<Unit> = TODO() }}{nl}", encoding="utf-8"
  )
  normalize_api_client.verify_kmp_client_invariants(kmp_dir)

  kt_file.write_text(
    f"package sample{nl}class SampleApi {{ suspend fun bad(): HttpResponse<Unit> = TODO() }}{nl}", encoding="utf-8"
  )
  with pytest.raises(normalize_api_client.OpenApiClientVerificationError, match="must return Result<T>"):
    normalize_api_client.verify_kmp_client_invariants(kmp_dir)

  kt_file.write_text(f"package sample{nl}val bad = x!!{nl}", encoding="utf-8")
  with pytest.raises(normalize_api_client.OpenApiClientVerificationError, match="forbidden non-null"):
    normalize_api_client.verify_kmp_client_invariants(kmp_dir)
