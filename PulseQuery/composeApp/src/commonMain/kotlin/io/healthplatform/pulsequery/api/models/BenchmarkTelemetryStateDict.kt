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
 * Typed dictionary representing real-time benchmark execution progress state.
 * @property active Whether a benchmark run is currently executing.
 * @property completed Number of benchmark scenarios completed.
 * @property total Total number of scenarios in the test matrix.
 * @property currentModel Currently evaluated LLM model tag.
 * @property status Current execution phase description.
 * @property etaSeconds Estimated remaining seconds to completion.
 */
@Serializable
data class BenchmarkTelemetryStateDict(
    /** Whether a benchmark run is currently executing. */
    @SerialName(value = "active") @Required val active: kotlin.Boolean,
    /** Number of benchmark scenarios completed. */
    @SerialName(value = "completed") @Required val completed: kotlin.Int,
    /** Total number of scenarios in the test matrix. */
    @SerialName(value = "total") @Required val total: kotlin.Int,
    /** Currently evaluated LLM model tag. */
    @SerialName(value = "current_model") @Required val currentModel: kotlin.String,
    /** Current execution phase description. */
    @SerialName(value = "status") @Required val status: kotlin.String,
    /** Estimated remaining seconds to completion. */
    @SerialName(value = "eta_seconds") @Required val etaSeconds: kotlin.Int
)
