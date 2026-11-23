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

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Payload for voting on a winning Arena candidate.
 * @property candidateId UUID of the chosen winning MessageCandidate.
 */
@Serializable
data class MessageVoteRequest(
    /** UUID of the chosen winning MessageCandidate. */
    @SerialName(value = "candidate_id") @Required val candidateId: kotlin.String
)
