"""
Comprehensive unit and integration tests for the LLM + JAX + MPAX Hospital Operations

Optimization Platform (`app.schemas.optimization`, `app.services.optimization`,
and `app.api.routers.optimization`).

Verifies 100% function, line, and branch coverage across:
1. Partner Institution Profiles & Federated LOS Prior Aggregation
2. JAX Discrete Event Simulation (DES) Expert Baseline Engine
3. Use Case 1: Service-Unit Assignments & Bed-Use Optimization + Census Quick Actions
4. Use Case 2: BEDS & POINTS Surgical Scheduling Optimization & Post-Op LOS Estimator
5. Use Case 3: Cross-Unit Physician & Nurse Scheduling Optimization
6. Conversational LLM Optimization Copilot, Sessions, Iterations & Qualitative User Surveys
7. FastAPI `/api/v1/optimization` HTTP Endpoints
"""

from __future__ import annotations

import uuid

import pytest

from app.api.deps import get_current_user
from app.core.result import Err, ErrorCode, Ok
from app.main import app
from app.models.user import User
from app.schemas.optimization import (
  OptimizationIterationRequest,
  QuickActionExecutionRequest,
  ServiceUnitConstraint,
  StaffingConstraint,
  SurgicalScheduleConstraint,
  validate_quick_action_result,
  validate_use_case_result,
)
from app.services.optimization import (
  aggregate_federated_los_priors,
  estimate_postop_los_distribution,
  evaluate_staffing_schedule_des,
  evaluate_surgical_schedule_des,
  execute_census_quick_action_result,
  extract_service_unit_constraints_from_prompt,
  extract_staffing_constraints_from_prompt,
  extract_surgical_constraints_from_prompt,
  get_institution_profile_result,
  list_institution_profiles,
  list_model_compendium,
  list_quick_actions,
  llm_optimization_copilot,
  solve_service_unit_assignment_result,
  solve_staffing_optimization_result,
  solve_surgical_scheduling_result,
)
from app.services.optimization.des_baseline_engine import _compute_improvement_and_attainment
from app.services.optimization.llm_optimization_copilot import parse_llm_constraints_json_result
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from sqlalchemy.ext.asyncio import AsyncSession
  from httpx import AsyncClient
  from pathlib import Path
  from collections.abc import AsyncGenerator, Sequence


@pytest.fixture
async def opt_user(db_session: AsyncSession) -> AsyncGenerator[User, None]:
  """
  Creates an authenticated hospital decision-maker user and overrides `get_current_user`.

  Args:
      db_session (AsyncSession): Active test database session.

  Yields:
      User: Persisted user record.
  """
  user = User(
    email=f"opt_leader_{uuid.uuid4()}@stanford.edu",
    hashed_password="pw",
    is_active=True,
    is_admin=False,
    role="CLINICAL_VIEWER",
  )
  db_session.add(user)
  await db_session.commit()
  await db_session.refresh(user)

  app.dependency_overrides[get_current_user] = lambda: user
  yield user
  app.dependency_overrides.pop(get_current_user, None)


def test_schema_validators_and_institution_profiles() -> None:
  """Verify `validate_use_case_result`, `validate_quick_action_result`, institution profiles, and federated averaging."""
  assert isinstance(validate_use_case_result("service_unit"), Ok)
  assert isinstance(validate_use_case_result("surgical_scheduling"), Ok)
  assert isinstance(validate_use_case_result("staffing_optimization"), Ok)
  bad_uc = validate_use_case_result("invalid_uc")
  assert isinstance(bad_uc, Err)
  assert bad_uc.error.code == ErrorCode.OPTIMIZATION_USE_CASE_INVALID

  assert isinstance(validate_quick_action_result("patient_days_by_unit"), Ok)
  bad_act = validate_quick_action_result("invalid_action")
  assert isinstance(bad_act, Err)
  assert bad_act.error.code == ErrorCode.VALIDATION_ERROR

  profiles = list_institution_profiles()
  assert len(profiles) == 7
  assert any(p.institution_id == "stanford_childrens" for p in profiles)
  assert any(p.institution_id == "mgh" for p in profiles)

  prof_ok = get_institution_profile_result("STANFORD_CHILDRENS")
  assert isinstance(prof_ok, Ok)
  prof_err = get_institution_profile_result("unknown_hospital")
  assert isinstance(prof_err, Err)
  assert prof_err.error.code == ErrorCode.INSTITUTION_PROFILE_NOT_FOUND

  models = list_model_compendium()
  assert any(m.model_id == "gemini-2.5-pro" for m in models)
  assert any(m.model_id == "medgemma-27b-text-it" for m in models)
  assert any(m.model_id == "vaultgemma-9b" and m.supports_differential_privacy for m in models)
  assert any(m.model_id == "litert-medgemma-4b-int4" and m.supports_hot_loading for m in models)

  all_qa = list_quick_actions()
  assert len(all_qa) == 7
  surg_qa = list_quick_actions("surgical_scheduling")
  assert len(surg_qa) == 5  # 4 core census + smooth_surgical_schedule

  # Federated LOS prior aggregation
  assert aggregate_federated_los_priors([]) == []
  unweighted = aggregate_federated_los_priors([[2.0, 4.0], [4.0, 6.0]])
  assert unweighted == [3.0, 5.0]
  weighted = aggregate_federated_los_priors([[2.0, 4.0], [4.0, 6.0]], sample_weights=[3.0, 1.0])
  assert weighted == [2.5, 4.5]


def test_des_baseline_engine_edge_cases() -> None:
  """Verify DES baseline evaluation helpers on empty inputs and zero-gain edge cases."""
  imp, att = _compute_improvement_and_attainment(10.0, 10.0, 10.0)
  assert imp == 0.0
  assert att == 100.0

  surg_empty = evaluate_surgical_schedule_des([])
  assert surg_empty.use_case == "surgical_scheduling"
  assert len(surg_empty.metrics) == 2

  staff_empty = evaluate_staffing_schedule_des([])
  assert staff_empty.use_case == "staffing_optimization"
  assert len(staff_empty.metrics) == 3


def test_service_unit_solver_all_constraint_types_and_errors() -> None:
  """Verify Use Case 1 JAX/MPAX solver across all constraint types and infeasibility/validation branches."""
  assert isinstance(solve_service_unit_assignment_result("nonexistent_inst"), Err)

  # Valid combined constraints
  valid_constraints = [
    ServiceUnitConstraint(constraint_type="unit_capacity_delta", unit="PCU 360", value=10.0),
    ServiceUnitConstraint(constraint_type="unit_capacity_override", unit="PCU 350", value=30.0),
    ServiceUnitConstraint(constraint_type="prohibit_service_on_unit", service="Neurosurgery", unit="PCU 360"),
    ServiceUnitConstraint(constraint_type="lock_service_to_unit", service="Neonatology", unit="NICU"),
    ServiceUnitConstraint(constraint_type="min_service_beds", service="General Pediatrics", unit="PCU 350", value=5.0),
    ServiceUnitConstraint(constraint_type="max_service_beds", service="Cardiology", unit="CVICU", value=20.0),
  ]
  res_ok = solve_service_unit_assignment_result("stanford_childrens", valid_constraints)
  assert isinstance(res_ok, Ok)
  assert res_ok.value.solver_status == "OPTIMAL"
  assert len(res_ok.value.service_unit_assignments) > 0

  # Error branches: unknown unit/service and infeasible bounds
  err_cases = [
    [ServiceUnitConstraint(constraint_type="unit_capacity_delta", unit="UnknownUnit", value=5.0)],
    [ServiceUnitConstraint(constraint_type="unit_capacity_delta", unit="PCU 350", value=-100.0)],
    [ServiceUnitConstraint(constraint_type="unit_capacity_override", unit="UnknownUnit", value=10.0)],
    [ServiceUnitConstraint(constraint_type="unit_capacity_override", unit="PCU 350", value=-5.0)],
    [ServiceUnitConstraint(constraint_type="prohibit_service_on_unit", service="UnknownSvc", unit="PCU 350")],
    [ServiceUnitConstraint(constraint_type="lock_service_to_unit", service="UnknownSvc", unit="PCU 350")],
    [ServiceUnitConstraint(constraint_type="min_service_beds", service="UnknownSvc", unit="PCU 350", value=5.0)],
    [ServiceUnitConstraint(constraint_type="max_service_beds", service="UnknownSvc", unit="PCU 350", value=5.0)],
    [
      ServiceUnitConstraint(constraint_type="min_service_beds", service="General Pediatrics", unit="PCU 350", value=15.0),
      ServiceUnitConstraint(constraint_type="max_service_beds", service="General Pediatrics", unit="PCU 350", value=5.0),
    ],
    [
      ServiceUnitConstraint(constraint_type="min_service_beds", service="General Pediatrics", unit="PCU 350", value=16.0),
      ServiceUnitConstraint(constraint_type="min_service_beds", service="Pulmonary", unit="PCU 350", value=16.0),
    ],
    [ServiceUnitConstraint(constraint_type="min_service_beds", service="General Pediatrics", unit="PCU 350", value=99.0)],
  ]
  for bad_list in err_cases:
    res_err = solve_service_unit_assignment_result("stanford_childrens", bad_list)
    assert isinstance(res_err, Err)

  # Census Quick Actions
  assert isinstance(execute_census_quick_action_result("patient_days_by_unit", "bad_inst"), Err)
  for act in (
    "patient_days_by_unit",
    "patient_days_by_service",
    "combined_analysis",
    "summary_statistics",
    "optimize_service_units",
  ):
    qa_res = execute_census_quick_action_result(act, "stanford_childrens")
    assert isinstance(qa_res, Ok)
    assert len(qa_res.value.rows) > 0


def test_surgical_scheduling_solver_all_constraint_types_and_errors() -> None:
  """Verify Use Case 2 (BEDS & POINTS) JAX/MPAX solver and post-op LOS estimator."""
  los, kernel = estimate_postop_los_distribution(3.5, 0.55)
  assert los > 3.5
  assert len(kernel) == 5
  assert abs(sum(kernel) - 1.0) < 1e-2

  assert isinstance(solve_surgical_scheduling_result("unknown_inst"), Err)

  valid_surg = [
    SurgicalScheduleConstraint(constraint_type="reserve_emergency_beds", recovery_unit="PICU", value=4.0),
    SurgicalScheduleConstraint(constraint_type="max_daily_postop_admits", recovery_unit="CVICU", value=5.0),
    SurgicalScheduleConstraint(constraint_type="prohibit_procedure_day", program="BEDS", day_of_week="Fri", value=0.0),
    SurgicalScheduleConstraint(constraint_type="lock_procedure_day", program="POINTS", day_of_week="Wed", value=1.5),
    SurgicalScheduleConstraint(constraint_type="surgeon_block_cap", value=8.0),
  ]
  res_ok = solve_surgical_scheduling_result("stanford_childrens", valid_surg)
  assert isinstance(res_ok, Ok)
  assert len(res_ok.value.surgical_schedule_assignments) == 20

  bad_surg_cases = [
    [SurgicalScheduleConstraint(constraint_type="surgeon_block_cap", value=-1.0)],
    [SurgicalScheduleConstraint(constraint_type="reserve_emergency_beds", recovery_unit="PICU", value=999.0)],
    [SurgicalScheduleConstraint(constraint_type="max_daily_postop_admits", recovery_unit="CVICU", value=0.5)],
    [SurgicalScheduleConstraint(constraint_type="prohibit_procedure_day", day_of_week=None, value=0.0)],
    [SurgicalScheduleConstraint(constraint_type="lock_procedure_day", day_of_week=None, value=2.0)],
    [SurgicalScheduleConstraint(constraint_type="surgeon_block_cap", value=0.1)],
  ]
  for bad_c in bad_surg_cases:
    assert isinstance(solve_surgical_scheduling_result("stanford_childrens", bad_c), Err)


def test_staffing_scheduling_solver_all_constraint_types_and_errors() -> None:
  """Verify Use Case 3 (Physician & Nurse Staffing) JAX/MPAX solver and error branches."""
  assert isinstance(solve_staffing_optimization_result("unknown_inst"), Err)

  valid_staff = [
    StaffingConstraint(constraint_type="min_nurse_to_patient_ratio", value=0.45),
    StaffingConstraint(constraint_type="float_pool_cap", value=6.0),
    StaffingConstraint(constraint_type="max_overtime_shifts", value=4.0),
    StaffingConstraint(constraint_type="max_a_days", value=3.0),
    StaffingConstraint(constraint_type="seasonality_surge_multiplier", value=1.05),
  ]
  res_ok = solve_staffing_optimization_result("stanford_childrens", valid_staff)
  assert isinstance(res_ok, Ok)
  assert len(res_ok.value.staffing_assignments) == 12

  bad_staff_cases = [
    [StaffingConstraint(constraint_type="float_pool_cap", value=0.0)],
    [StaffingConstraint(constraint_type="min_nurse_to_patient_ratio", value=2.5)],
  ]
  for bad_c in bad_staff_cases:
    assert isinstance(solve_staffing_optimization_result("stanford_childrens", bad_c), Err)


def test_natural_language_constraint_extractors() -> None:
  """Verify natural-language constraint extractors across empty and clinical prompts."""
  prof_res = get_institution_profile_result("stanford_childrens")
  assert isinstance(prof_res, Ok)
  prof = prof_res.value

  assert extract_service_unit_constraints_from_prompt("   ", prof) == []
  assert extract_surgical_constraints_from_prompt("   ", prof) == []
  assert extract_staffing_constraints_from_prompt("   ") == []

  c_svc = extract_service_unit_constraints_from_prompt(
    "Place all Gen Peds patients on PCU 350, open PCU 360 with 10 additional beds, "
    "close 2 beds on PICU, prohibit Gen Peds on NICU, and reserve at least 6 beds on PCU 350",
    prof,
  )
  assert len(c_svc) >= 4
  assert extract_service_unit_constraints_from_prompt("Lock neuro patients to PCU 380", prof) != []
  assert extract_service_unit_constraints_from_prompt("Lock cardio patients to CVICU", prof) != []
  assert extract_service_unit_constraints_from_prompt("Lock onc patients to PCU 380", prof) != []
  assert extract_service_unit_constraints_from_prompt("Prohibit neuro patients on PCU 350", prof) != []
  assert extract_service_unit_constraints_from_prompt("Add 4 beds on PCU 350", prof) != []

  c_surg = extract_surgical_constraints_from_prompt(
    "For POINTS cardiac schedule, cap daily CVICU admits at 4, reserve 3 emergency beds on PICU, "
    "and prohibit Monday procedures.",
    prof,
  )
  assert len(c_surg) == 3

  c_staff = extract_staffing_constraints_from_prompt(
    "Cap unexpected overtime shifts at 2, limit A-days to 2, and set float pool to 5."
  )
  assert len(c_staff) == 3

  # Verify parse_llm_constraints_json_result across raw JSON, markdown-fenced JSON, invalid JSON, and fallback
  fenced_svc = """```json
  [{"constraint_type": "unit_capacity_delta", "unit": "PCU 350", "value": 6.0}]
  ```"""
  parsed_svc = parse_llm_constraints_json_result("service_unit", fenced_svc, "", prof)
  assert isinstance(parsed_svc, Ok)
  assert len(parsed_svc.value) == 1

  raw_surg = '[{"constraint_type": "reserve_emergency_beds", "recovery_unit": "PICU", "value": 3.0}]'
  parsed_surg = parse_llm_constraints_json_result("surgical_scheduling", raw_surg, "", prof)
  assert isinstance(parsed_surg, Ok)
  assert len(parsed_surg.value) == 1

  raw_staff = '[{"constraint_type": "max_overtime_shifts", "value": 2.0}]'
  parsed_staff = parse_llm_constraints_json_result("staffing_optimization", raw_staff, "", prof)
  assert isinstance(parsed_staff, Ok)
  assert len(parsed_staff.value) == 1

  bad_json = '[{"constraint_type": "invalid_type_xyz"}]'
  assert isinstance(parse_llm_constraints_json_result("service_unit", bad_json, "", prof), Err)

  # Fallback when raw_llm_output is prose / empty
  fb_svc = parse_llm_constraints_json_result("service_unit", "Natural language fallback", "Add 4 beds on PCU 350", prof)
  assert isinstance(fb_svc, Ok)
  assert len(fb_svc.value) == 1
  fb_surg = parse_llm_constraints_json_result("surgical_scheduling", "", "Reserve 2 emergency beds on PICU", prof)
  assert isinstance(fb_surg, Ok)
  assert len(fb_surg.value) == 1
  fb_staff = parse_llm_constraints_json_result("staffing_optimization", "", "Limit A-days to 2", prof)
  assert isinstance(fb_staff, Ok)
  assert len(fb_staff.value) == 1

  # Mathematical invariants across partner institutions: non-negativity and capacity bounds
  for inst_profile in list_institution_profiles():
    sol_res = solve_service_unit_assignment_result(inst_profile.institution_id)
    assert isinstance(sol_res, Ok)
    for row in sol_res.value.service_unit_assignments:
      assert row.optimized_patient_days >= 0.0
      assert row.baseline_patient_days >= 0.0

  # Verify _coerce_stored_use_case fallback warning and generate_follow_up_suggestions across all use cases
  from app.services.optimization.llm_optimization_copilot import (
    _coerce_stored_use_case,
    generate_follow_up_suggestions,
  )

  assert _coerce_stored_use_case("service_unit", "test") == "service_unit"
  assert _coerce_stored_use_case("legacy_unknown_use_case", "test") == "service_unit"
  assert len(generate_follow_up_suggestions("service_unit", prof)) == 3
  assert len(generate_follow_up_suggestions("surgical_scheduling", prof)) == 3
  assert len(generate_follow_up_suggestions("staffing_optimization", prof)) == 3

  # Verify invalid JSON constraint schemas across all 3 use cases return OPTIMIZATION_INVALID_CONSTRAINT
  for uc_invalid in ("service_unit", "surgical_scheduling", "staffing_optimization"):
    err_res = parse_llm_constraints_json_result(uc_invalid, '[{"constraint_type": "invalid_xyz"}]', "", prof)
    assert isinstance(err_res, Err)
    assert err_res.error.code == ErrorCode.OPTIMIZATION_INVALID_CONSTRAINT


@pytest.mark.asyncio
async def test_optimization_router_and_copilot_end_to_end(
  client: AsyncClient,
  opt_user: User,
  db_session: AsyncSession,
) -> None:
  """
  Verify all `/api/v1/optimization` endpoints, session lifecycle, iterations, quick actions, and surveys.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      opt_user (User): Authenticated user fixture for MPAX optimization API tests.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  _ = opt_user

  # 1. Institutions, Models, Quick Actions
  inst_res = await client.get("/api/v1/optimization/institutions")
  assert inst_res.status_code == 200
  assert len(inst_res.json()) == 7

  models_res = await client.get("/api/v1/optimization/models")
  assert models_res.status_code == 200
  assert len(models_res.json()) >= 7

  qa_res = await client.get("/api/v1/optimization/quick-actions?use_case=service_unit")
  assert qa_res.status_code == 200
  assert len(qa_res.json()) >= 5

  # Execute all 7 Quick Actions via POST /quick-actions/{action_id}
  for action_id in (
    "patient_days_by_unit",
    "patient_days_by_service",
    "combined_analysis",
    "summary_statistics",
    "optimize_service_units",
    "smooth_surgical_schedule",
    "optimize_nurse_staffing",
  ):
    exec_res = await client.post(
      f"/api/v1/optimization/quick-actions/{action_id}",
      json={"institution_id": "stanford_childrens", "use_case": "service_unit"},
    )
    assert exec_res.status_code == 200
    assert exec_res.json()["action_id"] == action_id

  bad_qa = await client.post(
    "/api/v1/optimization/quick-actions/invalid_action",
    json={"institution_id": "stanford_childrens", "use_case": "service_unit"},
  )
  assert bad_qa.status_code == 400

  bad_inst_qa = llm_optimization_copilot.execute_quick_action_result(
    "patient_days_by_unit",
    QuickActionExecutionRequest(institution_id="bad_inst", use_case="service_unit"),
  )
  assert isinstance(bad_inst_qa, Err)

  # 2. Stateless solve across all 3 use cases + invalid institution error branch
  bad_solve = await client.post(
    "/api/v1/optimization/solve",
    json={"use_case": "service_unit", "institution_id": "bad_inst"},
  )
  assert bad_solve.status_code == 404

  for uc in ("service_unit", "surgical_scheduling", "staffing_optimization"):
    s_res = await client.post(
      "/api/v1/optimization/solve",
      json={
        "use_case": uc,
        "institution_id": "stanford_childrens",
        "prompt": "Optimize hospital operations and open 4 additional beds",
      },
    )
    assert s_res.status_code == 200
    assert s_res.json()["use_case"] == uc

  # 3. Stateful session creation, listing, iteration, and deletion across Use Cases 1, 2, and 3
  sess1_res = await client.post(
    "/api/v1/optimization/sessions",
    json={
      "use_case": "service_unit",
      "institution_id": "stanford_childrens",
      "initial_prompt": "Place all General Pediatrics patients on PCU 350",
      "model_id": "medgemma-27b-text-it",
    },
  )
  assert sess1_res.status_code == 200
  sess1 = sess1_res.json()
  sess1_id = sess1["id"]
  assert len(sess1["iterations"]) == 1

  # Iterate session 1 with natural language and then with explicit service_constraints
  it1_res = await client.post(
    f"/api/v1/optimization/sessions/{sess1_id}/iterate",
    json={
      "prompt": "Assume we open PCU 360 with 10 additional beds",
      "model_id": "gemini-2.5-pro",
      "reset_constraints": False,
    },
  )
  assert it1_res.status_code == 200
  assert it1_res.json()["turn_index"] == 2

  it1_explicit = await client.post(
    f"/api/v1/optimization/sessions/{sess1_id}/iterate",
    json={
      "prompt": "Apply explicit service constraint",
      "service_constraints": [{"constraint_type": "unit_capacity_delta", "unit": "PCU 350", "value": 4.0}],
    },
  )
  assert it1_explicit.status_code == 200

  it1_infeasible = await client.post(
    f"/api/v1/optimization/sessions/{sess1_id}/iterate",
    json={"prompt": "Close 999 beds on PCU 350"},
  )
  assert it1_infeasible.status_code == 400

  # Session creation error branches (invalid institution and infeasible initial_prompt)
  assert (
    await client.post(
      "/api/v1/optimization/sessions",
      json={"use_case": "service_unit", "institution_id": "bad_inst"},
    )
  ).status_code == 404
  assert (
    await client.post(
      "/api/v1/optimization/sessions",
      json={
        "use_case": "service_unit",
        "institution_id": "stanford_childrens",
        "initial_prompt": "Close 999 beds on PCU 350",
      },
    )
  ).status_code == 400

  # Create & iterate Use Case 2 and Use Case 3 sessions with explicit constraints
  sess2_res = await client.post(
    "/api/v1/optimization/sessions",
    json={"use_case": "surgical_scheduling", "institution_id": "stanford_childrens"},
  )
  assert sess2_res.status_code == 200
  sess2_id = sess2_res.json()["id"]
  it2_res = await client.post(
    f"/api/v1/optimization/sessions/{sess2_id}/iterate",
    json={
      "prompt": "Smooth cardiac blocks",
      "surgical_constraints": [
        {"constraint_type": "max_daily_postop_admits", "program": "POINTS", "recovery_unit": "CVICU", "value": 4.0}
      ],
      "reset_constraints": True,
    },
  )
  assert it2_res.status_code == 200
  it2_nl = await client.post(
    f"/api/v1/optimization/sessions/{sess2_id}/iterate",
    json={"prompt": "Reserve 2 emergency beds on PICU"},
  )
  assert it2_nl.status_code == 200

  sess3_res = await client.post(
    "/api/v1/optimization/sessions",
    json={"use_case": "staffing_optimization", "institution_id": "stanford_childrens"},
  )
  assert sess3_res.status_code == 200
  sess3_id = sess3_res.json()["id"]
  it3_res = await client.post(
    f"/api/v1/optimization/sessions/{sess3_id}/iterate",
    json={
      "prompt": "Cap overtime and A-days",
      "staffing_constraints": [{"constraint_type": "max_overtime_shifts", "value": 3.0}],
    },
  )
  assert it3_res.status_code == 200
  it3_nl = await client.post(
    f"/api/v1/optimization/sessions/{sess3_id}/iterate",
    json={"prompt": "Limit A-days to 2 per week"},
  )
  assert it3_nl.status_code == 200

  # List and fetch sessions
  list_res = await client.get("/api/v1/optimization/sessions")
  assert list_res.status_code == 200
  assert len(list_res.json()) >= 3

  get_res = await client.get(f"/api/v1/optimization/sessions/{sess1_id}")
  assert get_res.status_code == 200
  assert get_res.json()["id"] == sess1_id

  # Error cases for get / delete / iterate
  assert (await client.get("/api/v1/optimization/sessions/not-a-uuid")).status_code == 400
  assert (await client.get(f"/api/v1/optimization/sessions/{uuid.uuid4()}")).status_code == 404
  assert (await client.delete("/api/v1/optimization/sessions/not-a-uuid")).status_code == 400
  assert (await client.delete(f"/api/v1/optimization/sessions/{uuid.uuid4()}")).status_code == 404
  assert (
    await client.post(f"/api/v1/optimization/sessions/{sess1_id}/iterate", json={"prompt": "   "})
  ).status_code == 400
  assert (
    await client.post("/api/v1/optimization/sessions/not-a-uuid/iterate", json={"prompt": "test"})
  ).status_code == 400
  assert (
    await client.post(f"/api/v1/optimization/sessions/{uuid.uuid4()}/iterate", json={"prompt": "test"})
  ).status_code == 404

  # Ownership authorization checks
  other_user = User(
    email=f"other_{uuid.uuid4()}@stanford.edu",
    hashed_password="pw",
    is_active=True,
    is_admin=False,
  )
  db_session.add(other_user)
  await db_session.commit()
  await db_session.refresh(other_user)

  assert isinstance(await llm_optimization_copilot.get_session_result(sess1_id, db_session, other_user), Err)
  assert isinstance(await llm_optimization_copilot.delete_session_result(sess1_id, db_session, other_user), Err)
  assert isinstance(
    await llm_optimization_copilot.iterate_session_result(
      sess1_id,
      OptimizationIterationRequest(prompt="test"),
      db_session,
      other_user,
    ),
    Err,
  )

  # 4. Submit qualitative & quantitative UX survey and fetch evaluation summary
  survey_res = await client.post(
    "/api/v1/optimization/surveys",
    json={
      "session_id": sess1_id,
      "use_case": "service_unit",
      "role_category": "Physician",
      "score_vs_manual_process": 5,
      "score_vs_other_workflow_tech": 5,
      "interpretability_score": 5,
      "qualitative_feedback": "Eliminates the multi-day graduate-student email back-and-forth!",
    },
  )
  assert survey_res.status_code == 200
  assert survey_res.json()["score_vs_manual_process"] == 5

  survey_no_sess = await client.post(
    "/api/v1/optimization/surveys",
    json={
      "session_id": None,
      "use_case": "surgical_scheduling",
      "role_category": "Nurse Leader",
      "score_vs_manual_process": 5,
      "score_vs_other_workflow_tech": 5,
      "interpretability_score": 5,
      "qualitative_feedback": "Great surgical smoothing!",
    },
  )
  assert survey_no_sess.status_code == 200
  assert survey_no_sess.json()["session_id"] is None

  bad_survey = await client.post(
    "/api/v1/optimization/surveys",
    json={
      "session_id": "invalid-uuid",
      "use_case": "service_unit",
      "role_category": "Physician",
      "score_vs_manual_process": 4,
      "score_vs_other_workflow_tech": 4,
      "interpretability_score": 4,
    },
  )
  assert bad_survey.status_code == 400

  summary_res = await client.get("/api/v1/optimization/surveys/summary")
  assert summary_res.status_code == 200
  summary_data = summary_res.json()
  assert summary_data["survey_count"] >= 1
  assert summary_data["mean_score_vs_manual_process"] == 5.0

  # Delete session
  del_res = await client.delete(f"/api/v1/optimization/sessions/{sess3_id}")
  assert del_res.status_code == 200
  assert del_res.json()["status"] == "deleted"


def test_mpax_lp_runner_termination_statuses_and_solver_error_propagation(
  tmp_path: Path,
  monkeypatch: pytest.MonkeyPatch,
) -> None:
  """
  Verify MPAX `TerminationStatus` classification, post-solve constraint residual checks,

  solver `Err` propagation across Use Cases 1-3, and DuckDB empirical census blending.

  Args:
      tmp_path (Path): Temporary pytest directory path fixture.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture.
  """
  from dataclasses import dataclass
  import duckdb
  import jax.numpy as jnp
  from mpax.utils import TerminationStatus

  from app.core.result import AppError
  from app.database.duckdb import DuckDBReadableConnectionProtocol, ReadOnlyDuckDBConnectionProxy, duckdb_manager
  from app.services.optimization import (
    mpax_lp_runner,
    service_unit_solver,
    staffing_scheduling_solver,
    surgical_scheduling_solver,
  )
  from app.services.optimization.mpax_lp_runner import (
    MpaxLinearProgramProtocol,
    _classify_termination_status,
    optimization_solution_cache,
    solve_mpax_linear_program_result,
  )
  from app.services.optimization.service_unit_solver import _build_baseline_matrix, _query_duckdb_empirical_counts

  t_dir = tmp_path

  # 1. _classify_termination_status branches
  assert _classify_termination_status(int(TerminationStatus.OPTIMAL), 0.0, 0.0) == Ok("OPTIMAL")
  infeas_st = _classify_termination_status(int(TerminationStatus.PRIMAL_INFEASIBLE), 0.0, 1.0)
  assert isinstance(infeas_st, Err)
  assert infeas_st.error.code == ErrorCode.OPTIMIZATION_INFEASIBLE
  unb_st = _classify_termination_status(int(TerminationStatus.DUAL_INFEASIBLE), 1.0, 0.0)
  assert isinstance(unb_st, Err)
  assert unb_st.error.code == ErrorCode.OPTIMIZATION_UNBOUNDED
  feas_st = _classify_termination_status(int(TerminationStatus.ITERATION_LIMIT), 5e-3, 5e-3)
  assert feas_st == Ok("FEASIBLE")
  nonconv_iter = _classify_termination_status(int(TerminationStatus.ITERATION_LIMIT), 0.25, 0.25)
  assert isinstance(nonconv_iter, Err)
  assert nonconv_iter.error.code == ErrorCode.OPTIMIZATION_SOLVER_NOT_CONVERGED
  nonconv_other = _classify_termination_status(int(TerminationStatus.NUMERICAL_ERROR), 0.0, 0.0)
  assert isinstance(nonconv_other, Err)
  assert nonconv_other.error.code == ErrorCode.OPTIMIZATION_SOLVER_NOT_CONVERGED

  # 2. Fake solver stub exercising non-converged return and post-projection residual failure
  @dataclass(frozen=True)
  class _StubMPAXOutput:
    """
    Minimal typed MPAX output double for residual and status testing.

    Attributes:
        termination_status (jax.Array): Scalar MPAX solver termination code array.
        relative_optimality_gap (jax.Array): Scalar primal-dual relative optimality gap.
        relative_primal_residual_norm (jax.Array): Scalar relative primal constraint residual norm.
        primal_solution (jax.Array): Primal decision variable vector returned by the solver.
    """

    termination_status: jax.Array
    relative_optimality_gap: jax.Array
    relative_primal_residual_norm: jax.Array
    primal_solution: jax.Array

  import jax

  class _StubSolver:
    """Typed solver double returning deterministic `_StubMPAXOutput`."""

    def __init__(self, out: _StubMPAXOutput) -> None:
      """
      Initializes `_StubSolver`.

      Args:
          out (_StubMPAXOutput): Canned solver output.
      """
      self._out = out

    def optimize(self, _lp: MpaxLinearProgramProtocol) -> _StubMPAXOutput:
      """
      Returns canned `_StubMPAXOutput`.

      Args:
          _lp (MpaxLinearProgramProtocol): Ignored LP structure.

      Returns:
          _StubMPAXOutput: Configured output.
      """
      return self._out

  monkeypatch.setattr(mpax_lp_runner, "create_lp", lambda *args: args)

  bad_status_solver = _StubSolver(
    _StubMPAXOutput(
      termination_status=jnp.asarray(int(TerminationStatus.DUAL_INFEASIBLE)),
      relative_optimality_gap=jnp.asarray(0.5),
      relative_primal_residual_norm=jnp.asarray(0.5),
      primal_solution=jnp.asarray([0.0, 0.0]),
    )
  )
  res_unb = solve_mpax_linear_program_result(
    [1.0, 1.0],
    [[1.0, 1.0]],
    [10.0],
    [[-1.0, 0.0]],
    [-5.0],
    [0.0, 0.0],
    [10.0, 10.0],
    solver=bad_status_solver,
  )
  assert isinstance(res_unb, Err)
  assert res_unb.error.code == ErrorCode.OPTIMIZATION_UNBOUNDED

  violating_solver = _StubSolver(
    _StubMPAXOutput(
      termination_status=jnp.asarray(int(TerminationStatus.OPTIMAL)),
      relative_optimality_gap=jnp.asarray(0.0),
      relative_primal_residual_norm=jnp.asarray(0.0),
      primal_solution=jnp.asarray([0.0, 0.0]),
    )
  )
  res_viol = solve_mpax_linear_program_result(
    [1.0, 1.0],
    [[1.0, 1.0]],
    [10.0],
    [[-1.0, 0.0]],
    [-5.0],
    [0.0, 0.0],
    [2.0, 2.0],
    solver=violating_solver,
  )
  assert isinstance(res_viol, Err)
  assert res_viol.error.code == ErrorCode.OPTIMIZATION_INFEASIBLE

  # Empty equality/inequality branch check
  ok_empty_solver = _StubSolver(
    _StubMPAXOutput(
      termination_status=jnp.asarray(int(TerminationStatus.OPTIMAL)),
      relative_optimality_gap=jnp.asarray(0.0),
      relative_primal_residual_norm=jnp.asarray(0.0),
      primal_solution=jnp.asarray([1.5]),
    )
  )
  res_box_only = solve_mpax_linear_program_result(
    [2.0],
    [],
    [],
    [],
    [],
    [0.0],
    [3.0],
    solver=ok_empty_solver,
  )
  assert isinstance(res_box_only, Ok)
  assert res_box_only.value.objective_value == 3.0

  # 3. Solver Err propagation across Use Cases 1, 2, and 3
  def _err_stub(
    _cost: Sequence[float],
    _a_eq: Sequence[Sequence[float]],
    _b_eq: Sequence[float],
    _g_ineq: Sequence[Sequence[float]],
    _h_ineq: Sequence[float],
    _lb: Sequence[float],
    _ub: Sequence[float],
  ) -> Err[AppError]:
    """
    Returns non-converged solver `Err` for error-propagation testing.

    Args:
        _cost (Sequence[float]): Ignored objective cost vector.
        _a_eq (Sequence[Sequence[float]]): Ignored equality matrix.
        _b_eq (Sequence[float]): Ignored equality RHS vector.
        _g_ineq (Sequence[Sequence[float]]): Ignored inequality matrix.
        _h_ineq (Sequence[float]): Ignored inequality RHS vector.
        _lb (Sequence[float]): Ignored lower bounds.
        _ub (Sequence[float]): Ignored upper bounds.

    Returns:
        Err[AppError]: Solver non-convergence error result.
    """
    _ = (_cost, _a_eq, _b_eq, _g_ineq, _h_ineq, _lb, _ub)
    return Err(AppError(code=ErrorCode.OPTIMIZATION_SOLVER_NOT_CONVERGED, message="did not converge", status_code=422))

  optimization_solution_cache.clear()
  monkeypatch.setattr(service_unit_solver, "solve_mpax_linear_program_result", _err_stub)
  monkeypatch.setattr(surgical_scheduling_solver, "solve_mpax_linear_program_result", _err_stub)
  monkeypatch.setattr(staffing_scheduling_solver, "solve_mpax_linear_program_result", _err_stub)

  assert isinstance(solve_service_unit_assignment_result("stanford_childrens"), Err)
  assert isinstance(solve_surgical_scheduling_result("stanford_childrens"), Err)
  assert isinstance(solve_staffing_optimization_result("stanford_childrens"), Err)

  # 4. DuckDB empirical midnight census blending & graceful fallback branches
  prof_res = get_institution_profile_result("stanford_childrens")
  assert isinstance(prof_res, Ok)
  prof = prof_res.value

  # Branch: connection_factory returns Err
  def _err_conn_factory() -> Err[AppError]:
    """
    Returns `DATABASE_UNAVAILABLE` error for connection fallback testing.

    Returns:
        Err[AppError]: Database unavailable error result.
    """
    return Err(AppError(code=ErrorCode.DATABASE_UNAVAILABLE, message="offline", status_code=503))

  assert _query_duckdb_empirical_counts(prof, connection_factory=_err_conn_factory) is None

  # Branch: missing file path in duckdb_manager.db_path
  monkeypatch.setattr(duckdb_manager, "db_path", str(t_dir / "nonexistent_census.duckdb"))
  assert _query_duckdb_empirical_counts(prof) is None

  # Branch: DuckDB file exists without Synthetic_hospital_data table -> catches duckdb.Error -> None
  empty_db_path = t_dir / "empty_census.duckdb"
  raw_empty = duckdb.connect(str(empty_db_path))
  raw_empty.execute("CREATE TABLE other_tbl (x INTEGER)")
  raw_empty.close()
  monkeypatch.setattr(duckdb_manager, "db_path", str(empty_db_path))
  assert _query_duckdb_empirical_counts(prof) is None

  # Branch: Synthetic_hospital_data exists with unmatched labels -> sum == 0 -> None
  unmatched_db_path = t_dir / "unmatched_census.duckdb"
  raw_unmatched = duckdb.connect(str(unmatched_db_path))
  raw_unmatched.execute("CREATE TABLE Synthetic_hospital_data (Clinical_Service VARCHAR, Location VARCHAR)")
  raw_unmatched.execute("INSERT INTO Synthetic_hospital_data VALUES ('UnknownSvc', 'UnknownLoc')")
  raw_unmatched.close()

  def _open_unmatched() -> Ok[DuckDBReadableConnectionProtocol]:
    """
    Opens read-only proxy to `unmatched_db_path`.

    Returns:
        Ok[DuckDBReadableConnectionProtocol]: Wrapped read-only DuckDB connection.
    """
    return Ok(ReadOnlyDuckDBConnectionProxy(duckdb.connect(str(unmatched_db_path), read_only=True)))

  assert _query_duckdb_empirical_counts(prof, connection_factory=_open_unmatched) is None

  # Branch: Populated Synthetic_hospital_data blends real empirical proportions
  populated_db_path = t_dir / "populated_census.duckdb"
  raw_pop = duckdb.connect(str(populated_db_path))
  raw_pop.execute("CREATE TABLE Synthetic_hospital_data (Clinical_Service VARCHAR, Location VARCHAR)")
  raw_pop.execute(
    "INSERT INTO Synthetic_hospital_data VALUES "
    "('Gen_Peds', 'PCU_Nursery_A'), "
    "('Gen_Peds', 'PCU_Cardiology_A'), "
    "('Cardiology', 'ICU_Cardiology_B'), "
    "('Hem_Onc', 'PCU_Hem_Onc_A'), "
    "('NICU', 'ICU_Neonatalogy_A')"
  )
  raw_pop.close()
  monkeypatch.setattr(duckdb_manager, "db_path", str(populated_db_path))
  emp_counts = _query_duckdb_empirical_counts(prof)
  assert emp_counts is not None
  assert emp_counts[("General Pediatrics", "PCU 350")] == 1.0
  blended_matrix, blended_demands = _build_baseline_matrix(prof)
  assert sum(blended_matrix.values()) > 0.0
  assert len(blended_demands) == len(prof.clinical_services)


@pytest.mark.asyncio
async def test_jax_forecaster_federated_custom_census_and_model_comparison_full_branches(
  client: AsyncClient,
  opt_user: User,
  tmp_path: Path,
  monkeypatch: pytest.MonkeyPatch,
) -> None:
  """
  Verify 100% function, line, and branch coverage across JAX 1D U-Net + Transformer forecasting,

  LiteRT `.litertlm` INT4 scoring, integer primal polishing, propensity-score matching edge cases,
  Federated DP learning, Custom Non-PHI Census uploads, and Model Compendium comparison endpoints.

  Args:
      client (AsyncClient): HTTPX async test client.
      opt_user (User): Authenticated user fixture.
      tmp_path (Path): Temporary directory path fixture.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture.
  """
  import asyncio
  import struct
  import jax
  import jax.numpy as jnp

  from app.core.result import AppError, AppResult
  from app.schemas.optimization import (
    CustomCensusCalibrationResponse,
    CustomCensusRowInput,
    CustomCensusUploadRequest,
    FederatedAggregationRequest,
    ServiceUnitAssignmentRow,
  )
  from app.services.optimization import custom_census_service
  from app.services.optimization.constraint_parser import (
    apply_model_domain_calibration,
    detect_clarifying_questions,
  )
  from app.services.optimization.des_baseline_engine import compute_propensity_matched_los
  from app.services.optimization.federated_learning_service import aggregate_federated_hospital_priors_result
  from app.services.optimization.jax_healthcare_forecaster import (
    LITERT_MAGIC_HEADER,
    estimate_hospital_operational_footprint,
    forecast_seasonal_volume_multipliers,
    score_litert_int4_prompt,
  )
  from app.services.optimization.model_benchmark_service import (
    build_model_comparison_report_result,
    load_canonical_benchmark_scenarios,
    score_constraint_translation_f1,
    score_explanation_metric_faithfulness,
  )
  from app.services.optimization.mpax_lp_runner import polish_integer_primal, solve_mpax_linear_program_result

  _ = opt_user
  prof = get_institution_profile_result("stanford_childrens").unwrap_or(list_institution_profiles()[0])

  # 1. JAX Forecaster, TFRC TPU footprint (< 3M points for 700-bed SHC), & LiteRT INT4 scoring
  shc_fp = estimate_hospital_operational_footprint(700)
  assert shc_fp.annual_discrete_data_points == 2_555_000
  assert shc_fp.under_three_million_points_target is True
  big_fp = estimate_hospital_operational_footprint(900)
  assert big_fp.under_three_million_points_target is False

  w_p, sf_p, s_p = forecast_seasonal_volume_multipliers("pediatric", 1.05)
  w_a, sf_a, s_a = forecast_seasonal_volume_multipliers("adult", 1.0)
  assert w_p > s_p
  assert w_a > s_a
  assert sf_p > 0.0
  assert sf_a > 0.0

  litert_ok = score_litert_int4_prompt("Place General Pediatrics on PCU 350")
  assert isinstance(litert_ok, Ok)
  assert len(litert_ok.value) == 3

  # LiteRT INT4 error branches: missing file, bad magic, bad meta length, malformed JSON, short weight payload
  assert isinstance(score_litert_int4_prompt("x", tmp_path / "missing.litertlm"), Err)

  bad_magic = tmp_path / "bad_magic.litertlm"
  bad_magic.write_bytes(b"NOT_LITERT_0123456789")
  assert isinstance(score_litert_int4_prompt("x", bad_magic), Err)

  bad_len = tmp_path / "bad_len.litertlm"
  bad_len.write_bytes(LITERT_MAGIC_HEADER + struct.pack(">I", 9999) + b"abc")
  assert isinstance(score_litert_int4_prompt("x", bad_len), Err)

  bad_json_f = tmp_path / "bad_json.litertlm"
  bad_json_f.write_bytes(LITERT_MAGIC_HEADER + struct.pack(">I", 4) + b"{bad" + b"\x00\x00")
  assert isinstance(score_litert_int4_prompt("x", bad_json_f), Err)

  short_buf = tmp_path / "short_buf.litertlm"
  meta_bytes = b'{"lora_a_shape":[16,4],"lora_b_shape":[4,8],"scale_a":0.1,"scale_b":0.1}'
  short_buf.write_bytes(LITERT_MAGIC_HEADER + struct.pack(">I", len(meta_bytes)) + meta_bytes + b"\x01")
  assert isinstance(score_litert_int4_prompt("x", short_buf), Err)

  # 2. Integer primal polishing (both accepted rounding and rejected infeasible rounding)
  a_eq = jnp.asarray([[1.0, 1.0]], dtype=jnp.float64)
  b_eq = jnp.asarray([4.0], dtype=jnp.float64)
  g_in = jnp.asarray([[1.0, 0.0]], dtype=jnp.float64)
  h_in = jnp.asarray([1.0], dtype=jnp.float64)
  pol_accept = polish_integer_primal([2.001, 1.999], [0, 1], [0.0, 0.0], [5.0, 5.0], a_eq, b_eq, g_in, h_in, 0.05)
  assert pol_accept == [2.0, 2.0]
  pol_reject = polish_integer_primal([1.5, 2.5], [0], [0.0, 0.0], [5.0, 5.0], a_eq, b_eq, g_in, h_in, 0.01)
  assert pol_reject == [1.5, 2.5]
  pol_empty_con = polish_integer_primal(
    [1.8], [0], [0.0], [5.0], jnp.zeros((0, 1)), jnp.zeros((0,)), jnp.zeros((0, 1)), jnp.zeros((0,)), 0.1
  )
  assert pol_empty_con == [2.0]

  lp_int_res = solve_mpax_linear_program_result(
    [1.0, 2.0], [[1.0, 1.0]], [6.0], [[1.0, 0.0]], [2.0], [0.0, 0.0], [6.0, 6.0], integer_indices=[0, 1]
  )
  assert isinstance(lp_int_res, Ok)

  # 3. Propensity-Score Matching edge cases (empty list & homogeneous all-home strata)
  _, _, _, imp_empty = compute_propensity_matched_los([], 100.0, 20.0, 30.0, 1000.0)
  assert imp_empty.off_service_los_penalty_days == 0.42
  only_home = [
    ServiceUnitAssignmentRow(
      service="General Pediatrics",
      unit="PCU 350",
      is_home_unit=True,
      baseline_patient_days=500.0,
      expert_baseline_patient_days=500.0,
      optimized_patient_days=500.0,
      allocated_beds=10,
      delta_patient_days=0.0,
    )
  ]
  _, _, _, imp_homog = compute_propensity_matched_los(only_home, 0.0, 0.0, 0.0, 500.0)
  assert imp_homog.off_service_los_penalty_days == 0.42

  # 4. Clarifying questions & model domain calibration across all 3 use cases and model tiers
  for uc_q in ("service_unit", "surgical_scheduling", "staffing_optimization"):
    qs = detect_clarifying_questions(uc_q, "Please help improve operations", prof, 0)
    assert len(qs) == 2
    assert detect_clarifying_questions(uc_q, "", prof, 0) == []
    assert detect_clarifying_questions(uc_q, "Open 10 beds", prof, 1) == []

  surg_sample = extract_surgical_constraints_from_prompt(
    "For POINTS schedule, cap daily admits at 4 and prohibit Monday", prof
  )
  staff_sample = extract_staffing_constraints_from_prompt("Cap overtime at 2 and limit A-days to 2")
  svc_sample = extract_service_unit_constraints_from_prompt("Add 4 beds on PCU 350", prof)

  s1_llama, d_surg_llama, d_staff_llama = apply_model_domain_calibration(
    "llama-3.3-70b", "POINTS Monday A-days", svc_sample, surg_sample, staff_sample
  )
  assert s1_llama == svc_sample
  assert d_surg_llama == surg_sample
  assert d_staff_llama == staff_sample

  s2_ds, d_surg_ds, d_staff_ds = apply_model_domain_calibration(
    "deepseek-r1", "limit A-days to 2", svc_sample, surg_sample, staff_sample
  )
  assert s2_ds == svc_sample
  assert d_surg_ds == surg_sample
  assert d_staff_ds == staff_sample

  s3_lt, _d_surg_lt, _d_staff_lt = apply_model_domain_calibration(
    "litert-medgemma-4b-int4", "Add 4 beds on PCU 350", svc_sample, surg_sample, staff_sample
  )
  assert len(s3_lt) == 1
  assert "LiteRT INT4 logit=" in (s3_lt[0].rationale or "")
  s3_lt_empty, _, _ = apply_model_domain_calibration("litert-medgemma-4b-int4", "noop", [], [], [])
  assert s3_lt_empty == []

  # 5. Specific Queries filters on Quick Actions
  qa_unit = await client.post(
    "/api/v1/optimization/quick-actions/patient_days_by_unit",
    json={"institution_id": "stanford_childrens", "use_case": "service_unit", "unit_filter": "PCU 350"},
  )
  assert qa_unit.status_code == 200
  assert len(qa_unit.json()["rows"]) == 1

  qa_svc = await client.post(
    "/api/v1/optimization/quick-actions/patient_days_by_service",
    json={"institution_id": "stanford_childrens", "use_case": "service_unit", "service_filter": "Cardiology"},
  )
  assert qa_svc.status_code == 200
  assert len(qa_svc.json()["rows"]) == 1

  qa_comb = await client.post(
    "/api/v1/optimization/quick-actions/combined_analysis",
    json={
      "institution_id": "stanford_childrens",
      "use_case": "service_unit",
      "unit_filter": "PCU",
      "service_filter": "Pediatrics",
    },
  )
  assert qa_comb.status_code == 200
  assert len(qa_comb.json()["rows"]) >= 1

  # 6. Federated Learning endpoints & error branches
  fed_status = await client.get("/api/v1/optimization/federated/status")
  assert fed_status.status_code == 200
  assert fed_status.json()["zero_phi_verified"] is True
  assert len(fed_status.json()["participating_institutions"]) == 7

  fed_custom = await client.post(
    "/api/v1/optimization/federated/aggregate",
    json={
      "institution_ids": ["stanford_childrens", "chop", "mgh"],
      "dp_epsilon": 1.5,
      "dp_delta": 1e-5,
      "clip_norm": 6.0,
    },
  )
  assert fed_custom.status_code == 200
  assert len(fed_custom.json()["node_contributions"]) == 3

  assert isinstance(
    aggregate_federated_hospital_priors_result(FederatedAggregationRequest(institution_ids=["unknown_hosp"])), Err
  )

  # 7. Custom Non-PHI Census Upload & Calibration + PHI Rejection branches
  valid_csv = (
    "unit,service,patient_days,licensed_beds,is_home_unit\n"
    "PCU North,General Pediatrics,1800,24,true\n"
    "PCU South,General Pediatrics,420,18,false\n"
    "PCU South,Pulmonary,1500,18,true\n"
  )
  cust_res = await client.post(
    "/api/v1/optimization/custom-census",
    json={
      "hospital_name": "Children's Pilot Clinic",
      "csv_text": valid_csv,
      "prompt": "Open PCU North with 4 additional beds",
    },
  )
  assert cust_res.status_code == 200
  assert cust_res.json()["zero_phi_screen_passed"] is True
  assert cust_res.json()["solution"]["solver_status"] == "OPTIMAL"

  def _solve_under_thread_local_x32() -> AppResult[CustomCensusCalibrationResponse]:
    """
    Verifies worker-thread x64 override when thread-local `jax_enable_x64` starts `False`.

    Returns:
        AppResult[CustomCensusCalibrationResponse]: Solved custom census calibration result.
    """
    with jax.enable_x64(False):
      return custom_census_service.calibrate_and_solve_custom_census_result(
        CustomCensusUploadRequest(
          hospital_name="Children's Pilot Clinic",
          csv_text=valid_csv,
          prompt="Open PCU North with 4 additional beds",
        )
      )

  x32_thread_res = await asyncio.to_thread(_solve_under_thread_local_x32)
  assert isinstance(x32_thread_res, Ok)
  assert x32_thread_res.value.solution.solver_status == "OPTIMAL"

  # Structured rows upload with adult hospital classification & missing home unit fallback
  struct_res = custom_census_service.calibrate_and_solve_custom_census_result(
    CustomCensusUploadRequest(
      hospital_name="Adult Regional Medical Center",
      rows=[
        CustomCensusRowInput(
          unit="Med 4", service="Internal Medicine", patient_days=2100.0, licensed_beds=30, is_home_unit=False
        ),
        CustomCensusRowInput(
          unit="ICU 2", service="Critical Care", patient_days=1400.0, licensed_beds=20, is_home_unit=True
        ),
      ],
    )
  )
  assert isinstance(struct_res, Ok)
  assert struct_res.value.derived_profile.hospital_type == "adult"

  # Error branches in custom_census_service
  bad_csv_payloads = [
    CustomCensusUploadRequest(csv_text="unit,service,mrn,patient_days,licensed_beds\nU1,S1,123,10,5"),
    CustomCensusUploadRequest(csv_text="unit,service,patient_days,licensed_beds\nU1,jane@stanford.edu,10,5"),
    CustomCensusUploadRequest(csv_text="unit,service\nU1,S1"),
    CustomCensusUploadRequest(csv_text="unit,service,patient_days,licensed_beds\nU1,S1,not_a_float,10"),
    CustomCensusUploadRequest(csv_text="unit,service,patient_days,licensed_beds"),
    CustomCensusUploadRequest(rows=[]),
    CustomCensusUploadRequest(
      rows=[CustomCensusRowInput(unit="123-45-6789", service="Med", patient_days=10.0, licensed_beds=5)]
    ),
    CustomCensusUploadRequest(
      rows=[CustomCensusRowInput(unit="U1", service="Med", patient_days=100.0, licensed_beds=10)],
      prompt="Close 99 beds on U1",
    ),
  ]
  for bad_req in bad_csv_payloads:
    assert isinstance(custom_census_service.calibrate_and_solve_custom_census_result(bad_req), Err)

  assert isinstance(custom_census_service._parse_csv_census_rows(""), Err)

  monkeypatch.setattr(
    custom_census_service,
    "solve_mpax_linear_program_result",
    lambda *_a, **_k: Err(AppError(code=ErrorCode.OPTIMIZATION_SOLVER_NOT_CONVERGED, message="nc", status_code=422)),
  )
  assert isinstance(
    custom_census_service.calibrate_and_solve_custom_census_result(
      CustomCensusUploadRequest(
        rows=[CustomCensusRowInput(unit="U1", service="Med", patient_days=100.0, licensed_beds=10)]
      )
    ),
    Err,
  )

  # 8. Model Comparison Benchmark Report endpoint & edge branches
  comp_res = await client.get("/api/v1/optimization/benchmarks/comparison")
  assert comp_res.status_code == 200
  comp_json = comp_res.json()
  assert len(comp_json["models"]) == 7
  assert comp_json["fine_tuned_gain_pct"] > 0.0
  assert comp_json["reference_hospital_footprint"]["annual_discrete_data_points"] == 2_555_000

  assert len(load_canonical_benchmark_scenarios(tmp_path / "missing_bench.json")) == 1
  assert score_constraint_translation_f1({}, {}) == 100.0
  assert score_constraint_translation_f1({"service_constraints": "not_a_list"}, {}) == 100.0
  assert score_constraint_translation_f1({"service_constraints": [{"constraint_type": "x"}]}, {}) == 0.0
  assert (
    score_constraint_translation_f1(
      {"service_constraints": [{"constraint_type": "a"}]},
      {"service_constraints": [{"constraint_type": "b"}]},
    )
    == 0.0
  )
  assert score_explanation_metric_faithfulness("", [1.0]) == 0.0
  assert score_explanation_metric_faithfulness("non-empty", []) == 100.0

  err_comp = build_model_comparison_report_result(
    lambda _r: Err(AppError(code=ErrorCode.OPTIMIZATION_INFEASIBLE, message="err", status_code=400)),
    benchmark_path=tmp_path / "missing_bench.json",
  )
  assert isinstance(err_comp, Ok)
  assert all(m.mean_composite_score == 0.0 for m in err_comp.value.models)


@pytest.mark.asyncio
async def test_copilot_llm_structured_json_translation_and_solver_modes(
  db_session: AsyncSession,
  opt_user: User,
) -> None:
  """
  Verify real `LLMArenaClient` structured JSON constraint translation and `solver_mode`

  tagging (`llm_structured_json`, `litert_on_device`, `explicit_constraints`,
  and `deterministic_regex_fallback`) across stateless and iterative solves.

  Args:
      db_session (AsyncSession): Isolated async database session.
      opt_user (User): Authenticated optimization test user.
  """
  from app.core.result import AppError, AppResult
  from app.schemas.optimization import (
    CompendiumModelId,
    InstitutionId,
    OptimizationIterationRequest,
    OptimizationSessionCreate,
    OptimizationSolveRequest,
    to_model_id,
  )
  from app.services.llm.any_llm_adapter import ArenaResponse, SwarmCombatantDict
  from app.services.optimization.constraint_parser import build_constraint_translation_messages
  from app.services.optimization.llm_optimization_copilot import LlmOptimizationCopilotService
  from app.services.optimization.optimization_session_service import _invoke_solve_fn

  assert to_model_id("  vaultgemma-9b ") == CompendiumModelId.VAULTGEMMA_9B.value
  assert to_model_id("   ") == CompendiumModelId.GEMINI_2_5_PRO.value
  prof = get_institution_profile_result(InstitutionId.STANFORD_CHILDRENS).unwrap_or(list_institution_profiles()[0])
  for uc in ("service_unit", "surgical_scheduling", "staffing_optimization"):
    msgs = build_constraint_translation_messages(uc, "Optimize beds", prof)
    assert len(msgs) == 2
    assert msgs[0]["role"] == "system"

  class _FakeArenaClient:
    """Test double implementing `ConstraintArenaClientProtocol`."""

    def __init__(self, responses: AppResult[list[ArenaResponse]]) -> None:
      """
      Initializes fake Arena client with deterministic responses.

      Args:
          responses (AppResult[list[ArenaResponse]]): Canned completion responses.
      """
      self.swarm: list[SwarmCombatantDict] = []
      self._unconfigured_cloud_ids: set[str] = set()
      self._responses = responses

    async def generate_arena_competition_result(
      self,
      messages: list[dict[str, str]],
      temperature: float = 0.0,
      max_tokens: int = 512,
      stop: list[str] | None = None,
      target_model_ids: list[str] | None = None,
    ) -> AppResult[list[ArenaResponse]]:
      """
      Returns canned `ArenaResponse` items.

      Args:
          messages (list[dict[str, str]]): Input prompt messages.
          temperature (float): Sampling temperature.
          max_tokens (int): Maximum response tokens.
          stop (list[str] | None): Optional stop sequences.
          target_model_ids (list[str] | None): Requested model IDs.

      Returns:
          AppResult[list[ArenaResponse]]: Configured `AppResult`.
      """
      _ = (messages, temperature, max_tokens, stop, target_model_ids)
      return self._responses

  json_svc_content = (
    '[{"constraint_type":"unit_capacity_delta","service":null,"unit":"PCU 350","value":4,"rationale":"LLM JSON"}]'
  )
  copilot_json = LlmOptimizationCopilotService(
    arena_client=_FakeArenaClient(
      Ok(
        [
          ArenaResponse("ErrProv", "err", "", 1, "failed"),
          ArenaResponse("Gemini", "gemini-2.5-pro", json_svc_content, 12, None),
        ]
      )
    )
  )

  # 1. Async stateless solve via LLM structured JSON -> solver_mode == "llm_structured_json"
  async_json_res = await copilot_json.solve_stateless_async_result(
    OptimizationSolveRequest(use_case="service_unit", prompt="Open 4 beds on PCU 350", model_id="gemini-2.5-pro")
  )
  assert isinstance(async_json_res, Ok)
  assert async_json_res.value.solver_mode == "llm_structured_json"
  assert len(async_json_res.value.applied_service_constraints) == 1

  # Unknown institution error branch in solve_stateless_async_result and solve_stateless_result
  bad_inst = await copilot_json.solve_stateless_async_result(OptimizationSolveRequest(institution_id="nonexistent"))
  assert isinstance(bad_inst, Err)
  bad_inst_sync = copilot_json.solve_stateless_result(OptimizationSolveRequest(institution_id="nonexistent"))
  assert isinstance(bad_inst_sync, Err)

  # 2. Inline JSON prompt & fenced JSON prompt & sync non-event-loop LLM call via asyncio.to_thread
  inline_res = copilot_json.solve_stateless_result(
    OptimizationSolveRequest(use_case="service_unit", prompt=f"```json\n{json_svc_content}\n```")
  )
  assert isinstance(inline_res, Ok)
  assert inline_res.value.solver_mode == "llm_structured_json"

  inline_async_res = await copilot_json.solve_stateless_async_result(
    OptimizationSolveRequest(use_case="service_unit", prompt=json_svc_content)
  )
  assert isinstance(inline_async_res, Ok)
  assert inline_async_res.value.solver_mode == "llm_structured_json"

  surg_json = (
    '[{"constraint_type":"max_daily_postop_admits","program":"BEDS","recovery_unit":"PCU 380",'
    '"procedure_group":null,"day_of_week":"Mon","value":4,"rationale":"LLM"}]'
  )
  surg_res = copilot_json.solve_stateless_result(
    OptimizationSolveRequest(use_case="surgical_scheduling", prompt="Cap Mon admits"),
    raw_llm_output=surg_json,
  )
  assert isinstance(surg_res, Ok)
  assert surg_res.value.solver_mode == "llm_structured_json"

  staff_json = '[{"constraint_type":"max_overtime_shifts","unit":"ALL","provider_role":"RN","value":2,"rationale":"LLM"}]'
  staff_res = copilot_json.solve_stateless_result(
    OptimizationSolveRequest(use_case="staffing_optimization", prompt="Cap overtime"),
    raw_llm_output=staff_json,
  )
  assert isinstance(staff_res, Ok)
  assert staff_res.value.solver_mode == "llm_structured_json"

  sync_fallback_res = copilot_json.solve_stateless_result(
    OptimizationSolveRequest(use_case="service_unit", prompt="Add 4 beds on PCU 350", model_id="gemini-2.5-pro")
  )
  assert isinstance(sync_fallback_res, Ok)
  assert sync_fallback_res.value.solver_mode == "deterministic_regex_fallback"

  # All-error ArenaResponse list falls back cleanly
  copilot_all_err_cand = LlmOptimizationCopilotService(
    arena_client=_FakeArenaClient(Ok([ArenaResponse("ErrProv", "err", "", 1, "timeout")]))
  )
  all_err_res = await copilot_all_err_cand.solve_stateless_async_result(
    OptimizationSolveRequest(use_case="service_unit", prompt="Add 4 beds on PCU 350", model_id="gemini-2.5-pro")
  )
  assert isinstance(all_err_res, Ok)
  assert all_err_res.value.solver_mode == "deterministic_regex_fallback"

  # 3. Malformed JSON returned by LLM propagates OPTIMIZATION_INVALID_CONSTRAINT
  copilot_bad_json = LlmOptimizationCopilotService(
    arena_client=_FakeArenaClient(Ok([ArenaResponse("Gemini", "gemini-2.5-pro", '[{"bad_field": 1}]', 5, None)]))
  )
  bad_json_res = await copilot_bad_json.solve_stateless_async_result(
    OptimizationSolveRequest(use_case="service_unit", prompt="Open beds", model_id="gemini-2.5-pro")
  )
  assert isinstance(bad_json_res, Err)

  # 4. Arena Err fallback -> deterministic_regex_fallback, empty prompt -> explicit_constraints, LiteRT -> litert_on_device
  copilot_offline = LlmOptimizationCopilotService(
    arena_client=_FakeArenaClient(Err(AppError(code=ErrorCode.LLM_PROVIDER_ERROR, message="offline", status_code=503)))
  )
  offline_res = await copilot_offline.solve_stateless_async_result(
    OptimizationSolveRequest(use_case="staffing_optimization", prompt="Cap overtime at 2", model_id="gemini-2.5-pro")
  )
  assert isinstance(offline_res, Ok)
  assert offline_res.value.solver_mode == "deterministic_regex_fallback"

  explicit_res = await copilot_offline.solve_stateless_async_result(
    OptimizationSolveRequest(use_case="surgical_scheduling", prompt=None, model_id="")
  )
  assert isinstance(explicit_res, Ok)
  assert explicit_res.value.solver_mode == "explicit_constraints"

  litert_res = await copilot_json.solve_stateless_async_result(
    OptimizationSolveRequest(
      use_case="service_unit",
      prompt="Add 4 beds on PCU 350",
      model_id="litert-medgemma-4b-int4",
    )
  )
  assert isinstance(litert_res, Ok)
  assert litert_res.value.solver_mode == "litert_on_device"

  # 5. Iterative session via LLM structured JSON + default client swarm combatant check
  sess_res = await copilot_json.create_session_result(
    OptimizationSessionCreate(use_case="service_unit", institution_id="stanford_childrens"),
    db_session,
    opt_user,
  )
  assert isinstance(sess_res, Ok)
  assert sess_res.value.latest_solution is not None
  assert sess_res.value.latest_solution.solver_mode == "explicit_constraints"

  iter_res = await copilot_json.iterate_session_result(
    sess_res.value.id,
    OptimizationIterationRequest(prompt="Open 4 beds on PCU 350", model_id="gemini-2.5-pro"),
    db_session,
    opt_user,
  )
  assert isinstance(iter_res, Ok)
  assert iter_res.value.solution.solver_mode == "llm_structured_json"

  # Default singleton swarm combatant matching branches (unconfigured vs configured vs non-matching)
  default_copilot = LlmOptimizationCopilotService()
  assert default_copilot._has_live_combatant_for_model("") is False
  orig_swarm = list(default_copilot.arena_client.swarm)
  orig_unconf = set(default_copilot.arena_client._unconfigured_cloud_ids)
  try:
    default_copilot.arena_client.swarm = [
      {
        "id": "unconf-1",
        "name": "Unconf 1",
        "model_name": "unconf-1",
        "provider": "openai",
        "is_local": False,
        "client": None,
      },
      {
        "id": "conf-other",
        "name": "Other",
        "model_name": "conf-other",
        "provider": "openai",
        "is_local": False,
        "client": None,
      },
      {
        "id": "conf-match",
        "name": "Match",
        "model_name": "conf-match",
        "provider": "openai",
        "is_local": False,
        "client": None,
      },
    ]
    default_copilot.arena_client._unconfigured_cloud_ids = {"unconf-1"}
    assert default_copilot._has_live_combatant_for_model("nonexistent-model-xyz") is False
    assert default_copilot._has_live_combatant_for_model("conf-match") is True
  finally:
    default_copilot.arena_client.swarm = orig_swarm
    default_copilot.arena_client._unconfigured_cloud_ids = orig_unconf

  # Direct sync _invoke_solve_fn branch
  sync_invoked = await _invoke_solve_fn(
    default_copilot.solve_stateless_result,
    OptimizationSolveRequest(use_case="service_unit"),
  )
  assert isinstance(sync_invoked, Ok)
