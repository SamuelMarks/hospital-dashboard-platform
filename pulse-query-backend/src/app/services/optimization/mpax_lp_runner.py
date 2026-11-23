"""
Shared JAX + MPAX Linear Programming Solver Wrapper (`mpax_lp_runner.py`).

Centralizes construction, convergence verification, and mathematical feasibility validation
of JAX/MPAX restarted adaptive primal-dual hybrid gradient (`raPDHG`) linear programming
models (`create_lp`) alongside a bounded, thread-safe LRU solution cache
(`ResultCacheService[OptimizationSolutionPayload]`) shared across Use Case 1, Use Case 2,
and Use Case 3 hospital operations solvers.
"""

from __future__ import annotations

from dataclasses import dataclass
from typing import Literal, Protocol, TYPE_CHECKING

import jax
import jax.numpy as jnp
from mpax import create_qp, raPDHG
from mpax.utils import TerminationStatus

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.services.cache_service import ResultCacheService

if TYPE_CHECKING:
  from collections.abc import Sequence

  from mpax import LinearProgram

  from app.schemas.optimization import OptimizationSolutionPayload


class MpaxSaddlePointOutputProtocol(Protocol):
  """Structural protocol describing the fields returned by MPAX `raPDHG.optimize`."""

  @property
  def termination_status(self) -> jax.Array:
    """
    MPAX integer termination status array.

    Returns:
        jax.Array: Scalar integer termination status.
    """
    ...

  @property
  def relative_optimality_gap(self) -> jax.Array:
    """
    Relative primal-dual optimality gap scalar array.

    Returns:
        jax.Array: Relative optimality gap.
    """
    ...

  @property
  def relative_primal_residual_norm(self) -> jax.Array:
    """
    Relative primal residual norm scalar array.

    Returns:
        jax.Array: Relative primal residual norm.
    """
    ...

  @property
  def primal_solution(self) -> jax.Array:
    """
    Solved primal decision vector array.

    Returns:
        jax.Array: Primal solution vector.
    """
    ...


type MpaxLinearProgramProtocol = LinearProgram


class MpaxOptimizerProtocol(Protocol):
  """Structural protocol for an MPAX linear programming optimizer."""

  def optimize(self, lp: MpaxLinearProgramProtocol) -> MpaxSaddlePointOutputProtocol:
    """
    Solves a constructed MPAX linear program.

    Args:
        lp (MpaxLinearProgramProtocol): MPAX linear programming problem instance.

    Returns:
        MpaxSaddlePointOutputProtocol: Solved saddle-point output record.
    """
    ...


class _JaxConfigProtocol(Protocol):
  """Structural protocol for `jax.config` supporting typed boolean flag updates."""

  def update(self, name: str, val: bool) -> None:
    """
    Updates a JAX global configuration option.

    Args:
        name (str): Configuration flag name.
        val (bool): Desired boolean setting.
    """
    ...


def _enable_jax_float64() -> None:
  """Enables IEEE-754 double precision (`float64`) in JAX so MPAX `raPDHG` accumulators avoid `float32` underflow."""
  cfg: _JaxConfigProtocol = jax.config
  cfg.update("jax_enable_x64", True)


_enable_jax_float64()


def create_lp(
  c: jax.Array,
  a_mat: jax.Array,
  b: jax.Array,
  g_mat: jax.Array,
  h: jax.Array,
  l_vec: jax.Array,
  u_vec: jax.Array,
) -> MpaxLinearProgramProtocol:
  """
  Constructs a zero-initialized dense MPAX linear program (`Q = 0`, `is_lp = True`)

  avoiding `jax.experimental.sparse.BCOO`/`BCSR` and `jnp.empty` uninitialized buffer NaNs on CPU.

  Args:
      c (jax.Array): Linear objective cost vector of shape `(N,)`.
      a_mat (jax.Array): Equality constraint matrix of shape `(M_eq, N)`.
      b (jax.Array): Equality RHS vector of shape `(M_eq,)`.
      g_mat (jax.Array): Inequality constraint matrix of shape `(M_ineq, N)`.
      h (jax.Array): Inequality RHS vector of shape `(M_ineq,)`.
      l_vec (jax.Array): Variable lower-bound vector of shape `(N,)`.
      u_vec (jax.Array): Variable upper-bound vector of shape `(N,)`.

  Returns:
      MpaxLinearProgramProtocol: Zero-initialized dense MPAX linear program instance.
  """
  zero_q = jnp.zeros((c.shape[0], c.shape[0]), dtype=c.dtype)
  return create_qp(zero_q, c, a_mat, b, g_mat, h, l_vec, u_vec, use_sparse_matrix=False)


def _create_default_mpax_solver() -> MpaxOptimizerProtocol:
  """
  Creates a fresh stateless `raPDHG` linear programming solver with tight convergence tolerances.

  Returns:
      MpaxOptimizerProtocol: Configured MPAX restarted adaptive primal-dual hybrid gradient solver.
  """
  solver: MpaxOptimizerProtocol = raPDHG(
    eps_abs=1e-4,
    eps_rel=1e-4,
    iteration_limit=5000,
    verbose=False,
  )
  return solver


optimization_solution_cache: ResultCacheService[OptimizationSolutionPayload] = ResultCacheService()


@dataclass(frozen=True, slots=True)
class MpaxLpSolution:
  r"""
  Verified primal solution and convergence diagnostics from MPAX `r2HPDHG`.

  Attributes:
      primal (list[float]): Box-projected primal decision vector verified against $Ax = b$ and $Gx \ge h$.
      objective_value (float): Rounded objective value $c^T x$.
      solver_status (Literal["OPTIMAL", "FEASIBLE"]): Verified solver convergence status.
      optimality_gap_pct (float): Relative primal-dual optimality gap in percent.
      primal_residual_norm (float): Maximum constraint residual norm after bound projection.
  """

  primal: list[float]
  objective_value: float
  solver_status: Literal["OPTIMAL", "FEASIBLE"]
  optimality_gap_pct: float
  primal_residual_norm: float


def _classify_termination_status(
  term_code: int,
  rel_opt_gap: float,
  rel_primal_res: float,
) -> AppResult[Literal["OPTIMAL", "FEASIBLE"]]:
  """
  Maps MPAX `TerminationStatus` codes and relative residuals into an `AppResult` convergence status.

  Args:
      term_code (int): Integer `TerminationStatus` code returned by MPAX `r2HPDHG`.
      rel_opt_gap (float): Relative primal-dual optimality gap reported by MPAX.
      rel_primal_res (float): Relative primal residual norm reported by MPAX.

  Returns:
      AppResult[Literal["OPTIMAL", "FEASIBLE"]]: `Ok("OPTIMAL" | "FEASIBLE")` or typed `Err(AppError)`.
  """
  if term_code == int(TerminationStatus.OPTIMAL):
    return Ok("OPTIMAL")
  if term_code == int(TerminationStatus.PRIMAL_INFEASIBLE):
    return Err(
      AppError(
        code=ErrorCode.OPTIMIZATION_INFEASIBLE,
        message="Linear program is primal infeasible under the requested clinical constraints.",
        status_code=400,
      )
    )
  if term_code == int(TerminationStatus.DUAL_INFEASIBLE):
    return Err(
      AppError(
        code=ErrorCode.OPTIMIZATION_UNBOUNDED,
        message="Linear program objective is unbounded (dual infeasible).",
        status_code=400,
      )
    )
  feasible_tol = 1e-2
  if (
    term_code in (int(TerminationStatus.ITERATION_LIMIT), int(TerminationStatus.TIME_LIMIT))
    and rel_opt_gap <= feasible_tol
    and rel_primal_res <= feasible_tol
  ):
    return Ok("FEASIBLE")
  return Err(
    AppError(
      code=ErrorCode.OPTIMIZATION_SOLVER_NOT_CONVERGED,
      message=(
        f"MPAX solver did not converge to a valid solution "
        f"(status={term_code}, rel_gap={rel_opt_gap:.4g}, rel_primal_res={rel_primal_res:.4g})."
      ),
      status_code=422,
    )
  )


def polish_integer_primal(
  primal: Sequence[float],
  integer_indices: Sequence[int],
  l_bounds: Sequence[float],
  u_bounds: Sequence[float],
  a_jnp: jax.Array,
  b_orig: jax.Array,
  g_jnp: jax.Array,
  h_orig: jax.Array,
  feasibility_tol: float,
) -> list[float]:
  r"""
  Deterministically rounds requested `integer_indices` to nearest feasible integers when linear

  equality and inequality residuals remain within `feasibility_tol`.

  Args:
      primal (Sequence[float]): Continuous box-projected primal solution vector.
      integer_indices (Sequence[int]): Variable indices requiring discrete integer polishing.
      l_bounds (Sequence[float]): Variable lower bounds.
      u_bounds (Sequence[float]): Variable upper bounds.
      a_jnp (jax.Array): Equality matrix $A$.
      b_orig (jax.Array): Equality RHS vector $b$.
      g_jnp (jax.Array): Inequality matrix $G$ ($Gx \ge h$).
      h_orig (jax.Array): Inequality RHS vector $h$.
      feasibility_tol (float): Maximum admissible constraint residual.

  Returns:
      list[float]: Integer-polished primal vector (falls back per coordinate if rounding violates constraints).
  """
  polished = list(primal)
  with jax.enable_x64(True):
    for idx in integer_indices:
      candidate = list(polished)
      candidate[idx] = min(max(float(round(polished[idx])), float(l_bounds[idx])), float(u_bounds[idx]))
      x_cand = jnp.asarray(candidate, dtype=jnp.float64)
      eq_v = float(jnp.max(jnp.abs((a_jnp @ x_cand) - b_orig))) if b_orig.shape[0] > 0 else 0.0
      in_v = float(jnp.max(jnp.maximum(0.0, h_orig - (g_jnp @ x_cand)))) if h_orig.shape[0] > 0 else 0.0
      if max(eq_v, in_v) <= feasibility_tol:
        polished = candidate
  return polished


def solve_mpax_linear_program_result(
  cost_list: Sequence[float],
  a_rows: Sequence[Sequence[float]],
  b_vals: Sequence[float],
  g_rows: Sequence[Sequence[float]],
  h_vals: Sequence[float],
  l_bounds: Sequence[float],
  u_bounds: Sequence[float],
  solver: MpaxOptimizerProtocol | None = None,
  integer_indices: Sequence[int] = (),
) -> AppResult[MpaxLpSolution]:
  r"""
  Builds, solves, and mathematically verifies a standard-form MPAX linear program using `r2HPDHG`.

  Verifies `TerminationStatus`, projects minor floating-point noise onto `[l_bounds, u_bounds]`,
  optionally polishes discrete `integer_indices`, and checks explicit $Ax = b$ and $Gx \ge h$
  residuals before returning `Ok(MpaxLpSolution)`.

  Args:
      cost_list (Sequence[float]): Objective cost coefficients $c$.
      a_rows (Sequence[Sequence[float]]): Equality constraint matrix $A$.
      b_vals (Sequence[float]): Equality right-hand-side vector $b$.
      g_rows (Sequence[Sequence[float]]): Inequality constraint matrix $G$ ($Gx \ge h$).
      h_vals (Sequence[float]): Inequality right-hand-side vector $h$.
      l_bounds (Sequence[float]): Variable lower bounds $l$.
      u_bounds (Sequence[float]): Variable upper bounds $u$.
      solver (MpaxOptimizerProtocol | None): Optional custom MPAX solver instance (defaults to `_create_default_mpax_solver()`).
      integer_indices (Sequence[int]): Optional variable indices for discrete integer coordinate polishing.

  Returns:
      AppResult[MpaxLpSolution]: Verified `Ok(MpaxLpSolution)` or `Err(AppError)` on infeasibility/non-convergence.
  """
  _enable_jax_float64()
  with jax.enable_x64(True):
    active_solver = solver if solver is not None else _create_default_mpax_solver()
    rhs_scale = max(
      max((abs(float(v)) for v in b_vals), default=0.0),
      max((abs(float(v)) for v in h_vals), default=0.0),
      1.0,
    )
    cost_scale = max(max((abs(float(v)) for v in cost_list), default=0.0), 1.0)

    c_orig = jnp.asarray(cost_list, dtype=jnp.float64)
    a_jnp = jnp.asarray(a_rows, dtype=jnp.float64)
    b_orig = jnp.asarray(b_vals, dtype=jnp.float64)
    g_jnp = jnp.asarray(g_rows, dtype=jnp.float64)
    h_orig = jnp.asarray(h_vals, dtype=jnp.float64)
    l_scaled = jnp.asarray([float(v) / rhs_scale for v in l_bounds], dtype=jnp.float64)
    u_scaled = jnp.asarray([float(v) / rhs_scale for v in u_bounds], dtype=jnp.float64)

    lp = create_lp(
      c_orig / cost_scale,
      a_jnp,
      b_orig / rhs_scale,
      g_jnp,
      h_orig / rhs_scale,
      l_scaled,
      u_scaled,
    )
    result = active_solver.optimize(lp)

    status_res = _classify_termination_status(
      term_code=int(result.termination_status),
      rel_opt_gap=float(result.relative_optimality_gap),
      rel_primal_res=float(result.relative_primal_residual_norm),
    )
    if isinstance(status_res, Err):
      return status_res

    raw_primal = [float(v) * rhs_scale for v in result.primal_solution.tolist()]
    primal = [min(max(val, float(lo)), float(hi)) for val, lo, hi in zip(raw_primal, l_bounds, u_bounds, strict=True)]
    feasibility_tol = max(1e-2, 2e-3 * rhs_scale)
    if integer_indices:
      primal = polish_integer_primal(
        primal, integer_indices, l_bounds, u_bounds, a_jnp, b_orig, g_jnp, h_orig, feasibility_tol
      )
    x_jnp = jnp.asarray(primal, dtype=jnp.float64)

    eq_res = float(jnp.max(jnp.abs((a_jnp @ x_jnp) - b_orig))) if len(b_vals) > 0 else 0.0
    ineq_res = float(jnp.max(jnp.maximum(0.0, h_orig - (g_jnp @ x_jnp)))) if len(h_vals) > 0 else 0.0
    max_viol = max(eq_res, ineq_res)
    if max_viol > feasibility_tol:
      return Err(
        AppError(
          code=ErrorCode.OPTIMIZATION_INFEASIBLE,
          message=(
            f"Solved primal vector violates linear constraints after bound projection "
            f"(max_violation={max_viol:.4f} > tol={feasibility_tol:.4f})."
          ),
          status_code=400,
        )
      )

    obj_val = round(float(jnp.dot(c_orig, x_jnp)), 2)
    gap_pct = round(max(0.0, float(result.relative_optimality_gap) * 100.0), 4)
  return Ok(
    MpaxLpSolution(
      primal=primal,
      objective_value=obj_val,
      solver_status=status_res.value,
      optimality_gap_pct=gap_pct,
      primal_residual_norm=round(max_viol, 6),
    )
  )


__all__ = [
  "MpaxLpSolution",
  "optimization_solution_cache",
  "polish_integer_primal",
  "solve_mpax_linear_program_result",
]
