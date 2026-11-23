"""Type stubs for `mpax.utils`."""

from enum import IntEnum

class TerminationStatus(IntEnum):
  """Enumeration of MPAX solver termination statuses."""

  UNSPECIFIED = 0
  OPTIMAL = 1
  PRIMAL_INFEASIBLE = 2
  DUAL_INFEASIBLE = 3
  INFEASIBLE_OR_UNBOUNDED = 4
  ITERATION_LIMIT = 5
  TIME_LIMIT = 6
  NUMERICAL_ERROR = 7

__all__ = ["TerminationStatus"]
