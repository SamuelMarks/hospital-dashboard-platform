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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Response returned when a user clicks one of the Quick Action buttons in the workspace.
 * @property actionId Executed Quick Action identifier.
 * @property title Localized human-readable report title.
 * @property summaryMarkdown Clinical narrative explaining the table or MPAX output.
 * @property columns Ordered column headers for tabular display.
 * @property rows Tabular rows computed from DuckDB census data or MPAX.
 * @property optimizationSolution Populated when the Quick Action runs an MPAX solve.
 */
@Serializable(with = QuickActionExecutionResponse.Codec::class)
data class QuickActionExecutionResponse(
    /** Executed Quick Action identifier. */
    @SerialName(value = "action_id") @Required val actionId: QuickActionType,
    /** Localized human-readable report title. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Clinical narrative explaining the table or MPAX output. */
    @SerialName(value = "summary_markdown") @Required val summaryMarkdown: kotlin.String,
    /** Ordered column headers for tabular display. */
    @SerialName(value = "columns") @Required val columns: kotlin.collections.List<kotlin.String>,
    /** Tabular rows computed from DuckDB census data or MPAX. */
    @SerialName(value = "rows") @Required val rows: kotlin.collections.List<kotlin.collections.Map<kotlin.String, SqlScalar>>,
    /** Populated when the Quick Action runs an MPAX solve. */
    @SerialName(value = "optimization_solution") val optimizationSolution: OptimizationSolutionPayload? = null
) {
    /** JSON object codec for [QuickActionExecutionResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<QuickActionExecutionResponse>(
        "io.healthplatform.pulsequery.api.models.QuickActionExecutionResponse"
    ) {
        /** Serializer for `action_id`. */
        private val f0_actionIdSer = QuickActionType.serializer()
        /** Serializer for `title`. */
        private val f1_titleSer = String.serializer()
        /** Serializer for `summary_markdown`. */
        private val f2_summaryMarkdownSer = String.serializer()
        /** Serializer for `columns`. */
        private val f3_columnsSer = ListSerializer(String.serializer())
        /** Serializer for `rows`. */
        private val f4_rowsSer = ListSerializer(MapSerializer(String.serializer(), JsonPrimitive.serializer()))
        /** Serializer for `optimization_solution`. */
        private val f5_optimizationSolutionSer = OptimizationSolutionPayload.serializer().nullable

        /**
         * Decodes a [QuickActionExecutionResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [QuickActionExecutionResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): QuickActionExecutionResponse =
            QuickActionExecutionResponse(
                actionId = obj.reqField(json, "action_id", f0_actionIdSer),
                title = obj.reqField(json, "title", f1_titleSer),
                summaryMarkdown = obj.reqField(json, "summary_markdown", f2_summaryMarkdownSer),
                columns = obj.reqField(json, "columns", f3_columnsSer),
                rows = obj.reqField(json, "rows", f4_rowsSer),
                optimizationSolution = obj.optField(json, "optimization_solution", f5_optimizationSolutionSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [QuickActionExecutionResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: QuickActionExecutionResponse) {
            writer.putReq("action_id", f0_actionIdSer, value.actionId)
            writer.putReq("title", f1_titleSer, value.title)
            writer.putReq("summary_markdown", f2_summaryMarkdownSer, value.summaryMarkdown)
            writer.putReq("columns", f3_columnsSer, value.columns)
            writer.putReq("rows", f4_rowsSer, value.rows)
            writer.put("optimization_solution", f5_optimizationSolutionSer, value.optimizationSolution, null)
        }
    }
}
