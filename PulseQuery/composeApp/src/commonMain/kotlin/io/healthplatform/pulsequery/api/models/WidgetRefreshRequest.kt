/**
 * Generated OpenAPI model representing a single-widget refresh request payload.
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
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Strongly typed request payload for refreshing a single widget (`POST /dashboards/{id}/widgets/{wid}/refresh`).
 *
 * @property globalParams Optional nested global filter parameters dictionary.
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
    @SerialName(value = "global_params")
    val globalParams: kotlin.collections.Map<kotlin.String, JsonElement>? = null,
    @SerialName(value = "natural_text") val naturalText: kotlin.String? = null,
    @SerialName(value = "processor") val processor: kotlin.String? = null,
    @SerialName(value = "dept") val dept: kotlin.String? = null,
    @SerialName(value = "department") val department: kotlin.String? = null,
    @SerialName(value = "service") val service: kotlin.String? = null,
    @SerialName(value = "start_date") val startDate: kotlin.String? = null,
    @SerialName(value = "end_date") val endDate: kotlin.String? = null,
    @SerialName(value = "unit") val unit: kotlin.String? = null,
) {
    /** JSON object codec for [WidgetRefreshRequest]. */
    object Codec : JsonObjectSerializer<WidgetRefreshRequest>(
        "io.healthplatform.pulsequery.api.models.WidgetRefreshRequest"
    ) {
        private val mapNullSer = MapSerializer(String.serializer(), JsonElement.serializer()).nullable
        private val strNullSer = String.serializer().nullable

        override fun fromJsonObject(json: Json, obj: JsonObject): WidgetRefreshRequest =
            WidgetRefreshRequest(
                globalParams = obj.optField(json, "global_params", mapNullSer, null),
                naturalText = obj.optField(json, "natural_text", strNullSer, null),
                processor = obj.optField(json, "processor", strNullSer, null),
                dept = obj.optField(json, "dept", strNullSer, null),
                department = obj.optField(json, "department", strNullSer, null),
                service = obj.optField(json, "service", strNullSer, null),
                startDate = obj.optField(json, "start_date", strNullSer, null),
                endDate = obj.optField(json, "end_date", strNullSer, null),
                unit = obj.optField(json, "unit", strNullSer, null)
            )

        override fun writeFields(writer: JsonObjectWriter, value: WidgetRefreshRequest) {
            writer.put("global_params", mapNullSer, value.globalParams, null)
            writer.put("natural_text", strNullSer, value.naturalText, null)
            writer.put("processor", strNullSer, value.processor, null)
            writer.put("dept", strNullSer, value.dept, null)
            writer.put("department", strNullSer, value.department, null)
            writer.put("service", strNullSer, value.service, null)
            writer.put("start_date", strNullSer, value.startDate, null)
            writer.put("end_date", strNullSer, value.endDate, null)
            writer.put("unit", strNullSer, value.unit, null)
        }
    }
}
