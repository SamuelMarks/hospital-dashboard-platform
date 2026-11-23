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
 * Strongly typed request payload for refreshing a single widget (`POST /dashboards/{id}/widgets/{wid}/refresh`).
 * @property globalParams Optional nested global filter parameters model.
 * @property naturalText Optional user-entered natural language prompt or raw SQL query.
 * @property processor Optional processor override (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`).
 * @property dept Optional clinical department filter shorthand.
 * @property department Optional department filter shorthand.
 * @property service Optional clinical service filter shorthand.
 * @property startDate Optional start date filter shorthand (`YYYY-MM-DD`).
 * @property endDate Optional end date filter shorthand (`YYYY-MM-DD`).
 * @property unit Optional hospital unit filter shorthand.
 */
@Serializable(with = WidgetRefreshRequest.Codec::class)
data class WidgetRefreshRequest(
    /** Optional nested global filter parameters model. */
    @SerialName(value = "global_params") val globalParams: GlobalFilterParams? = null,
    /** Optional user-entered natural language prompt or raw SQL query. */
    @SerialName(value = "natural_text") val naturalText: kotlin.String? = null,
    /** Optional processor override (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`). */
    @SerialName(value = "processor") val processor: kotlin.String? = null,
    /** Optional clinical department filter shorthand. */
    @SerialName(value = "dept") val dept: kotlin.String? = null,
    /** Optional department filter shorthand. */
    @SerialName(value = "department") val department: kotlin.String? = null,
    /** Optional clinical service filter shorthand. */
    @SerialName(value = "service") val service: kotlin.String? = null,
    /** Optional start date filter shorthand (`YYYY-MM-DD`). */
    @SerialName(value = "start_date") val startDate: kotlin.String? = null,
    /** Optional end date filter shorthand (`YYYY-MM-DD`). */
    @SerialName(value = "end_date") val endDate: kotlin.String? = null,
    /** Optional hospital unit filter shorthand. */
    @SerialName(value = "unit") val unit: kotlin.String? = null
) {
    /** JSON object codec for [WidgetRefreshRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<WidgetRefreshRequest>(
        "io.healthplatform.pulsequery.api.models.WidgetRefreshRequest"
    ) {
        /** Serializer for `global_params`. */
        private val f0_globalParamsSer = GlobalFilterParams.serializer().nullable
        /** Serializer for `natural_text`. */
        private val f1_naturalTextSer = String.serializer().nullable
        /** Serializer for `processor`. */
        private val f2_processorSer = String.serializer().nullable
        /** Serializer for `dept`. */
        private val f3_deptSer = String.serializer().nullable
        /** Serializer for `department`. */
        private val f4_departmentSer = String.serializer().nullable
        /** Serializer for `service`. */
        private val f5_serviceSer = String.serializer().nullable
        /** Serializer for `start_date`. */
        private val f6_startDateSer = String.serializer().nullable
        /** Serializer for `end_date`. */
        private val f7_endDateSer = String.serializer().nullable
        /** Serializer for `unit`. */
        private val f8_unitSer = String.serializer().nullable

        /**
         * Decodes a [WidgetRefreshRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [WidgetRefreshRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): WidgetRefreshRequest =
            WidgetRefreshRequest(
                globalParams = obj.optField(json, "global_params", f0_globalParamsSer, null),
                naturalText = obj.optField(json, "natural_text", f1_naturalTextSer, null),
                processor = obj.optField(json, "processor", f2_processorSer, null),
                dept = obj.optField(json, "dept", f3_deptSer, null),
                department = obj.optField(json, "department", f4_departmentSer, null),
                service = obj.optField(json, "service", f5_serviceSer, null),
                startDate = obj.optField(json, "start_date", f6_startDateSer, null),
                endDate = obj.optField(json, "end_date", f7_endDateSer, null),
                unit = obj.optField(json, "unit", f8_unitSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [WidgetRefreshRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: WidgetRefreshRequest) {
            writer.put("global_params", f0_globalParamsSer, value.globalParams, null)
            writer.put("natural_text", f1_naturalTextSer, value.naturalText, null)
            writer.put("processor", f2_processorSer, value.processor, null)
            writer.put("dept", f3_deptSer, value.dept, null)
            writer.put("department", f4_departmentSer, value.department, null)
            writer.put("service", f5_serviceSer, value.service, null)
            writer.put("start_date", f6_startDateSer, value.startDate, null)
            writer.put("end_date", f7_endDateSer, value.endDate, null)
            writer.put("unit", f8_unitSer, value.unit, null)
        }
    }
}
