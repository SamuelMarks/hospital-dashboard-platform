"""
Federated Differential Privacy (`FedAvg` + Gaussian DP) and custom non-PHI census calibration schemas.

Defines multi-institutional federated aggregation payloads, custom hospital CSV/JSON
upload schemas, and Google Cloud TFRC TPU operational footprint estimates.
"""

from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.schemas.optimization.constraints import InstitutionProfileSchema
from app.schemas.optimization.solutions import OptimizationSolutionPayload


class FederatedNodeContributionSchema(BaseModel):
  """
  Non-PHI parameter contribution summary from a single partner hospital federated node.

  Attributes:
      institution_id (str): Partner hospital identifier.
      short_name (str): Concise hospital display name.
      licensed_beds (int): Total licensed inpatient beds weighting the federated average.
      sample_weight (float): Normalized aggregation weight in `(0, 1]`.
      clipped_l2_norm (float): L2 norm of local LOS/seasonal prior vector after DP clipping.
  """

  model_config = ConfigDict(extra="forbid")

  institution_id: str = Field(..., description="Partner hospital identifier.")
  short_name: str = Field(..., description="Concise hospital display name.")
  licensed_beds: int = Field(..., description="Total licensed inpatient beds weighting the federated average.")
  sample_weight: float = Field(..., description="Normalized aggregation weight in (0, 1].")
  clipped_l2_norm: float = Field(..., description="L2 norm of local LOS/seasonal prior vector after DP clipping.")


class FederatedAggregationRequest(BaseModel):
  """
  Request payload for running a privacy-preserving Federated Learning + Differential Privacy round.

  Attributes:
      institution_ids (list[str]): Participating partner hospital IDs (defaults to all enabled nodes when empty).
      dp_epsilon (float): Differential privacy budget epsilon (> 0).
      dp_delta (float): Differential privacy failure probability delta in `(0, 1)`.
      clip_norm (float): Maximum L2 sensitivity norm applied to each institution's local prior vector.
  """

  model_config = ConfigDict(extra="forbid")

  institution_ids: list[str] = Field(
    default_factory=list,
    description="Participating partner hospital IDs (defaults to all enabled nodes when empty).",
  )
  dp_epsilon: float = Field(
    default=2.0,
    gt=0.0,
    le=50.0,
    description="Differential privacy budget epsilon (> 0).",
  )
  dp_delta: float = Field(
    default=1e-5,
    gt=0.0,
    lt=1.0,
    description="Differential privacy failure probability delta in (0, 1).",
  )
  clip_norm: float = Field(
    default=8.0,
    gt=0.0,
    le=100.0,
    description="Maximum L2 sensitivity norm applied to each institution's local prior vector.",
  )


class FederatedAggregationResponse(BaseModel):
  """
  Result of privacy-preserving multi-institutional Federated Averaging (`FedAvg` + Gaussian DP).

  Attributes:
      participating_institutions (list[str]): Partner hospital IDs included in the aggregation round.
      total_hospital_beds_covered (int): Sum of licensed inpatient beds across participating institutions.
      dp_epsilon (float): Applied Differential Privacy epsilon budget.
      dp_delta (float): Applied Differential Privacy delta bound.
      noise_sigma (float): Calibrated Gaussian mechanism standard deviation applied to aggregated priors.
      aggregated_los_priors_days (list[float]): Privacy-preserving consensus post-op/inpatient LOS priors (days).
      aggregated_seasonal_multipliers (list[float]): Consensus Winter/Spring-Fall/Summer seasonal multipliers.
      zero_phi_verified (bool): Guaranteed True because only aggregate operational priors are exchanged.
      node_contributions (list[FederatedNodeContributionSchema]): Per-institution weight and norm diagnostics.
  """

  model_config = ConfigDict(extra="forbid")

  participating_institutions: list[str] = Field(
    ...,
    description="Partner hospital IDs included in the aggregation round.",
  )
  total_hospital_beds_covered: int = Field(
    ...,
    description="Sum of licensed inpatient beds across participating institutions.",
  )
  dp_epsilon: float = Field(..., description="Applied Differential Privacy epsilon budget.")
  dp_delta: float = Field(..., description="Applied Differential Privacy delta bound.")
  noise_sigma: float = Field(
    ...,
    description="Calibrated Gaussian mechanism standard deviation applied to aggregated priors.",
  )
  aggregated_los_priors_days: list[float] = Field(
    ...,
    description="Privacy-preserving consensus post-op/inpatient LOS priors in days.",
  )
  aggregated_seasonal_multipliers: list[float] = Field(
    ...,
    description="Consensus Winter/Spring-Fall/Summer seasonal demand multipliers.",
  )
  zero_phi_verified: bool = Field(
    default=True,
    description="True verifying that only non-PHI aggregate operational priors were exchanged.",
  )
  node_contributions: list[FederatedNodeContributionSchema] = Field(
    ...,
    description="Per-institution aggregation weights and clipped L2 norm diagnostics.",
  )


class CustomCensusRowInput(BaseModel):
  """
  Single non-PHI unit-by-service patient-day record uploaded by hospital/clinic staff.

  Attributes:
      unit (str): Hospital unit label (e.g., `'PCU 350'`).
      service (str): Clinical service name (e.g., `'General Pediatrics'`).
      patient_days (float): Total patient days over the reporting window (>= 0).
      licensed_beds (int): Physical bed capacity of `unit` (>= 1).
      is_home_unit (bool): Whether `unit` is a designated home unit for `service`.
  """

  model_config = ConfigDict(extra="forbid")

  unit: str = Field(..., description="Hospital unit label (e.g., 'PCU 350').")
  service: str = Field(..., description="Clinical service name (e.g., 'General Pediatrics').")
  patient_days: float = Field(..., ge=0.0, description="Total patient days over the reporting window (>= 0).")
  licensed_beds: int = Field(..., ge=1, description="Physical bed capacity of the unit (>= 1).")
  is_home_unit: bool = Field(default=True, description="Whether unit is a designated home unit for service.")


class CustomCensusUploadRequest(BaseModel):
  """
  Request payload allowing non-technical hospital/clinic staff to upload non-PHI census CSV or JSON rows,

  calibrate operational parameters, and immediately solve a Use Case 1 MPAX bed reassignment.

  Attributes:
      hospital_name (str): Display name for the custom hospital/clinic dataset.
      csv_text (str | None): Optional CSV text with headers `unit,service,patient_days,licensed_beds,is_home_unit`.
      rows (list[CustomCensusRowInput]): Optional structured census rows (used when `csv_text` is omitted).
      prompt (str | None): Optional natural-language constraint prompt applied to the custom census solve.
  """

  model_config = ConfigDict(extra="forbid")

  hospital_name: str = Field(
    default="Custom Partner Hospital",
    description="Display name for the custom hospital or clinic dataset.",
  )
  csv_text: str | None = Field(
    default=None,
    description="Optional CSV text with headers unit,service,patient_days,licensed_beds,is_home_unit.",
  )
  rows: list[CustomCensusRowInput] = Field(
    default_factory=list,
    description="Optional structured census rows used when csv_text is omitted.",
  )
  prompt: str | None = Field(
    default=None,
    description="Optional natural-language constraint prompt applied to the custom census solve.",
  )


class TpuOperationalCostEstimate(BaseModel):
  """
  Annual operational data footprint and Google Cloud TFRC TPU spot-cost estimate

  implementing the Cost formula in `MPAX_PROJECT_PLAN_ADDENDUM.md`.

  Attributes:
      licensed_beds (int): Total licensed inpatient beds.
      annual_discrete_data_points (int): `licensed_beds * 365 * 10` discrete operational data points per year.
      under_three_million_points_target (bool): True when `< 3,000,000` discrete points/yr (e.g., ~700-bed SHC = 2.555M).
      estimated_tfrc_spot_hours_per_year (float): Estimated annual TPU spot compute hours for MPAX + LoRA refreshes.
      estimated_annual_gcp_storage_compute_usd (float): Estimated annual cloud compute/storage cost in USD.
  """

  model_config = ConfigDict(extra="forbid")

  licensed_beds: int = Field(..., description="Total licensed inpatient beds.")
  annual_discrete_data_points: int = Field(
    ...,
    description="Annual discrete operational data points (licensed_beds * 365 * 10).",
  )
  under_three_million_points_target: bool = Field(
    ...,
    description="True when annual discrete points remain under 3,000,000.",
  )
  estimated_tfrc_spot_hours_per_year: float = Field(
    ...,
    description="Estimated annual TPU spot compute hours for MPAX and LoRA refreshes.",
  )
  estimated_annual_gcp_storage_compute_usd: float = Field(
    ...,
    description="Estimated annual GCP storage and TPU compute cost in USD.",
  )


class CustomCensusCalibrationResponse(BaseModel):
  """
  Response returned after screening, calibrating, and solving a custom non-PHI hospital census upload.

  Attributes:
      hospital_name (str): Calibrated hospital name.
      zero_phi_screen_passed (bool): Guaranteed True when PHI column/pattern screening succeeds.
      derived_profile (InstitutionProfileSchema): Derived non-PHI hospital institution profile.
      lora_adapter_norm (float): Frobenius norm of the JAX LoRA calibration update computed on local priors.
      footprint_estimate (TpuOperationalCostEstimate): Annual discrete data-point and TPU spot-cost summary.
      solution (OptimizationSolutionPayload): Solved JAX/MPAX service-unit bed allocation on the custom dataset.
  """

  model_config = ConfigDict(extra="forbid")

  hospital_name: str = Field(..., description="Calibrated hospital display name.")
  zero_phi_screen_passed: bool = Field(
    default=True,
    description="True confirming automated non-PHI column and pattern screening succeeded.",
  )
  derived_profile: InstitutionProfileSchema = Field(
    ...,
    description="Derived non-PHI hospital institution profile.",
  )
  lora_adapter_norm: float = Field(
    ...,
    description="Frobenius norm of the JAX LoRA calibration update computed on local priors.",
  )
  footprint_estimate: TpuOperationalCostEstimate = Field(
    ...,
    description="Annual discrete data-point and TPU spot-cost summary.",
  )
  solution: OptimizationSolutionPayload = Field(
    ...,
    description="Solved JAX/MPAX service-unit bed allocation on the custom dataset.",
  )
