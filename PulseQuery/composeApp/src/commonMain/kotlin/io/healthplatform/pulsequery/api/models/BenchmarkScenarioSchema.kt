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
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Strongly typed Pydantic model for SQL and Optimization benchmark entries.
 * @property id Optional unique scenario identifier.
 * @property useCase Optional optimization use case (`service_unit`, `surgical_scheduling`, `staffing_optimization`).
 * @property institutionId Optional hospital institution identifier.
 * @property theme Clinical theme or category label.
 * @property question Natural-language analytical question (SQL benchmarks).
 * @property goldSql Reference gold-standard DuckDB SQL query (SQL benchmarks).
 * @property complexity Complexity tier (`Low`, `Medium`, `High`).
 * @property prompt Natural-language optimization prompt (Optimization benchmarks).
 * @property scenario Scenario identifier or summary label.
 * @property expectedConstraintsJson Gold-standard extracted constraint payload.
 * @property expertBaselineMetrics Reference DES baseline metric values.
 * @property demandData Optional clinical service demand entries.
 * @property baseCapacity Optional unit capacity dictionary.
 * @property expectedMetrics Optional expected metrics dictionary.
 */
@Serializable(with = BenchmarkScenarioSchema.Codec::class)
data class BenchmarkScenarioSchema(
    /** Optional unique scenario identifier. */
    @SerialName(value = "id") val id: kotlin.String? = null,
    /** Optional optimization use case (`service_unit`, `surgical_scheduling`, `staffing_optimization`). */
    @SerialName(value = "use_case") val useCase: kotlin.String? = null,
    /** Optional hospital institution identifier. */
    @SerialName(value = "institution_id") val institutionId: kotlin.String? = null,
    /** Clinical theme or category label. */
    @SerialName(value = "theme") val theme: kotlin.String? = null,
    /** Natural-language analytical question (SQL benchmarks). */
    @SerialName(value = "question") val question: kotlin.String? = null,
    /** Reference gold-standard DuckDB SQL query (SQL benchmarks). */
    @SerialName(value = "gold_sql") val goldSql: kotlin.String? = null,
    /** Complexity tier (`Low`, `Medium`, `High`). */
    @SerialName(value = "complexity") val complexity: kotlin.String? = null,
    /** Natural-language optimization prompt (Optimization benchmarks). */
    @SerialName(value = "prompt") val prompt: kotlin.String? = null,
    /** Scenario identifier or summary label. */
    @SerialName(value = "scenario") val scenario: kotlin.String? = null,
    /** Gold-standard extracted constraint payload. */
    @SerialName(value = "expected_constraints_json") val expectedConstraintsJson: ExpectedConstraintsPayload? = null,
    /** Reference DES baseline metric values. */
    @SerialName(value = "expert_baseline_metrics") val expertBaselineMetrics: kotlin.collections.Map<kotlin.String, kotlin.Double>? = null,
    /** Optional clinical service demand entries. */
    @SerialName(value = "demand_data") val demandData: kotlin.collections.List<ServiceDemandEntrySchema>? = null,
    /** Optional unit capacity dictionary. */
    @SerialName(value = "base_capacity") val baseCapacity: kotlin.collections.Map<kotlin.String, kotlin.Double>? = null,
    /** Optional expected metrics dictionary. */
    @SerialName(value = "expected_metrics") val expectedMetrics: kotlin.collections.Map<kotlin.String, kotlin.Double>? = null
) {
    /** JSON object codec for [BenchmarkScenarioSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<BenchmarkScenarioSchema>(
        "io.healthplatform.pulsequery.api.models.BenchmarkScenarioSchema"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer().nullable
        /** Serializer for `use_case`. */
        private val f1_useCaseSer = String.serializer().nullable
        /** Serializer for `institution_id`. */
        private val f2_institutionIdSer = String.serializer().nullable
        /** Serializer for `theme`. */
        private val f3_themeSer = String.serializer().nullable
        /** Serializer for `question`. */
        private val f4_questionSer = String.serializer().nullable
        /** Serializer for `gold_sql`. */
        private val f5_goldSqlSer = String.serializer().nullable
        /** Serializer for `complexity`. */
        private val f6_complexitySer = String.serializer().nullable
        /** Serializer for `prompt`. */
        private val f7_promptSer = String.serializer().nullable
        /** Serializer for `scenario`. */
        private val f8_scenarioSer = String.serializer().nullable
        /** Serializer for `expected_constraints_json`. */
        private val f9_expectedConstraintsJsonSer = ExpectedConstraintsPayload.serializer().nullable
        /** Serializer for `expert_baseline_metrics`. */
        private val f10_expertBaselineMetricsSer = MapSerializer(String.serializer(), Double.serializer()).nullable
        /** Serializer for `demand_data`. */
        private val f11_demandDataSer = ListSerializer(ServiceDemandEntrySchema.serializer()).nullable
        /** Serializer for `base_capacity`. */
        private val f12_baseCapacitySer = MapSerializer(String.serializer(), Double.serializer()).nullable
        /** Serializer for `expected_metrics`. */
        private val f13_expectedMetricsSer = MapSerializer(String.serializer(), Double.serializer()).nullable

        /**
         * Decodes a [BenchmarkScenarioSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [BenchmarkScenarioSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): BenchmarkScenarioSchema =
            BenchmarkScenarioSchema(
                id = obj.optField(json, "id", f0_idSer, null),
                useCase = obj.optField(json, "use_case", f1_useCaseSer, null),
                institutionId = obj.optField(json, "institution_id", f2_institutionIdSer, null),
                theme = obj.optField(json, "theme", f3_themeSer, null),
                question = obj.optField(json, "question", f4_questionSer, null),
                goldSql = obj.optField(json, "gold_sql", f5_goldSqlSer, null),
                complexity = obj.optField(json, "complexity", f6_complexitySer, null),
                prompt = obj.optField(json, "prompt", f7_promptSer, null),
                scenario = obj.optField(json, "scenario", f8_scenarioSer, null),
                expectedConstraintsJson = obj.optField(json, "expected_constraints_json", f9_expectedConstraintsJsonSer, null),
                expertBaselineMetrics = obj.optField(json, "expert_baseline_metrics", f10_expertBaselineMetricsSer, null),
                demandData = obj.optField(json, "demand_data", f11_demandDataSer, null),
                baseCapacity = obj.optField(json, "base_capacity", f12_baseCapacitySer, null),
                expectedMetrics = obj.optField(json, "expected_metrics", f13_expectedMetricsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [BenchmarkScenarioSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: BenchmarkScenarioSchema) {
            writer.put("id", f0_idSer, value.id, null)
            writer.put("use_case", f1_useCaseSer, value.useCase, null)
            writer.put("institution_id", f2_institutionIdSer, value.institutionId, null)
            writer.put("theme", f3_themeSer, value.theme, null)
            writer.put("question", f4_questionSer, value.question, null)
            writer.put("gold_sql", f5_goldSqlSer, value.goldSql, null)
            writer.put("complexity", f6_complexitySer, value.complexity, null)
            writer.put("prompt", f7_promptSer, value.prompt, null)
            writer.put("scenario", f8_scenarioSer, value.scenario, null)
            writer.put("expected_constraints_json", f9_expectedConstraintsJsonSer, value.expectedConstraintsJson, null)
            writer.put("expert_baseline_metrics", f10_expertBaselineMetricsSer, value.expertBaselineMetrics, null)
            writer.put("demand_data", f11_demandDataSer, value.demandData, null)
            writer.put("base_capacity", f12_baseCapacitySer, value.baseCapacity, null)
            writer.put("expected_metrics", f13_expectedMetricsSer, value.expectedMetrics, null)
        }
    }
}
