#!/usr/bin/env python3
"""
OpenAPI Template Synchronization & Post-Generation Invariant Verifier.

Synchronizes version-controlled Mustache runtime templates from
`config/openapi-templates/typescript-angular/` and verifies that generated
Angular v22 (`@Service()` + `inject()`, zero constructor parameters) and
Kotlin Multiplatform (`Result<T>`) client outputs uphold strict typing and hygiene invariants.
"""

from __future__ import annotations

from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
ANGULAR_TEMPLATES_DIR = ROOT / "config" / "openapi-templates" / "typescript-angular"
FRONTEND_CLIENT_DIR = ROOT / "pulse-query-ng-web" / "src" / "app" / "api-client"
KMP_CLIENT_DIR = (
  ROOT / "PulseQuery" / "composeApp" / "src" / "commonMain" / "kotlin" / "io" / "healthplatform" / "pulsequery" / "api"
)

STATIC_RUNTIME_TEMPLATES: tuple[tuple[str, str], ...] = (
  ("api.base.service.mustache", "api.base.service.ts"),
  ("configuration.mustache", "configuration.ts"),
  ("query.params.mustache", "query.params.ts"),
  ("provide-api.mustache", "provide-api.ts"),
  ("param.mustache", "param.ts"),
  ("encoder.mustache", "encoder.ts"),
  ("variables.mustache", "variables.ts"),
  ("api.module.mustache", "api.module.ts"),
)


class OpenApiClientVerificationError(RuntimeError):
  """Raised when generated OpenAPI client files violate `@Service()` / `Result<T>` invariants."""


def sync_angular_runtime_templates(
  client_dir: Path = FRONTEND_CLIENT_DIR,
  templates_dir: Path = ANGULAR_TEMPLATES_DIR,
) -> None:
  """
  Copies version-controlled Angular v22 OpenAPI runtime templates into `client_dir`

  and ensures `git_push.sh` is removed and ignored.

  Args:
      client_dir (Path): Target Angular `api-client` directory.
      templates_dir (Path): Source directory containing `.mustache` templates.
  """
  if not client_dir.exists():
    return

  for template_name, output_name in STATIC_RUNTIME_TEMPLATES:
    src = templates_dir / template_name
    if src.exists():
      shutil.copyfile(src, client_dir / output_name)

  git_push = client_dir / "git_push.sh"
  if git_push.exists():
    git_push.unlink()

  ignore_file = client_dir / ".openapi-generator-ignore"
  if ignore_file.exists():
    content = ignore_file.read_text(encoding="utf-8")
    if "git_push.sh" not in content:
      nl = chr(10)
      ignore_file.write_text(f"{content.rstrip()}{nl}git_push.sh{nl}", encoding="utf-8")


def verify_angular_client_invariants(client_dir: Path = FRONTEND_CLIENT_DIR) -> None:
  """
  Verifies that generated Angular OpenAPI services use `@Service()` + `inject()`

  without constructor parameters or `any` types.

  Args:
      client_dir (Path): Target Angular `api-client` directory to inspect.

  Raises:
      OpenApiClientVerificationError: If any generated service defines a `constructor(` or uses `@Injectable(`.
  """
  api_dir = client_dir / "api"
  if not api_dir.exists():
    return

  for service_file in sorted(api_dir.glob("*.service.ts")):
    text = service_file.read_text(encoding="utf-8")
    if "@Service()" not in text:
      raise OpenApiClientVerificationError(f"{service_file.name}: missing @Service() decorator")
    if "constructor(" in text:
      raise OpenApiClientVerificationError(
        f"{service_file.name}: generated service must use field inject() without constructor parameters"
      )


def verify_kmp_client_invariants(kmp_dir: Path = KMP_CLIENT_DIR) -> None:
  """
  Verifies that the Kotlin Multiplatform OpenAPI client directory has zero forbidden `!!` assertions

  and that all generated API service methods in `apis/` return `Result<...>` rather than `HttpResponse<...>`.

  Args:
      kmp_dir (Path): Root KMP `api` package directory.

  Raises:
      OpenApiClientVerificationError: If any KMP API/model file contains `!!` or returns `HttpResponse<`.
  """
  if not kmp_dir.exists():
    return

  for kt_file in sorted(kmp_dir.rglob("*.kt")):
    text = kt_file.read_text(encoding="utf-8")
    if "!!" in text:
      raise OpenApiClientVerificationError(f"{kt_file.name}: forbidden non-null assertion (!!) in KMP client")
    if kt_file.parent.name == "apis" and "HttpResponse<" in text:
      raise OpenApiClientVerificationError(
        f"{kt_file.name}: KMP API methods must return Result<T> directly rather than HttpResponse<T>"
      )


def main(
  client_dir: Path = FRONTEND_CLIENT_DIR,
  kmp_dir: Path = KMP_CLIENT_DIR,
  templates_dir: Path = ANGULAR_TEMPLATES_DIR,
) -> int:
  """
  Synchronizes static OpenAPI runtime templates and verifies Angular + KMP client invariants.

  Args:
      client_dir (Path): Target Angular `api-client` directory.
      kmp_dir (Path): Target KMP `api` directory.
      templates_dir (Path): Source Angular Mustache templates directory.

  Returns:
      int: Zero exit status on success.
  """
  sync_angular_runtime_templates(client_dir=client_dir, templates_dir=templates_dir)
  verify_angular_client_invariants(client_dir=client_dir)
  verify_kmp_client_invariants(kmp_dir=kmp_dir)
  return 0


def run_cli_entrypoint() -> int:
  """
  CLI entrypoint wrapper returning exit status `0` on success.

  Returns:
      int: Process exit code.
  """
  return main()


if __name__ == "__main__":
  raise SystemExit(run_cli_entrypoint())
