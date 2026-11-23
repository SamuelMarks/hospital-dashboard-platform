"""Comprehensive unit tests for .env, libscript.json, test.sh, test.cmd, and DEPLOY.md."""

from __future__ import annotations

import json
import os
from pathlib import Path
import shutil
import stat
import subprocess

from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import JsonObject, JsonValue

REPO_ROOT = Path(__file__).resolve().parents[2]
ENV_FILE_PATH = REPO_ROOT / ".env"
ENV_SECRETS_TPL_PATH = REPO_ROOT / ".env.secrets.tpl"
GITIGNORE_PATH = REPO_ROOT / ".gitignore"
TEST_SH_PATH = REPO_ROOT / "test.sh"
TEST_CMD_PATH = REPO_ROOT / "test.cmd"


def _parse_env_file(path: Path) -> dict[str, str]:
  """
  Parse key=value pairs from an env-formatted file.

  Args:
      path (Path): Path to the `.env` file to parse.

  Returns:
      dict[str, str]: Mapping of environment variable keys to unquoted string values.
  """
  values: dict[str, str] = {}
  if path.is_file():
    for raw_line in path.read_text(encoding="utf-8").splitlines():
      line = raw_line.strip()
      if not line or line.startswith("#") or "=" not in line:
        continue
      k, v = line.split("=", 1)
      values[k.strip()] = v.strip().strip('"').strip("'")
  return values


def load_repo_env() -> dict[str, str]:
  """
  Parse key=value pairs from the root `.env` file.

  Returns:
      dict[str, str]: Mapping of root `.env` keys to string values.
  """
  return _parse_env_file(ENV_FILE_PATH)


def make_executable(script_path: Path, content: str) -> None:
  """
  Write an executable shell script to disk.

  Args:
      script_path (Path): Filesystem path to the target shell or Python script.
      content (str): Text or completion content payload.
  """
  script_path.write_text(content, encoding="utf-8")
  script_path.chmod(script_path.stat().st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)


def run_test_sh(
  args: list[str],
  env_overrides: dict[str, str] | None = None,
  cwd: Path | None = None,
) -> subprocess.CompletedProcess[str]:
  """
  Execute test.sh with isolated environment overrides.

  Args:
      args (list[str]): Positional command-line argument tokens.
      env_overrides (dict[str, str] | None): Optional environment variable overrides for subprocess execution.
      cwd (Path | None): Optional working directory path for subprocess execution.

  Returns:
      subprocess.CompletedProcess[str]: Completed subprocess result containing stdout, stderr, and returncode.
  """
  env = os.environ.copy()
  if env_overrides:
    env.update(env_overrides)
  return subprocess.run(
    ["/bin/sh", str(TEST_SH_PATH), *args],
    cwd=str(cwd or REPO_ROOT),
    capture_output=True,
    text=True,
    env=env,
    check=False,
    timeout=10,
  )


def test_test_sh_help_and_unknown_flag() -> None:
  """Test that test.sh --help, -h, and unknown flags behave as expected."""
  for flag in ["--help", "-h"]:
    res = run_test_sh([flag])
    assert res.returncode == 0
    assert "Usage: " in res.stdout
    assert "--unit-mock, --mock-cloud" in res.stdout
    assert "--live-cloud" in res.stdout
    assert "--local, -l" in res.stdout
    assert "CLOUD_PROVIDER" in res.stdout

  res_unknown = run_test_sh(["--unknown-flag"])
  assert res_unknown.returncode == 1
  assert "Error: Unknown option '--unknown-flag'" in res_unknown.stderr


def test_test_sh_mock_cloud_modes(tmp_path: Path) -> None:
  """
  Test test.sh mock cloud modes with and without remote test execution.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  bin_dir = tmp_path / "bin"
  bin_dir.mkdir()
  fake_pytest = bin_dir / "pytest"
  make_executable(
    fake_pytest,
    """#!/bin/sh
echo 'fake pytest passed'
exit 0
""",
  )

  env = {"PATH": f"{bin_dir}:{os.environ['PATH']}"}

  for flag in ["--unit-mock", "--mock-cloud", "--dry-run"]:
    res = run_test_sh([flag], env_overrides=env)
    assert res.returncode == 0
    assert "Running in Mock Cloud mode" in res.stdout
    assert "Deployment test successful" in res.stdout
    assert "Deployment and remote health verification passed successfully." in res.stdout
    assert "Mock deprovisioning cloud resources" in res.stdout
    assert "Deprovisioning complete." in res.stdout

  # DRY_RUN=true environment variable
  res_dry = run_test_sh(["aws"], env_overrides={**env, "DRY_RUN": "true"})
  assert res_dry.returncode == 0
  assert "Simulating provisioning on aws" in res_dry.stdout

  # With remote tests
  for flag in ["--run-remote-tests", "-t"]:
    res_t = run_test_sh(["--mock-cloud", flag, "gcp"], env_overrides=env)
    assert res_t.returncode == 0
    assert "Running test suite on mock remote instance..." in res_t.stdout


def test_test_sh_local_tests(tmp_path: Path) -> None:
  """
  Test test.sh --local flag and automatic fallback when Libscript CLI is missing.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  bin_dir = tmp_path / "bin"
  bin_dir.mkdir()
  fake_pytest = bin_dir / "pytest"
  make_executable(
    fake_pytest,
    """#!/bin/sh
echo 'local pytest executed'
exit 0
""",
  )
  fake_npm = bin_dir / "npm"
  make_executable(
    fake_npm,
    """#!/bin/sh
echo 'local npm test executed'
exit 0
""",
  )

  env = {
    "PATH": f"{bin_dir}:{os.environ['PATH']}",
    "LIBSCRIPT_CLI": str(tmp_path / "nonexistent-libscript.sh"),
  }

  # 1. Fallback when CLI missing (with pulse-query-backend and pulse-query-ng-web dirs)
  workdir_with_dirs = tmp_path / "repo1"
  workdir_with_dirs.mkdir()
  (workdir_with_dirs / "pulse-query-backend").mkdir()
  (workdir_with_dirs / "pulse-query-ng-web").mkdir()
  res_fallback = run_test_sh([], env_overrides=env, cwd=workdir_with_dirs)
  assert res_fallback.returncode == 0
  assert "Libscript CLI not found" in res_fallback.stdout
  assert "Local test suite completed successfully." in res_fallback.stdout

  # 2. Explicit --local and -l without subdirectories
  workdir_no_dirs = tmp_path / "repo2"
  workdir_no_dirs.mkdir()
  for flag in ["--local", "-l"]:
    res_local = run_test_sh([flag], env_overrides=env, cwd=workdir_no_dirs)
    assert res_local.returncode == 0
    assert "Running test suite locally (--local specified)..." in res_local.stdout
    assert "Local test suite completed successfully." in res_local.stdout


def test_test_sh_cloud_credentials_verification(tmp_path: Path) -> None:
  """
  Test check_cloud_credentials for the configured default provider, gcp, aws, and unknown providers.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  env_cfg = load_repo_env()
  default_provider = env_cfg["DEFAULT_CLOUD_PROVIDER"]
  cli_bin = env_cfg["CLOUD_CLI_BIN"]
  display_name = env_cfg["CLOUD_CLI_DISPLAY_NAME"]
  login_hint = env_cfg["CLOUD_CLI_LOGIN_HINT"]

  bin_dir = tmp_path / "bin"
  bin_dir.mkdir()
  fake_cli = tmp_path / "libscript.sh"
  make_executable(
    fake_cli,
    """#!/bin/sh
exit 1
""",
  )

  def create_tool(name: str, exit_code: int) -> None:
    """
    Create a mock tool executable with a fixed exit code.

    Args:
        name (str): Target UDF, strategy, or entity identifier string.
        exit_code (int): Simulated process exit status code.
    """
    p = bin_dir / name
    make_executable(
      p,
      f"""#!/bin/sh
exit {exit_code}
""",
    )

  # 1. Default cloud provider credential checks from .env
  create_tool(cli_bin, 0)
  env = {
    "PATH": f"{bin_dir}:{os.environ['PATH']}",
    "CLOUD_PROVIDER": default_provider,
    "LIBSCRIPT_CLI": str(fake_cli),
  }
  res = run_test_sh([], env_overrides=env)
  assert f"Verifying CLI authentication credentials for '{default_provider}'..." in res.stdout
  assert f"ERROR: Provisioning failed on {default_provider}." in res.stderr

  create_tool(cli_bin, 1)
  res_warn = run_test_sh([], env_overrides=env)
  assert f"WARNING: {display_name} CLI not authenticated. Run '{login_hint}'." in res_warn.stderr

  res_live_fail = run_test_sh(["--live-cloud"], env_overrides=env)
  assert res_live_fail.returncode == 1
  assert f"ERROR: --live-cloud requires authenticated {display_name} credentials." in res_live_fail.stderr

  isolated_bin = tmp_path / "isolated_bin"
  isolated_bin.mkdir()
  for tool_name in [
    "date",
    "dirname",
    "basename",
    "sh",
    "echo",
    "pwd",
    "cat",
    "grep",
    "[",
    "test",
  ]:
    tool_src = shutil.which(tool_name)
    assert tool_src is not None
    dest = isolated_bin / tool_name
    dest.symlink_to(tool_src)

  (bin_dir / cli_bin).unlink()
  env_clean = {
    "PATH": str(isolated_bin),
    "CLOUD_PROVIDER": default_provider,
    "LIBSCRIPT_CLI": str(fake_cli),
  }
  res_default_missing = run_test_sh(["--live-cloud"], env_overrides=env_clean)
  assert res_default_missing.returncode == 1
  assert f"ERROR: {display_name} CLI ('{cli_bin}') not found." in res_default_missing.stderr

  # 2. GCP credential checks
  create_tool("gcloud", 0)
  env["CLOUD_PROVIDER"] = "gcp"
  res_gcp = run_test_sh([], env_overrides=env)
  assert "Verifying CLI authentication credentials for 'gcp'..." in res_gcp.stdout

  create_tool("gcloud", 1)
  res_gcp_warn = run_test_sh([], env_overrides=env)
  assert "WARNING: Google Cloud CLI not authenticated." in res_gcp_warn.stderr

  res_gcp_live_fail = run_test_sh(["--live-cloud"], env_overrides=env)
  assert res_gcp_live_fail.returncode == 1
  assert "ERROR: --live-cloud requires authenticated GCP credentials." in res_gcp_live_fail.stderr

  (bin_dir / "gcloud").unlink()
  res_gcloud_missing = run_test_sh(
    ["--live-cloud"],
    env_overrides={**env_clean, "CLOUD_PROVIDER": "gcp"},
  )
  assert res_gcloud_missing.returncode == 1
  assert "ERROR: Google Cloud CLI ('gcloud') not found." in res_gcloud_missing.stderr

  # 3. AWS credential checks
  create_tool("aws", 0)
  env["CLOUD_PROVIDER"] = "aws"
  res_aws = run_test_sh([], env_overrides=env)
  assert "Verifying CLI authentication credentials for 'aws'..." in res_aws.stdout

  create_tool("aws", 1)
  res_aws_warn = run_test_sh([], env_overrides=env)
  assert "WARNING: AWS CLI not authenticated." in res_aws_warn.stderr

  res_aws_live_fail = run_test_sh(["--live-cloud"], env_overrides=env)
  assert res_aws_live_fail.returncode == 1
  assert "ERROR: --live-cloud requires authenticated AWS credentials." in res_aws_live_fail.stderr

  (bin_dir / "aws").unlink()
  res_aws_missing = run_test_sh(
    ["--live-cloud"],
    env_overrides={**env_clean, "CLOUD_PROVIDER": "aws"},
  )
  assert res_aws_missing.returncode == 1
  assert "ERROR: AWS CLI ('aws') not found." in res_aws_missing.stderr

  # 4. Unknown cloud provider
  env["CLOUD_PROVIDER"] = "custom_cloud"
  res_custom = run_test_sh([], env_overrides=env)
  assert "Verifying CLI authentication credentials for 'custom_cloud'..." in res_custom.stdout


def test_test_sh_remote_execution_branches(tmp_path: Path) -> None:
  """
  Test remote execution verification steps, failures, and diagnostic log collection.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  cli_script = tmp_path / "libscript.sh"

  # 1. Connectivity test fails
  cli_code_conn_fail = """#!/bin/sh
cmd="$1"
if [ "$cmd" = "provision" ]; then exit 0; fi
if [ "$cmd" = "deprovision" ]; then exit 0; fi
if [ "$cmd" = "cloud" ]; then
    exit 1
fi
exit 0
"""
  make_executable(cli_script, cli_code_conn_fail)
  env = {
    "LIBSCRIPT_CLI": str(cli_script),
    "CLOUD_PROVIDER": "custom_cloud",
  }
  res_conn_fail = run_test_sh([], env_overrides=env)
  assert res_conn_fail.returncode == 1
  assert "ERROR: Remote connectivity test failed" in res_conn_fail.stderr

  # 2. Backend API health check fails
  cli_code_backend_fail = """#!/bin/sh
cmd="$1"
if [ "$cmd" = "provision" ]; then exit 0; fi
if [ "$cmd" = "deprovision" ]; then exit 0; fi
if [ "$cmd" = "cloud" ]; then
    shift 6
    remote_cmd="$1"
    case "$remote_cmd" in
        *Deployment*) exit 0 ;;
        *api/v1/system/health*) exit 1 ;;
        *docker*) echo "mock diagnostic logs collected"; exit 0 ;;
    esac
fi
exit 0
"""
  make_executable(cli_script, cli_code_backend_fail)
  res_back_fail = run_test_sh([], env_overrides=env)
  assert res_back_fail.returncode == 1
  assert "WARNING: Backend API health endpoint check failed. Gathering diagnostic logs..." in res_back_fail.stdout
  assert "mock diagnostic logs collected" in res_back_fail.stdout

  # 3. Frontend check fails
  cli_code_frontend_fail = """#!/bin/sh
cmd="$1"
if [ "$cmd" = "provision" ]; then exit 0; fi
if [ "$cmd" = "deprovision" ]; then exit 0; fi
if [ "$cmd" = "cloud" ]; then
    shift 6
    remote_cmd="$1"
    case "$remote_cmd" in
        *Deployment*) exit 0 ;;
        *api/v1/system/health*) exit 0 ;;
        *:80*) exit 1 ;;
        *docker*) echo "frontend diagnostic logs collected"; exit 0 ;;
    esac
fi
exit 0
"""
  make_executable(cli_script, cli_code_frontend_fail)
  res_front_fail = run_test_sh([], env_overrides=env)
  assert res_front_fail.returncode == 1
  assert "WARNING: Frontend check failed. Gathering diagnostic logs..." in res_front_fail.stdout
  assert "frontend diagnostic logs collected" in res_front_fail.stdout

  # 4. Remote tests fail
  cli_code_remote_fail = """#!/bin/sh
cmd="$1"
if [ "$cmd" = "provision" ]; then exit 0; fi
if [ "$cmd" = "deprovision" ]; then exit 0; fi
if [ "$cmd" = "cloud" ]; then
    shift 6
    remote_cmd="$1"
    case "$remote_cmd" in
        *pytest*) exit 1 ;;
        *) exit 0 ;;
    esac
fi
exit 0
"""
  make_executable(cli_script, cli_code_remote_fail)
  res_rem_fail = run_test_sh(["--run-remote-tests"], env_overrides=env)
  assert res_rem_fail.returncode == 1
  assert "ERROR: Remote test suite failed." in res_rem_fail.stderr

  # 5. Full success with provider-specific cli.sh and remote tests
  libscript_root = tmp_path / "libscript"
  provider_dir = libscript_root / "_lib" / "cloud-providers" / "custom_cloud"
  provider_dir.mkdir(parents=True)
  provider_cli = provider_dir / "cli.sh"
  provider_code = """#!/bin/sh
echo "custom provider cli executing: $*"
exit 0
"""
  make_executable(provider_cli, provider_code)

  cli_code_success = """#!/bin/sh
cmd="$1"
if [ "$cmd" = "provision" ]; then exit 0; fi
if [ "$cmd" = "deprovision" ]; then
    echo "deprovisioning triggered"
    exit 0
fi
exit 0
"""
  make_executable(cli_script, cli_code_success)
  env_success = {
    "LIBSCRIPT_CLI": str(cli_script),
    "LIBSCRIPT_ROOT_DIR": str(libscript_root),
    "CLOUD_PROVIDER": "custom_cloud",
  }
  res_success = run_test_sh(["-t"], env_overrides=env_success)
  assert res_success.returncode == 0
  assert "custom provider cli executing:" in res_success.stdout
  assert "Remote test suite passed." in res_success.stdout
  assert "Deployment and remote health verification passed successfully in " in res_success.stdout
  assert "deprovisioning triggered" in res_success.stdout


def test_test_sh_deprovision_failure_handling(tmp_path: Path) -> None:
  """
  Test that cleanup handles deprovision command failures gracefully.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  cli_script = tmp_path / "libscript.sh"
  cli_code = """#!/bin/sh
cmd="$1"
if [ "$cmd" = "provision" ]; then exit 1; fi
if [ "$cmd" = "deprovision" ]; then exit 1; fi
"""
  make_executable(cli_script, cli_code)
  env = {
    "LIBSCRIPT_CLI": str(cli_script),
    "CLOUD_PROVIDER": "custom_cloud",
  }
  res = run_test_sh([], env_overrides=env)
  assert res.returncode == 1
  assert "Cleanup failed, but continuing." in res.stdout


def test_test_cmd_static_and_control_flow_validation() -> None:
  """Statically verify test.cmd batch file labels, branches, flags, and exit codes."""
  assert TEST_CMD_PATH.is_file()
  content = TEST_CMD_PATH.read_text(encoding="utf-8")

  expected_labels = [
    ":parse_args",
    ":show_help",
    ":after_args",
    ":check_cloud_credentials",
    ":cleanup",
    ":run_mock_cloud",
    ":run_local_tests",
  ]
  for label in expected_labels:
    assert label in content, f"Missing label {label} in test.cmd"

  for flag in (
    "--help",
    "-h",
    "--mock-cloud",
    "--unit-mock",
    "--dry-run",
    "--live-cloud",
  ):
    assert flag in content, f"Expected CLI flag '{flag}' in test.cmd"

  assert 'call "%LIBSCRIPT_CLI%" provision' in content
  assert 'call "%LIBSCRIPT_CLI%" deprovision' in content
  assert 'call "%LIBSCRIPT_CLI%" cloud' in content
  assert "echo Deployment test successful" in content
  assert "api/v1/system/health" in content
  assert "npm test" in content
  assert "exit /b !EXIT_CODE!" in content
  assert "Usage: %0" in content
  assert "Running in Mock Cloud mode" in content
  assert "Deprovisioning complete." in content
  assert "exit /b 0" in content
  assert "exit /b 1" in content
  assert "--live-cloud requires authenticated %CLOUD_CLI_DISPLAY_NAME% credentials." in content
  assert "--live-cloud requires authenticated GCP credentials." in content
  assert "--live-cloud requires authenticated AWS credentials." in content


def test_env_isolation_and_libscript_config_consistency() -> None:
  """Verify .env holds service/cloud/OS specifics and libscript.json/scripts never hardcode them."""
  env_cfg = load_repo_env()
  service_user = env_cfg.get("SERVICE_USER", "")
  assert service_user, "SERVICE_USER must be defined in .env"
  assert env_cfg.get("DATA_MOUNT_DIR"), "DATA_MOUNT_DIR must be defined in .env"
  assert env_cfg.get("DUCKDB_PATH"), "DUCKDB_PATH must be defined in .env"
  assert env_cfg.get("VM_SIZE") == "Standard_D8s_v7", "VM_SIZE must be Standard_D8s_v7 in .env"
  assert env_cfg.get("POSTGRES_DATA_DIR") == "/mnt/data/postgres"
  assert env_cfg.get("PGDATA") == "/mnt/data/postgres"
  assert env_cfg.get("VALKEY_DATA_DIR") == "/mnt/data/valkey"
  assert env_cfg.get("REDIS_DATA_DIR") == "/mnt/data/valkey"
  assert env_cfg.get("DEFAULT_CLOUD_PROVIDER"), "DEFAULT_CLOUD_PROVIDER must be defined in .env"

  # Secrets must be separated into .env.secrets / .env.secrets.tpl and ignored by git
  assert ENV_SECRETS_TPL_PATH.is_file(), ".env.secrets.tpl must exist at repo root"
  secrets_tpl_cfg = _parse_env_file(ENV_SECRETS_TPL_PATH)
  for secret_key in ("SECRET_KEY", "POSTGRES_PASSWORD", "OPENAI_API_KEY", "GEMINI_API_KEY", "ANTHROPIC_API_KEY"):
    assert secret_key not in env_cfg, f"{secret_key} must not be stored in .env; use .env.secrets"
    assert secret_key in secrets_tpl_cfg, f"{secret_key} must be documented in .env.secrets.tpl"
  gitignore_lines = [line.strip() for line in GITIGNORE_PATH.read_text(encoding="utf-8").splitlines()]
  assert ".env.secrets" in gitignore_lines, ".env.secrets must be listed in .gitignore"

  # Ensure SERVICE_USER and platform-specific literals never appear outside .env
  checked_files = [
    REPO_ROOT / "libscript.json",
    REPO_ROOT / "test.sh",
    REPO_ROOT / "test.cmd",
    REPO_ROOT / "DEPLOY.md",
  ]
  for file_path in checked_files:
    file_text = file_path.read_text(encoding="utf-8")
    assert service_user not in file_text, f"Service user literal found outside .env in {file_path.name}"
    assert env_cfg["VM_OS_IMAGE"] not in file_text, f"VM_OS_IMAGE literal found in {file_path.name}"
    assert env_cfg["INIT_SYSTEM"] not in file_text, f"INIT_SYSTEM literal found in {file_path.name}"
  assert env_cfg["DATA_MOUNT_DIR"] not in (REPO_ROOT / "test.sh").read_text(encoding="utf-8")
  assert env_cfg["DATA_MOUNT_DIR"] not in (REPO_ROOT / "test.cmd").read_text(encoding="utf-8")

  libscript_json_path = REPO_ROOT / "libscript.json"
  config = json.loads(libscript_json_path.read_text(encoding="utf-8"))
  assert config["$schema"].endswith("libscript.schema.json")
  required = config["dependencies"]["required"]

  db_names = [d["name"] for d in required.get("databases", [])]
  server_names = [s["name"] for s in required.get("servers", [])]
  toolchain_names = [t["name"] for t in required.get("toolchains", [])]
  runtime_names = [r["name"] for r in config["dependencies"].get("runtime", [])]
  build_names = [b["name"] for b in config["dependencies"].get("build", [])]

  assert "postgres" in db_names
  assert "duckdb" in db_names
  assert "nginx" in server_names
  assert "ollama" in server_names
  ollama_server = next(s for s in required.get("servers", []) if s["name"] == "ollama")
  assert ollama_server.get("models") == [
    "gemma:2b",
    "phi4-mini",
    "llama3.2:1b",
  ]
  assert "nodejs" in toolchain_names
  assert "python" in toolchain_names
  assert "uv" in toolchain_names
  assert {"python", "nodejs", "postgres", "duckdb", "nginx", "ollama"}.issubset(runtime_names)
  assert "uv" in build_names

  # Declarative databases and frontends (Angular + KMP)
  db_engines = {d["engine"]: d for d in config["databases"]}
  assert db_engines["postgres"]["name"] == "pulse_query_db"
  assert db_engines["postgres"]["min_tables"] == 2
  assert db_engines["postgres"]["required_tables"] == ["templates", "alembic_version"]
  assert db_engines["duckdb"]["path"] == "${DUCKDB_PATH}"
  assert db_engines["duckdb"]["min_tables"] == 2
  assert db_engines["duckdb"]["required_tables"] == ["hospital_data", "Synthetic_hospital_data_transfers"]
  assert config["frontends"]["web"]["framework"] == "angular"
  assert config["frontends"]["web"]["source_dir"] == "pulse-query-ng-web"
  assert config["frontends"]["web"]["output_dir"] == "dist/pulse-query-ng-web/browser"
  assert config["frontends"]["web"]["artifact_check"] == "dist/pulse-query-ng-web/browser/index.html"
  assert ".libscript_build.sha256" in config["frontends"]["web"]["build_command"]
  assert "dist/.libscript_src_hash" in config["frontends"]["web"]["build_command"]
  assert config["frontends"]["kmp"]["framework"] == "kmp"
  assert config["frontends"]["kmp"]["source_dir"] == "PulseQuery"

  # Also check top-level deps, services, hooks, ingress, and ml
  assert config["deps"]["python"] == "3.12"
  assert config["deps"]["nodejs"] == "22"
  assert config["deps"]["postgres"] == "18"
  assert config["vars"]["POSTGRES_PASSWORD"] == "${POSTGRES_PASSWORD:-postgres}"
  assert config["vars"]["DEFAULT_OLLAMA_MODEL"] == "gemma:2b"
  assert "gemma:2b" in config["vars"]["OLLAMA_MODEL_LIST"]
  assert len(config["services"]) == 1
  svc = config["services"][0]
  assert svc["name"] == "pulse-query-backend"
  assert svc["working_dir"] == "pulse-query-backend"
  assert svc["port"] == 8000
  assert svc["user"] == "${SERVICE_USER}"
  assert svc["env"] == svc["environment"]
  assert svc["env"]["POSTGRES_PASSWORD"] == "${POSTGRES_PASSWORD:-postgres}"
  assert config["infrastructure"]["services"][0]["env"]["POSTGRES_PASSWORD"] == "${POSTGRES_PASSWORD:-postgres}"
  assert svc["env"]["DEFAULT_OLLAMA_MODEL"] == "gemma:2b"
  assert "OLLAMA_MODELS" not in svc["env"]
  assert svc["health_check"]["url"] == "http://127.0.0.1:8000/api/v1/system/health"
  assert svc["health_check"]["expect_status"] == 200
  assert '.datasets.status == "ready"' in svc["health_check"]["expect_json"]
  assert ".templates.template_count >= 10" in svc["health_check"]["expect_json"]
  for hook_phase in (
    "pre_install",
    "install",
    "post_install",
    "build",
    "db_migrate",
    "pre_start",
    "before_start",
    "health",
  ):
    assert hook_phase in config["hooks"]
    assert hook_phase in config["infrastructure"]["hooks"]
    for hook in config["hooks"][hook_phase]:
      assert "name" in hook
      assert "command" in hook

  before_start_hooks = {h["name"]: h for h in config["hooks"]["before_start"]}
  assert "ensure-default-choice-ollama-models" in before_start_hooks
  hook_cmd = before_start_hooks["ensure-default-choice-ollama-models"]["command"]
  assert "http://127.0.0.1:11434/api/tags" in hook_cmd
  assert "gemma2:27b" in hook_cmd
  assert "gemma4:26b" in hook_cmd
  for choice_model in (
    "gemma:2b",
    "phi4-mini",
    "llama3.2:1b",
  ):
    assert choice_model in hook_cmd
    assert choice_model in svc["env"]["OLLAMA_MODEL_LIST"]

  health_hooks = {h["name"]: h for h in config["hooks"]["health"]}
  assert "verify-ollama-models-ready" in health_hooks
  assert "(.models | length) >= 1" in health_hooks["verify-ollama-models-ready"]["command"]

  # Verify working_dir and cmd_windows on cross-platform hooks
  install_hooks = {h["name"]: h for h in config["hooks"]["install"]}
  assert install_hooks["install-backend-deps"]["working_dir"] == "pulse-query-backend"
  assert "cmd_windows" in install_hooks["install-backend-deps"]
  backend_inst_cmd = install_hooks["install-backend-deps"]["command"]
  assert "cksum uv.lock pyproject.toml requirements.txt" in backend_inst_cmd
  assert backend_inst_cmd.index(".venv/.libscript_lock_hash") < backend_inst_cmd.index("libscript_python_venv")
  assert "uv sync --python 3.12" in backend_inst_cmd
  assert "pip install -r requirements.txt" in backend_inst_cmd
  assert ".venv\\Scripts\\pip.exe install -r requirements.txt" in install_hooks["install-backend-deps"]["cmd_windows"]
  assert install_hooks["install-frontend-deps"]["working_dir"] == "pulse-query-ng-web"
  assert "cmd_windows" in install_hooks["install-frontend-deps"]
  frontend_inst_cmd = install_hooks["install-frontend-deps"]["command"]
  assert "cksum package.json package-lock.json" in frontend_inst_cmd
  assert "npm i --legacy-peer-deps" in frontend_inst_cmd
  assert "node_modules/.libscript_pkg_hash" in frontend_inst_cmd
  assert ".libscript_deps.sha256" in frontend_inst_cmd
  assert "npm i --legacy-peer-deps" in install_hooks["install-frontend-deps"]["cmd_windows"]

  angular_json = json.loads((REPO_ROOT / "pulse-query-ng-web" / "angular.json").read_text(encoding="utf-8"))
  ng_arch = angular_json["projects"]["pulse-query-ng-web"]["architect"]
  assert "release" in ng_arch["build"]["configurations"]
  assert ng_arch["build"]["configurations"]["release"]["optimization"] is True
  assert "release" in ng_arch["serve"]["configurations"]
  assert ng_arch["serve"]["configurations"]["release"]["buildTarget"] == "pulse-query-ng-web:build:release"
  frontend_pkg_json = json.loads((REPO_ROOT / "pulse-query-ng-web" / "package.json").read_text(encoding="utf-8"))
  assert frontend_pkg_json["scripts"]["build"] == "ng build --configuration=release"
  assert frontend_pkg_json["scripts"]["build:release"] == "ng build --configuration=release"
  assert frontend_pkg_json["scripts"]["build:prod"] == "ng build --configuration=production"

  post_install_hooks = {h["name"]: h for h in config["hooks"]["post_install"]}
  assert "ensure-default-choice-ollama-models" in post_install_hooks
  assert "gemma2:27b" in post_install_hooks["ensure-default-choice-ollama-models"]["command"]
  assert "http://127.0.0.1:11434/api/tags" in post_install_hooks["ensure-default-choice-ollama-models"]["command"]

  build_hooks = {h["name"]: h for h in config["hooks"]["build"]}
  assert "build-angular-web" in build_hooks
  build_cmd = build_hooks["build-angular-web"]["command"]
  build_cmd_win = build_hooks["build-angular-web"]["cmd_windows"]
  assert "npx ng build --configuration=release" in build_cmd
  assert "npx ng build --configuration=release" in config["frontends"]["web"]["build_command"]
  assert "npx ng build --configuration=release" in build_cmd_win
  for expected_fp_token in (
    "package.json",
    "package-lock.json",
    "pnpm-lock.yaml",
    "yarn.lock",
    "angular.json",
    "tsconfig.json",
    "tsconfig.app.json",
    "tsconfig.spec.json",
    "index.html",
    "src",
    "public",
    "dist/.libscript_src_hash",
    ".libscript_build.sha256",
  ):
    assert expected_fp_token in build_cmd
  assert ".libscript_build.sha256" in build_cmd_win
  assert "dist\\.libscript_src_hash" in build_cmd_win

  migrate_hooks = {h["name"]: h for h in config["hooks"]["db_migrate"]}
  assert "ensure-postgres-role-and-db" in migrate_hooks
  assert "CREATE DATABASE" in migrate_hooks["ensure-postgres-role-and-db"]["command"]
  assert "CREATE DATABASE" in migrate_hooks["ensure-postgres-role-and-db"]["cmd_windows"]
  assert migrate_hooks["alembic-upgrade-head"]["working_dir"] == "pulse-query-backend"
  assert ".venv/.libscript_lock_hash" in migrate_hooks["alembic-upgrade-head"]["command"]
  assert migrate_hooks["ingest-clinical-datasets"]["working_dir"] == "pulse-query-backend"
  assert "SELECT COUNT(*) FROM hospital_data" in migrate_hooks["ingest-clinical-datasets"]["command"]
  assert "Synthetic_hospital_data_transfers" in migrate_hooks["ingest-clinical-datasets"]["command"]
  assert "hospital_analytics.duckdb" in migrate_hooks["ingest-clinical-datasets"]["cmd_windows"]
  assert migrate_hooks["seed-dashboard-templates"]["working_dir"] == "pulse-query-backend"
  assert "SELECT COUNT(*) FROM templates" in migrate_hooks["seed-dashboard-templates"]["command"]
  assert "SELECT COUNT(*) FROM templates" in migrate_hooks["seed-dashboard-templates"]["cmd_windows"]
  assert "hospital_analytics.duckdb" in migrate_hooks["seed-dashboard-templates"]["cmd_windows"]
  assert "fix-data-directory-ownership" in migrate_hooks
  assert "${SERVICE_USER" in migrate_hooks["fix-data-directory-ownership"]["command"]
  assert "u+rwX,go+rX" in migrate_hooks["fix-data-directory-ownership"]["command"]
  assert "ollama:ollama" in migrate_hooks["fix-data-directory-ownership"]["command"]
  assert "02775" in migrate_hooks["fix-data-directory-ownership"]["command"]

  pre_start_hooks = {h["name"]: h for h in config["hooks"]["pre_start"]}
  assert "ollama:ollama" in pre_start_hooks["ensure-service-user-data-ownership"]["command"]
  assert "02775" in pre_start_hooks["ensure-service-user-data-ownership"]["command"]
  assert "ollama cp llama3.2:1b gemma:2b" not in pre_start_hooks["ensure-default-choice-ollama-models"]["command"]
  assert "ollama cp llama3.2:1b gemma:2b" not in pre_start_hooks["ensure-default-choice-ollama-models"]["cmd_windows"]
  assert "ollama show gemma:2b" in pre_start_hooks["ensure-default-choice-ollama-models"]["command"]
  assert "ollama show gemma:2b" in pre_start_hooks["ensure-default-choice-ollama-models"]["cmd_windows"]
  assert "verify-ollama-gemma-2b" in health_hooks

  for overrides_root in (
    config["service_overrides"],
    config["infrastructure"]["service_overrides"],
  ):
    assert overrides_root["postgres"] == {
      "POSTGRES_DATA_DIR": "${DATA_MOUNT_DIR:-/mnt/data}/postgres",
      "PGDATA": "${DATA_MOUNT_DIR:-/mnt/data}/postgres",
    }
    assert overrides_root["postgresql"] == overrides_root["postgres"]
    assert overrides_root["valkey"] == {
      "VALKEY_DATA_DIR": "${DATA_MOUNT_DIR:-/mnt/data}/valkey",
      "REDIS_DATA_DIR": "${DATA_MOUNT_DIR:-/mnt/data}/valkey",
    }
    assert overrides_root["redis"] == overrides_root["valkey"]
    overrides_block = overrides_root["ollama"]
    assert overrides_block["OLLAMA_MODELS"] == "${DATA_MOUNT_DIR}/ollama_models"
    assert overrides_block["OLLAMA_MODELS_DIR"] == "${DATA_MOUNT_DIR}/ollama_models"
    assert overrides_block["OLLAMA_HOST"] == "127.0.0.1:11434"
    assert overrides_block["OLLAMA_NUM_PARALLEL"] == "1"
    assert overrides_block["OLLAMA_MAX_LOADED_MODELS"] == "1"
    assert overrides_block["OLLAMA_LLM_LIBRARY"] == "cpu_avx2"
    assert overrides_block["OLLAMA_NUM_GPU"] == "0"
    assert overrides_block["OLLAMA_FLASH_ATTENTION"] == "0"
    assert overrides_block["OLLAMA_KV_CACHE_TYPE"] == "f16"
    assert overrides_block["OLLAMA_CONTEXT_LENGTH"] == "2048"
    assert overrides_block["OLLAMA_MAX_QUEUE"] == "16"
    assert overrides_block["OLLAMA_KEEP_ALIVE"] == "10m"
    assert overrides_block["GGML_BACKEND_AMX"] == "0"

  assert config["vars"]["POSTGRES_DATA_DIR"] == "${POSTGRES_DATA_DIR:-${DATA_MOUNT_DIR:-/mnt/data}/postgres}"
  assert config["vars"]["PGDATA"] == "${PGDATA:-${DATA_MOUNT_DIR:-/mnt/data}/postgres}"
  assert config["vars"]["VALKEY_DATA_DIR"] == "${VALKEY_DATA_DIR:-${DATA_MOUNT_DIR:-/mnt/data}/valkey}"
  assert config["vars"]["REDIS_DATA_DIR"] == "${REDIS_DATA_DIR:-${DATA_MOUNT_DIR:-/mnt/data}/valkey}"
  node_cfg = config["infrastructure"]["node"]
  assert node_cfg["size"] == "${VM_SIZE:-Standard_D8s_v7}"
  disk_cfg = node_cfg["data_disks"][0]
  assert disk_cfg["name"] == "data-disk"
  assert disk_cfg["size_gb"] == 100
  assert disk_cfg["mount_path"] == "${DATA_MOUNT_DIR:-/mnt/data}"
  assert disk_cfg["fstype"] == "ext4"
  assert disk_cfg["delete_on_termination"] is False
  assert disk_cfg["retain_on_deprovision"] is True

  raw_libscript_text = (REPO_ROOT / "libscript.json").read_text(encoding="utf-8")
  assert "ollama cp llama3.2:1b gemma:2b" not in raw_libscript_text
  assert (
    "! -name ollama_models ! -name postgres ! -name valkey ! -name redis ! -name certs -exec sudo chown -R"
    in raw_libscript_text
  )

  ingress = config["ingress"]
  assert ingress == config["infrastructure"]["network"]["ingress"]
  assert ingress["provider"] == "nginx"
  assert ingress["domain"] == "pulse-query.healthplatform.io"
  assert ingress["server_name"] == "pulse-query.healthplatform.io"
  assert ingress["tls"] == "letsencrypt"
  assert ingress["cert_store_dir"] == "${CERT_STORE_DIR:-/mnt/data/certs}"
  assert ingress["acme_webroot"] == "${CERT_STORE_DIR:-/mnt/data/certs}/acme-webroot"
  assert ingress["email"] == "${LETSENCRYPT_EMAIL:-admin@healthplatform.io}"
  assert ingress["renew_before_seconds"] == 0
  assert ingress["proxy_connect_timeout"] == 60
  assert ingress["proxy_send_timeout"] == 300
  assert ingress["proxy_read_timeout"] == 300
  assert ingress["proxy_buffering"] == "off"
  assert config["env"]["OLLAMA_KEEP_ALIVE"] == "24h"
  assert config["remote_env"]["OLLAMA_KEEP_ALIVE"] == "24h"
  assert config["env"]["CERT_STORE_DIR"] == "${CERT_STORE_DIR:-/mnt/data/certs}"
  assert config["env"]["LETSENCRYPT_EMAIL"] == "${LETSENCRYPT_EMAIL:-admin@healthplatform.io}"
  assert config["env"]["LETSENCRYPT_RENEW_BEFORE_SECONDS"] == "${LETSENCRYPT_RENEW_BEFORE_SECONDS:-0}"
  assert config["remote_env"]["CERT_STORE_DIR"] == "${CERT_STORE_DIR:-/mnt/data/certs}"
  assert config["remote_env"]["LETSENCRYPT_EMAIL"] == "${LETSENCRYPT_EMAIL:-admin@healthplatform.io}"
  assert config["remote_env"]["LETSENCRYPT_RENEW_BEFORE_SECONDS"] == "${LETSENCRYPT_RENEW_BEFORE_SECONDS:-0}"
  assert config["dependencies"]["system"]["certbot"] == "latest"
  assert "/mnt/data/certs" in config["infrastructure"]["storage"]["data_disk"]["directories"]
  assert "/mnt/data/certs/live" in config["infrastructure"]["storage"]["data_disk"]["directories"]
  assert "/mnt/data/certs/letsencrypt" in config["infrastructure"]["storage"]["data_disk"]["directories"]
  assert "/mnt/data/certs/acme-webroot" in config["infrastructure"]["storage"]["data_disk"]["directories"]
  assert "/mnt/data/certs" in config["state"]["directories"]
  assert ingress["routes"]["/api"]["proxy"] == "http://127.0.0.1:8000"
  assert ingress["routes"]["/ws"]["ws"] == "ws://127.0.0.1:8000"
  assert ingress["routes"]["/"]["spa"] is True

  assert config["ml"]["backend"] == "jax"
  assert "run_benchmark.py" in config["ml"]["train_command"]
  assert "train_tpu_optimization_llm.py" in config["ml"]["train_command"]
  assert "evaluate_optimization_models.py" in config["ml"]["infer_command"]

  deploy_md = (REPO_ROOT / "DEPLOY.md").read_text(encoding="utf-8")
  assert "libscript.sh install-deps libscript.json" in deploy_md
  assert "libscript.sh start libscript.json" in deploy_md
  assert "libscript.sh stop libscript.json" in deploy_md
  assert "libscript.sh train libscript.json" in deploy_md
  assert "libscript.sh infer libscript.json" in deploy_md
  assert "libscript.sh install android-sdk latest" in deploy_md
  assert "provision_frontend.sh" in deploy_md
  assert "netctl/cli.sh apply libscript.json" in deploy_md
  assert "libscript.sh deprovision aws" in deploy_md
  assert 'libscript.sh deprovision "$CLOUD_PROVIDER"' in deploy_md
  assert "libscript.sh deprovision gcp" in deploy_md
  assert "libscript.sh cloud deprovision" not in deploy_md
  assert "libscript.sh cloud aws storage create" in deploy_md
  assert 'libscript.sh cloud "$CLOUD_PROVIDER" storage create' in deploy_md
  assert "libscript.sh cloud gcp storage create" in deploy_md
  assert "./test.sh --unit-mock" in deploy_md
  assert "./test.sh --live-cloud" in deploy_md

  readme_md = (REPO_ROOT / "README.md").read_text(encoding="utf-8")
  assert "libscript.sh install-deps libscript.json" in readme_md
  assert "libscript.sh train libscript.json" in readme_md
  assert "libscript.sh infer libscript.json" in readme_md

  mpax_md = (REPO_ROOT / "MPAX.md").read_text(encoding="utf-8")
  assert "libscript.sh train libscript.json" in mpax_md
  assert "libscript.sh infer libscript.json" in mpax_md

  makefile_content = (REPO_ROOT / "Makefile").read_text(encoding="utf-8")
  make_bat_content = (REPO_ROOT / "make.bat").read_text(encoding="utf-8")
  expected_targets = (
    "help",
    "setup",
    "setup_native",
    "run_native",
    "test_native",
    "clean_native",
    "setup_docker",
    "build_docker",
    "run_docker",
    "test_docker",
    "clean_docker",
    "db_docker",
    "migrate_docker",
    "seed_docker",
    "setup_db_docker",
    "backend_docker",
    "frontend_docker",
    "install_base",
    "install_deps",
    "install_db",
    "init_db",
    "migrate_db",
    "seed_db",
    "setup_db",
    "setup_backend",
    "build_backend",
    "dev_backend",
    "setup_frontend",
    "generate_client",
    "build_frontend",
    "dev_frontend",
    "build_docs",
    "build",
    "serve",
    "start_stack",
    "stop_stack",
    "status_stack",
    "health_stack",
    "logs_stack",
    "train_ml",
    "infer_ml",
    "test",
    "fmt",
  )
  for target in expected_targets:
    assert f"{target}:" in makefile_content, f"Missing target '{target}:' in Makefile"
    assert f":{target}" in make_bat_content, f"Missing label ':{target}' in make.bat"
    assert f'if "%~1"=="{target}" goto {target}' in make_bat_content, f"Missing dispatch for '{target}' in make.bat"


def test_makefile_dry_run_and_docker_compose_integrity() -> None:
  """Verify `make help` and `make -n <target>` succeed for all targets and validate docker-compose files."""
  res_help = subprocess.run(
    ["make", "help"],
    cwd=str(REPO_ROOT),
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_help.returncode == 0
  assert "setup_native" in res_help.stdout
  assert "setup_docker" in res_help.stdout
  assert "setup_db" in res_help.stdout
  assert "setup_backend" in res_help.stdout
  assert "setup_frontend" in res_help.stdout

  for target in (
    "setup",
    "setup_native",
    "run_native",
    "test_native",
    "clean_native",
    "setup_docker",
    "build_docker",
    "run_docker",
    "test_docker",
    "clean_docker",
    "db_docker",
    "migrate_docker",
    "seed_docker",
    "setup_db_docker",
    "backend_docker",
    "frontend_docker",
    "install_base",
    "install_deps",
    "install_db",
    "init_db",
    "migrate_db",
    "seed_db",
    "setup_db",
    "setup_backend",
    "build_backend",
    "dev_backend",
    "setup_frontend",
    "generate_client",
    "build_frontend",
    "dev_frontend",
    "build_docs",
    "build",
    "serve",
    "start_stack",
    "stop_stack",
    "status_stack",
    "health_stack",
    "logs_stack",
    "train_ml",
    "infer_ml",
    "test",
    "fmt",
  ):
    res_dry = subprocess.run(
      ["make", "-n", target],
      cwd=str(REPO_ROOT),
      capture_output=True,
      text=True,
      check=False,
    )
    assert res_dry.returncode == 0, f"make -n {target} failed: {res_dry.stderr}"

  root_compose = (REPO_ROOT / "docker-compose.yml").read_text(encoding="utf-8")
  backend_compose = (REPO_ROOT / "pulse-query-backend" / "docker-compose.yml").read_text(encoding="utf-8")
  for compose_text in (root_compose, backend_compose):
    assert "pg_isready -U postgres -d pulse_query_db" in compose_text
    assert "postgres_data:/var/lib/postgresql/data" in compose_text
    assert "duckdb_data:/var/lib/pulse-query" in compose_text
    assert "condition: service_healthy" in compose_text
    assert "USE_SQLITE_ALEMBIC=${USE_SQLITE_ALEMBIC:-0}" in compose_text
  assert "frontend:" in root_compose

  readme_text = (REPO_ROOT / "README.md").read_text(encoding="utf-8")
  assert "### `Makefile` & `make.bat` Usage Guide" in readme_text
  assert "#### Complete Target Reference Table" in readme_text
  assert "#### Configurable Makefile Variables" in readme_text
  for target in (
    "setup_native",
    "setup_docker",
    "setup_db",
    "setup_db_docker",
    "setup_backend",
    "backend_docker",
    "setup_frontend",
    "frontend_docker",
  ):
    assert f"`{target}`" in readme_text, f"Missing `{target}` in README.md usage table"


def test_make_sh_generate_client_and_frontend_build_cache_reuse(tmp_path: Path) -> None:
  """
  Verify make.sh, generate_client.sh/.cmd headers/guards, and build-angular-web fingerprint cache reuse.

  Args:
      tmp_path (Path): Temporary directory fixture.
  """
  make_sh_path = REPO_ROOT / "make.sh"
  gen_sh_path = REPO_ROOT / "generate_client.sh"
  gen_cmd_path = REPO_ROOT / "generate_client.cmd"

  for sh_path in (make_sh_path, gen_sh_path, TEST_SH_PATH):
    sh_text = sh_path.read_text(encoding="utf-8")
    assert sh_text.startswith("#!/bin/sh\n")
    assert "set -feu" in sh_text
    assert "THIS_FILE=" in sh_text
    assert "STACK=" in sh_text
    assert "LIBSCRIPT_ROOT_DIR" in sh_text

  for cmd_path in (REPO_ROOT / "make.bat", gen_cmd_path, TEST_CMD_PATH):
    cmd_text = cmd_path.read_text(encoding="utf-8")
    assert cmd_text.startswith("@echo off\n")
    assert "EnableDelayedExpansion" in cmd_text
    assert 'set "THIS_FILE=%~f0"' in cmd_text
    assert 'findstr /I /C:":!THIS_FILE!:"' in cmd_text
    assert "LIBSCRIPT_ROOT_DIR" in cmd_text

  # Execute make.sh with no args (dispatches to make help) and with help arg
  res_make_no_args = subprocess.run(
    ["/bin/sh", str(make_sh_path)],
    cwd=str(REPO_ROOT),
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_make_no_args.returncode == 0
  assert "Available commands:" in res_make_no_args.stdout

  res_make_help = subprocess.run(
    ["/bin/sh", str(make_sh_path), "help"],
    cwd=str(REPO_ROOT),
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_make_help.returncode == 0
  assert "Available commands:" in res_make_help.stdout

  # Verify STACK guard header logging on make.sh
  res_guard = subprocess.run(
    ["/bin/sh", str(make_sh_path), "help"],
    cwd=str(REPO_ROOT),
    env={**os.environ, "SCRIPT_NAME": str(make_sh_path)},
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_guard.returncode == 0
  assert "[CONTINUE]" in res_guard.stderr

  # Verify hooks.build[0].command writes both dist/.libscript_src_hash and .libscript_build.sha256
  # and reuses the build on a second invocation without calling npm run build again.
  config = json.loads((REPO_ROOT / "libscript.json").read_text(encoding="utf-8"))
  build_cmd = config["hooks"]["build"][0]["command"]

  fe_dir = tmp_path / "pulse-query-ng-web"
  (fe_dir / "src").mkdir(parents=True)
  (fe_dir / "public").mkdir(parents=True)
  (fe_dir / "package.json").write_text('{"name": "pulse-query-ng-web"}', encoding="utf-8")
  (fe_dir / "package-lock.json").write_text('{"lockfileVersion": 3}', encoding="utf-8")
  (fe_dir / "angular.json").write_text("{}", encoding="utf-8")
  (fe_dir / "tsconfig.json").write_text("{}", encoding="utf-8")
  (fe_dir / "tsconfig.app.json").write_text("{}", encoding="utf-8")
  (fe_dir / "tsconfig.spec.json").write_text("{}", encoding="utf-8")
  (fe_dir / "index.html").write_text("<html></html>", encoding="utf-8")
  (fe_dir / "src" / "main.ts").write_text("console.log('hi');", encoding="utf-8")
  (fe_dir / "public" / "favicon.ico").write_text("icon", encoding="utf-8")

  mock_bin = tmp_path / "mock_bin"
  mock_bin.mkdir()
  npm_count_file = tmp_path / "npm_build_count.txt"
  npm_count_file.write_text("0", encoding="utf-8")
  make_executable(
    mock_bin / "npm",
    f"""#!/bin/sh
c=$(cat "{npm_count_file}")
echo $((c + 1)) > "{npm_count_file}"
mkdir -p dist/pulse-query-ng-web/browser
echo "<html><app-root></app-root></html>" > dist/pulse-query-ng-web/browser/index.html
echo "const built = '2026-01-01 00:00:00 UTC';" > dist/pulse-query-ng-web/browser/main.js
""",
  )

  build_env = {
    **os.environ,
    "SERVICE_EXTRA_PATH": str(mock_bin),
    "FORCE_REBUILD": "0",
  }

  # 1st run builds and writes both hash files
  res_build_1 = subprocess.run(
    ["/bin/sh", "-c", build_cmd],
    cwd=str(fe_dir),
    env=build_env,
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_build_1.returncode == 0
  assert "[BUILD] [ng build]" in res_build_1.stdout
  assert npm_count_file.read_text(encoding="utf-8").strip() == "1"
  src_hash_file = fe_dir / "dist" / ".libscript_src_hash"
  sha_hash_file = fe_dir / ".libscript_build.sha256"
  assert src_hash_file.is_file()
  assert sha_hash_file.is_file()
  assert src_hash_file.read_text(encoding="utf-8").strip() == sha_hash_file.read_text(encoding="utf-8").strip()

  # 2nd run reuses cached build without invoking npm again
  res_build_2 = subprocess.run(
    ["/bin/sh", "-c", build_cmd],
    cwd=str(fe_dir),
    env=build_env,
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_build_2.returncode == 0
  assert "[BUILD] [REUSE]" in res_build_2.stdout
  assert npm_count_file.read_text(encoding="utf-8").strip() == "1"

  # Verify install-frontend-deps and install-backend-deps idempotency & reuse
  install_hooks_by_name = {h["name"]: h for h in config["hooks"]["install"]}
  fe_inst_cmd = install_hooks_by_name["install-frontend-deps"]["command"]
  make_executable(
    mock_bin / "npm",
    f"""#!/bin/sh
c=$(cat "{npm_count_file}")
echo $((c + 1)) > "{npm_count_file}"
mkdir -p node_modules/@angular/core node_modules/.bin
touch node_modules/.bin/ng
chmod +x node_modules/.bin/ng
""",
  )
  npm_count_file.write_text("0", encoding="utf-8")
  inst_env = {
    **os.environ,
    "SERVICE_EXTRA_PATH": str(mock_bin),
    "FORCE_REINSTALL": "0",
  }
  res_fe_inst_1 = subprocess.run(
    ["/bin/sh", "-c", fe_inst_cmd],
    cwd=str(fe_dir),
    env=inst_env,
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_fe_inst_1.returncode == 0
  assert npm_count_file.read_text(encoding="utf-8").strip() == "1"
  assert (fe_dir / "node_modules" / ".libscript_pkg_hash").is_file()
  assert (fe_dir / ".libscript_deps.sha256").is_file()

  res_fe_inst_2 = subprocess.run(
    ["/bin/sh", "-c", fe_inst_cmd],
    cwd=str(fe_dir),
    env=inst_env,
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_fe_inst_2.returncode == 0
  assert "[REUSE]" in res_fe_inst_2.stdout
  assert npm_count_file.read_text(encoding="utf-8").strip() == "1"

  be_dir = tmp_path / "pulse-query-backend"
  be_dir.mkdir(parents=True)
  (be_dir / "uv.lock").write_text("version = 1", encoding="utf-8")
  (be_dir / "pyproject.toml").write_text('[project]\nname = "app"', encoding="utf-8")
  (be_dir / "requirements.txt").write_text("fastapi>=0.109.0\n", encoding="utf-8")
  uv_count_file = tmp_path / "uv_count.txt"
  uv_count_file.write_text("0", encoding="utf-8")
  make_executable(
    mock_bin / "uv",
    f"""#!/bin/sh
if [ "$1" = "sync" ]; then
  c=$(cat "{uv_count_file}")
  echo $((c + 1)) > "{uv_count_file}"
  mkdir -p .venv/bin
  touch .venv/bin/uvicorn .venv/bin/alembic .venv/bin/python
  chmod +x .venv/bin/uvicorn .venv/bin/alembic .venv/bin/python
fi
exit 0
""",
  )
  be_inst_cmd = install_hooks_by_name["install-backend-deps"]["command"]
  res_be_inst_1 = subprocess.run(
    ["/bin/sh", "-c", be_inst_cmd],
    cwd=str(be_dir),
    env=inst_env,
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_be_inst_1.returncode == 0
  assert uv_count_file.read_text(encoding="utf-8").strip() == "1"
  assert (be_dir / ".venv" / ".libscript_lock_hash").is_file()

  res_be_inst_2 = subprocess.run(
    ["/bin/sh", "-c", be_inst_cmd],
    cwd=str(be_dir),
    env=inst_env,
    capture_output=True,
    text=True,
    check=False,
  )
  assert res_be_inst_2.returncode == 0
  assert "[REUSE]" in res_be_inst_2.stdout
  assert uv_count_file.read_text(encoding="utf-8").strip() == "1"


def _assert_valid_posix_command(cmd: JsonValue, label: str) -> None:
  """
  Verifies that a shell command string `cmd` is non-empty, single-line, and passes `/bin/sh -n -c`.

  Args:
      cmd (JsonValue): Shell command string to validate.
      label (str): Diagnostic label for assertion failures.
  """
  assert isinstance(cmd, str)
  assert cmd.strip()
  assert "\n" not in cmd, f"{label} contains newline"
  res = subprocess.run(["/bin/sh", "-n", "-c", cmd], capture_output=True, text=True, check=False)
  assert res.returncode == 0, f"Syntax error in {label}: {res.stderr}"


def _validate_manifest_section(root_label: str, root_obj: JsonObject) -> None:
  """
  Validates all `databases`, `frontends`, `services`, and `hooks` commands within a manifest section.

  Args:
      root_label (str): Section label (`"top"` or `"infrastructure"`).
      root_obj (JsonObject): Parsed manifest section dictionary.
  """
  databases = root_obj.get("databases")
  assert isinstance(databases, list)
  for db_entry in databases:
    if isinstance(db_entry, dict) and db_entry.get("seed_command"):
      _assert_valid_posix_command(db_entry["seed_command"], f"{root_label}.databases[{db_entry.get('name')}]")

  frontends = root_obj.get("frontends")
  assert isinstance(frontends, dict)
  for fe_key, fe_entry in frontends.items():
    if isinstance(fe_entry, dict) and fe_entry.get("build_command"):
      _assert_valid_posix_command(fe_entry["build_command"], f"{root_label}.frontends.{fe_key}")

  services = root_obj.get("services")
  assert isinstance(services, list)
  for svc_entry in services:
    if isinstance(svc_entry, dict):
      _assert_valid_posix_command(svc_entry.get("command"), f"{root_label}.services[{svc_entry.get('name')}].command")
      if isinstance(svc_entry.get("health_check"), str):
        _assert_valid_posix_command(
          svc_entry["health_check"], f"{root_label}.services[{svc_entry.get('name')}].health_check"
        )

  hooks = root_obj.get("hooks")
  assert isinstance(hooks, dict)
  for phase, hook_list in hooks.items():
    assert isinstance(hook_list, list)
    for hook in hook_list:
      assert isinstance(hook, dict)
      hook_name = hook.get("name", phase)
      _assert_valid_posix_command(hook.get("command"), f"{root_label}.hooks.{phase}[{hook_name}].command")
      cmd_win = hook.get("cmd_windows")
      assert isinstance(cmd_win, str)
      assert cmd_win.strip()
      assert "\n" not in cmd_win, f"{root_label}.hooks.{phase}[{hook_name}].cmd_windows contains newline"
      assert '\\"' not in cmd_win, f"{root_label}.hooks.{phase}[{hook_name}].cmd_windows contains nested quote escape"


def test_libscript_json_commands_shell_syntax_and_escape_free() -> None:
  """
  Verifies that every `seed_command`, `build_command`, `services[].command`, and `hooks.*[].command`

  in both top-level and `infrastructure.*` sections of `libscript.json` is single-line,
  contains no nested quote escapes in `cmd_windows`, and passes `/bin/sh -n -c <cmd>` syntax validation.
  """
  raw_text = (REPO_ROOT / "libscript.json").read_text(encoding="utf-8")
  assert '\\\\"' not in raw_text
  config = json.loads(raw_text)
  _validate_manifest_section("top", config)
  _validate_manifest_section("infrastructure", config["infrastructure"])


def test_precommit_shellcheck_and_wincheck_hooks() -> None:
  """Verify pre-commit configures shellcheck (.sh) and win-cmd-rs (.cmd/.bat) hooks and scripts pass."""
  precommit_text = (REPO_ROOT / ".pre-commit-config.yaml").read_text(encoding="utf-8")
  assert "id: libscript-shellcheck" in precommit_text
  assert "name: LibScript ShellCheck Audit" in precommit_text
  assert "shellcheck -s sh" in precommit_text
  assert "id: libscript-wincheck" in precommit_text
  assert "name: LibScript WinCheck Batch Audit" in precommit_text
  assert "win-cmd-rs" in precommit_text
  assert "wincheck" in precommit_text

  editorconfig_text = (REPO_ROOT / ".editorconfig").read_text(encoding="utf-8")
  assert "[*.{cmd,bat}]" in editorconfig_text
  assert "end_of_line = crlf" in editorconfig_text

  gitattributes_text = (REPO_ROOT / ".gitattributes").read_text(encoding="utf-8")
  assert "*.sh text eol=lf" in gitattributes_text
  assert "*.cmd text eol=crlf" in gitattributes_text
  assert "*.bat text eol=crlf" in gitattributes_text

  for sh_rel in ("generate_client.sh", "make.sh", "test.sh", "PulseQuery/gradlew"):
    sh_bytes = (REPO_ROOT / sh_rel).read_bytes()
    assert b"\r\n" not in sh_bytes, f"{sh_rel} must use LF line endings"

  for cmd_rel in ("generate_client.cmd", "test.cmd", "make.bat", "PulseQuery/gradlew.bat"):
    cmd_bytes = (REPO_ROOT / cmd_rel).read_bytes()
    assert b"\r\n" in cmd_bytes, f"{cmd_rel} must use CRLF line endings"
    assert b"\n" not in cmd_bytes.replace(b"\r\n", b""), f"{cmd_rel} contains bare LF line endings"

  precommit_bin = shutil.which("pre-commit")
  if precommit_bin is not None:
    for hook_id in ("libscript-shellcheck", "libscript-wincheck"):
      res = subprocess.run(
        [precommit_bin, "run", hook_id, "--all-files"],
        cwd=str(REPO_ROOT),
        capture_output=True,
        text=True,
        check=False,
      )
      assert res.returncode == 0, f"{hook_id} failed: {res.stdout}\n{res.stderr}"

    # Verify standalone wincheck fallback branch when LIBSCRIPT_ROOT_DIR is absent from relative/env lookup
    wincheck_env = {**os.environ, "LIBSCRIPT_ROOT_DIR": "/nonexistent_libscript_dir"}
    res_fallback = subprocess.run(
      [precommit_bin, "run", "libscript-wincheck", "--all-files"],
      cwd=str(REPO_ROOT),
      env=wincheck_env,
      capture_output=True,
      text=True,
      check=False,
    )
    assert res_fallback.returncode == 0, f"libscript-wincheck fallback failed: {res_fallback.stdout}"
