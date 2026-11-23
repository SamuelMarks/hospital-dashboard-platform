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
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Describes a partner hospital institution profile and its non-PHI operational baseline parameters.
 * @property institutionId Canonical partner hospital identifier (e.g., 'stanford_childrens').
 * @property name Full official hospital name.
 * @property shortName Concise UI display name for the hospital.
 * @property hospitalType Pediatric or adult academic medical center classification.
 * @property totalLicensedBeds Total licensed inpatient beds across modeled units.
 * @property unitCapacities Default physical bed capacity per clinical unit.
 * @property clinicalServices Modeled inpatient clinical services.
 * @property homeUnitMap Designated specialized home units for each clinical service.
 * @property surgicalPrograms Supported surgical scheduling programs (e.g., ['BEDS', 'POINTS']).
 * @property federatedNodeEnabled Whether privacy-preserving federated parameter sharing is active.
 */
@Serializable(with = InstitutionProfileSchema.Codec::class)
data class InstitutionProfileSchema(
    /** Canonical partner hospital identifier (e.g., 'stanford_childrens'). */
    @SerialName(value = "institution_id") @Required val institutionId: kotlin.String,
    /** Full official hospital name. */
    @SerialName(value = "name") @Required val name: kotlin.String,
    /** Concise UI display name for the hospital. */
    @SerialName(value = "short_name") @Required val shortName: kotlin.String,
    /** Pediatric or adult academic medical center classification. */
    @SerialName(value = "hospital_type") @Required val hospitalType: InstitutionProfileSchema.HospitalType,
    /** Total licensed inpatient beds across modeled units. */
    @SerialName(value = "total_licensed_beds") @Required val totalLicensedBeds: kotlin.Int,
    /** Default physical bed capacity per clinical unit. */
    @SerialName(value = "unit_capacities") @Required val unitCapacities: kotlin.collections.Map<kotlin.String, kotlin.Int>,
    /** Modeled inpatient clinical services. */
    @SerialName(value = "clinical_services") @Required val clinicalServices: kotlin.collections.List<kotlin.String>,
    /** Designated specialized home units for each clinical service. */
    @SerialName(value = "home_unit_map") @Required val homeUnitMap: kotlin.collections.Map<kotlin.String, kotlin.collections.List<kotlin.String>>,
    /** Supported surgical scheduling programs (e.g., ['BEDS', 'POINTS']). */
    @SerialName(value = "surgical_programs") @Required val surgicalPrograms: kotlin.collections.List<kotlin.String>,
    /** Whether privacy-preserving federated parameter sharing is active. */
    @SerialName(value = "federated_node_enabled") val federatedNodeEnabled: kotlin.Boolean? = true
) {
    /** JSON object codec for [InstitutionProfileSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<InstitutionProfileSchema>(
        "io.healthplatform.pulsequery.api.models.InstitutionProfileSchema"
    ) {
        /** Serializer for `institution_id`. */
        private val f0_institutionIdSer = String.serializer()
        /** Serializer for `name`. */
        private val f1_nameSer = String.serializer()
        /** Serializer for `short_name`. */
        private val f2_shortNameSer = String.serializer()
        /** Serializer for `hospital_type`. */
        private val f3_hospitalTypeSer = InstitutionProfileSchema.HospitalType.serializer()
        /** Serializer for `total_licensed_beds`. */
        private val f4_totalLicensedBedsSer = Int.serializer()
        /** Serializer for `unit_capacities`. */
        private val f5_unitCapacitiesSer = MapSerializer(String.serializer(), Int.serializer())
        /** Serializer for `clinical_services`. */
        private val f6_clinicalServicesSer = ListSerializer(String.serializer())
        /** Serializer for `home_unit_map`. */
        private val f7_homeUnitMapSer = MapSerializer(String.serializer(), ListSerializer(String.serializer()))
        /** Serializer for `surgical_programs`. */
        private val f8_surgicalProgramsSer = ListSerializer(String.serializer())
        /** Serializer for `federated_node_enabled`. */
        private val f9_federatedNodeEnabledSer = Boolean.serializer().nullable

        /**
         * Decodes a [InstitutionProfileSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [InstitutionProfileSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): InstitutionProfileSchema =
            InstitutionProfileSchema(
                institutionId = obj.reqField(json, "institution_id", f0_institutionIdSer),
                name = obj.reqField(json, "name", f1_nameSer),
                shortName = obj.reqField(json, "short_name", f2_shortNameSer),
                hospitalType = obj.reqField(json, "hospital_type", f3_hospitalTypeSer),
                totalLicensedBeds = obj.reqField(json, "total_licensed_beds", f4_totalLicensedBedsSer),
                unitCapacities = obj.reqField(json, "unit_capacities", f5_unitCapacitiesSer),
                clinicalServices = obj.reqField(json, "clinical_services", f6_clinicalServicesSer),
                homeUnitMap = obj.reqField(json, "home_unit_map", f7_homeUnitMapSer),
                surgicalPrograms = obj.reqField(json, "surgical_programs", f8_surgicalProgramsSer),
                federatedNodeEnabled = obj.optField(json, "federated_node_enabled", f9_federatedNodeEnabledSer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [InstitutionProfileSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: InstitutionProfileSchema) {
            writer.putReq("institution_id", f0_institutionIdSer, value.institutionId)
            writer.putReq("name", f1_nameSer, value.name)
            writer.putReq("short_name", f2_shortNameSer, value.shortName)
            writer.putReq("hospital_type", f3_hospitalTypeSer, value.hospitalType)
            writer.putReq("total_licensed_beds", f4_totalLicensedBedsSer, value.totalLicensedBeds)
            writer.putReq("unit_capacities", f5_unitCapacitiesSer, value.unitCapacities)
            writer.putReq("clinical_services", f6_clinicalServicesSer, value.clinicalServices)
            writer.putReq("home_unit_map", f7_homeUnitMapSer, value.homeUnitMap)
            writer.putReq("surgical_programs", f8_surgicalProgramsSer, value.surgicalPrograms)
            writer.put("federated_node_enabled", f9_federatedNodeEnabledSer, value.federatedNodeEnabled, true)
        }
    }

    /**
     * Pediatric or adult academic medical center classification.
     *
     * @property value Wire string representation of [HospitalType].
     */
    @Serializable
    enum class HospitalType(/** Wire string representation of [HospitalType]. */ val value: kotlin.String) {
        /** Serialized [HospitalType] constant for `"pediatric"`. */
        @SerialName(value = "pediatric") pediatric("pediatric"),
        /** Serialized [HospitalType] constant for `"adult"`. */
        @SerialName(value = "adult") adult("adult")
    }
}
