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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Payload for sending a user message in an active conversation.
 * @property content Natural-language message text content.
 * @property targetModels Optional list of specific model identifiers to query.
 * @property autoExecuteSql Whether to automatically execute extracted SQL against read-only DuckDB and attach a preview.
 * @property asyncPoll If true, immediately returns a 'pending' assistant MessageResponse and completes LLM generation asynchronously in the background for polling.
 */
@Serializable(with = MessageCreate.Codec::class)
data class MessageCreate(
    /** Natural-language message text content. */
    @SerialName(value = "content") @Required val content: kotlin.String,
    /** Optional list of specific model identifiers to query. */
    @SerialName(value = "target_models") val targetModels: kotlin.collections.List<kotlin.String>? = null,
    /** Whether to automatically execute extracted SQL against read-only DuckDB and attach a preview. */
    @SerialName(value = "auto_execute_sql") val autoExecuteSql: kotlin.Boolean? = true,
    /** If true, immediately returns a 'pending' assistant MessageResponse and completes LLM generation asynchronously in the background for polling. */
    @SerialName(value = "async_poll") val asyncPoll: kotlin.Boolean? = false
) {
    /** JSON object codec for [MessageCreate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<MessageCreate>(
        "io.healthplatform.pulsequery.api.models.MessageCreate"
    ) {
        /** Serializer for `content`. */
        private val f0_contentSer = String.serializer()
        /** Serializer for `target_models`. */
        private val f1_targetModelsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `auto_execute_sql`. */
        private val f2_autoExecuteSqlSer = Boolean.serializer().nullable
        /** Serializer for `async_poll`. */
        private val f3_asyncPollSer = Boolean.serializer().nullable

        /**
         * Decodes a [MessageCreate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [MessageCreate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): MessageCreate =
            MessageCreate(
                content = obj.reqField(json, "content", f0_contentSer),
                targetModels = obj.optField(json, "target_models", f1_targetModelsSer, null),
                autoExecuteSql = obj.optField(json, "auto_execute_sql", f2_autoExecuteSqlSer, true),
                asyncPoll = obj.optField(json, "async_poll", f3_asyncPollSer, false)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [MessageCreate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: MessageCreate) {
            writer.putReq("content", f0_contentSer, value.content)
            writer.put("target_models", f1_targetModelsSer, value.targetModels, null)
            writer.put("auto_execute_sql", f2_autoExecuteSqlSer, value.autoExecuteSql, true)
            writer.put("async_poll", f3_asyncPollSer, value.asyncPoll, false)
        }
    }
}
