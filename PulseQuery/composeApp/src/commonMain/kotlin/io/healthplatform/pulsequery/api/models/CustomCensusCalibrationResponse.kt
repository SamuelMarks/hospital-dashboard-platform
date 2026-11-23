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
 * Response returned after screening, calibrating, and solving a custom non-PHI hospital census upload.
 * @property hospitalName Calibrated hospital display name.
 * @property derivedProfile Derived non-PHI hospital institution profile.
 * @property loraAdapterNorm Frobenius norm of the JAX LoRA calibration update computed on local priors.
 * @property footprintEstimate Annual discrete data-point and TPU spot-cost summary.
 * @property solution Solved JAX/MPAX service-unit bed allocation on the custom dataset.
 * @property zeroPhiScreenPassed True confirming automated non-PHI column and pattern screening succeeded.
 */
@Serializable(with = CustomCensusCalibrationResponse.Codec::class)
data class CustomCensusCalibrationResponse(
    /** Calibrated hospital display name. */
    @SerialName(value = "hospital_name") @Required val hospitalName: kotlin.String,
    /** Derived non-PHI hospital institution profile. */
    @SerialName(value = "derived_profile") @Required val derivedProfile: InstitutionProfileSchema,
    /** Frobenius norm of the JAX LoRA calibration update computed on local priors. */
    @SerialName(value = "lora_adapter_norm") @Required val loraAdapterNorm: kotlin.Double,
    /** Annual discrete data-point and TPU spot-cost summary. */
    @SerialName(value = "footprint_estimate") @Required val footprintEstimate: TpuOperationalCostEstimate,
    /** Solved JAX/MPAX service-unit bed allocation on the custom dataset. */
    @SerialName(value = "solution") @Required val solution: OptimizationSolutionPayload,
    /** True confirming automated non-PHI column and pattern screening succeeded. */
    @SerialName(value = "zero_phi_screen_passed") val zeroPhiScreenPassed: kotlin.Boolean? = true
) {
    /** JSON object codec for [CustomCensusCalibrationResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<CustomCensusCalibrationResponse>(
        "io.healthplatform.pulsequery.api.models.CustomCensusCalibrationResponse"
    ) {
        /** Serializer for `hospital_name`. */
        private val f0_hospitalNameSer = String.serializer()
        /** Serializer for `derived_profile`. */
        private val f1_derivedProfileSer = InstitutionProfileSchema.serializer()
        /** Serializer for `lora_adapter_norm`. */
        private val f2_loraAdapterNormSer = Double.serializer()
        /** Serializer for `footprint_estimate`. */
        private val f3_footprintEstimateSer = TpuOperationalCostEstimate.serializer()
        /** Serializer for `solution`. */
        private val f4_solutionSer = OptimizationSolutionPayload.serializer()
        /** Serializer for `zero_phi_screen_passed`. */
        private val f5_zeroPhiScreenPassedSer = Boolean.serializer().nullable

        /**
         * Decodes a [CustomCensusCalibrationResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [CustomCensusCalibrationResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): CustomCensusCalibrationResponse =
            CustomCensusCalibrationResponse(
                hospitalName = obj.reqField(json, "hospital_name", f0_hospitalNameSer),
                derivedProfile = obj.reqField(json, "derived_profile", f1_derivedProfileSer),
                loraAdapterNorm = obj.reqField(json, "lora_adapter_norm", f2_loraAdapterNormSer),
                footprintEstimate = obj.reqField(json, "footprint_estimate", f3_footprintEstimateSer),
                solution = obj.reqField(json, "solution", f4_solutionSer),
                zeroPhiScreenPassed = obj.optField(json, "zero_phi_screen_passed", f5_zeroPhiScreenPassedSer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [CustomCensusCalibrationResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: CustomCensusCalibrationResponse) {
            writer.putReq("hospital_name", f0_hospitalNameSer, value.hospitalName)
            writer.putReq("derived_profile", f1_derivedProfileSer, value.derivedProfile)
            writer.putReq("lora_adapter_norm", f2_loraAdapterNormSer, value.loraAdapterNorm)
            writer.putReq("footprint_estimate", f3_footprintEstimateSer, value.footprintEstimate)
            writer.putReq("solution", f4_solutionSer, value.solution)
            writer.put("zero_phi_screen_passed", f5_zeroPhiScreenPassedSer, value.zeroPhiScreenPassed, true)
        }
    }
}
