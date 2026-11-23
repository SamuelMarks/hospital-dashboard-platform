"""Tests for core i18n."""

from pathlib import Path

from app.core.i18n import Translator, get_translated_message


def test_translator_fallback() -> None:
  """Verifies `get_translated_message` and `Translator.get_message` across valid, fallback, and malformed locales."""
  msg = get_translated_message("en-US", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test complex Accept-Language
  msg = get_translated_message("es-ES,es;q=0.9,en;q=0.8", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  # Test complex Accept-Language with bad format
  msg = get_translated_message("es-ES;", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  msg = get_translated_message("es-ES-bad", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  # Test completely bad accept lang format
  msg = get_translated_message(";", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  msg = get_translated_message("-", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  msg = get_translated_message("-", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test French locale translation and missing language fallback to default
  msg = get_translated_message("fr-FR", "error.invalid_credentials")
  assert msg == "Adresse e-mail ou mot de passe incorrect"
  msg = get_translated_message("pt-BR", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test unknown language falling back to en where key missing defaults to key
  msg = get_translated_message("zh", "some.weird.key")
  assert msg == "some.weird.key"

  # Test none language
  msg = get_translated_message(None, "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test empty string language
  msg = get_translated_message("", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test multiple languages where first is skipped because empty
  msg = get_translated_message(",es", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test multiple languages where first is valid
  msg = get_translated_message("es,en-US;q=0.9", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  # Test short prefix
  msg = get_translated_message("a-b", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test es missing key
  msg = get_translated_message("es", "missing.key", "Hola Default")
  assert msg == "Hola Default"

  # Test malformed but with subparts without first
  msg = get_translated_message("-en", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  msg = get_translated_message("-a;b", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  msg = get_translated_message("a;b", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test unknown language falling back to default
  msg = get_translated_message("zh", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test malformed with no parts after split
  msg = get_translated_message("  ", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  msg = get_translated_message("a;b", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Branch missing condition: parts > 0 but not parts[0]
  msg = get_translated_message(",en", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  msg = get_translated_message("a-b;c", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  msg = get_translated_message("a-", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test valid but missing language
  msg = get_translated_message("zh-CN", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test translator without dir passed
  t = Translator()
  assert t.get_message("en", "error.invalid_credentials") == "Incorrect email or password"

  # Test translator language not in dictionary
  assert t.get_message("ru", "error.invalid_credentials") == "Incorrect email or password"

  # Test malformed but valid
  msg = get_translated_message("es;", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  # Test malformed where there's no dash but parts
  msg = get_translated_message("es;q=0.9", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  # Test malformed where first part is empty string
  msg = get_translated_message(",es", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test spanish
  msg = get_translated_message("es", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  # Test missing separator branch
  msg = get_translated_message("a", "error.invalid_credentials")
  assert msg == "Incorrect email or password"

  # Test malformed but parseable Accept-Language
  msg = get_translated_message("es;", "error.invalid_credentials")
  assert msg == "Correo o contraseña incorrectos"

  # Test missing key returns default arg
  msg = get_translated_message("en", "missing.key", "My Default")
  assert msg == "My Default"

  # Test missing key without default returns key
  msg = get_translated_message("en", "missing.key2")
  assert msg == "missing.key2"


def test_load_locales(tmp_path: Path) -> None:
  """
  Verifies `Translator.load_locales` loads valid JSON files and handles missing or corrupted files safely.

  Args:
      tmp_path (Path): Temporary directory path fixture.
  """
  import json

  locale_dir = tmp_path / "locales"
  locale_dir.mkdir()

  # Create fake locale
  es_file = locale_dir / "es.json"
  with open(es_file, "w", encoding="utf-8") as f:
    json.dump({"test.msg": "Hola mundo"}, f)

  # Create a new language file to hit self.messages[lang] = {}
  de_file = locale_dir / "de.json"
  with open(de_file, "w", encoding="utf-8") as f:
    json.dump({"test.msg": "Hallo Welt"}, f)

  t = Translator(str(locale_dir))
  assert t.get_message("es", "test.msg") == "Hola mundo"
  assert t.get_message("de", "test.msg") == "Hallo Welt"

  # Test missing file gracefully handled
  t.load_locales("/invalid/dir/path")

  import os

  # Create fake directory but it's actually a file
  not_dir = locale_dir / "not_dir"
  with open(not_dir, "w", encoding="utf-8") as f:
    f.write("text")
  t.load_locales(str(not_dir))

  # Invalid json handled gracefully
  bad_file = locale_dir / "bad.json"
  with open(bad_file, "w", encoding="utf-8") as f:
    f.write("{ bad json ")

  t.load_locales(str(locale_dir))

  # Try directory without permissions or similar error gracefully
  os.chmod(str(bad_file), 0o000)
  t.load_locales(str(locale_dir))
  os.chmod(str(bad_file), 0o644)

  # Check that the print fallback exception is hit for json decode error
  bad_json = locale_dir / "bad_format.json"
  with open(bad_json, "w", encoding="utf-8") as f:
    f.write("{ invalid")
  t.load_locales(str(locale_dir))


def test_optimization_copilot_localization_es_fr_en() -> None:
  """Verifies Optimization Copilot Quick Actions, clarifying questions, suggestions, and explanations localize across `en`, `es`, and `fr`."""
  from typing import Literal

  from app.core.i18n import format_translated_message, resolve_accept_language
  from app.core.result import Ok
  from app.schemas.optimization import InstitutionId, OptimizationSolveRequest
  from app.services.optimization.constraint_parser import detect_clarifying_questions
  from app.services.optimization.institution_profiles import (
    INSTITUTION_PROFILES,
    list_quick_actions,
  )
  from app.services.optimization.llm_optimization_copilot import llm_optimization_copilot
  from app.services.optimization.optimization_session_service import generate_clinical_explanation

  assert resolve_accept_language("es-MX,es;q=0.9", "en") == "es-MX,es;q=0.9"
  assert resolve_accept_language(None, "fr") == "fr"
  assert resolve_accept_language("   ", "   ") == "en"
  assert format_translated_message("es", "opt.clarify.staffing.2").startswith("¿Deben")

  qa_default = list_quick_actions()
  qa_es = list_quick_actions(accept_language="es")
  qa_fr = list_quick_actions(use_case="surgical_scheduling", accept_language="fr")
  assert qa_default[0].label == "Patient Days by Unit"
  assert qa_es[0].label == "Días-paciente por unidad"
  assert any("Lisser" in qa.label for qa in qa_fr)

  profile = INSTITUTION_PROFILES[InstitutionId.STANFORD_CHILDRENS]
  q_es = detect_clarifying_questions("service_unit", "make things better", profile, 0, "es")
  q_fr = detect_clarifying_questions("surgical_scheduling", "improve blocks", profile, 0, "fr")
  assert any("¿Qué unidad" in item for item in q_es)
  assert any("Quel programme" in item for item in q_fr)

  use_cases: tuple[
    Literal["service_unit", "surgical_scheduling", "staffing_optimization"],
    ...,
  ] = ("service_unit", "surgical_scheduling", "staffing_optimization")
  for uc in use_cases:
    sol_res = llm_optimization_copilot.solve_stateless_result(
      OptimizationSolveRequest(use_case=uc, institution_id="stanford_childrens"),
      accept_language="es",
    )
    assert isinstance(sol_res, Ok)
    sol = sol_res.value
    exp_es, sug_es = generate_clinical_explanation(sol, profile, "gemini-2.5-pro", "es")
    exp_fr, sug_fr = generate_clinical_explanation(sol, profile, "gemini-2.5-pro", "fr")
    assert len(sug_es) == 3
    assert len(sug_fr) == 3
    assert exp_es != exp_fr
