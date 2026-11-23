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
 * Single non-PHI unit-by-service patient-day record uploaded by hospital/clinic staff.
 * @property unit Hospital unit label (e.g., 'PCU 350').
 * @property service Clinical service name (e.g., 'General Pediatrics').
 * @property patientDays Total patient days over the reporting window (>= 0).
 * @property licensedBeds Physical bed capacity of the unit (>= 1).
 * @property isHomeUnit Whether unit is a designated home unit for service.
 */
@Serializable(with = CustomCensusRowInput.Codec::class)
data class CustomCensusRowInput(
    /** Hospital unit label (e.g., 'PCU 350'). */
    @SerialName(value = "unit") @Required val unit: kotlin.String,
    /** Clinical service name (e.g., 'General Pediatrics'). */
    @SerialName(value = "service") @Required val service: kotlin.String,
    /** Total patient days over the reporting window (>= 0). */
    @SerialName(value = "patient_days") @Required val patientDays: kotlin.Double,
    /** Physical bed capacity of the unit (>= 1). */
    @SerialName(value = "licensed_beds") @Required val licensedBeds: kotlin.Int,
    /** Whether unit is a designated home unit for service. */
    @SerialName(value = "is_home_unit") val isHomeUnit: kotlin.Boolean? = true
) {
    /** JSON object codec for [CustomCensusRowInput] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<CustomCensusRowInput>(
        "io.healthplatform.pulsequery.api.models.CustomCensusRowInput"
    ) {
        /** Serializer for `unit`. */
        private val f0_unitSer = String.serializer()
        /** Serializer for `service`. */
        private val f1_serviceSer = String.serializer()
        /** Serializer for `patient_days`. */
        private val f2_patientDaysSer = Double.serializer()
        /** Serializer for `licensed_beds`. */
        private val f3_licensedBedsSer = Int.serializer()
        /** Serializer for `is_home_unit`. */
        private val f4_isHomeUnitSer = Boolean.serializer().nullable

        /**
         * Decodes a [CustomCensusRowInput] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [CustomCensusRowInput] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): CustomCensusRowInput =
            CustomCensusRowInput(
                unit = obj.reqField(json, "unit", f0_unitSer),
                service = obj.reqField(json, "service", f1_serviceSer),
                patientDays = obj.reqField(json, "patient_days", f2_patientDaysSer),
                licensedBeds = obj.reqField(json, "licensed_beds", f3_licensedBedsSer),
                isHomeUnit = obj.optField(json, "is_home_unit", f4_isHomeUnitSer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [CustomCensusRowInput] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: CustomCensusRowInput) {
            writer.putReq("unit", f0_unitSer, value.unit)
            writer.putReq("service", f1_serviceSer, value.service)
            writer.putReq("patient_days", f2_patientDaysSer, value.patientDays)
            writer.putReq("licensed_beds", f3_licensedBedsSer, value.licensedBeds)
            writer.put("is_home_unit", f4_isHomeUnitSer, value.isHomeUnit, true)
        }
    }
}
