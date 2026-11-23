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
 * API Response model for a persisted conversation message.
 * @property content Natural-language message text content.
 * @property id Unique database UUID of the message.
 * @property conversationId UUID of the parent conversation.
 * @property role Speaker role ('user' or 'assistant').
 * @property createdAt UTC timestamp when the message was created.
 * @property status Lifecycle status of assistant message generation ('pending', 'complete', 'failed').
 * @property sqlSnippet Selected or single-model SQL snippet.
 * @property candidates Competing Arena candidate responses for voting.
 * @property sqlPreview Optional inline read-only DuckDB preview payload.
 */
@Serializable(with = MessageResponse.Codec::class)
data class MessageResponse(
    /** Natural-language message text content. */
    @SerialName(value = "content") @Required val content: kotlin.String,
    /** Unique database UUID of the message. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** UUID of the parent conversation. */
    @SerialName(value = "conversation_id") @Required val conversationId: kotlin.String,
    /** Speaker role ('user' or 'assistant'). */
    @SerialName(value = "role") @Required val role: kotlin.String,
    /** UTC timestamp when the message was created. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** Lifecycle status of assistant message generation ('pending', 'complete', 'failed'). */
    @SerialName(value = "status") val status: MessageResponse.Status? = Status.complete,
    /** Selected or single-model SQL snippet. */
    @SerialName(value = "sql_snippet") val sqlSnippet: kotlin.String? = null,
    /** Competing Arena candidate responses for voting. */
    @SerialName(value = "candidates") val candidates: kotlin.collections.List<MessageCandidateResponse>? = null,
    /** Optional inline read-only DuckDB preview payload. */
    @SerialName(value = "sql_preview") val sqlPreview: SqlPreviewPayload? = null
) {
    /** JSON object codec for [MessageResponse] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<MessageResponse>(
        "io.healthplatform.pulsequery.api.models.MessageResponse"
    ) {
        /** Serializer for `content`. */
        private val f0_contentSer = String.serializer()
        /** Serializer for `id`. */
        private val f1_idSer = String.serializer()
        /** Serializer for `conversation_id`. */
        private val f2_conversationIdSer = String.serializer()
        /** Serializer for `role`. */
        private val f3_roleSer = String.serializer()
        /** Serializer for `created_at`. */
        private val f4_createdAtSer = Instant.serializer()
        /** Serializer for `status`. */
        private val f5_statusSer = MessageResponse.Status.serializer().nullable
        /** Serializer for `sql_snippet`. */
        private val f6_sqlSnippetSer = String.serializer().nullable
        /** Serializer for `candidates`. */
        private val f7_candidatesSer = ListSerializer(MessageCandidateResponse.serializer()).nullable
        /** Serializer for `sql_preview`. */
        private val f8_sqlPreviewSer = SqlPreviewPayload.serializer().nullable

        /**
         * Decodes a [MessageResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [MessageResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): MessageResponse =
            MessageResponse(
                content = obj.reqField(json, "content", f0_contentSer),
                id = obj.reqField(json, "id", f1_idSer),
                conversationId = obj.reqField(json, "conversation_id", f2_conversationIdSer),
                role = obj.reqField(json, "role", f3_roleSer),
                createdAt = obj.reqField(json, "created_at", f4_createdAtSer),
                status = obj.optField(json, "status", f5_statusSer, Status.complete),
                sqlSnippet = obj.optField(json, "sql_snippet", f6_sqlSnippetSer, null),
                candidates = obj.optField(json, "candidates", f7_candidatesSer, null),
                sqlPreview = obj.optField(json, "sql_preview", f8_sqlPreviewSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [MessageResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: MessageResponse) {
            writer.putReq("content", f0_contentSer, value.content)
            writer.putReq("id", f1_idSer, value.id)
            writer.putReq("conversation_id", f2_conversationIdSer, value.conversationId)
            writer.putReq("role", f3_roleSer, value.role)
            writer.putReq("created_at", f4_createdAtSer, value.createdAt)
            writer.put("status", f5_statusSer, value.status, Status.complete)
            writer.put("sql_snippet", f6_sqlSnippetSer, value.sqlSnippet, null)
            writer.put("candidates", f7_candidatesSer, value.candidates, null)
            writer.put("sql_preview", f8_sqlPreviewSer, value.sqlPreview, null)
        }
    }

    /**
     * Lifecycle status of assistant message generation ('pending', 'complete', 'failed').
     *
     * @property value Wire string representation of [Status].
     */
    @Serializable
    enum class Status(/** Wire string representation of [Status]. */ val value: kotlin.String) {
        /** Serialized [Status] constant for `"pending"`. */
        @SerialName(value = "pending") pending("pending"),
        /** Serialized [Status] constant for `"complete"`. */
        @SerialName(value = "complete") complete("complete"),
        /** Serialized [Status] constant for `"failed"`. */
        @SerialName(value = "failed") failed("failed")
    }
}
