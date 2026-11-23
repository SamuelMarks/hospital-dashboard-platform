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
 * Asynchronous Arena SQL generation job status and result schema.
 * @property jobId Unique identifier for the asynchronous Arena SQL generation job.
 * @property status Lifecycle status of the Arena SQL generation job ('pending', 'complete', 'failed').
 * @property experiment Populated `ExperimentResponse` once `status == 'complete'`.
 * @property error Error message when `status == 'failed'`.
 */
@Serializable(with = ExperimentJobResponse.Codec::class)
data class ExperimentJobResponse(
    /** Unique identifier for the asynchronous Arena SQL generation job. */
    @SerialName(value = "job_id") @Required val jobId: kotlin.String,
    /** Lifecycle status of the Arena SQL generation job ('pending', 'complete', 'failed'). */
    @SerialName(value = "status") val status: ExperimentJobResponse.Status? = Status.pending,
    /** Populated `ExperimentResponse` once `status == 'complete'`. */
    @SerialName(value = "experiment") val experiment: ExperimentResponse? = null,
    /** Error message when `status == 'failed'`. */
    @SerialName(value = "error") val error: kotlin.String? = null
) {
    /** JSON object codec for [ExperimentJobResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ExperimentJobResponse>(
        "io.healthplatform.pulsequery.api.models.ExperimentJobResponse"
    ) {
        /** Serializer for `job_id`. */
        private val f0_jobIdSer = String.serializer()
        /** Serializer for `status`. */
        private val f1_statusSer = ExperimentJobResponse.Status.serializer().nullable
        /** Serializer for `experiment`. */
        private val f2_experimentSer = ExperimentResponse.serializer().nullable
        /** Serializer for `error`. */
        private val f3_errorSer = String.serializer().nullable

        /**
         * Decodes a [ExperimentJobResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ExperimentJobResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ExperimentJobResponse =
            ExperimentJobResponse(
                jobId = obj.reqField(json, "job_id", f0_jobIdSer),
                status = obj.optField(json, "status", f1_statusSer, Status.pending),
                experiment = obj.optField(json, "experiment", f2_experimentSer, null),
                error = obj.optField(json, "error", f3_errorSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ExperimentJobResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ExperimentJobResponse) {
            writer.putReq("job_id", f0_jobIdSer, value.jobId)
            writer.put("status", f1_statusSer, value.status, Status.pending)
            writer.put("experiment", f2_experimentSer, value.experiment, null)
            writer.put("error", f3_errorSer, value.error, null)
        }
    }

    /**
     * Lifecycle status of the Arena SQL generation job ('pending', 'complete', 'failed').
     *
     * @property value Wire string representation of [Status].
     */
    @Serializable
    enum class Status(/** Wire string representation of [Status]. */ val value: kotlin.String) {
        /** Serialized [Status] constant for `"pending"`. */
        @SerialName(value = "pending") pending("pending"),
        /** Serialized [Status] constant for `"complete"`. */
        @SerialName(value = "complete") complete("complete"),
        /** Serialized [Status] constant for `"failed"`. */
        @SerialName(value = "failed") failed("failed")
    }
}
