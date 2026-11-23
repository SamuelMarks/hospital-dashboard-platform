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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Request payload for executing a deterministic Quick Action (`patient_days_by_unit`, etc.).
 * @property institutionId Target hospital institution profile ID.
 * @property useCase Active optimization use case.
 * @property unitFilter Optional specific hospital unit filter for targeted census queries.
 * @property serviceFilter Optional specific clinical service filter for targeted census queries.
 */
@Serializable(with = QuickActionExecutionRequest.Codec::class)
data class QuickActionExecutionRequest(
    /** Target hospital institution profile ID. */
    @SerialName(value = "institution_id") val institutionId: kotlin.String? = "stanford_childrens",
    /** Active optimization use case. */
    @SerialName(value = "use_case") val useCase: OptimizationUseCase? = null,
    /** Optional specific hospital unit filter for targeted census queries. */
    @SerialName(value = "unit_filter") val unitFilter: kotlin.String? = null,
    /** Optional specific clinical service filter for targeted census queries. */
    @SerialName(value = "service_filter") val serviceFilter: kotlin.String? = null
) {
    /** JSON object codec for [QuickActionExecutionRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<QuickActionExecutionRequest>(
        "io.healthplatform.pulsequery.api.models.QuickActionExecutionRequest"
    ) {
        /** Serializer for `institution_id`. */
        private val f0_institutionIdSer = String.serializer().nullable
        /** Serializer for `use_case`. */
        private val f1_useCaseSer = OptimizationUseCase.serializer().nullable
        /** Serializer for `unit_filter`. */
        private val f2_unitFilterSer = String.serializer().nullable
        /** Serializer for `service_filter`. */
        private val f3_serviceFilterSer = String.serializer().nullable

        /**
         * Decodes a [QuickActionExecutionRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [QuickActionExecutionRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): QuickActionExecutionRequest =
            QuickActionExecutionRequest(
                institutionId = obj.optField(json, "institution_id", f0_institutionIdSer, "stanford_childrens"),
                useCase = obj.optField(json, "use_case", f1_useCaseSer, null),
                unitFilter = obj.optField(json, "unit_filter", f2_unitFilterSer, null),
                serviceFilter = obj.optField(json, "service_filter", f3_serviceFilterSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [QuickActionExecutionRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: QuickActionExecutionRequest) {
            writer.put("institution_id", f0_institutionIdSer, value.institutionId, "stanford_childrens")
            writer.put("use_case", f1_useCaseSer, value.useCase, null)
            writer.put("unit_filter", f2_unitFilterSer, value.unitFilter, null)
            writer.put("service_filter", f3_serviceFilterSer, value.serviceFilter, null)
        }
    }
}
