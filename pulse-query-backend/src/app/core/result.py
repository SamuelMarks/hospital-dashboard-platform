"""
Strongly typed Result monad and unified domain error hierarchy.

Provides `Ok[T]`, `Err[E]`, `Result[T, E]` (railway-oriented programming),
and the canonical `ErrorCode` enum + `AppError` domain error structure to
represent failures explicitly without relying on untyped exception control flow.
"""

from __future__ import annotations

from dataclasses import dataclass, field
from enum import StrEnum
from typing import Never, TypeVar, TYPE_CHECKING

from fastapi import HTTPException


if TYPE_CHECKING:
  from app.schemas.json_types import JsonValue
  from collections.abc import Callable, Mapping

T_co = TypeVar("T_co", covariant=True)
T = TypeVar("T")
D = TypeVar("D")
U = TypeVar("U")
E_co = TypeVar("E_co", covariant=True)
E = TypeVar("E")
F = TypeVar("F")


class ErrorCode(StrEnum):
  """
  Canonical error code enumeration for all backend domain operations.

  Attributes:
      DATABASE_UNAVAILABLE (str): Relational or analytical database engine is unreachable.
      DUCKDB_STORAGE_ERROR (str): DuckDB storage initialization, attachment, or I/O failure.
      POSTGRES_UNAVAILABLE (str): PostgreSQL async engine or connection pool failure.
      SQL_VALIDATION_ERROR (str): SQL query failed syntax, read-only, or single-statement validation.
      SQL_EXECUTION_ERROR (str): DuckDB query runtime execution error.
      SSRF_BLOCKED (str): Outbound HTTP widget URL blocked by SSRF security policy.
      HTTP_EXECUTION_ERROR (str): Outbound HTTP widget request failed or timed out.
      OPTIMIZATION_INFEASIBLE (str): Linear program has no feasible primal solution under active constraints.
      OPTIMIZATION_UNBOUNDED (str): Linear program objective is unbounded.
      OPTIMIZATION_SOLVER_NOT_CONVERGED (str): MPAX primal-dual solver exceeded iteration or residual tolerances.
      OPTIMIZATION_INVALID_CONSTRAINT (str): Constraint specification failed domain validation.
      OPTIMIZATION_SESSION_NOT_FOUND (str): Requested stateful optimization session does not exist.
      OPTIMIZATION_USE_CASE_INVALID (str): Requested optimization use case identifier is unsupported.
      DES_BASELINE_EVALUATION_ERROR (str): Discrete-event simulation baseline evaluation failed.
      SURVEY_SUBMISSION_INVALID (str): Clinician UX survey submission failed validation.
      INSTITUTION_PROFILE_NOT_FOUND (str): Requested partner hospital institution profile does not exist.
      RESOURCE_NOT_FOUND (str): Requested domain entity was not found.
      AUTHORIZATION_ERROR (str): Authenticated caller lacks permission for the requested resource.
      AUTHENTICATION_ERROR (str): Request is missing valid authentication credentials.
      AUTH_INVALID_CREDENTIALS (str): Login email or password is invalid.
      AUTH_INACTIVE_USER (str): Authenticated user account is deactivated.
      AUTH_USER_EXISTS (str): Registration email address is already registered.
      AUTH_INVALID_TOKEN (str): JWT access, refresh, or reset token is malformed or expired.
      AUTH_TOKEN_REVOKED (str): Refresh token has been rotated or revoked.
      AUTH_INSUFFICIENT_ROLE (str): User role rank is insufficient for the administrative endpoint.
      ADMIN_INVALID_SECRET (str): Provided bootstrap admin secret is invalid.
      ADMIN_SELF_MODIFICATION_FORBIDDEN (str): Administrator attempted to deactivate or demote their own account.
      ADMIN_INVALID_ROLE (str): Requested RBAC role identifier is not a valid clinical role.
      CONVERSATION_NOT_FOUND (str): Requested chat conversation does not exist or is not owned by the caller.
      MESSAGE_NOT_FOUND (str): Requested chat message does not exist in the conversation.
      CANDIDATE_NOT_FOUND (str): Requested Arena candidate response does not exist.
      CANDIDATE_MESSAGE_MISMATCH (str): Arena candidate does not belong to the target message.
      ALERT_RULE_NOT_FOUND (str): Requested bed-occupancy alert rule does not exist.
      SHARE_NOT_FOUND (str): Requested dashboard share record does not exist.
      SHARE_SELF_FORBIDDEN (str): Dashboard owner attempted to create a share entry for themselves.
      SHARE_INVALID_PERMISSION (str): Requested share permission level is neither VIEW nor EDIT.
      CONFIGURATION_ERROR (str): Application runtime setting or secret configuration is invalid.
      LLM_PROVIDER_ERROR (str): Upstream cloud or local LLM provider returned an error.
      LLM_LOCAL_PROCESS_CRASHED (str): Local inference server or subprocess terminated unexpectedly.
      LLM_CONNECTION_REFUSED (str): Network connection to the configured LLM endpoint was refused.
      LLM_AUTH_INVALID (str): Upstream LLM provider rejected the configured API key.
      LLM_MODEL_NOT_FOUND (str): Configured model identifier is unavailable on the target provider.
      LLM_QUOTA_EXCEEDED (str): Upstream LLM provider rate limit or quota was exceeded.
      EMAIL_DELIVERY_FAILED (str): SMTP password reset or notification email dispatch failed.
      VALIDATION_ERROR (str): Domain input or schema validation failed.
      IO_ERROR (str): Local filesystem read or write operation failed.
      INTERNAL_ERROR (str): Unexpected internal error converted at an AppResult boundary.
  """

  DATABASE_UNAVAILABLE = "DATABASE_UNAVAILABLE"
  DUCKDB_STORAGE_ERROR = "DUCKDB_STORAGE_ERROR"
  POSTGRES_UNAVAILABLE = "POSTGRES_UNAVAILABLE"
  SQL_VALIDATION_ERROR = "SQL_VALIDATION_ERROR"
  SQL_EXECUTION_ERROR = "SQL_EXECUTION_ERROR"
  SSRF_BLOCKED = "SSRF_BLOCKED"
  HTTP_EXECUTION_ERROR = "HTTP_EXECUTION_ERROR"
  OPTIMIZATION_INFEASIBLE = "OPTIMIZATION_INFEASIBLE"
  OPTIMIZATION_UNBOUNDED = "OPTIMIZATION_UNBOUNDED"
  OPTIMIZATION_SOLVER_NOT_CONVERGED = "OPTIMIZATION_SOLVER_NOT_CONVERGED"
  OPTIMIZATION_INVALID_CONSTRAINT = "OPTIMIZATION_INVALID_CONSTRAINT"
  OPTIMIZATION_SESSION_NOT_FOUND = "OPTIMIZATION_SESSION_NOT_FOUND"
  OPTIMIZATION_USE_CASE_INVALID = "OPTIMIZATION_USE_CASE_INVALID"
  DES_BASELINE_EVALUATION_ERROR = "DES_BASELINE_EVALUATION_ERROR"
  SURVEY_SUBMISSION_INVALID = "SURVEY_SUBMISSION_INVALID"
  INSTITUTION_PROFILE_NOT_FOUND = "INSTITUTION_PROFILE_NOT_FOUND"
  RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND"
  AUTHORIZATION_ERROR = "AUTHORIZATION_ERROR"
  AUTHENTICATION_ERROR = "AUTHENTICATION_ERROR"
  AUTH_INVALID_CREDENTIALS = "AUTH_INVALID_CREDENTIALS"
  AUTH_INACTIVE_USER = "AUTH_INACTIVE_USER"
  AUTH_USER_EXISTS = "AUTH_USER_EXISTS"
  AUTH_INVALID_TOKEN = "AUTH_INVALID_TOKEN"
  AUTH_TOKEN_REVOKED = "AUTH_TOKEN_REVOKED"
  AUTH_INSUFFICIENT_ROLE = "AUTH_INSUFFICIENT_ROLE"
  ADMIN_INVALID_SECRET = "ADMIN_INVALID_SECRET"
  ADMIN_SELF_MODIFICATION_FORBIDDEN = "ADMIN_SELF_MODIFICATION_FORBIDDEN"
  ADMIN_INVALID_ROLE = "ADMIN_INVALID_ROLE"
  CONVERSATION_NOT_FOUND = "CONVERSATION_NOT_FOUND"
  MESSAGE_NOT_FOUND = "MESSAGE_NOT_FOUND"
  CANDIDATE_NOT_FOUND = "CANDIDATE_NOT_FOUND"
  CANDIDATE_MESSAGE_MISMATCH = "CANDIDATE_MESSAGE_MISMATCH"
  ALERT_RULE_NOT_FOUND = "ALERT_RULE_NOT_FOUND"
  SHARE_NOT_FOUND = "SHARE_NOT_FOUND"
  SHARE_SELF_FORBIDDEN = "SHARE_SELF_FORBIDDEN"
  SHARE_INVALID_PERMISSION = "SHARE_INVALID_PERMISSION"
  CONFIGURATION_ERROR = "CONFIGURATION_ERROR"
  LLM_PROVIDER_ERROR = "LLM_PROVIDER_ERROR"
  LLM_LOCAL_PROCESS_CRASHED = "LLM_LOCAL_PROCESS_CRASHED"
  LLM_CONNECTION_REFUSED = "LLM_CONNECTION_REFUSED"
  LLM_AUTH_INVALID = "LLM_AUTH_INVALID"
  LLM_MODEL_NOT_FOUND = "LLM_MODEL_NOT_FOUND"
  LLM_QUOTA_EXCEEDED = "LLM_QUOTA_EXCEEDED"
  EMAIL_DELIVERY_FAILED = "EMAIL_DELIVERY_FAILED"
  VALIDATION_ERROR = "VALIDATION_ERROR"
  IO_ERROR = "IO_ERROR"
  INTERNAL_ERROR = "INTERNAL_ERROR"


@dataclass(frozen=True, slots=True)
class AppError:
  """
  Structured domain error value returned inside `Err[AppError]`.

  Attributes:
      code (ErrorCode): Canonical domain error classification.
      message (str): Human-readable description of the error.
      status_code (int): Corresponding HTTP status code for API translation.
      details (Mapping[str, JsonValue]): Optional structured diagnostic key-value pairs.
  """

  code: ErrorCode
  message: str
  status_code: int = 400
  details: Mapping[str, JsonValue] = field(default_factory=dict)

  @classmethod
  def from_exception(
    cls,
    exc: BaseException,
    default_code: ErrorCode = ErrorCode.INTERNAL_ERROR,
    status_code: int = 400,
  ) -> AppError:
    """
    Constructs a structured `AppError` from a caught Python `BaseException`.

    Args:
        exc (BaseException): Caught exception instance.
        default_code (ErrorCode): Domain `ErrorCode` to assign.
        status_code (int): HTTP status code associated with the error.

    Returns:
        AppError: Structured domain error with exception class metadata.
    """
    exc_type_name = type(exc).__name__
    return cls(
      code=default_code,
      message=str(exc) or exc_type_name,
      status_code=status_code,
      details={"exception_type": exc_type_name},
    )


@dataclass(frozen=True, slots=True)
class Ok[T_co]:
  """
  Represents a successful computation containing a typed value `T_co`.

  Attributes:
      value (T_co): The wrapped success payload.
  """

  value: T_co

  def is_ok(self) -> bool:
    """
    Returns True indicating this Result is an `Ok` variant.

    Returns:
        bool: Always True for `Ok`.
    """
    return True

  def is_err(self) -> bool:
    """
    Returns False indicating this Result is not an `Err` variant.

    Returns:
        bool: Always False for `Ok`.
    """
    return False

  def unwrap_or(self, _default: D) -> T_co | D:
    """
    Returns the contained `Ok` value, ignoring the fallback `_default`.

    Args:
        _default (D): Fallback value (unused for `Ok`).

    Returns:
        T_co | D: The wrapped `value`.
    """
    return self.value

  def map(self, op: Callable[[T_co], U]) -> Ok[U]:
    """
    Maps a `Result[T_co, E]` to `Result[U, E]` by applying `op` to the contained `Ok` value.

    Args:
        op (Callable[[T_co], U]): Transformation function applied to `self.value`.

    Returns:
        Ok[U]: New `Ok` wrapping `op(self.value)`.
    """
    return Ok(op(self.value))

  def map_err(self, _op: Callable[[Never], F]) -> Ok[T_co]:
    """
    Maps a `Result[T_co, E]` to `Result[T_co, F]`, leaving `Ok` untouched.

    Args:
        _op (Callable[[Never], F]): Error transformation function (unused for `Ok`).

    Returns:
        Ok[T_co]: `Ok(self.value)`.
    """
    return Ok(self.value)

  def and_then(self, op: Callable[[T_co], Result[U, E]]) -> Result[U, E]:
    """
    Chains another `Result`-returning operation onto the contained `Ok` value.

    Args:
        op (Callable[[T_co], Result[U, E]]): Continuation function returning a `Result`.

    Returns:
        Result[U, E]: The result of calling `op(self.value)`.
    """
    return op(self.value)


@dataclass(frozen=True, slots=True)
class Err[E_co]:
  """
  Represents a failed computation containing a typed error `E_co`.

  Attributes:
      error (E_co): The wrapped error payload.
  """

  error: E_co

  def is_ok(self) -> bool:
    """
    Returns False indicating this Result is not an `Ok` variant.

    Returns:
        bool: Always False for `Err`.
    """
    return False

  def is_err(self) -> bool:
    """
    Returns True indicating this Result is an `Err` variant.

    Returns:
        bool: Always True for `Err`.
    """
    return True

  def unwrap_or(self, default: T) -> T:
    """
    Returns the provided fallback `default` value since this is an `Err`.

    Args:
        default (T): Fallback value to return.

    Returns:
        T: The `default` argument.
    """
    return default

  def map(self, _op: Callable[[Never], U]) -> Err[E_co]:
    """
    Leaves the `Err` value untouched when mapping over the success type.

    Args:
        _op (Callable[[Never], U]): Success transformation function (unused for `Err`).

    Returns:
        Err[E_co]: `Err(self.error)`.
    """
    return Err(self.error)

  def map_err(self, op: Callable[[E_co], F]) -> Err[F]:
    """
    Maps a `Result[T, E_co]` to `Result[T, F]` by applying `op` to the contained `Err` value.

    Args:
        op (Callable[[E_co], F]): Transformation function applied to `self.error`.

    Returns:
        Err[F]: New `Err` wrapping `op(self.error)`.
    """
    return Err(op(self.error))

  def and_then(self, _op: Callable[[Never], Result[U, F]]) -> Err[E_co]:
    """
    Short-circuits a chained operation, propagating the existing `Err`.

    Args:
        _op (Callable[[Never], Result[U, F]]): Continuation function (unused for `Err`).

    Returns:
        Err[E_co]: `Err(self.error)`.
    """
    return Err(self.error)


Result = Ok[T] | Err[E]
AppResult = Result[T, AppError]


def unwrap_or_raise_http[T](result: AppResult[T], headers: dict[str, str] | None = None) -> T:
  """
  Unwraps an `AppResult[T]` value or raises a FastAPI `HTTPException` from `AppError`.

  Args:
      result (AppResult[T]): Domain result to unwrap.
      headers (dict[str, str] | None): Optional HTTP response headers to attach on error.

  Returns:
      T: The unwrapped success value when `result` is `Ok[T]`.

  Raises:
      HTTPException: When `result` is `Err[AppError]`, using `status_code` and `message`.
  """
  if isinstance(result, Err):
    raise HTTPException(
      status_code=result.error.status_code,
      detail=result.error.message,
      headers=headers,
    )
  return result.value
