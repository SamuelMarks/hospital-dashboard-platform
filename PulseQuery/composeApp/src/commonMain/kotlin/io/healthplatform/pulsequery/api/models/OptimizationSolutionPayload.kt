/**
 * Generated OpenAPI Multiplatform model definitions for PulseQuery.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "EnumNaming"
)

package io.healthplatform.pulsequery.api.models

import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer
import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter
import io.healthplatform.pulsequery.api.infrastructure.optField
import io.healthplatform.pulsequery.api.infrastructure.reqField
import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Unified JAX/MPAX optimization result payload across all three clinical use cases.
 * @property useCase Clinical optimization use case that was solved.
 * @property objectiveValue Optimal linear-program objective value from MPAX.
 * @property solveTimeMs JAX/MPAX solver execution duration in milliseconds.
 * @property desEvaluation Quantitative JAX DES comparison against the expert baseline.
 * @property institutionId Target hospital institution identifier.
 * @property solverStatus MPAX primal-dual solver convergence status.
 * @property solverMode Constraint translation and solver dispatch mode ('llm_structured_json', 'litert_on_device', 'explicit_constraints', or 'deterministic_regex_fallback').
 * @property serviceUnitAssignments Service-unit assignments for Use Case 1.
 * @property surgicalScheduleAssignments Surgical block assignments for Use Case 2.
 * @property staffingAssignments Clinician staffing shift assignments for Use Case 3.
 * @property appliedServiceConstraints Active Use Case 1 linear constraints applied during the solve.
 * @property appliedSurgicalConstraints Active Use Case 2 linear constraints applied during the solve.
 * @property appliedStaffingConstraints Active Use Case 3 linear constraints applied during the solve.
 * @property clarifyingQuestions Clarifying prompts surfaced when a user's request is underspecified.
 */
@Serializable(with = OptimizationSolutionPayload.Codec::class)
data class OptimizationSolutionPayload(
    /** Clinical optimization use case that was solved. */
    @SerialName(value = "use_case") @Required val useCase: OptimizationUseCase,
    /** Optimal linear-program objective value from MPAX. */
    @SerialName(value = "objective_value") @Required val objectiveValue: kotlin.Double,
    /** JAX/MPAX solver execution duration in milliseconds. */
    @SerialName(value = "solve_time_ms") @Required val solveTimeMs: kotlin.Double,
    /** Quantitative JAX DES comparison against the expert baseline. */
    @SerialName(value = "des_evaluation") @Required val desEvaluation: DesEvaluationSummary,
    /** Target hospital institution identifier. */
    @SerialName(value = "institution_id") val institutionId: kotlin.String? = "stanford_childrens",
    /** MPAX primal-dual solver convergence status. */
    @SerialName(value = "solver_status") val solverStatus: OptimizationSolutionPayload.SolverStatus? = SolverStatus.OPTIMAL,
    /** Constraint translation and solver dispatch mode ('llm_structured_json', 'litert_on_device', 'explicit_constraints', or 'deterministic_regex_fallback'). */
    @SerialName(value = "solver_mode") val solverMode: OptimizationSolutionPayload.SolverMode? = SolverMode.explicit_constraints,
    /** Service-unit assignments for Use Case 1. */
    @SerialName(value = "service_unit_assignments") val serviceUnitAssignments: kotlin.collections.List<ServiceUnitAssignmentRow>? = null,
    /** Surgical block assignments for Use Case 2. */
    @SerialName(value = "surgical_schedule_assignments") val surgicalScheduleAssignments: kotlin.collections.List<SurgicalBlockAssignmentRow>? = null,
    /** Clinician staffing shift assignments for Use Case 3. */
    @SerialName(value = "staffing_assignments") val staffingAssignments: kotlin.collections.List<StaffingShiftAssignmentRow>? = null,
    /** Active Use Case 1 linear constraints applied during the solve. */
    @SerialName(value = "applied_service_constraints") val appliedServiceConstraints: kotlin.collections.List<ServiceUnitConstraint>? = null,
    /** Active Use Case 2 linear constraints applied during the solve. */
    @SerialName(value = "applied_surgical_constraints") val appliedSurgicalConstraints: kotlin.collections.List<SurgicalScheduleConstraint>? = null,
    /** Active Use Case 3 linear constraints applied during the solve. */
    @SerialName(value = "applied_staffing_constraints") val appliedStaffingConstraints: kotlin.collections.List<StaffingConstraint>? = null,
    /** Clarifying prompts surfaced when a user's request is underspecified. */
    @SerialName(value = "clarifying_questions") val clarifyingQuestions: kotlin.collections.List<kotlin.String>? = null
) {
    /** JSON object codec for [OptimizationSolutionPayload] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<OptimizationSolutionPayload>(
        "io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload"
    ) {
        /** Serializer for `use_case`. */
        private val f0_useCaseSer = OptimizationUseCase.serializer()
        /** Serializer for `objective_value`. */
        private val f1_objectiveValueSer = Double.serializer()
        /** Serializer for `solve_time_ms`. */
        private val f2_solveTimeMsSer = Double.serializer()
        /** Serializer for `des_evaluation`. */
        private val f3_desEvaluationSer = DesEvaluationSummary.serializer()
        /** Serializer for `institution_id`. */
        private val f4_institutionIdSer = String.serializer().nullable
        /** Serializer for `solver_status`. */
        private val f5_solverStatusSer = OptimizationSolutionPayload.SolverStatus.serializer().nullable
        /** Serializer for `solver_mode`. */
        private val f6_solverModeSer = OptimizationSolutionPayload.SolverMode.serializer().nullable
        /** Serializer for `service_unit_assignments`. */
        private val f7_serviceUnitAssignmentsSer = ListSerializer(ServiceUnitAssignmentRow.serializer()).nullable
        /** Serializer for `surgical_schedule_assignments`. */
        private val f8_surgicalScheduleAssignmentsSer = ListSerializer(SurgicalBlockAssignmentRow.serializer()).nullable
        /** Serializer for `staffing_assignments`. */
        private val f9_staffingAssignmentsSer = ListSerializer(StaffingShiftAssignmentRow.serializer()).nullable
        /** Serializer for `applied_service_constraints`. */
        private val f10_appliedServiceConstraintsSer = ListSerializer(ServiceUnitConstraint.serializer()).nullable
        /** Serializer for `applied_surgical_constraints`. */
        private val f11_appliedSurgicalConstraintsSer = ListSerializer(SurgicalScheduleConstraint.serializer()).nullable
        /** Serializer for `applied_staffing_constraints`. */
        private val f12_appliedStaffingConstraintsSer = ListSerializer(StaffingConstraint.serializer()).nullable
        /** Serializer for `clarifying_questions`. */
        private val f13_clarifyingQuestionsSer = ListSerializer(String.serializer()).nullable

        /**
         * Decodes a [OptimizationSolutionPayload] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationSolutionPayload] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationSolutionPayload =
            OptimizationSolutionPayload(
                useCase = obj.reqField(json, "use_case", f0_useCaseSer),
                objectiveValue = obj.reqField(json, "objective_value", f1_objectiveValueSer),
                solveTimeMs = obj.reqField(json, "solve_time_ms", f2_solveTimeMsSer),
                desEvaluation = obj.reqField(json, "des_evaluation", f3_desEvaluationSer),
                institutionId = obj.optField(json, "institution_id", f4_institutionIdSer, "stanford_childrens"),
                solverStatus = obj.optField(json, "solver_status", f5_solverStatusSer, SolverStatus.OPTIMAL),
                solverMode = obj.optField(json, "solver_mode", f6_solverModeSer, SolverMode.explicit_constraints),
                serviceUnitAssignments = obj.optField(json, "service_unit_assignments", f7_serviceUnitAssignmentsSer, null),
                surgicalScheduleAssignments = obj.optField(json, "surgical_schedule_assignments", f8_surgicalScheduleAssignmentsSer, null),
                staffingAssignments = obj.optField(json, "staffing_assignments", f9_staffingAssignmentsSer, null),
                appliedServiceConstraints = obj.optField(json, "applied_service_constraints", f10_appliedServiceConstraintsSer, null),
                appliedSurgicalConstraints = obj.optField(json, "applied_surgical_constraints", f11_appliedSurgicalConstraintsSer, null),
                appliedStaffingConstraints = obj.optField(json, "applied_staffing_constraints", f12_appliedStaffingConstraintsSer, null),
                clarifyingQuestions = obj.optField(json, "clarifying_questions", f13_clarifyingQuestionsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationSolutionPayload] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationSolutionPayload) {
            writer.putReq("use_case", f0_useCaseSer, value.useCase)
            writer.putReq("objective_value", f1_objectiveValueSer, value.objectiveValue)
            writer.putReq("solve_time_ms", f2_solveTimeMsSer, value.solveTimeMs)
            writer.putReq("des_evaluation", f3_desEvaluationSer, value.desEvaluation)
            writer.put("institution_id", f4_institutionIdSer, value.institutionId, "stanford_childrens")
            writer.put("solver_status", f5_solverStatusSer, value.solverStatus, SolverStatus.OPTIMAL)
            writer.put("solver_mode", f6_solverModeSer, value.solverMode, SolverMode.explicit_constraints)
            writer.put("service_unit_assignments", f7_serviceUnitAssignmentsSer, value.serviceUnitAssignments, null)
            writer.put("surgical_schedule_assignments", f8_surgicalScheduleAssignmentsSer, value.surgicalScheduleAssignments, null)
            writer.put("staffing_assignments", f9_staffingAssignmentsSer, value.staffingAssignments, null)
            writer.put("applied_service_constraints", f10_appliedServiceConstraintsSer, value.appliedServiceConstraints, null)
            writer.put("applied_surgical_constraints", f11_appliedSurgicalConstraintsSer, value.appliedSurgicalConstraints, null)
            writer.put("applied_staffing_constraints", f12_appliedStaffingConstraintsSer, value.appliedStaffingConstraints, null)
            writer.put("clarifying_questions", f13_clarifyingQuestionsSer, value.clarifyingQuestions, null)
        }
    }

    /**
     * MPAX primal-dual solver convergence status.
     *
     * @property value Wire string representation of [SolverStatus].
     */
    @Serializable
    enum class SolverStatus(/** Wire string representation of [SolverStatus]. */ val value: kotlin.String) {
        /** Serialized [SolverStatus] constant for `"OPTIMAL"`. */
        @SerialName(value = "OPTIMAL") OPTIMAL("OPTIMAL"),
        /** Serialized [SolverStatus] constant for `"FEASIBLE"`. */
        @SerialName(value = "FEASIBLE") FEASIBLE("FEASIBLE"),
        /** Serialized [SolverStatus] constant for `"INFEASIBLE"`. */
        @SerialName(value = "INFEASIBLE") INFEASIBLE("INFEASIBLE")
    }
    /**
     * Constraint translation and solver dispatch mode ('llm_structured_json', 'litert_on_device', 'explicit_constraints', or 'deterministic_regex_fallback').
     *
     * @property value Wire string representation of [SolverMode].
     */
    @Serializable
    enum class SolverMode(/** Wire string representation of [SolverMode]. */ val value: kotlin.String) {
        /** Serialized [SolverMode] constant for `"llm_structured_json"`. */
        @SerialName(value = "llm_structured_json") llm_structured_json("llm_structured_json"),
        /** Serialized [SolverMode] constant for `"litert_on_device"`. */
        @SerialName(value = "litert_on_device") litert_on_device("litert_on_device"),
        /** Serialized [SolverMode] constant for `"explicit_constraints"`. */
        @SerialName(value = "explicit_constraints") explicit_constraints("explicit_constraints"),
        /** Serialized [SolverMode] constant for `"deterministic_regex_fallback"`. */
        @SerialName(value = "deterministic_regex_fallback") deterministic_regex_fallback("deterministic_regex_fallback")
    }
}
