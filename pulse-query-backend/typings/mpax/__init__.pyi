"""Type stubs for `mpax` (Mathematical Programming in JAX)."""

import jax
from mpax.utils import TerminationStatus as TerminationStatus

class LinearProgram:
  """Constructed MPAX standard-form linear programming problem."""

class SaddlePointOutput:
  """Solution and convergence metrics returned by MPAX primal-dual LP solvers."""

  @property
  def termination_status(self) -> jax.Array:
    """Integer termination status code array."""

  @property
  def relative_optimality_gap(self) -> jax.Array:
    """Relative primal-dual optimality gap scalar array."""

  @property
  def relative_primal_residual_norm(self) -> jax.Array:
    """Relative primal residual norm scalar array."""

  @property
  def primal_solution(self) -> jax.Array:
    """Solved primal decision vector array."""

  @property
  def dual_solution(self) -> jax.Array:
    """Solved dual multiplier vector array."""

def create_lp(
  c: jax.Array,
  A: jax.Array,
  b: jax.Array,
  G: jax.Array,
  h: jax.Array,
  l: jax.Array,
  u: jax.Array,
  use_preconditioner: bool = False,
) -> LinearProgram:
  """Constructs a standard-form MPAX linear program instance."""

def create_qp(
  Q: jax.Array,
  c: jax.Array,
  A: jax.Array,
  b: jax.Array,
  G: jax.Array,
  h: jax.Array,
  l: jax.Array,
  u: jax.Array,
  use_sparse_matrix: bool = True,
) -> LinearProgram:
  """Constructs a boxed MPAX quadratic or linear (`Q = 0`) program instance."""

class raPDHG:
  """Restarted Adaptive Primal-Dual Hybrid Gradient LP solver."""

  def __init__(
    self,
    eps_abs: float = 1e-4,
    eps_rel: float = 1e-4,
    eps_primal_infeasible: float = 1e-8,
    eps_dual_infeasible: float = 1e-8,
    iteration_limit: int = 100000,
    verbose: bool = False,
  ) -> None:
    """Initializes `raPDHG` with convergence tolerances and iteration limit."""

  def optimize(self, lp: LinearProgram) -> SaddlePointOutput:
    """Solves `lp` and returns a `SaddlePointOutput`."""

class r2HPDHG(raPDHG):
  """Reflected Restarted Halpern Primal-Dual Hybrid Gradient LP solver."""

__all__ = ["LinearProgram", "SaddlePointOutput", "TerminationStatus", "create_lp", "create_qp", "r2HPDHG", "raPDHG"]
