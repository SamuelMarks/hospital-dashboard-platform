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
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Request payload allowing non-technical hospital/clinic staff to upload non-PHI census CSV or JSON rows,  calibrate operational parameters, and immediately solve a Use Case 1 MPAX bed reassignment.
 * @property hospitalName Display name for the custom hospital or clinic dataset.
 * @property csvText Optional CSV text with headers `unit,service,patient_days,licensed_beds,is_home_unit`.
 * @property rows Optional structured census rows used when csv_text is omitted.
 * @property prompt Optional natural-language constraint prompt applied to the custom census solve.
 */
@Serializable(with = CustomCensusUploadRequest.Codec::class)
data class CustomCensusUploadRequest(
    /** Display name for the custom hospital or clinic dataset. */
    @SerialName(value = "hospital_name") val hospitalName: kotlin.String? = "Custom Partner Hospital",
    /** Optional CSV text with headers `unit,service,patient_days,licensed_beds,is_home_unit`. */
    @SerialName(value = "csv_text") val csvText: kotlin.String? = null,
    /** Optional structured census rows used when csv_text is omitted. */
    @SerialName(value = "rows") val rows: kotlin.collections.List<CustomCensusRowInput>? = null,
    /** Optional natural-language constraint prompt applied to the custom census solve. */
    @SerialName(value = "prompt") val prompt: kotlin.String? = null
) {
    /** JSON object codec for [CustomCensusUploadRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<CustomCensusUploadRequest>(
        "io.healthplatform.pulsequery.api.models.CustomCensusUploadRequest"
    ) {
        /** Serializer for `hospital_name`. */
        private val f0_hospitalNameSer = String.serializer().nullable
        /** Serializer for `csv_text`. */
        private val f1_csvTextSer = String.serializer().nullable
        /** Serializer for `rows`. */
        private val f2_rowsSer = ListSerializer(CustomCensusRowInput.serializer()).nullable
        /** Serializer for `prompt`. */
        private val f3_promptSer = String.serializer().nullable

        /**
         * Decodes a [CustomCensusUploadRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [CustomCensusUploadRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): CustomCensusUploadRequest =
            CustomCensusUploadRequest(
                hospitalName = obj.optField(json, "hospital_name", f0_hospitalNameSer, "Custom Partner Hospital"),
                csvText = obj.optField(json, "csv_text", f1_csvTextSer, null),
                rows = obj.optField(json, "rows", f2_rowsSer, null),
                prompt = obj.optField(json, "prompt", f3_promptSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [CustomCensusUploadRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: CustomCensusUploadRequest) {
            writer.put("hospital_name", f0_hospitalNameSer, value.hospitalName, "Custom Partner Hospital")
            writer.put("csv_text", f1_csvTextSer, value.csvText, null)
            writer.put("rows", f2_rowsSer, value.rows, null)
            writer.put("prompt", f3_promptSer, value.prompt, null)
        }
    }
}
