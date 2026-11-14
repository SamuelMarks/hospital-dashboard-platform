/**
 * Generated OpenAPI model representing a Text-to-SQL or MPAX What-If benchmark scenario entry.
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
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Strongly typed OpenAPI schema for a Text-to-SQL or MPAX What-If benchmark scenario entry.
 *
 * @property id Optional scenario UUID string.
 * @property theme Analytical or clinical optimization theme name.
 * @property question Natural language clinical question (SQL benchmark).
 * @property goldSql Ground-truth DuckDB SQL query (SQL benchmark).
 * @property complexity Complexity tier (`'Low'`, `'Medium'`, `'High'`, `'Easy'`, `'Hard'`).
 * @property prompt Natural language scenario prompt (MPAX benchmark).
 * @property scenario Optional scenario identifier or summary label.
 * @property demandData List of clinical service demand objects.
 * @property baseCapacity Unit capacity dictionary.
 * @property expectedMetrics Expected demand/capacity/overflow metrics.
 */
@Serializable(with = BenchmarkScenarioSchema.Codec::class)
data class BenchmarkScenarioSchema(
    @SerialName(value = "id") val id: kotlin.String? = null,
    @SerialName(value = "theme") val theme: kotlin.String? = null,
    @SerialName(value = "question") val question: kotlin.String? = null,
    @SerialName(value = "gold_sql") val goldSql: kotlin.String? = null,
    @SerialName(value = "complexity") val complexity: kotlin.String? = null,
    @SerialName(value = "prompt") val prompt: kotlin.String? = null,
    @SerialName(value = "scenario") val scenario: kotlin.String? = null,
    @SerialName(value = "demand_data")
    val demandData: kotlin.collections.List<kotlin.collections.Map<kotlin.String, JsonElement>>? = null,
    @SerialName(value = "base_capacity")
    val baseCapacity: kotlin.collections.Map<kotlin.String, kotlin.Double>? = null,
    @SerialName(value = "expected_metrics")
    val expectedMetrics: kotlin.collections.Map<kotlin.String, kotlin.Double>? = null,
) {
    /** JSON object codec for [BenchmarkScenarioSchema]. */
    object Codec : JsonObjectSerializer<BenchmarkScenarioSchema>(
        "io.healthplatform.pulsequery.api.models.BenchmarkScenarioSchema"
    ) {
        private val strNullSer = String.serializer().nullable
        private val demandListSer = ListSerializer(
            MapSerializer(String.serializer(), JsonElement.serializer())
        ).nullable
        private val dblMapSer = MapSerializer(String.serializer(), Double.serializer()).nullable

        override fun fromJsonObject(json: Json, obj: JsonObject): BenchmarkScenarioSchema =
            BenchmarkScenarioSchema(
                id = obj.optField(json, "id", strNullSer, null),
                theme = obj.optField(json, "theme", strNullSer, null),
                question = obj.optField(json, "question", strNullSer, null),
                goldSql = obj.optField(json, "gold_sql", strNullSer, null),
                complexity = obj.optField(json, "complexity", strNullSer, null),
                prompt = obj.optField(json, "prompt", strNullSer, null),
                scenario = obj.optField(json, "scenario", strNullSer, null),
                demandData = obj.optField(json, "demand_data", demandListSer, null),
                baseCapacity = obj.optField(json, "base_capacity", dblMapSer, null),
                expectedMetrics = obj.optField(json, "expected_metrics", dblMapSer, null)
            )

        override fun writeFields(writer: JsonObjectWriter, value: BenchmarkScenarioSchema) {
            writer.put("id", strNullSer, value.id, null)
            writer.put("theme", strNullSer, value.theme, null)
            writer.put("question", strNullSer, value.question, null)
            writer.put("gold_sql", strNullSer, value.goldSql, null)
            writer.put("complexity", strNullSer, value.complexity, null)
            writer.put("prompt", strNullSer, value.prompt, null)
            writer.put("scenario", strNullSer, value.scenario, null)
            writer.put("demand_data", demandListSer, value.demandData, null)
            writer.put("base_capacity", dblMapSer, value.baseCapacity, null)
            writer.put("expected_metrics", dblMapSer, value.expectedMetrics, null)
        }
    }
}
