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
 * Mathematical constraint for Use Case 1 (Service-Unit Assignments & Bed-Use Optimization).
 * @property constraintType Use Case 1 service-unit linear constraint type.
 * @property service Target clinical service (e.g.
 * @property unit Target hospital unit (e.g.
 * @property `value` Numeric bed count, delta, or capacity bound.
 * @property rationale Clinical rationale extracted from the leader's prompt.
 */
@Serializable(with = ServiceUnitConstraint.Codec::class)
data class ServiceUnitConstraint(
    /** Use Case 1 service-unit linear constraint type. */
    @SerialName(value = "constraint_type") @Required val constraintType: ServiceUnitConstraint.ConstraintType,
    /** Target clinical service (e.g. */
    @SerialName(value = "service") val service: kotlin.String? = null,
    /** Target hospital unit (e.g. */
    @SerialName(value = "unit") val unit: kotlin.String? = null,
    /** Numeric bed count, delta, or capacity bound. */
    @SerialName(value = "value") val `value`: kotlin.Double? = (0.0).toDouble(),
    /** Clinical rationale extracted from the leader's prompt. */
    @SerialName(value = "rationale") val rationale: kotlin.String? = ""
) {
    /** JSON object codec for [ServiceUnitConstraint] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ServiceUnitConstraint>(
        "io.healthplatform.pulsequery.api.models.ServiceUnitConstraint"
    ) {
        /** Serializer for `constraint_type`. */
        private val f0_constraintTypeSer = ServiceUnitConstraint.ConstraintType.serializer()
        /** Serializer for `service`. */
        private val f1_serviceSer = String.serializer().nullable
        /** Serializer for `unit`. */
        private val f2_unitSer = String.serializer().nullable
        /** Serializer for `value`. */
        private val f3_valueSer = Double.serializer().nullable
        /** Serializer for `rationale`. */
        private val f4_rationaleSer = String.serializer().nullable

        /**
         * Decodes a [ServiceUnitConstraint] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ServiceUnitConstraint] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ServiceUnitConstraint =
            ServiceUnitConstraint(
                constraintType = obj.reqField(json, "constraint_type", f0_constraintTypeSer),
                service = obj.optField(json, "service", f1_serviceSer, null),
                unit = obj.optField(json, "unit", f2_unitSer, null),
                `value` = obj.optField(json, "value", f3_valueSer, 0.0),
                rationale = obj.optField(json, "rationale", f4_rationaleSer, "")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ServiceUnitConstraint] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ServiceUnitConstraint) {
            writer.putReq("constraint_type", f0_constraintTypeSer, value.constraintType)
            writer.put("service", f1_serviceSer, value.service, null)
            writer.put("unit", f2_unitSer, value.unit, null)
            writer.put("value", f3_valueSer, value.`value`, 0.0)
            writer.put("rationale", f4_rationaleSer, value.rationale, "")
        }
    }

    /**
     * Use Case 1 service-unit linear constraint type.
     *
     * @property value Wire string representation of [ConstraintType].
     */
    @Serializable
    enum class ConstraintType(/** Wire string representation of [ConstraintType]. */ val value: kotlin.String) {
        /** Serialized [ConstraintType] constant for `"lock_service_to_unit"`. */
        @SerialName(value = "lock_service_to_unit") lock_service_to_unit("lock_service_to_unit"),
        /** Serialized [ConstraintType] constant for `"prohibit_service_on_unit"`. */
        @SerialName(value = "prohibit_service_on_unit") prohibit_service_on_unit("prohibit_service_on_unit"),
        /** Serialized [ConstraintType] constant for `"unit_capacity_delta"`. */
        @SerialName(value = "unit_capacity_delta") unit_capacity_delta("unit_capacity_delta"),
        /** Serialized [ConstraintType] constant for `"unit_capacity_override"`. */
        @SerialName(value = "unit_capacity_override") unit_capacity_override("unit_capacity_override"),
        /** Serialized [ConstraintType] constant for `"min_service_beds"`. */
        @SerialName(value = "min_service_beds") min_service_beds("min_service_beds"),
        /** Serialized [ConstraintType] constant for `"max_service_beds"`. */
        @SerialName(value = "max_service_beds") max_service_beds("max_service_beds")
    }
}
