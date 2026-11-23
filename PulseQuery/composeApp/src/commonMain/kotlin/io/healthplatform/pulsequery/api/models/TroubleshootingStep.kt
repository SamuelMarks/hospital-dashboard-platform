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

/**
 * Schema for a copyable troubleshooting remediation step.
 * @property title Step title or action description.
 * @property description Contextual explanation for why this step resolves the issue.
 * @property command Copyable terminal command.
 */
@Serializable(with = TroubleshootingStep.Codec::class)
data class TroubleshootingStep(
    /** Step title or action description. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Contextual explanation for why this step resolves the issue. */
    @SerialName(value = "description") @Required val description: kotlin.String,
    /** Copyable terminal command. */
    @SerialName(value = "command") val command: kotlin.String? = null
) {
    /** JSON object codec for [TroubleshootingStep] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<TroubleshootingStep>(
        "io.healthplatform.pulsequery.api.models.TroubleshootingStep"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer()
        /** Serializer for `description`. */
        private val f1_descriptionSer = String.serializer()
        /** Serializer for `command`. */
        private val f2_commandSer = String.serializer().nullable

        /**
         * Decodes a [TroubleshootingStep] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TroubleshootingStep] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TroubleshootingStep =
            TroubleshootingStep(
                title = obj.reqField(json, "title", f0_titleSer),
                description = obj.reqField(json, "description", f1_descriptionSer),
                command = obj.optField(json, "command", f2_commandSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TroubleshootingStep] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TroubleshootingStep) {
            writer.putReq("title", f0_titleSer, value.title)
            writer.putReq("description", f1_descriptionSer, value.description)
            writer.put("command", f2_commandSer, value.command, null)
        }
    }
}
