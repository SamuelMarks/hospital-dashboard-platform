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
 * Typed inpatient clinical service demand entry used in optimization benchmark scenarios.
 * @property service Clinical service name.
 * @property patientDays Expected patient days demanded over the planning window.
 * @property homeUnit Optional primary home unit designated for `service`.
 */
@Serializable(with = ServiceDemandEntrySchema.Codec::class)
data class ServiceDemandEntrySchema(
    /** Clinical service name. */
    @SerialName(value = "service") @Required val service: kotlin.String,
    /** Expected patient days demanded over the planning window. */
    @SerialName(value = "patient_days") val patientDays: kotlin.Double? = (0.0).toDouble(),
    /** Optional primary home unit designated for `service`. */
    @SerialName(value = "home_unit") val homeUnit: kotlin.String? = null
) {
    /** JSON object codec for [ServiceDemandEntrySchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ServiceDemandEntrySchema>(
        "io.healthplatform.pulsequery.api.models.ServiceDemandEntrySchema"
    ) {
        /** Serializer for `service`. */
        private val f0_serviceSer = String.serializer()
        /** Serializer for `patient_days`. */
        private val f1_patientDaysSer = Double.serializer().nullable
        /** Serializer for `home_unit`. */
        private val f2_homeUnitSer = String.serializer().nullable

        /**
         * Decodes a [ServiceDemandEntrySchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ServiceDemandEntrySchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ServiceDemandEntrySchema =
            ServiceDemandEntrySchema(
                service = obj.reqField(json, "service", f0_serviceSer),
                patientDays = obj.optField(json, "patient_days", f1_patientDaysSer, 0.0),
                homeUnit = obj.optField(json, "home_unit", f2_homeUnitSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ServiceDemandEntrySchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ServiceDemandEntrySchema) {
            writer.putReq("service", f0_serviceSer, value.service)
            writer.put("patient_days", f1_patientDaysSer, value.patientDays, 0.0)
            writer.put("home_unit", f2_homeUnitSer, value.homeUnit, null)
        }
    }
}
