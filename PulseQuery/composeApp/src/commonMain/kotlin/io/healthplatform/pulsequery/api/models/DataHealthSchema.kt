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

/**
 * Schema for clinical dataset health and availability.
 * @property hasDefaultData True if default hospital_data.csv was found.
 * @property fallbackGenerated True if synthetic fallback sample data was generated.
 * @property status Dataset readiness status: ready, empty, or critical.
 * @property tableCount Total number of clinical dataset tables.
 * @property tables List of available clinical dataset tables.
 * @property missingFiles List of expected files not found.
 * @property rowCounts Row count per ingested dataset.
 */
@Serializable(with = DataHealthSchema.Codec::class)
data class DataHealthSchema(
    /** True if default hospital_data.csv was found. */
    @SerialName(value = "has_default_data") @Required val hasDefaultData: kotlin.Boolean,
    /** True if synthetic fallback sample data was generated. */
    @SerialName(value = "fallback_generated") @Required val fallbackGenerated: kotlin.Boolean,
    /** Dataset readiness status: ready, empty, or critical. */
    @SerialName(value = "status") val status: kotlin.String? = "ready",
    /** Total number of clinical dataset tables. */
    @SerialName(value = "table_count") val tableCount: kotlin.Int? = 0,
    /** List of available clinical dataset tables. */
    @SerialName(value = "tables") val tables: kotlin.collections.List<kotlin.String>? = null,
    /** List of expected files not found. */
    @SerialName(value = "missing_files") val missingFiles: kotlin.collections.List<kotlin.String>? = null,
    /** Row count per ingested dataset. */
    @SerialName(value = "row_counts") val rowCounts: kotlin.collections.Map<kotlin.String, kotlin.Int>? = null
) {
    /** JSON object codec for [DataHealthSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<DataHealthSchema>(
        "io.healthplatform.pulsequery.api.models.DataHealthSchema"
    ) {
        /** Serializer for `has_default_data`. */
        private val f0_hasDefaultDataSer = Boolean.serializer()
        /** Serializer for `fallback_generated`. */
        private val f1_fallbackGeneratedSer = Boolean.serializer()
        /** Serializer for `status`. */
        private val f2_statusSer = String.serializer().nullable
        /** Serializer for `table_count`. */
        private val f3_tableCountSer = Int.serializer().nullable
        /** Serializer for `tables`. */
        private val f4_tablesSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `missing_files`. */
        private val f5_missingFilesSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `row_counts`. */
        private val f6_rowCountsSer = MapSerializer(String.serializer(), Int.serializer()).nullable

        /**
         * Decodes a [DataHealthSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [DataHealthSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): DataHealthSchema =
            DataHealthSchema(
                hasDefaultData = obj.reqField(json, "has_default_data", f0_hasDefaultDataSer),
                fallbackGenerated = obj.reqField(json, "fallback_generated", f1_fallbackGeneratedSer),
                status = obj.optField(json, "status", f2_statusSer, "ready"),
                tableCount = obj.optField(json, "table_count", f3_tableCountSer, 0),
                tables = obj.optField(json, "tables", f4_tablesSer, null),
                missingFiles = obj.optField(json, "missing_files", f5_missingFilesSer, null),
                rowCounts = obj.optField(json, "row_counts", f6_rowCountsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [DataHealthSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: DataHealthSchema) {
            writer.putReq("has_default_data", f0_hasDefaultDataSer, value.hasDefaultData)
            writer.putReq("fallback_generated", f1_fallbackGeneratedSer, value.fallbackGenerated)
            writer.put("status", f2_statusSer, value.status, "ready")
            writer.put("table_count", f3_tableCountSer, value.tableCount, 0)
            writer.put("tables", f4_tablesSer, value.tables, null)
            writer.put("missing_files", f5_missingFilesSer, value.missingFiles, null)
            writer.put("row_counts", f6_rowCountsSer, value.rowCounts, null)
        }
    }
}
