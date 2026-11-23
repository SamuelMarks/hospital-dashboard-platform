"""
Multilingual (`en`, `es`, `fr`) message catalog for the Hospital Operations Optimization Copilot.

Provides canonical translation keys for Quick Action labels/descriptions, clarifying questions,
iterative follow-up prompt suggestions, and clinician-facing JAX/MPAX solution explanations.
"""

from __future__ import annotations

_NL = chr(10)

OPTIMIZATION_I18N_MESSAGES: dict[str, dict[str, str]] = {
  "en": {
    "opt.qa.patient_days_by_unit.label": "Patient Days by Unit",
    "opt.qa.patient_days_by_unit.description": (
      "How many patient days each hospital unit had, with occupancy and capacity utilization."
    ),
    "opt.qa.patient_days_by_service.label": "Patient Days by Service",
    "opt.qa.patient_days_by_service.description": (
      "How many patient days each medical service had, including on-service vs. off-service days."
    ),
    "opt.qa.combined_analysis.label": "Combined Analysis",
    "opt.qa.combined_analysis.description": (
      "Detailed cross-breakdown of patient days by both hospital unit and medical service."
    ),
    "opt.qa.summary_statistics.label": "Summary Statistics",
    "opt.qa.summary_statistics.description": (
      "Hospital-wide census summary statistics, peak percentiles, off-service days, and diverts."
    ),
    "opt.qa.optimize_service_units.label": "Optimize Service-Unit Assignments",
    "opt.qa.optimize_service_units.description": (
      "Solve Use Case 1 in JAX/MPAX to minimize off-service days and denied transfers (diverts)."
    ),
    "opt.qa.smooth_surgical_schedule.label": "Smooth Surgical Schedule (BEDS / POINTS)",
    "opt.qa.smooth_surgical_schedule.description": (
      "Solve Use Case 2 in JAX/MPAX to smooth post-operative bed demand and reduce short-notice cancellations."
    ),
    "opt.qa.optimize_nurse_staffing.label": "Optimize Nurse & Physician Staffing",
    "opt.qa.optimize_nurse_staffing.description": (
      "Solve Use Case 3 in JAX/MPAX to reduce unexpected RN overtime, A-days, and staffing cost per patient day."
    ),
    "opt.clarify.service_unit.1": (
      "Which hospital unit should expand or contract capacity (e.g., 'Open {u1} with 10 additional beds')?"
    ),
    "opt.clarify.service_unit.2": (
      "Should a clinical service be co-located on a dedicated home unit (e.g., 'Place all {s0} patients on {u0}')?"
    ),
    "opt.clarify.surgical.1": (
      "Which surgical program (`BEDS` non-cardiac or `POINTS` cardiac) and daily recovery admission cap should apply?"
    ),
    "opt.clarify.surgical.2": (
      "How many emergency post-operative beds should remain reserved on {u0} (e.g., 'Reserve 3 emergency beds')?"
    ),
    "opt.clarify.staffing.1": (
      "What maximum weekly unexpected RN overtime cap should be enforced (e.g., 'Cap overtime shifts at 2')?"
    ),
    "opt.clarify.staffing.2": (
      "Should Administrative Days (A-days) or float-pool FTE shifts also be bounded (e.g., 'Limit A-days to 2')?"
    ),
    "opt.suggest.service_unit.1": "Place all {s0} patients on {u0} and open {u1} with 10 additional beds",
    "opt.suggest.service_unit.2": "Reserve at least 10 beds for {s1} on {u1}",
    "opt.suggest.service_unit.3": "What happens if we close 4 beds on {u0} for renovation?",
    "opt.suggest.surgical.1": "Cap daily CVICU post-op admissions for POINTS cardiac procedures at 4 cases",
    "opt.suggest.surgical.2": "Reserve 4 emergency recovery beds on PICU for trauma and urgent add-ons",
    "opt.suggest.surgical.3": "Avoid scheduling elective BEDS spine fusion procedures on Monday",
    "opt.suggest.staffing.1": "Cap unexpected RN overtime shifts at 2 per unit per week",
    "opt.suggest.staffing.2": "Expand cross-unit float pool capacity to 6 FTE shifts during winter surge",
    "opt.suggest.staffing.3": "Limit RN Administrative Days (A-days) to at most 2 per week",
    "opt.explain.service_unit": (
      f"### Service-Unit Assignment Optimization ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Off-Service Patient Days:** Reduced from **{off_manual}** (manual baseline) "
      "to **{off_mpax} patient-days** (**{off_imp}% reduction**, "
      f"capturing **{{off_att}}%** of the expert Gurobi/MPAX baseline).{_NL}"
      "- **Denied Transfer Requests (Diverts):** Reduced from **{div_manual}** "
      f"to **{{div_mpax}} diverts** (**{{div_imp}}% reduction**).{_NL}"
      "- **Propensity-Matched LOS Impact:** Saves an estimated **{saved_days} inpatient bed-days** "
      "by co-locating patients with specialized nursing teams."
    ),
    "opt.explain.surgical": (
      f"### BEDS & POINTS Surgical Schedule Smoothing ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Short-Notice Surgical Cancellations:** Reduced from **{canc_manual}** "
      f"to **{{canc_mpax}} cancellations / 6-mo** (**{{canc_imp}}% reduction**).{_NL}"
      "- **Post-Operative Demand Tail Smoothing:** Mean-to-median daily admission ratio improved from "
      "**{tail_manual}** to **{tail_mpax}** "
      "(expert baseline: **{tail_expert}**), eliminating early-week PICU/CVICU bottlenecks."
    ),
    "opt.explain.staffing": (
      f"### Cross-Unit Physician & Nurse Scheduling Optimization ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Unexpected RN Overtime Shifts:** Reduced from **{ot_manual}** "
      f"to **{{ot_mpax}} shifts/wk** (**{{ot_imp}}% burnout reduction**).{_NL}"
      "- **RN Administrative Days (A-Days Sent Home):** Reduced from **{ad_manual}** "
      f"to **{{ad_mpax}} A-days/wk** (**{{ad_imp}}% reduction**).{_NL}"
      "- **RN Staffing Cost per Patient Day:** Reduced from **${cost_manual}** "
      "to **${cost_mpax} / patient-day** (**{cost_imp}% savings**)."
    ),
  },
  "es": {
    "opt.qa.patient_days_by_unit.label": "Días-paciente por unidad",
    "opt.qa.patient_days_by_unit.description": (
      "Cuántos días-paciente registró cada unidad hospitalaria, con ocupación y utilización de capacidad."
    ),
    "opt.qa.patient_days_by_service.label": "Días-paciente por servicio",
    "opt.qa.patient_days_by_service.description": (
      "Cuántos días-paciente tuvo cada servicio clínico, desglosando asignaciones dentro y fuera de servicio."
    ),
    "opt.qa.combined_analysis.label": "Análisis combinado",
    "opt.qa.combined_analysis.description": (
      "Desglose cruzado detallado de días-paciente por unidad hospitalaria y servicio clínico."
    ),
    "opt.qa.summary_statistics.label": "Estadísticas resumidas",
    "opt.qa.summary_statistics.description": (
      "Estadísticas globales de censo hospitalario, percentiles pico, días fuera de servicio y desvíos."
    ),
    "opt.qa.optimize_service_units.label": "Optimizar asignaciones servicio-unidad",
    "opt.qa.optimize_service_units.description": (
      "Resolver el Caso de Uso 1 en JAX/MPAX para minimizar días fuera de servicio y traslados rechazados."
    ),
    "opt.qa.smooth_surgical_schedule.label": "Suavizar programación quirúrgica (BEDS / POINTS)",
    "opt.qa.smooth_surgical_schedule.description": (
      "Resolver el Caso de Uso 2 en JAX/MPAX para nivelar camas postoperatorias y reducir cancelaciones."
    ),
    "opt.qa.optimize_nurse_staffing.label": "Optimizar dotación de enfermería y médicos",
    "opt.qa.optimize_nurse_staffing.description": (
      "Resolver el Caso de Uso 3 en JAX/MPAX para reducir horas extra de RN, días A y costo por día-paciente."
    ),
    "opt.clarify.service_unit.1": (
      "¿Qué unidad hospitalaria debe ampliar o reducir su capacidad (ej., 'Abrir {u1} con 10 camas adicionales')?"
    ),
    "opt.clarify.service_unit.2": (
      "¿Debe ubicarse algún servicio clínico en su unidad base dedicada (ej., 'Ubicar {s0} en {u0}')?"
    ),
    "opt.clarify.surgical.1": (
      "¿Qué programa quirúrgico (`BEDS` no cardíaco o `POINTS` cardíaco) y límite diario de admisión aplica?"
    ),
    "opt.clarify.surgical.2": (
      "¿Cuántas camas postoperatorias de emergencia deben reservarse en {u0} (ej., 'Reservar 3 camas')?"
    ),
    "opt.clarify.staffing.1": (
      "¿Qué límite máximo semanal de horas extra imprevistas de RN debe aplicarse (ej., 'Limitar horas extra a 2')?"
    ),
    "opt.clarify.staffing.2": ("¿Deben acotarse también los Días Administrativos (días A) o turnos del grupo flotante?"),
    "opt.suggest.service_unit.1": "Ubicar todos los pacientes de {s0} en {u0} y abrir {u1} con 10 camas adicionales",
    "opt.suggest.service_unit.2": "Reservar al menos 10 camas para {s1} en {u1}",
    "opt.suggest.service_unit.3": "¿Qué ocurre si cerramos 4 camas en {u0} por renovación?",
    "opt.suggest.surgical.1": "Limitar admisiones postoperatorias diarias en CVICU para POINTS a 4 casos",
    "opt.suggest.surgical.2": "Reservar 4 camas de recuperación de emergencia en PICU para trauma y urgencias",
    "opt.suggest.surgical.3": "Evitar programar cirugías electivas BEDS de fusión espinal los lunes",
    "opt.suggest.staffing.1": "Limitar turnos de horas extra imprevistas de RN a 2 por unidad por semana",
    "opt.suggest.staffing.2": "Ampliar capacidad del grupo flotante entre unidades a 6 turnos FTE en invierno",
    "opt.suggest.staffing.3": "Limitar Días Administrativos de RN (días A) a un máximo de 2 por semana",
    "opt.explain.service_unit": (
      f"### Optimización de Asignación Servicio-Unidad ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Días-Paciente Fuera de Servicio:** Reducidos de **{off_manual}** (línea base manual) "
      "a **{off_mpax} días-paciente** (**{off_imp}% de reducción**, "
      f"alcanzando **{{off_att}}%** de la referencia experta Gurobi/MPAX).{_NL}"
      "- **Solicitudes de Traslado Rechazadas (Desvíos):** Reducidas de **{div_manual}** "
      f"a **{{div_mpax}} desvíos** (**{{div_imp}}% de reducción**).{_NL}"
      "- **Impacto en Estancia Media (LOS) por Propensión:** Ahorra aproximadamente **{saved_days} días-cama** "
      "al co-localizar pacientes con equipos especializados de enfermería."
    ),
    "opt.explain.surgical": (
      f"### Nivelación de Programación Quirúrgica BEDS y POINTS ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Cancelaciones Quirúrgicas de Última Hora:** Reducidas de **{canc_manual}** "
      f"a **{{canc_mpax}} cancelaciones / 6 meses** (**{{canc_imp}}% de reducción**).{_NL}"
      "- **Suavizado de Cola de Demanda Postoperatoria:** La razón media/mediana diaria mejoró de "
      "**{tail_manual}** a **{tail_mpax}** "
      "(referencia experta: **{tail_expert}**), eliminando cuellos de botella en PICU/CVICU."
    ),
    "opt.explain.staffing": (
      f"### Optimización de Dotación Médica y de Enfermería ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Turnos de Horas Extra Imprevistas de RN:** Reducidos de **{ot_manual}** "
      f"a **{{ot_mpax}} turnos/sem** (**{{ot_imp}}% menos agotamiento**).{_NL}"
      "- **Días Administrativos de RN (Días A):** Reducidos de **{ad_manual}** "
      f"a **{{ad_mpax}} días A/sem** (**{{ad_imp}}% de reducción**).{_NL}"
      "- **Costo de Enfermería por Día-Paciente:** Reducido de **${cost_manual}** "
      "a **${cost_mpax} / día-paciente** (**{cost_imp}% de ahorro**)."
    ),
  },
  "fr": {
    "opt.qa.patient_days_by_unit.label": "Journées-patients par unité",
    "opt.qa.patient_days_by_unit.description": (
      "Nombre de journées-patients par unité hospitalière, avec taux d'occupation et capacité utilisée."
    ),
    "opt.qa.patient_days_by_service.label": "Journées-patients par service",
    "opt.qa.patient_days_by_service.description": (
      "Nombre de journées-patients par service médical, incluant les placements dans et hors service."
    ),
    "opt.qa.combined_analysis.label": "Analyse combinée",
    "opt.qa.combined_analysis.description": (
      "Répartition croisée détaillée des journées-patients par unité hospitalière et service médical."
    ),
    "opt.qa.summary_statistics.label": "Statistiques récapitulatives",
    "opt.qa.summary_statistics.description": (
      "Statistiques globales du recensement hospitalier, centiles de pointe, journées hors service et délestages."
    ),
    "opt.qa.optimize_service_units.label": "Optimiser les affectations service-unité",
    "opt.qa.optimize_service_units.description": (
      "Résoudre le Cas d'Usage 1 sous JAX/MPAX pour minimiser les journées hors service et les transferts refusés."
    ),
    "opt.qa.smooth_surgical_schedule.label": "Lisser le programme chirurgical (BEDS / POINTS)",
    "opt.qa.smooth_surgical_schedule.description": (
      "Résoudre le Cas d'Usage 2 sous JAX/MPAX pour lisser la demande postopératoire et réduire les annulations."
    ),
    "opt.qa.optimize_nurse_staffing.label": "Optimiser les effectifs infirmiers et médicaux",
    "opt.qa.optimize_nurse_staffing.description": (
      "Résoudre le Cas d'Usage 3 sous JAX/MPAX pour réduire les heures supplémentaires RN, jours A et coûts."
    ),
    "opt.clarify.service_unit.1": (
      "Quelle unité hospitalière doit augmenter ou réduire sa capacité (ex. « Ouvrir {u1} avec 10 lits ») ?"
    ),
    "opt.clarify.service_unit.2": (
      "Un service clinique doit-il être regroupé sur son unité dédiée (ex. « Placer {s0} sur {u0} ») ?"
    ),
    "opt.clarify.surgical.1": (
      "Quel programme chirurgical (`BEDS` non cardiaque ou `POINTS` cardiaque) et plafond quotidien appliquer ?"
    ),
    "opt.clarify.surgical.2": (
      "Combien de lits postopératoires d'urgence faut-il réserver sur {u0} (ex. « Réserver 3 lits ») ?"
    ),
    "opt.clarify.staffing.1": (
      "Quel plafond hebdomadaire d'heures supplémentaires RN imprévues imposer (ex. « Plafonner à 2 gardes ») ?"
    ),
    "opt.clarify.staffing.2": (
      "Faut-il également borner les Jours Administratifs (jours A) ou l'équipe de suppléance inter-unités ?"
    ),
    "opt.suggest.service_unit.1": "Placer tous les patients {s0} sur {u0} et ouvrir {u1} avec 10 lits supplémentaires",
    "opt.suggest.service_unit.2": "Réserver au moins 10 lits pour {s1} sur {u1}",
    "opt.suggest.service_unit.3": "Que se passe-t-il si nous fermons 4 lits sur {u0} pour rénovation ?",
    "opt.suggest.surgical.1": "Plafonner les admissions postopératoires quotidiennes CVICU POINTS à 4 cas",
    "opt.suggest.surgical.2": "Réserver 4 lits de réveil d'urgence en PICU pour la traumatologie",
    "opt.suggest.surgical.3": "Éviter de programmer les arthrodèses électives BEDS le lundi",
    "opt.suggest.staffing.1": "Plafonner les gardes supplémentaires RN imprévues à 2 par unité et par semaine",
    "opt.suggest.staffing.2": "Porter la capacité du pool flottant inter-unités à 6 ETP durant le pic hivernal",
    "opt.suggest.staffing.3": "Limiter les Jours Administratifs infirmiers (jours A) à 2 maximum par semaine",
    "opt.explain.service_unit": (
      f"### Optimisation des Affectations Service-Unité ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Journées-Patients Hors Service :** Réduites de **{off_manual}** (référence manuelle) "
      "à **{off_mpax} journées-patients** (**{off_imp}% de réduction**, "
      f"capturant **{{off_att}}%** de la référence experte Gurobi/MPAX).{_NL}"
      "- **Demandes de Transfert Refusées (Délestages) :** Réduites de **{div_manual}** "
      f"à **{{div_mpax}} délestages** (**{{div_imp}}% de réduction**).{_NL}"
      "- **Impact DMS Apparié par Propension :** Économise environ **{saved_days} journées-lits** "
      "en regroupant les patients auprès d'équipes infirmières spécialisées."
    ),
    "opt.explain.surgical": (
      f"### Lissage du Programme Chirurgical BEDS & POINTS ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Annulations Chirurgicales de Dernière Minute :** Réduites de **{canc_manual}** "
      f"à **{{canc_mpax}} annulations / 6 mois** (**{{canc_imp}}% de réduction**).{_NL}"
      "- **Lissage de la Queue Postopératoire :** Le ratio moyenne/médiane quotidien s'améliore de "
      "**{tail_manual}** à **{tail_mpax}** "
      "(référence experte : **{tail_expert}**), éliminant les goulets d'étranglement PICU/CVICU."
    ),
    "opt.explain.staffing": (
      f"### Optimisation des Plannings Médicaux et Infirmiers ({{short_name}} · `{{model_id}}`){_NL}{_NL}"
      "- **Heures Supplémentaires RN Imprévues :** Réduites de **{ot_manual}** "
      f"à **{{ot_mpax}} gardes/sem** (**{{ot_imp}}% d'épuisement en moins**).{_NL}"
      "- **Jours Administratifs RN (Jours A) :** Réduits de **{ad_manual}** "
      f"à **{{ad_mpax}} jours A/sem** (**{{ad_imp}}% de réduction**).{_NL}"
      "- **Coût Infirmier par Journée-Patient :** Réduit de **${cost_manual}** "
      "à **${cost_mpax} / journée-patient** (**{cost_imp}% d'économie**)."
    ),
  },
}

__all__ = ["OPTIMIZATION_I18N_MESSAGES"]
