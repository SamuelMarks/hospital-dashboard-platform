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
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Gold-standard extracted optimization constraint bundle across all three clinical use cases.
 * @property serviceConstraints Expected Use Case 1 service-unit assignment constraints.
 * @property surgicalConstraints Expected Use Case 2 surgical scheduling constraints.
 * @property staffingConstraints Expected Use Case 3 clinician staffing constraints.
 */
@Serializable(with = ExpectedConstraintsPayload.Codec::class)
data class ExpectedConstraintsPayload(
    /** Expected Use Case 1 service-unit assignment constraints. */
    @SerialName(value = "service_constraints") val serviceConstraints: kotlin.collections.List<ServiceUnitConstraint>? = null,
    /** Expected Use Case 2 surgical scheduling constraints. */
    @SerialName(value = "surgical_constraints") val surgicalConstraints: kotlin.collections.List<SurgicalScheduleConstraint>? = null,
    /** Expected Use Case 3 clinician staffing constraints. */
    @SerialName(value = "staffing_constraints") val staffingConstraints: kotlin.collections.List<StaffingConstraint>? = null
) {
    /** JSON object codec for [ExpectedConstraintsPayload] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ExpectedConstraintsPayload>(
        "io.healthplatform.pulsequery.api.models.ExpectedConstraintsPayload"
    ) {
        /** Serializer for `service_constraints`. */
        private val f0_serviceConstraintsSer = ListSerializer(ServiceUnitConstraint.serializer()).nullable
        /** Serializer for `surgical_constraints`. */
        private val f1_surgicalConstraintsSer = ListSerializer(SurgicalScheduleConstraint.serializer()).nullable
        /** Serializer for `staffing_constraints`. */
        private val f2_staffingConstraintsSer = ListSerializer(StaffingConstraint.serializer()).nullable

        /**
         * Decodes a [ExpectedConstraintsPayload] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ExpectedConstraintsPayload] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ExpectedConstraintsPayload =
            ExpectedConstraintsPayload(
                serviceConstraints = obj.optField(json, "service_constraints", f0_serviceConstraintsSer, null),
                surgicalConstraints = obj.optField(json, "surgical_constraints", f1_surgicalConstraintsSer, null),
                staffingConstraints = obj.optField(json, "staffing_constraints", f2_staffingConstraintsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ExpectedConstraintsPayload] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ExpectedConstraintsPayload) {
            writer.put("service_constraints", f0_serviceConstraintsSer, value.serviceConstraints, null)
            writer.put("surgical_constraints", f1_surgicalConstraintsSer, value.surgicalConstraints, null)
            writer.put("staffing_constraints", f2_staffingConstraintsSer, value.staffingConstraints, null)
        }
    }
}
