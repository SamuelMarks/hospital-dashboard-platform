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
 * Metadata for an LLM or On-Device ML (LiteRT) model in the optimization compendium.
 * @property modelId Canonical model identifier (e.g., 'gemini-2.5-pro').
 * @property displayName Human-readable model name.
 * @property family Foundation model family classification.
 * @property deploymentTarget Execution runtime target.
 * @property isFineTuned True when fine-tuned or calibrated in JAX/MaxText on hospital optimization corpora.
 * @property supportsDifferentialPrivacy True for differentially private models such as VaultGemma.
 * @property supportsHotLoading True if hot-loadable via LiteRT on Android and Chrome.
 */
@Serializable(with = ModelCompendiumEntrySchema.Codec::class)
data class ModelCompendiumEntrySchema(
    /** Canonical model identifier (e.g., 'gemini-2.5-pro'). */
    @SerialName(value = "model_id") @Required val modelId: kotlin.String,
    /** Human-readable model name. */
    @SerialName(value = "display_name") @Required val displayName: kotlin.String,
    /** Foundation model family classification. */
    @SerialName(value = "family") @Required val family: ModelCompendiumEntrySchema.Family,
    /** Execution runtime target. */
    @SerialName(value = "deployment_target") @Required val deploymentTarget: ModelCompendiumEntrySchema.DeploymentTarget,
    /** True when fine-tuned or calibrated in JAX/MaxText on hospital optimization corpora. */
    @SerialName(value = "is_fine_tuned") val isFineTuned: kotlin.Boolean? = false,
    /** True for differentially private models such as VaultGemma. */
    @SerialName(value = "supports_differential_privacy") val supportsDifferentialPrivacy: kotlin.Boolean? = false,
    /** True if hot-loadable via LiteRT on Android and Chrome. */
    @SerialName(value = "supports_hot_loading") val supportsHotLoading: kotlin.Boolean? = false
) {
    /** JSON object codec for [ModelCompendiumEntrySchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ModelCompendiumEntrySchema>(
        "io.healthplatform.pulsequery.api.models.ModelCompendiumEntrySchema"
    ) {
        /** Serializer for `model_id`. */
        private val f0_modelIdSer = String.serializer()
        /** Serializer for `display_name`. */
        private val f1_displayNameSer = String.serializer()
        /** Serializer for `family`. */
        private val f2_familySer = ModelCompendiumEntrySchema.Family.serializer()
        /** Serializer for `deployment_target`. */
        private val f3_deploymentTargetSer = ModelCompendiumEntrySchema.DeploymentTarget.serializer()
        /** Serializer for `is_fine_tuned`. */
        private val f4_isFineTunedSer = Boolean.serializer().nullable
        /** Serializer for `supports_differential_privacy`. */
        private val f5_supportsDifferentialPrivacySer = Boolean.serializer().nullable
        /** Serializer for `supports_hot_loading`. */
        private val f6_supportsHotLoadingSer = Boolean.serializer().nullable

        /**
         * Decodes a [ModelCompendiumEntrySchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ModelCompendiumEntrySchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ModelCompendiumEntrySchema =
            ModelCompendiumEntrySchema(
                modelId = obj.reqField(json, "model_id", f0_modelIdSer),
                displayName = obj.reqField(json, "display_name", f1_displayNameSer),
                family = obj.reqField(json, "family", f2_familySer),
                deploymentTarget = obj.reqField(json, "deployment_target", f3_deploymentTargetSer),
                isFineTuned = obj.optField(json, "is_fine_tuned", f4_isFineTunedSer, false),
                supportsDifferentialPrivacy = obj.optField(json, "supports_differential_privacy", f5_supportsDifferentialPrivacySer, false),
                supportsHotLoading = obj.optField(json, "supports_hot_loading", f6_supportsHotLoadingSer, false)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ModelCompendiumEntrySchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ModelCompendiumEntrySchema) {
            writer.putReq("model_id", f0_modelIdSer, value.modelId)
            writer.putReq("display_name", f1_displayNameSer, value.displayName)
            writer.putReq("family", f2_familySer, value.family)
            writer.putReq("deployment_target", f3_deploymentTargetSer, value.deploymentTarget)
            writer.put("is_fine_tuned", f4_isFineTunedSer, value.isFineTuned, false)
            writer.put("supports_differential_privacy", f5_supportsDifferentialPrivacySer, value.supportsDifferentialPrivacy, false)
            writer.put("supports_hot_loading", f6_supportsHotLoadingSer, value.supportsHotLoading, false)
        }
    }

    /**
     * Foundation model family classification.
     *
     * @property value Wire string representation of [Family].
     */
    @Serializable
    enum class Family(/** Wire string representation of [Family]. */ val value: kotlin.String) {
        /** Serialized [Family] constant for `"gemini"`. */
        @SerialName(value = "gemini") gemini("gemini"),
        /** Serialized [Family] constant for `"gemma"`. */
        @SerialName(value = "gemma") gemma("gemma"),
        /** Serialized [Family] constant for `"medgemma"`. */
        @SerialName(value = "medgemma") medgemma("medgemma"),
        /** Serialized [Family] constant for `"vaultgemma"`. */
        @SerialName(value = "vaultgemma") vaultgemma("vaultgemma"),
        /** Serialized [Family] constant for `"deepseek"`. */
        @SerialName(value = "deepseek") deepseek("deepseek"),
        /** Serialized [Family] constant for `"llama"`. */
        @SerialName(value = "llama") llama("llama"),
        /** Serialized [Family] constant for `"litert_odml"`. */
        @SerialName(value = "litert_odml") litert_odml("litert_odml")
    }
    /**
     * Execution runtime target.
     *
     * @property value Wire string representation of [DeploymentTarget].
     */
    @Serializable
    enum class DeploymentTarget(/** Wire string representation of [DeploymentTarget]. */ val value: kotlin.String) {
        /** Serialized [DeploymentTarget] constant for `"gcp_cloud"`. */
        @SerialName(value = "gcp_cloud") gcp_cloud("gcp_cloud"),
        /** Serialized [DeploymentTarget] constant for `"tpu_fine_tuned"`. */
        @SerialName(value = "tpu_fine_tuned") tpu_fine_tuned("tpu_fine_tuned"),
        /** Serialized [DeploymentTarget] constant for `"local_ollama"`. */
        @SerialName(value = "local_ollama") local_ollama("local_ollama"),
        /** Serialized [DeploymentTarget] constant for `"litert_on_device"`. */
        @SerialName(value = "litert_on_device") litert_on_device("litert_on_device")
    }
}
