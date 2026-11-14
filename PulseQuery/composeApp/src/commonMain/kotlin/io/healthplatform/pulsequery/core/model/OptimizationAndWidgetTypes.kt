/**
 * Optimization solver enumerations, tabular SQL cell models, chart data points, and processor options.
 */
package io.healthplatform.pulsequery.core.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Safe non-throwing [KSerializer] for [OptimizationUseCaseType].
 */
object OptimizationUseCaseTypeSerializer : WireSafeEnumSerializer<OptimizationUseCaseType>(
    serialName = "io.healthplatform.pulsequery.core.model.OptimizationUseCaseType",
    toWire = { it.wireValue },
    fromWire = OptimizationUseCaseType::fromWire
)

/**
 * Enumerated clinical operational optimization use cases from `MPAX_PROJECT_PLAN.md`.
 *
 *
 * @property wireValue Wire value value.
 */
@Serializable(with = OptimizationUseCaseTypeSerializer::class)
enum class OptimizationUseCaseType(val wireValue: String) {
    /** Use Case 1: LLM-Enabled Service-Unit Assignments & Bed-Use Optimization. */
    @SerialName("service_unit")
    SERVICE_UNIT("service_unit"),

    /** Use Case 2: LLM-Enabled Surgical Scheduling (BEDS & POINTS Post-Op Smoothing). */
    @SerialName("surgical_scheduling")
    SURGICAL_SCHEDULING("surgical_scheduling"),

    /** Use Case 3: LLM-Enabled Physician & Nurse Scheduling Optimization. */
    @SerialName("staffing_optimization")
    STAFFING_OPTIMIZATION("staffing_optimization");

    /**
     * Companion utilities for resolving [OptimizationUseCaseType] from wire strings.
     */
    companion object {
        /**
         * Resolves an [OptimizationUseCaseType] from [raw], defaulting to [SERVICE_UNIT].
         *
         * @param raw Raw wire string.
         * @return Matching [OptimizationUseCaseType].
         */
        fun fromWire(raw: String): OptimizationUseCaseType =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: SERVICE_UNIT
    }
}

/**
 * Safe non-throwing [KSerializer] for [SolverOutcomeStatus].
 */
object SolverOutcomeStatusSerializer : WireSafeEnumSerializer<SolverOutcomeStatus>(
    serialName = "io.healthplatform.pulsequery.core.model.SolverOutcomeStatus",
    toWire = { it.wireValue },
    fromWire = SolverOutcomeStatus::fromWire
)

/**
 * Enumerated JAX/MPAX optimization solver outcome statuses.
 *
 *
 * @property wireValue Wire value value.
 */
@Serializable(with = SolverOutcomeStatusSerializer::class)
enum class SolverOutcomeStatus(val wireValue: String) {
    /** Solver converged to a globally optimal solution. */
    @SerialName("OPTIMAL")
    OPTIMAL("OPTIMAL"),

    /** Solver returned a feasible solution within tolerance. */
    @SerialName("FEASIBLE")
    FEASIBLE("FEASIBLE"),

    /** Constraints could not be simultaneously satisfied. */
    @SerialName("INFEASIBLE")
    INFEASIBLE("INFEASIBLE");

    /**
     * Companion utilities for resolving [SolverOutcomeStatus] from wire strings.
     */
    companion object {
        /**
         * Resolves a [SolverOutcomeStatus] from [raw], defaulting to [OPTIMAL].
         *
         * @param raw Raw wire string.
         * @return Matching [SolverOutcomeStatus].
         */
        fun fromWire(raw: String): SolverOutcomeStatus =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: OPTIMAL
    }
}

/**
 * Safe non-throwing [KSerializer] for [ConstraintRuleType].
 */
object ConstraintRuleTypeSerializer : WireSafeEnumSerializer<ConstraintRuleType>(
    serialName = "io.healthplatform.pulsequery.core.model.ConstraintRuleType",
    toWire = { it.wireValue },
    fromWire = ConstraintRuleType::fromWire
)

/**
 * Enumerated linear programming constraint rule types for capacity simulations.
 *
 *
 * @property wireValue Wire value value.
 */
@Serializable(with = ConstraintRuleTypeSerializer::class)
enum class ConstraintRuleType(val wireValue: String) {
    /** Forces a specific patient flow between service and unit. */
    @SerialName("force_flow")
    FORCE_FLOW("force_flow"),

    /** Enforces a minimum patient capacity threshold on a unit. */
    @SerialName("min_capacity")
    MIN_CAPACITY("min_capacity"),

    /** Enforces a maximum patient capacity cap on a unit. */
    @SerialName("max_capacity")
    MAX_CAPACITY("max_capacity");

    /**
     * Companion utilities for resolving [ConstraintRuleType] from wire strings.
     */
    companion object {
        /**
         * Resolves a [ConstraintRuleType] from [raw], defaulting to [FORCE_FLOW].
         *
         * @param raw Raw wire string.
         * @return Matching [ConstraintRuleType].
         */
        fun fromWire(raw: String): ConstraintRuleType =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: FORCE_FLOW
    }
}

/**
 * Strongly typed cell value within a tabular SQL query result row.
 */
@Serializable
sealed interface SqlCellValue {
    /**
     * Textual cell value.
     *
     * @property text String content of the cell.
     */
    @Serializable
    data class TextCell(val text: String) : SqlCellValue

    /**
     * Numeric cell value.
     *
     * @property number Double precision value of the cell.
     */
    @Serializable
    data class NumberCell(val number: Double) : SqlCellValue

    /**
     * Boolean cell value.
     *
     * @property flag Boolean value of the cell.
     */
    @Serializable
    data class BooleanCell(val flag: Boolean) : SqlCellValue

    /**
     * SQL NULL cell value.
     *
     * @property label Label value.
     * @property value Value value.
     */
    @Serializable
    data object NullCell : SqlCellValue
}

/**
 * Immutable strongly-typed data point for chart visualizations.
 *
 * @property label Category or x-axis label.
 * @property value Numeric metric value.
 */
@Serializable
data class ChartDataPoint(
    val label: String,
    val value: Float
)

/**
 * Strongly typed descriptor for a selectable query processor option in UI dropdowns.
 *
 * @property id Strongly typed [ProcessorId].
 * @property displayName Human-readable label shown in the dropdown.
 * @property provider Provider slug (`"sql"`, `"ollama"`, `"openai"`, `"anthropic"`, etc.).
 * @property category Grouping [ProcessorCategory].
 * @property isLocal True when executed locally (DuckDB SQL or local Ollama).
 */
@Serializable
data class ProcessorSelectionOption(
    val id: ProcessorId,
    val displayName: String,
    val provider: String,
    val category: ProcessorCategory,
    val isLocal: Boolean
) {
    /**
     * Companion defaults for [ProcessorSelectionOption].
     */
    companion object {
        /** Default built-in `SQL [no model]` processor option. */
        val SQL_DEFAULT = ProcessorSelectionOption(
            id = ProcessorId.SQL_NO_MODEL,
            displayName = "SQL [no model]",
            provider = "sql",
            category = ProcessorCategory.SQL,
            isLocal = true
        )
    }
}
