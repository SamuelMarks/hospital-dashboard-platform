"""
Optimization use-case types, partner hospital metadata, and constraint schemas.

Defines `OptimizationUseCase`, `QuickActionType`, institutional operational baseline
profiles, LLM/LiteRT compendium metadata, and typed constraints across Use Cases 1-3.
"""

from __future__ import annotations

from enum import StrEnum
from typing import Literal, NewType, TYPE_CHECKING

from pydantic import BaseModel, ConfigDict, Field

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok

if TYPE_CHECKING:
  from app.schemas.json_types import JsonObject


class InstitutionId(StrEnum):
  """
  Partner hospital institution identifiers modeled across Use Cases 1-3.

  Attributes:
      STANFORD_CHILDRENS (str): Stanford Medicine Children's Health (Lucile Packard Children's Hospital).
      STANFORD_HEALTH_CARE (str): Stanford Health Care (Adult Hospital).
      CHOP (str): The Children's Hospital of Philadelphia.
      CHILDRENS_MERCY_KC (str): Children's Mercy Kansas City.
      RADY_CHILDRENS_UCSD (str): Rady Children's Health (UCSD).
      UCSD_HEALTH (str): UCSD Health (Adult Hospital).
      MGH (str): Massachusetts General Hospital.
  """

  STANFORD_CHILDRENS = "stanford_childrens"
  STANFORD_HEALTH_CARE = "stanford_health_care"
  CHOP = "chop"
  CHILDRENS_MERCY_KC = "childrens_mercy_kc"
  RADY_CHILDRENS_UCSD = "rady_childrens_ucsd"
  UCSD_HEALTH = "ucsd_health"
  MGH = "mgh"


class CompendiumModelId(StrEnum):
  """
  Canonical LLM and LiteRT on-device model identifiers in the Optimization Model Compendium.

  Attributes:
      GEMINI_2_5_PRO (str): Gemini 2.5 Pro cloud reasoning agent.
      MEDGEMMA_27B_TEXT_IT (str): MedGemma 27B JAX/TPU clinical optimization model.
      VAULTGEMMA_9B (str): VaultGemma 9B differentially private healthcare LLM.
      GEMMA4_26B (str): Gemma 4 26B JAX/MaxText TPU fine-tuned model.
      DEEPSEEK_R1 (str): DeepSeek R1 mathematical reasoning comparator.
      LLAMA_3_3_70B (str): Llama 3.3 70B open-source comparator.
      LITERT_MEDGEMMA_4B_INT4 (str): LiteRT MedGemma 4B INT4 on-device artifact.
  """

  GEMINI_2_5_PRO = "gemini-2.5-pro"
  MEDGEMMA_27B_TEXT_IT = "medgemma-27b-text-it"
  VAULTGEMMA_9B = "vaultgemma-9b"
  GEMMA4_26B = "gemma4:26b"
  DEEPSEEK_R1 = "deepseek-r1"
  LLAMA_3_3_70B = "llama-3.3-70b"
  LITERT_MEDGEMMA_4B_INT4 = "litert-medgemma-4b-int4"


ModelId = NewType("ModelId", str)


def parse_institution_id_result(raw_institution_id: str) -> AppResult[InstitutionId]:
  """
  Validates a raw string into a strongly typed `InstitutionId` enum value.

  Args:
      raw_institution_id (str): Candidate institution identifier string.

  Returns:
      AppResult[InstitutionId]: `Ok(InstitutionId)` when valid, else `Err(AppError)`.
  """
  cleaned = raw_institution_id.strip().lower()
  for member in InstitutionId:
    if member.value == cleaned:
      return Ok(member)
  valid_ids = ", ".join(m.value for m in InstitutionId)
  return Err(
    AppError(
      code=ErrorCode.INSTITUTION_PROFILE_NOT_FOUND,
      message=f"Institution profile '{raw_institution_id}' not found. Available: {valid_ids}",
      status_code=404,
    )
  )


def to_model_id(raw_model_id: str) -> ModelId:
  """
  Normalizes a non-empty model identifier string into a branded `ModelId`.

  Args:
      raw_model_id (str): Raw model identifier string.

  Returns:
      ModelId: Branded `ModelId` instance (defaulting to `CompendiumModelId.GEMINI_2_5_PRO` when blank).
  """
  cleaned = raw_model_id.strip()
  return ModelId(cleaned if cleaned else CompendiumModelId.GEMINI_2_5_PRO.value)


type OptimizationUseCase = Literal[
  "service_unit",
  "surgical_scheduling",
  "staffing_optimization",
]

type QuickActionType = Literal[
  "patient_days_by_unit",
  "patient_days_by_service",
  "combined_analysis",
  "summary_statistics",
  "optimize_service_units",
  "smooth_surgical_schedule",
  "optimize_nurse_staffing",
]

VALID_USE_CASES: tuple[OptimizationUseCase, ...] = (
  "service_unit",
  "surgical_scheduling",
  "staffing_optimization",
)

VALID_QUICK_ACTIONS: tuple[QuickActionType, ...] = (
  "patient_days_by_unit",
  "patient_days_by_service",
  "combined_analysis",
  "summary_statistics",
  "optimize_service_units",
  "smooth_surgical_schedule",
  "optimize_nurse_staffing",
)


def validate_use_case_result(raw_use_case: str) -> AppResult[OptimizationUseCase]:
  """
  Validates a raw string against `OptimizationUseCase`, returning an explicit `AppResult`.

  Args:
      raw_use_case (str): Candidate optimization use case string.

  Returns:
      AppResult[OptimizationUseCase]: `Ok(use_case)` if valid, else `Err(AppError)`.
  """
  cleaned = raw_use_case.strip()
  for uc in VALID_USE_CASES:
    if cleaned == uc:
      return Ok(uc)
  return Err(
    AppError(
      code=ErrorCode.OPTIMIZATION_USE_CASE_INVALID,
      message=f"Unsupported optimization use case '{raw_use_case}'. Valid: {', '.join(VALID_USE_CASES)}",
      status_code=400,
    )
  )


def validate_quick_action_result(raw_action: str) -> AppResult[QuickActionType]:
  """
  Validates a raw string against `QuickActionType`, returning an explicit `AppResult`.

  Args:
      raw_action (str): Candidate quick action identifier.

  Returns:
      AppResult[QuickActionType]: `Ok(action)` if valid, else `Err(AppError)`.
  """
  cleaned = raw_action.strip()
  for act in VALID_QUICK_ACTIONS:
    if cleaned == act:
      return Ok(act)
  return Err(
    AppError(
      code=ErrorCode.VALIDATION_ERROR,
      message=f"Unsupported quick action '{raw_action}'. Valid: {', '.join(VALID_QUICK_ACTIONS)}",
      status_code=400,
    )
  )


class InstitutionProfileSchema(BaseModel):
  """
  Describes a partner hospital institution profile and its non-PHI operational baseline parameters.

  Attributes:
      institution_id (str): Canonical identifier (e.g., `'stanford_childrens'`).
      name (str): Full hospital name.
      short_name (str): Concise display name.
      hospital_type (Literal["pediatric", "adult"]): Pediatric or adult academic medical center.
      total_licensed_beds (int): Total licensed inpatient beds across modeled units.
      unit_capacities (dict[str, int]): Default bed capacity per clinical unit.
      clinical_services (list[str]): Modeled clinical services.
      home_unit_map (dict[str, list[str]]): Specialized home units for each clinical service.
      surgical_programs (list[str]): Supported surgical scheduling algorithms (e.g., `['BEDS', 'POINTS']`).
      federated_node_enabled (bool): Whether privacy-preserving federated parameter sharing is active.
  """

  model_config = ConfigDict(extra="forbid")

  institution_id: str = Field(..., description="Canonical partner hospital identifier (e.g., 'stanford_childrens').")
  name: str = Field(..., description="Full official hospital name.")
  short_name: str = Field(..., description="Concise UI display name for the hospital.")
  hospital_type: Literal["pediatric", "adult"] = Field(
    ...,
    description="Pediatric or adult academic medical center classification.",
  )
  total_licensed_beds: int = Field(..., description="Total licensed inpatient beds across modeled units.")
  unit_capacities: dict[str, int] = Field(..., description="Default physical bed capacity per clinical unit.")
  clinical_services: list[str] = Field(..., description="Modeled inpatient clinical services.")
  home_unit_map: dict[str, list[str]] = Field(
    ...,
    description="Designated specialized home units for each clinical service.",
  )
  surgical_programs: list[str] = Field(
    ...,
    description="Supported surgical scheduling programs (e.g., ['BEDS', 'POINTS']).",
  )
  federated_node_enabled: bool = Field(
    default=True,
    description="Whether privacy-preserving federated parameter sharing is active.",
  )


class ModelCompendiumEntrySchema(BaseModel):
  """
  Metadata for an LLM or On-Device ML (LiteRT) model in the optimization compendium.

  Attributes:
      model_id (str): Canonical model identifier (e.g., `'gemini-2.5-pro'`, `'medgemma-27b-text-it'`).
      display_name (str): Human-readable model name.
      family (Literal["gemini", "gemma", "medgemma", "vaultgemma", "deepseek", "llama", "litert_odml"]): Model family.
      deployment_target (Literal["gcp_cloud", "tpu_fine_tuned", "local_ollama", "litert_on_device"]): Execution runtime.
      is_fine_tuned (bool): True when fine-tuned or calibrated in JAX/MaxText on hospital optimization corpora.
      supports_differential_privacy (bool): True for privacy-hardened models such as VaultGemma.
      supports_hot_loading (bool): True if hot-loadable via LiteRT on Android/Chrome.
  """

  model_config = ConfigDict(extra="forbid")

  model_id: str = Field(..., description="Canonical model identifier (e.g., 'gemini-2.5-pro').")
  display_name: str = Field(..., description="Human-readable model name.")
  family: Literal["gemini", "gemma", "medgemma", "vaultgemma", "deepseek", "llama", "litert_odml"] = Field(
    ...,
    description="Foundation model family classification.",
  )
  deployment_target: Literal["gcp_cloud", "tpu_fine_tuned", "local_ollama", "litert_on_device"] = Field(
    ...,
    description="Execution runtime target.",
  )
  is_fine_tuned: bool = Field(
    default=False,
    description="True when fine-tuned or calibrated in JAX/MaxText on hospital optimization corpora.",
  )
  supports_differential_privacy: bool = Field(
    default=False,
    description="True for differentially private models such as VaultGemma.",
  )
  supports_hot_loading: bool = Field(
    default=False,
    description="True if hot-loadable via LiteRT on Android and Chrome.",
  )


class QuickActionDefinitionSchema(BaseModel):
  """
  Metadata describing a one-click Quick Action button in the Hospital Optimization Workspace.

  Attributes:
      action_id (QuickActionType): Canonical Quick Action identifier.
      label (str): Display label shown on the Quick Action chip.
      icon (str): Icon identifier or emoji badge matching the alpha bed-use tool.
      description (str): Explanation of the analysis or optimization performed.
      use_case (OptimizationUseCase): Associated clinical optimization use case.
      default_prompt (str): Default natural-language prompt associated with this action.
  """

  model_config = ConfigDict(extra="forbid")

  action_id: QuickActionType = Field(..., description="Canonical Quick Action identifier.")
  label: str = Field(..., description="Localized display label shown on the Quick Action button.")
  icon: str = Field(..., description="Material icon identifier associated with the Quick Action.")
  description: str = Field(..., description="Localized explanation of the analysis or optimization performed.")
  use_case: OptimizationUseCase = Field(..., description="Associated clinical optimization use case.")
  default_prompt: str = Field(..., description="Default natural-language prompt executed by this action.")


class ServiceUnitConstraint(BaseModel):
  """
  Mathematical constraint for Use Case 1 (Service-Unit Assignments & Bed-Use Optimization).

  Attributes:
      constraint_type (Literal["lock_service_to_unit", "prohibit_service_on_unit", "unit_capacity_delta", "unit_capacity_override", "min_service_beds", "max_service_beds"]): Type of rule.
      service (str | None): Target clinical service (e.g., `'General Pediatrics'`, `'Neurosurgery'`).
      unit (str | None): Target hospital unit (e.g., `'PCU 350'`, `'PCU 360'`, `'PICU'`).
      value (float): Numeric bed count, delta, or bound.
      rationale (str): Human-readable clinical rationale extracted from the leader's prompt.
  """

  model_config = ConfigDict(extra="forbid")

  constraint_type: Literal[
    "lock_service_to_unit",
    "prohibit_service_on_unit",
    "unit_capacity_delta",
    "unit_capacity_override",
    "min_service_beds",
    "max_service_beds",
  ] = Field(..., description="Use Case 1 service-unit linear constraint type.")
  service: str | None = Field(default=None, description="Target clinical service name.")
  unit: str | None = Field(default=None, description="Target hospital care unit name.")
  value: float = Field(default=0.0, description="Numeric bed count, delta, or capacity bound.")
  rationale: str = Field(default="", description="Clinical rationale extracted from the leader's prompt.")


class SurgicalScheduleConstraint(BaseModel):
  """
  Mathematical constraint for Use Case 2 (Surgical Scheduling — BEDS & POINTS).

  Attributes:
      constraint_type (Literal["max_daily_postop_admits", "lock_procedure_day", "prohibit_procedure_day", "reserve_emergency_beds", "surgeon_block_cap"]): Type of surgical rule.
      program (Literal["BEDS", "POINTS", "ALL"]): Target surgical scheduling program.
      procedure_group (str | None): Surgical procedure cohort (e.g., `'Spine Fusion'`, `'VSD Repair'`).
      recovery_unit (str | None): Target post-operative recovery unit (e.g., `'PICU'`, `'CVICU'`, `'PCU 380'`).
      day_of_week (Literal["Mon", "Tue", "Wed", "Thu", "Fri"] | None): Target operating day.
      value (float): Numeric cap or reservation count.
      rationale (str): Clinical rationale for the scheduling constraint.
  """

  model_config = ConfigDict(extra="forbid")

  constraint_type: Literal[
    "max_daily_postop_admits",
    "lock_procedure_day",
    "prohibit_procedure_day",
    "reserve_emergency_beds",
    "surgeon_block_cap",
  ] = Field(..., description="Use Case 2 surgical scheduling linear constraint type.")
  program: Literal["BEDS", "POINTS", "ALL"] = Field(
    default="ALL",
    description="Target surgical scheduling program ('BEDS', 'POINTS', or 'ALL').",
  )
  procedure_group: str | None = Field(default=None, description="Target surgical procedure cohort label.")
  recovery_unit: str | None = Field(default=None, description="Target post-operative recovery unit.")
  day_of_week: Literal["Mon", "Tue", "Wed", "Thu", "Fri"] | None = Field(
    default=None,
    description="Target weekday of surgery ('Mon'-'Fri').",
  )
  value: float = Field(default=0.0, description="Numeric cap or bed reservation count.")
  rationale: str = Field(default="", description="Clinical rationale for the surgical scheduling constraint.")


class StaffingConstraint(BaseModel):
  """
  Mathematical constraint for Use Case 3 (Physician & Nurse Scheduling Optimization).

  Attributes:
      constraint_type (Literal["max_overtime_shifts", "max_a_days", "min_nurse_to_patient_ratio", "float_pool_cap", "seasonality_surge_multiplier"]): Type of staffing rule.
      unit (str | None): Target unit or `'ALL'` for cross-unit rules.
      provider_role (Literal["RN", "MD", "NP_PA", "FLOAT_RN"]): Clinical provider category.
      value (float): Numeric ratio, shift cap, or seasonal multiplier.
      rationale (str): Clinical burnout or productivity rationale.
  """

  model_config = ConfigDict(extra="forbid")

  constraint_type: Literal[
    "max_overtime_shifts",
    "max_a_days",
    "min_nurse_to_patient_ratio",
    "float_pool_cap",
    "seasonality_surge_multiplier",
  ] = Field(..., description="Use Case 3 clinician staffing linear constraint type.")
  unit: str | None = Field(default=None, description="Target hospital unit or 'ALL' for cross-unit rules.")
  provider_role: Literal["RN", "MD", "NP_PA", "FLOAT_RN"] = Field(
    default="RN",
    description="Clinical provider category ('RN', 'MD', 'NP_PA', 'FLOAT_RN').",
  )
  value: float = Field(default=0.0, description="Numeric ratio, shift cap, or seasonal multiplier.")
  rationale: str = Field(default="", description="Clinical burnout or productivity rationale.")


class ExpectedConstraintsPayload(BaseModel):
  """
  Gold-standard extracted optimization constraint bundle across all three clinical use cases.

  Attributes:
      service_constraints (list[ServiceUnitConstraint]): Expected Use Case 1 service-unit constraints.
      surgical_constraints (list[SurgicalScheduleConstraint]): Expected Use Case 2 surgical scheduling constraints.
      staffing_constraints (list[StaffingConstraint]): Expected Use Case 3 clinician staffing constraints.
  """

  model_config = ConfigDict(extra="allow")

  service_constraints: list[ServiceUnitConstraint] = Field(
    default_factory=list,
    description="Expected Use Case 1 service-unit assignment constraints.",
  )
  surgical_constraints: list[SurgicalScheduleConstraint] = Field(
    default_factory=list,
    description="Expected Use Case 2 surgical scheduling constraints.",
  )
  staffing_constraints: list[StaffingConstraint] = Field(
    default_factory=list,
    description="Expected Use Case 3 clinician staffing constraints.",
  )

  def to_json_dict(self) -> JsonObject:
    """
    Serializes the expected constraints bundle into a `JsonObject` dictionary for F1 scoring.

    Returns:
        JsonObject: Plain JSON dictionary containing serialized constraint lists.
    """
    return self.model_dump(mode="json")


class ServiceDemandEntrySchema(BaseModel):
  """
  Typed inpatient clinical service demand entry used in optimization benchmark scenarios.

  Attributes:
      service (str): Clinical service name.
      patient_days (float): Expected patient days demanded over the planning window.
      home_unit (str | None): Optional primary home unit designated for `service`.
  """

  model_config = ConfigDict(extra="allow")

  service: str = Field(..., description="Clinical service name.")
  patient_days: float = Field(default=0.0, description="Expected patient days demanded over the planning window.")
  home_unit: str | None = Field(default=None, description="Optional primary home unit designated for the service.")
