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
 * Mathematical constraint for Use Case 3 (Physician & Nurse Scheduling Optimization).
 * @property constraintType Use Case 3 clinician staffing linear constraint type.
 * @property unit Target unit or `'ALL'` for cross-unit rules.
 * @property providerRole Clinical provider category ('RN', 'MD', 'NP_PA', 'FLOAT_RN').
 * @property `value` Numeric ratio, shift cap, or seasonal multiplier.
 * @property rationale Clinical burnout or productivity rationale.
 */
@Serializable(with = StaffingConstraint.Codec::class)
data class StaffingConstraint(
    /** Use Case 3 clinician staffing linear constraint type. */
    @SerialName(value = "constraint_type") @Required val constraintType: StaffingConstraint.ConstraintType,
    /** Target unit or `'ALL'` for cross-unit rules. */
    @SerialName(value = "unit") val unit: kotlin.String? = null,
    /** Clinical provider category ('RN', 'MD', 'NP_PA', 'FLOAT_RN'). */
    @SerialName(value = "provider_role") val providerRole: StaffingConstraint.ProviderRole? = ProviderRole.RN,
    /** Numeric ratio, shift cap, or seasonal multiplier. */
    @SerialName(value = "value") val `value`: kotlin.Double? = (0.0).toDouble(),
    /** Clinical burnout or productivity rationale. */
    @SerialName(value = "rationale") val rationale: kotlin.String? = ""
) {
    /** JSON object codec for [StaffingConstraint] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<StaffingConstraint>(
        "io.healthplatform.pulsequery.api.models.StaffingConstraint"
    ) {
        /** Serializer for `constraint_type`. */
        private val f0_constraintTypeSer = StaffingConstraint.ConstraintType.serializer()
        /** Serializer for `unit`. */
        private val f1_unitSer = String.serializer().nullable
        /** Serializer for `provider_role`. */
        private val f2_providerRoleSer = StaffingConstraint.ProviderRole.serializer().nullable
        /** Serializer for `value`. */
        private val f3_valueSer = Double.serializer().nullable
        /** Serializer for `rationale`. */
        private val f4_rationaleSer = String.serializer().nullable

        /**
         * Decodes a [StaffingConstraint] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [StaffingConstraint] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): StaffingConstraint =
            StaffingConstraint(
                constraintType = obj.reqField(json, "constraint_type", f0_constraintTypeSer),
                unit = obj.optField(json, "unit", f1_unitSer, null),
                providerRole = obj.optField(json, "provider_role", f2_providerRoleSer, ProviderRole.RN),
                `value` = obj.optField(json, "value", f3_valueSer, 0.0),
                rationale = obj.optField(json, "rationale", f4_rationaleSer, "")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [StaffingConstraint] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: StaffingConstraint) {
            writer.putReq("constraint_type", f0_constraintTypeSer, value.constraintType)
            writer.put("unit", f1_unitSer, value.unit, null)
            writer.put("provider_role", f2_providerRoleSer, value.providerRole, ProviderRole.RN)
            writer.put("value", f3_valueSer, value.`value`, 0.0)
            writer.put("rationale", f4_rationaleSer, value.rationale, "")
        }
    }

    /**
     * Use Case 3 clinician staffing linear constraint type.
     *
     * @property value Wire string representation of [ConstraintType].
     */
    @Serializable
    enum class ConstraintType(/** Wire string representation of [ConstraintType]. */ val value: kotlin.String) {
        /** Serialized [ConstraintType] constant for `"max_overtime_shifts"`. */
        @SerialName(value = "max_overtime_shifts") max_overtime_shifts("max_overtime_shifts"),
        /** Serialized [ConstraintType] constant for `"max_a_days"`. */
        @SerialName(value = "max_a_days") max_a_days("max_a_days"),
        /** Serialized [ConstraintType] constant for `"min_nurse_to_patient_ratio"`. */
        @SerialName(value = "min_nurse_to_patient_ratio") min_nurse_to_patient_ratio("min_nurse_to_patient_ratio"),
        /** Serialized [ConstraintType] constant for `"float_pool_cap"`. */
        @SerialName(value = "float_pool_cap") float_pool_cap("float_pool_cap"),
        /** Serialized [ConstraintType] constant for `"seasonality_surge_multiplier"`. */
        @SerialName(value = "seasonality_surge_multiplier") seasonality_surge_multiplier("seasonality_surge_multiplier")
    }
    /**
     * Clinical provider category ('RN', 'MD', 'NP_PA', 'FLOAT_RN').
     *
     * @property value Wire string representation of [ProviderRole].
     */
    @Serializable
    enum class ProviderRole(/** Wire string representation of [ProviderRole]. */ val value: kotlin.String) {
        /** Serialized [ProviderRole] constant for `"RN"`. */
        @SerialName(value = "RN") RN("RN"),
        /** Serialized [ProviderRole] constant for `"MD"`. */
        @SerialName(value = "MD") MD("MD"),
        /** Serialized [ProviderRole] constant for `"NP_PA"`. */
        @SerialName(value = "NP_PA") NP_PA("NP_PA"),
        /** Serialized [ProviderRole] constant for `"FLOAT_RN"`. */
        @SerialName(value = "FLOAT_RN") FLOAT_RN("FLOAT_RN")
    }
}
