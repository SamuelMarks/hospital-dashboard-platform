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
import kotlin.time.Instant

/**
 * Detailed conversation view including ordered message history.
 * @property id Unique database UUID of the conversation.
 * @property userId UUID of the user who owns the conversation.
 * @property createdAt UTC timestamp when the conversation started.
 * @property updatedAt UTC timestamp of the most recent conversation activity.
 * @property title Wire `title` attribute defined by the [ConversationDetail] OpenAPI schema.
 * @property messages Chronological message history for the conversation.
 */
@Serializable(with = ConversationDetail.Codec::class)
data class ConversationDetail(
    /** Unique database UUID of the conversation. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** UUID of the user who owns the conversation. */
    @SerialName(value = "user_id") @Required val userId: kotlin.String,
    /** UTC timestamp when the conversation started. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** UTC timestamp of the most recent conversation activity. */
    @SerialName(value = "updated_at") @Required val updatedAt: kotlin.time.Instant,
    /** Wire `title` attribute defined by the [ConversationDetail] OpenAPI schema. */
    @SerialName(value = "title") val title: kotlin.String? = null,
    /** Chronological message history for the conversation. */
    @SerialName(value = "messages") val messages: kotlin.collections.List<MessageResponse>? = null
) {
    /** JSON object codec for [ConversationDetail] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<ConversationDetail>(
        "io.healthplatform.pulsequery.api.models.ConversationDetail"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer()
        /** Serializer for `user_id`. */
        private val f1_userIdSer = String.serializer()
        /** Serializer for `created_at`. */
        private val f2_createdAtSer = Instant.serializer()
        /** Serializer for `updated_at`. */
        private val f3_updatedAtSer = Instant.serializer()
        /** Serializer for `title`. */
        private val f4_titleSer = String.serializer().nullable
        /** Serializer for `messages`. */
        private val f5_messagesSer = ListSerializer(MessageResponse.serializer()).nullable

        /**
         * Decodes a [ConversationDetail] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ConversationDetail] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ConversationDetail =
            ConversationDetail(
                id = obj.reqField(json, "id", f0_idSer),
                userId = obj.reqField(json, "user_id", f1_userIdSer),
                createdAt = obj.reqField(json, "created_at", f2_createdAtSer),
                updatedAt = obj.reqField(json, "updated_at", f3_updatedAtSer),
                title = obj.optField(json, "title", f4_titleSer, null),
                messages = obj.optField(json, "messages", f5_messagesSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ConversationDetail] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ConversationDetail) {
            writer.putReq("id", f0_idSer, value.id)
            writer.putReq("user_id", f1_userIdSer, value.userId)
            writer.putReq("created_at", f2_createdAtSer, value.createdAt)
            writer.putReq("updated_at", f3_updatedAtSer, value.updatedAt)
            writer.put("title", f4_titleSer, value.title, null)
            writer.put("messages", f5_messagesSer, value.messages, null)
        }
    }
}
