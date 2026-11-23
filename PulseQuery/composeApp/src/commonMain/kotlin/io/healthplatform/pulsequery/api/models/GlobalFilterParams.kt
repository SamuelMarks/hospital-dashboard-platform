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
 * Strongly typed global dashboard filter parameters injected into `{{global_*}}` SQL placeholders.
 * @property dept Optional clinical department filter shorthand.
 * @property department Optional clinical department filter label.
 * @property service Optional clinical service filter value.
 * @property unit Optional hospital care unit filter value.
 * @property startDate Optional ISO-8601 start date (`YYYY-MM-DD`).
 * @property endDate Optional ISO-8601 end date (`YYYY-MM-DD`).
 * @property timeRange Optional preset relative time range (e.g.
 */
@Serializable(with = GlobalFilterParams.Codec::class)
data class GlobalFilterParams(
    /** Optional clinical department filter shorthand. */
    @SerialName(value = "dept") val dept: kotlin.String? = null,
    /** Optional clinical department filter label. */
    @SerialName(value = "department") val department: kotlin.String? = null,
    /** Optional clinical service filter value. */
    @SerialName(value = "service") val service: kotlin.String? = null,
    /** Optional hospital care unit filter value. */
    @SerialName(value = "unit") val unit: kotlin.String? = null,
    /** Optional ISO-8601 start date (`YYYY-MM-DD`). */
    @SerialName(value = "start_date") val startDate: kotlin.String? = null,
    /** Optional ISO-8601 end date (`YYYY-MM-DD`). */
    @SerialName(value = "end_date") val endDate: kotlin.String? = null,
    /** Optional preset relative time range (e.g. */
    @SerialName(value = "time_range") val timeRange: kotlin.String? = null
) {
    /** JSON object codec for [GlobalFilterParams] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<GlobalFilterParams>(
        "io.healthplatform.pulsequery.api.models.GlobalFilterParams"
    ) {
        /** Serializer for `dept`. */
        private val f0_deptSer = String.serializer().nullable
        /** Serializer for `department`. */
        private val f1_departmentSer = String.serializer().nullable
        /** Serializer for `service`. */
        private val f2_serviceSer = String.serializer().nullable
        /** Serializer for `unit`. */
        private val f3_unitSer = String.serializer().nullable
        /** Serializer for `start_date`. */
        private val f4_startDateSer = String.serializer().nullable
        /** Serializer for `end_date`. */
        private val f5_endDateSer = String.serializer().nullable
        /** Serializer for `time_range`. */
        private val f6_timeRangeSer = String.serializer().nullable

        /**
         * Decodes a [GlobalFilterParams] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [GlobalFilterParams] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): GlobalFilterParams =
            GlobalFilterParams(
                dept = obj.optField(json, "dept", f0_deptSer, null),
                department = obj.optField(json, "department", f1_departmentSer, null),
                service = obj.optField(json, "service", f2_serviceSer, null),
                unit = obj.optField(json, "unit", f3_unitSer, null),
                startDate = obj.optField(json, "start_date", f4_startDateSer, null),
                endDate = obj.optField(json, "end_date", f5_endDateSer, null),
                timeRange = obj.optField(json, "time_range", f6_timeRangeSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [GlobalFilterParams] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: GlobalFilterParams) {
            writer.put("dept", f0_deptSer, value.dept, null)
            writer.put("department", f1_departmentSer, value.department, null)
            writer.put("service", f2_serviceSer, value.service, null)
            writer.put("unit", f3_unitSer, value.unit, null)
            writer.put("start_date", f4_startDateSer, value.startDate, null)
            writer.put("end_date", f5_endDateSer, value.endDate, null)
            writer.put("time_range", f6_timeRangeSer, value.timeRange, null)
        }
    }
}
