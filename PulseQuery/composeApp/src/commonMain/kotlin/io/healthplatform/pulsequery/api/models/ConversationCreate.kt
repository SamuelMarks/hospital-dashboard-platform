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
 * Payload for starting a new conversation thread.
 * @property title Wire `title` attribute defined by the [ConversationCreate] OpenAPI schema.
 * @property message Optional initial user message to seed the first turn.
 * @property targetModels Optional list of specific model IDs to query.
 * @property autoExecuteSql Whether to automatically execute generated SQL against read-only DuckDB.
 * @property asyncPoll If true, immediately returns a 'pending' assistant MessageResponse and completes LLM generation asynchronously in the background for polling.
 */
@Serializable(with = ConversationCreate.Codec::class)
data class ConversationCreate(
    /** Wire `title` attribute defined by the [ConversationCreate] OpenAPI schema. */
    @SerialName(value = "title") val title: kotlin.String? = null,
    /** Optional initial user message to seed the first turn. */
    @SerialName(value = "message") val message: kotlin.String? = null,
    /** Optional list of specific model IDs to query. */
    @SerialName(value = "target_models") val targetModels: kotlin.collections.List<kotlin.String>? = null,
    /** Whether to automatically execute generated SQL against read-only DuckDB. */
    @SerialName(value = "auto_execute_sql") val autoExecuteSql: kotlin.Boolean? = true,
    /** If true, immediately returns a 'pending' assistant MessageResponse and completes LLM generation asynchronously in the background for polling. */
    @SerialName(value = "async_poll") val asyncPoll: kotlin.Boolean? = false
) {
    /** JSON object codec for [ConversationCreate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ConversationCreate>(
        "io.healthplatform.pulsequery.api.models.ConversationCreate"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer().nullable
        /** Serializer for `message`. */
        private val f1_messageSer = String.serializer().nullable
        /** Serializer for `target_models`. */
        private val f2_targetModelsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `auto_execute_sql`. */
        private val f3_autoExecuteSqlSer = Boolean.serializer().nullable
        /** Serializer for `async_poll`. */
        private val f4_asyncPollSer = Boolean.serializer().nullable

        /**
         * Decodes a [ConversationCreate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ConversationCreate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ConversationCreate =
            ConversationCreate(
                title = obj.optField(json, "title", f0_titleSer, null),
                message = obj.optField(json, "message", f1_messageSer, null),
                targetModels = obj.optField(json, "target_models", f2_targetModelsSer, null),
                autoExecuteSql = obj.optField(json, "auto_execute_sql", f3_autoExecuteSqlSer, true),
                asyncPoll = obj.optField(json, "async_poll", f4_asyncPollSer, false)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ConversationCreate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ConversationCreate) {
            writer.put("title", f0_titleSer, value.title, null)
            writer.put("message", f1_messageSer, value.message, null)
            writer.put("target_models", f2_targetModelsSer, value.targetModels, null)
            writer.put("auto_execute_sql", f3_autoExecuteSqlSer, value.autoExecuteSql, true)
            writer.put("async_poll", f4_asyncPollSer, value.asyncPoll, false)
        }
    }
}
