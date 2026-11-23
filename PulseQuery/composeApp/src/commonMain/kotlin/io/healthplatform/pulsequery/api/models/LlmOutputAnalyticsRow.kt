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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlin.time.Instant

/**
 * Flattened analytics row representing a single LLM candidate response or optimization iteration.
 * @property source Originating subsystem ('chat', 'ai', or 'optimization').
 * @property candidateId Unique candidate or optimization iteration UUID.
 * @property userId UUID of the user who initiated the prompt.
 * @property userEmail Email address of the user who initiated the prompt.
 * @property llm Generating LLM or processor identifier.
 * @property isSelected True if the user voted for or selected this candidate.
 * @property createdAt UTC timestamp when the candidate was recorded.
 * @property assistantMessageId Optional parent chat assistant message UUID.
 * @property conversationId Optional parent chat conversation or optimization session UUID.
 * @property conversationTitle Optional parent conversation or session title.
 * @property queryText User prompt or clinical question text.
 * @property promptStrategy Prompting or solver strategy label.
 * @property sqlSnippet Extracted SQL snippet or serialized constraint summary.
 * @property sqlHash Normalized SQL equivalence hash.
 */
@Serializable(with = LlmOutputAnalyticsRow.Codec::class)
data class LlmOutputAnalyticsRow(
    /** Originating subsystem ('chat', 'ai', or 'optimization'). */
    @SerialName(value = "source") @Required val source: LlmOutputAnalyticsRow.Source,
    /** Unique candidate or optimization iteration UUID. */
    @SerialName(value = "candidate_id") @Required val candidateId: kotlin.String,
    /** UUID of the user who initiated the prompt. */
    @SerialName(value = "user_id") @Required val userId: kotlin.String,
    /** Email address of the user who initiated the prompt. */
    @SerialName(value = "user_email") @Required val userEmail: kotlin.String,
    /** Generating LLM or processor identifier. */
    @SerialName(value = "llm") @Required val llm: kotlin.String,
    /** True if the user voted for or selected this candidate. */
    @SerialName(value = "is_selected") @Required val isSelected: kotlin.Boolean,
    /** UTC timestamp when the candidate was recorded. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** Optional parent chat assistant message UUID. */
    @SerialName(value = "assistant_message_id") val assistantMessageId: kotlin.String? = null,
    /** Optional parent chat conversation or optimization session UUID. */
    @SerialName(value = "conversation_id") val conversationId: kotlin.String? = null,
    /** Optional parent conversation or session title. */
    @SerialName(value = "conversation_title") val conversationTitle: kotlin.String? = null,
    /** User prompt or clinical question text. */
    @SerialName(value = "query_text") val queryText: kotlin.String? = null,
    /** Prompting or solver strategy label. */
    @SerialName(value = "prompt_strategy") val promptStrategy: kotlin.String? = null,
    /** Extracted SQL snippet or serialized constraint summary. */
    @SerialName(value = "sql_snippet") val sqlSnippet: kotlin.String? = null,
    /** Normalized SQL equivalence hash. */
    @SerialName(value = "sql_hash") val sqlHash: kotlin.String? = null
) {
    /** JSON object codec for [LlmOutputAnalyticsRow] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<LlmOutputAnalyticsRow>(
        "io.healthplatform.pulsequery.api.models.LlmOutputAnalyticsRow"
    ) {
        /** Serializer for `source`. */
        private val f0_sourceSer = LlmOutputAnalyticsRow.Source.serializer()
        /** Serializer for `candidate_id`. */
        private val f1_candidateIdSer = String.serializer()
        /** Serializer for `user_id`. */
        private val f2_userIdSer = String.serializer()
        /** Serializer for `user_email`. */
        private val f3_userEmailSer = String.serializer()
        /** Serializer for `llm`. */
        private val f4_llmSer = String.serializer()
        /** Serializer for `is_selected`. */
        private val f5_isSelectedSer = Boolean.serializer()
        /** Serializer for `created_at`. */
        private val f6_createdAtSer = Instant.serializer()
        /** Serializer for `assistant_message_id`. */
        private val f7_assistantMessageIdSer = String.serializer().nullable
        /** Serializer for `conversation_id`. */
        private val f8_conversationIdSer = String.serializer().nullable
        /** Serializer for `conversation_title`. */
        private val f9_conversationTitleSer = String.serializer().nullable
        /** Serializer for `query_text`. */
        private val f10_queryTextSer = String.serializer().nullable
        /** Serializer for `prompt_strategy`. */
        private val f11_promptStrategySer = String.serializer().nullable
        /** Serializer for `sql_snippet`. */
        private val f12_sqlSnippetSer = String.serializer().nullable
        /** Serializer for `sql_hash`. */
        private val f13_sqlHashSer = String.serializer().nullable

        /**
         * Decodes a [LlmOutputAnalyticsRow] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [LlmOutputAnalyticsRow] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): LlmOutputAnalyticsRow =
            LlmOutputAnalyticsRow(
                source = obj.reqField(json, "source", f0_sourceSer),
                candidateId = obj.reqField(json, "candidate_id", f1_candidateIdSer),
                userId = obj.reqField(json, "user_id", f2_userIdSer),
                userEmail = obj.reqField(json, "user_email", f3_userEmailSer),
                llm = obj.reqField(json, "llm", f4_llmSer),
                isSelected = obj.reqField(json, "is_selected", f5_isSelectedSer),
                createdAt = obj.reqField(json, "created_at", f6_createdAtSer),
                assistantMessageId = obj.optField(json, "assistant_message_id", f7_assistantMessageIdSer, null),
                conversationId = obj.optField(json, "conversation_id", f8_conversationIdSer, null),
                conversationTitle = obj.optField(json, "conversation_title", f9_conversationTitleSer, null),
                queryText = obj.optField(json, "query_text", f10_queryTextSer, null),
                promptStrategy = obj.optField(json, "prompt_strategy", f11_promptStrategySer, null),
                sqlSnippet = obj.optField(json, "sql_snippet", f12_sqlSnippetSer, null),
                sqlHash = obj.optField(json, "sql_hash", f13_sqlHashSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [LlmOutputAnalyticsRow] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: LlmOutputAnalyticsRow) {
            writer.putReq("source", f0_sourceSer, value.source)
            writer.putReq("candidate_id", f1_candidateIdSer, value.candidateId)
            writer.putReq("user_id", f2_userIdSer, value.userId)
            writer.putReq("user_email", f3_userEmailSer, value.userEmail)
            writer.putReq("llm", f4_llmSer, value.llm)
            writer.putReq("is_selected", f5_isSelectedSer, value.isSelected)
            writer.putReq("created_at", f6_createdAtSer, value.createdAt)
            writer.put("assistant_message_id", f7_assistantMessageIdSer, value.assistantMessageId, null)
            writer.put("conversation_id", f8_conversationIdSer, value.conversationId, null)
            writer.put("conversation_title", f9_conversationTitleSer, value.conversationTitle, null)
            writer.put("query_text", f10_queryTextSer, value.queryText, null)
            writer.put("prompt_strategy", f11_promptStrategySer, value.promptStrategy, null)
            writer.put("sql_snippet", f12_sqlSnippetSer, value.sqlSnippet, null)
            writer.put("sql_hash", f13_sqlHashSer, value.sqlHash, null)
        }
    }

    /**
     * Originating subsystem ('chat', 'ai', or 'optimization').
     *
     * @property value Wire string representation of [Source].
     */
    @Serializable
    enum class Source(/** Wire string representation of [Source]. */ val value: kotlin.String) {
        /** Serialized [Source] constant for `"chat"`. */
        @SerialName(value = "chat") chat("chat"),
        /** Serialized [Source] constant for `"ai"`. */
        @SerialName(value = "ai") ai("ai"),
        /** Serialized [Source] constant for `"optimization"`. */
        @SerialName(value = "optimization") optimization("optimization")
    }
}
