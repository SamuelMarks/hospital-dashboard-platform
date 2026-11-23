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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Mathematical constraint for Use Case 2 (Surgical Scheduling — BEDS & POINTS).
 * @property constraintType Use Case 2 surgical scheduling linear constraint type.
 * @property program Target surgical scheduling program ('BEDS', 'POINTS', or 'ALL').
 * @property procedureGroup Surgical procedure cohort (e.g.
 * @property recoveryUnit Target post-operative recovery unit (e.g.
 * @property dayOfWeek Target operating day.
 * @property `value` Numeric cap or bed reservation count.
 * @property rationale Clinical rationale for the surgical scheduling constraint.
 */
@Serializable(with = SurgicalScheduleConstraint.Codec::class)
data class SurgicalScheduleConstraint(
    /** Use Case 2 surgical scheduling linear constraint type. */
    @SerialName(value = "constraint_type") @Required val constraintType: SurgicalScheduleConstraint.ConstraintType,
    /** Target surgical scheduling program ('BEDS', 'POINTS', or 'ALL'). */
    @SerialName(value = "program") val program: SurgicalScheduleConstraint.Program? = Program.ALL,
    /** Surgical procedure cohort (e.g. */
    @SerialName(value = "procedure_group") val procedureGroup: kotlin.String? = null,
    /** Target post-operative recovery unit (e.g. */
    @SerialName(value = "recovery_unit") val recoveryUnit: kotlin.String? = null,
    /** Target operating day. */
    @SerialName(value = "day_of_week") val dayOfWeek: SurgicalScheduleConstraint.DayOfWeek? = null,
    /** Numeric cap or bed reservation count. */
    @SerialName(value = "value") val `value`: kotlin.Double? = (0.0).toDouble(),
    /** Clinical rationale for the surgical scheduling constraint. */
    @SerialName(value = "rationale") val rationale: kotlin.String? = ""
) {
    /** JSON object codec for [SurgicalScheduleConstraint] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<SurgicalScheduleConstraint>(
        "io.healthplatform.pulsequery.api.models.SurgicalScheduleConstraint"
    ) {
        /** Serializer for `constraint_type`. */
        private val f0_constraintTypeSer = SurgicalScheduleConstraint.ConstraintType.serializer()
        /** Serializer for `program`. */
        private val f1_programSer = SurgicalScheduleConstraint.Program.serializer().nullable
        /** Serializer for `procedure_group`. */
        private val f2_procedureGroupSer = String.serializer().nullable
        /** Serializer for `recovery_unit`. */
        private val f3_recoveryUnitSer = String.serializer().nullable
        /** Serializer for `day_of_week`. */
        private val f4_dayOfWeekSer = SurgicalScheduleConstraint.DayOfWeek.serializer().nullable
        /** Serializer for `value`. */
        private val f5_valueSer = Double.serializer().nullable
        /** Serializer for `rationale`. */
        private val f6_rationaleSer = String.serializer().nullable

        /**
         * Decodes a [SurgicalScheduleConstraint] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SurgicalScheduleConstraint] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SurgicalScheduleConstraint =
            SurgicalScheduleConstraint(
                constraintType = obj.reqField(json, "constraint_type", f0_constraintTypeSer),
                program = obj.optField(json, "program", f1_programSer, Program.ALL),
                procedureGroup = obj.optField(json, "procedure_group", f2_procedureGroupSer, null),
                recoveryUnit = obj.optField(json, "recovery_unit", f3_recoveryUnitSer, null),
                dayOfWeek = obj.optField(json, "day_of_week", f4_dayOfWeekSer, null),
                `value` = obj.optField(json, "value", f5_valueSer, 0.0),
                rationale = obj.optField(json, "rationale", f6_rationaleSer, "")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SurgicalScheduleConstraint] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SurgicalScheduleConstraint) {
            writer.putReq("constraint_type", f0_constraintTypeSer, value.constraintType)
            writer.put("program", f1_programSer, value.program, Program.ALL)
            writer.put("procedure_group", f2_procedureGroupSer, value.procedureGroup, null)
            writer.put("recovery_unit", f3_recoveryUnitSer, value.recoveryUnit, null)
            writer.put("day_of_week", f4_dayOfWeekSer, value.dayOfWeek, null)
            writer.put("value", f5_valueSer, value.`value`, 0.0)
            writer.put("rationale", f6_rationaleSer, value.rationale, "")
        }
    }

    /**
     * Use Case 2 surgical scheduling linear constraint type.
     *
     * @property value Wire string representation of [ConstraintType].
     */
    @Serializable
    enum class ConstraintType(/** Wire string representation of [ConstraintType]. */ val value: kotlin.String) {
        /** Serialized [ConstraintType] constant for `"max_daily_postop_admits"`. */
        @SerialName(value = "max_daily_postop_admits") max_daily_postop_admits("max_daily_postop_admits"),
        /** Serialized [ConstraintType] constant for `"lock_procedure_day"`. */
        @SerialName(value = "lock_procedure_day") lock_procedure_day("lock_procedure_day"),
        /** Serialized [ConstraintType] constant for `"prohibit_procedure_day"`. */
        @SerialName(value = "prohibit_procedure_day") prohibit_procedure_day("prohibit_procedure_day"),
        /** Serialized [ConstraintType] constant for `"reserve_emergency_beds"`. */
        @SerialName(value = "reserve_emergency_beds") reserve_emergency_beds("reserve_emergency_beds"),
        /** Serialized [ConstraintType] constant for `"surgeon_block_cap"`. */
        @SerialName(value = "surgeon_block_cap") surgeon_block_cap("surgeon_block_cap")
    }
    /**
     * Target surgical scheduling program ('BEDS', 'POINTS', or 'ALL').
     *
     * @property value Wire string representation of [Program].
     */
    @Serializable
    enum class Program(/** Wire string representation of [Program]. */ val value: kotlin.String) {
        /** Serialized [Program] constant for `"BEDS"`. */
        @SerialName(value = "BEDS") BEDS("BEDS"),
        /** Serialized [Program] constant for `"POINTS"`. */
        @SerialName(value = "POINTS") POINTS("POINTS"),
        /** Serialized [Program] constant for `"ALL"`. */
        @SerialName(value = "ALL") ALL("ALL")
    }
    /**
     * Enumerated values for [dayOfWeek].
     *
     * @property value Wire string representation of [DayOfWeek].
     */
    @Serializable
    enum class DayOfWeek(/** Wire string representation of [DayOfWeek]. */ val value: kotlin.String) {
        /** Serialized [DayOfWeek] constant for `"Mon"`. */
        @SerialName(value = "Mon") Mon("Mon"),
        /** Serialized [DayOfWeek] constant for `"Tue"`. */
        @SerialName(value = "Tue") Tue("Tue"),
        /** Serialized [DayOfWeek] constant for `"Wed"`. */
        @SerialName(value = "Wed") Wed("Wed"),
        /** Serialized [DayOfWeek] constant for `"Thu"`. */
        @SerialName(value = "Thu") Thu("Thu"),
        /** Serialized [DayOfWeek] constant for `"Fri"`. */
        @SerialName(value = "Fri") Fri("Fri")
    }
}
