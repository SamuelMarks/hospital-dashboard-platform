/**
 * Strongly typed domain identifiers and reusable wire-safe enum serializer base for PulseQuery.
 */
package io.healthplatform.pulsequery.core.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlin.jvm.JvmInline

/**
 * Reusable non-throwing [KSerializer] for wire-backed enumerations that resolves unknown
 * wire values via a safe [fromWire] fallback instead of throwing `SerializationException`.
 *
 * @param E Target enumeration type.
 * @param serialName Unique serializer descriptor name.
 * @param toWire Function extracting the wire string from an enum instance.
 * @param fromWire Safe factory resolving an enum instance from a raw wire string.
 */
open class WireSafeEnumSerializer<E : Enum<E>>(
    serialName: String,
    private val toWire: (E) -> String,
    private val fromWire: (String) -> E
) : KSerializer<E> {
    /** Primitive string descriptor for the wire-backed enum. */
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor(serialName, PrimitiveKind.STRING)

    /**
     * Encodes [value] as its canonical wire string.
     *
     * @param encoder Target [Encoder].
     * @param value Enum instance to serialize.
     */
    override fun serialize(encoder: Encoder, value: E) {
        encoder.encodeString(toWire(value))
    }

    /**
     * Decodes a raw string from [decoder] and resolves the enum via [fromWire] without throwing.
     *
     * @param decoder Source [Decoder].
     * @return Resolved enum instance [E].
     */
    override fun deserialize(decoder: Decoder): E =
        fromWire(decoder.decodeString())
}

/**
 * Strongly typed wrapper for a dashboard UUID identifier.
 *
 * @property value Underlying UUID string.
 */
@JvmInline
@Serializable
value class DashboardId(val value: String)

/**
 * Strongly typed wrapper for a dashboard widget UUID identifier.
 *
 * @property value Underlying UUID string.
 */
@JvmInline
@Serializable
value class WidgetId(val value: String)

/**
 * Strongly typed wrapper for a chat conversation UUID identifier.
 *
 * @property value Underlying UUID string.
 */
@JvmInline
@Serializable
value class ConversationId(val value: String)

/**
 * Strongly typed wrapper for a chat message UUID identifier.
 *
 * @property value Underlying UUID string.
 */
@JvmInline
@Serializable
value class MessageId(val value: String)

/**
 * Strongly typed wrapper for an LLM arena candidate UUID identifier.
 *
 * @property value Underlying UUID string.
 */
@JvmInline
@Serializable
value class CandidateId(val value: String)

/**
 * Strongly typed wrapper for a user account UUID identifier.
 *
 * @property value Underlying UUID string.
 */
@JvmInline
@Serializable
value class UserId(val value: String)

/**
 * Strongly typed wrapper for a capacity alert rule UUID identifier.
 *
 * @property value Underlying UUID string.
 */
@JvmInline
@Serializable
value class AlertRuleId(val value: String)

/**
 * Strongly typed wrapper for a SQL result column name.
 *
 * @property value Underlying column name string.
 */
@JvmInline
@Serializable
value class ColumnName(val value: String)

/**
 * Strongly typed wrapper for an iterative hospital optimization session UUID identifier.
 *
 * @property value Underlying session UUID string.
 */
@JvmInline
@Serializable
value class OptimizationSessionId(val value: String)

/**
 * Strongly typed wrapper for a partner hospital institution profile identifier.
 *
 * @property value Underlying institution identifier slug (e.g., `"stanford_childrens"`).
 */
@JvmInline
@Serializable
value class InstitutionId(val value: String)

/**
 * Strongly typed wrapper for a deterministic Quick Action identifier.
 *
 * @property value Underlying Quick Action slug (e.g., `"patient_days_by_unit"`).
 */
@JvmInline
@Serializable
value class QuickActionId(val value: String)

/**
 * Strongly typed wrapper for a 1-5 Likert survey score in the qualitative UX evaluation.
 *
 * @property value Underlying integer score clamped to `[1, 5]`.
 */
@JvmInline
@Serializable
value class SurveyScore(val value: Int) {
    /**
     * Companion utilities for clamping [SurveyScore] values safely without exceptions.
     */
    companion object {
        /**
         * Clamps [raw] into `[1, 5]` and returns a [SurveyScore].
         *
         * @param raw Raw integer rating.
         * @return Clamped [SurveyScore].
         */
        fun clamped(raw: Int): SurveyScore = SurveyScore(raw.coerceIn(1, 5))
    }
}

/**
 * Strongly typed wrapper for a query processor identifier (`"SQL"`, `"ollama:<model>"`, or `"<provider>:<model>"`).
 *
 * @property value Underlying processor identifier string.
 */
@JvmInline
@Serializable
value class ProcessorId(val value: String) {
    /**
     * Whether this processor represents direct DuckDB SQL execution (`"SQL"` / `SQL [no model]`) without an LLM.
     */
    val isDirectSql: Boolean
        get() = value.trim().equals("SQL", ignoreCase = true)

    /**
     * Companion constants for [ProcessorId].
     */
    companion object {
        /** Canonical processor identifier representing direct DuckDB SQL execution without an LLM. */
        val SQL_NO_MODEL = ProcessorId("SQL")
    }
}
