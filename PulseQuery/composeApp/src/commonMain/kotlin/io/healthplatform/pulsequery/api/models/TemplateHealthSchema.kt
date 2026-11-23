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
 * Schema for template seeder pack health.
 * @property templatesLoaded Number of widget templates seeded into database.
 * @property hasTemplates True if one or more templates are available.
 * @property missingFile True if initial_templates.json was missing.
 * @property status Template registry readiness status: ready, empty, or critical.
 * @property templateCount Total number of templates present in the database.
 */
@Serializable(with = TemplateHealthSchema.Codec::class)
data class TemplateHealthSchema(
    /** Number of widget templates seeded into database. */
    @SerialName(value = "templates_loaded") @Required val templatesLoaded: kotlin.Int,
    /** True if one or more templates are available. */
    @SerialName(value = "has_templates") @Required val hasTemplates: kotlin.Boolean,
    /** True if initial_templates.json was missing. */
    @SerialName(value = "missing_file") @Required val missingFile: kotlin.Boolean,
    /** Template registry readiness status: ready, empty, or critical. */
    @SerialName(value = "status") val status: kotlin.String? = "ready",
    /** Total number of templates present in the database. */
    @SerialName(value = "template_count") val templateCount: kotlin.Int? = 0
) {
    /** JSON object codec for [TemplateHealthSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<TemplateHealthSchema>(
        "io.healthplatform.pulsequery.api.models.TemplateHealthSchema"
    ) {
        /** Serializer for `templates_loaded`. */
        private val f0_templatesLoadedSer = Int.serializer()
        /** Serializer for `has_templates`. */
        private val f1_hasTemplatesSer = Boolean.serializer()
        /** Serializer for `missing_file`. */
        private val f2_missingFileSer = Boolean.serializer()
        /** Serializer for `status`. */
        private val f3_statusSer = String.serializer().nullable
        /** Serializer for `template_count`. */
        private val f4_templateCountSer = Int.serializer().nullable

        /**
         * Decodes a [TemplateHealthSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TemplateHealthSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TemplateHealthSchema =
            TemplateHealthSchema(
                templatesLoaded = obj.reqField(json, "templates_loaded", f0_templatesLoadedSer),
                hasTemplates = obj.reqField(json, "has_templates", f1_hasTemplatesSer),
                missingFile = obj.reqField(json, "missing_file", f2_missingFileSer),
                status = obj.optField(json, "status", f3_statusSer, "ready"),
                templateCount = obj.optField(json, "template_count", f4_templateCountSer, 0)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TemplateHealthSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TemplateHealthSchema) {
            writer.putReq("templates_loaded", f0_templatesLoadedSer, value.templatesLoaded)
            writer.putReq("has_templates", f1_hasTemplatesSer, value.hasTemplates)
            writer.putReq("missing_file", f2_missingFileSer, value.missingFile)
            writer.put("status", f3_statusSer, value.status, "ready")
            writer.put("template_count", f4_templateCountSer, value.templateCount, 0)
        }
    }
}
