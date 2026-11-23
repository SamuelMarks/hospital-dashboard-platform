/**
 * Benchmarks ViewModel module orchestrating the retrieval and parsing of
 * gold-standard Text-to-SQL and MPAX hospital optimization benchmark scenarios.
 */
package io.healthplatform.pulsequery.ui.screens.benchmarks

import io.healthplatform.pulsequery.api.apis.BenchmarksApi
import io.healthplatform.pulsequery.api.models.BenchmarkScenarioSchema
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.result.andThenSus
import io.healthplatform.pulsequery.core.result.messageOrDefault
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.di.AppDependencies
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Represents a parsed gold-standard SQL benchmark entry.
 *
 * @property theme Clinical or operational theme of the query.
 * @property sql Ground-truth SQL query text.
 * @property difficulty Complexity rating of the scenario.
 * @property description Detailed scenario problem statement.
 */
data class SqlBenchmarkItem(
    val theme: String,
    val sql: String,
    val difficulty: String,
    val description: String
)

/**
 * Typealias for [SqlBenchmarkItem] representing a SQL benchmark scenario.
 */
typealias SqlBenchmarkScenario = SqlBenchmarkItem

/**
 * Represents a parsed MPAX linear programming benchmark scenario.
 *
 * @property title Scenario title.
 * @property difficulty Difficulty tier (e.g., Simple, Medium, Complex).
 * @property description High-level description of capacity constraints.
 * @property targetService Target medical service or department.
 */
data class MpaxBenchmarkItem(
    val title: String,
    val difficulty: String,
    val description: String,
    val targetService: String
)

/**
 * Typealias for [MpaxBenchmarkItem] representing an MPAX benchmark scenario.
 */
typealias MpaxBenchmarkScenario = MpaxBenchmarkItem

/**
 * State container for the Benchmarks UI screen.
 *
 * @property isLoading Flag indicating whether benchmarks are currently being fetched.
 * @property errorMessage User-visible error text if loading fails.
 * @property selectedTabIndex Currently selected tab index (0 for SQL, 1 for MPAX).
 * @property sqlBenchmarks List of loaded SQL benchmark items.
 * @property mpaxBenchmarks List of loaded MPAX benchmark items.
 */
data class BenchmarksUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedTabIndex: Int = 0,
    val sqlBenchmarks: List<SqlBenchmarkItem> = emptyList(),
    val mpaxBenchmarks: List<MpaxBenchmarkItem> = emptyList()
)

/**
 * ViewModel managing state and backend calls for the Benchmarks screen.
 *
 * @property scope Coroutine scope used for asynchronous API requests.
 * @property benchmarksApi Constructor-injected [BenchmarksApi] client for retrieving SQL and MPAX benchmark catalogs.
 * @param initialState Initial [BenchmarksUiState] to seed the ViewModel.
 */
class BenchmarksViewModel(
    private val scope: CoroutineScope,
    private val benchmarksApi: BenchmarksApi,
    initialState: BenchmarksUiState = BenchmarksUiState(isLoading = true)
) {
    /**
     * Secondary constructor resolving [BenchmarksApi] from constructor-injected [AppDependencies].
     *
     * @param scope Coroutine scope used for asynchronous API requests.
     * @param dependencies Active [AppDependencies] container provided via composition or DI.
     * @param initialState Initial [BenchmarksUiState] to seed the ViewModel.
     */
    constructor(
        scope: CoroutineScope,
        dependencies: AppDependencies,
        initialState: BenchmarksUiState = BenchmarksUiState(isLoading = true)
    ) : this(
        scope = scope,
        benchmarksApi = dependencies.benchmarksApi,
        initialState = initialState
    )

    /** Backing mutable state flow holding the active [BenchmarksUiState]. */
    private val _state = MutableStateFlow(initialState)

    /** Reactive [StateFlow] of the current [BenchmarksUiState]. */
    val state: StateFlow<BenchmarksUiState> = _state.asStateFlow()

    /**
     * Selects the active benchmark category tab.
     *
     * @param tabIndex Selected tab index (0 for SQL, 1 for MPAX).
     */
    fun selectTab(tabIndex: Int) {
        _state.update { it.copy(selectedTabIndex = tabIndex) }
    }

    /**
     * Triggers asynchronous loading of SQL and MPAX benchmark catalogs.
     */
    fun loadBenchmarks() {
        scope.launch {
            performLoadBenchmarks()
        }
    }

    /**
     * Executes the asynchronous loading and parsing of SQL and MPAX benchmark catalogs.
     */
    suspend fun performLoadBenchmarks() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        runResultPulseAsync {
            benchmarksApi.getSqlBenchmarksApiV1BenchmarksSqlGet().andThenSus { sqlRaw ->
                benchmarksApi.getOptimizationBenchmarksApiV1BenchmarksOptimizationGet().map { optRaw ->
                    val sqlItems = sqlRaw.map { parseSqlBenchmarkItem(it) }
                    val optItems = optRaw.map { parseMpaxBenchmarkItem(it) }
                    Pair(sqlItems, optItems)
                }
            }
        }.fold(
            onSuccess = { (sqlItems, mpaxItems) ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        sqlBenchmarks = sqlItems,
                        mpaxBenchmarks = mpaxItems,
                        errorMessage = null
                    )
                }
            },
            onFailure = { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.messageOrDefault(UiErrorKey.LOAD_BENCHMARKS)
                    )
                }
            }
        )
    }

    /**
     * Maps a strongly-typed [BenchmarkScenarioSchema] into an [SqlBenchmarkItem].
     *
     * @param scenario Strongly typed benchmark scenario returned by `/api/v1/benchmarks/sql`.
     * @return Mapped [SqlBenchmarkItem].
     */
    private fun parseSqlBenchmarkItem(scenario: BenchmarkScenarioSchema): SqlBenchmarkItem {
        return SqlBenchmarkItem(
            theme = scenario.theme ?: "General",
            sql = scenario.goldSql.orEmpty(),
            difficulty = scenario.complexity ?: "Medium",
            description = scenario.question ?: scenario.scenario.orEmpty()
        )
    }

    /**
     * Maps a strongly-typed [BenchmarkScenarioSchema] into an [MpaxBenchmarkItem].
     *
     * @param scenario Strongly typed MPAX benchmark scenario returned by `/api/v1/benchmarks/optimization`.
     * @return Mapped [MpaxBenchmarkItem].
     */
    private fun parseMpaxBenchmarkItem(scenario: BenchmarkScenarioSchema): MpaxBenchmarkItem {
        return MpaxBenchmarkItem(
            title = scenario.scenario ?: scenario.theme ?: scenario.id ?: "Optimization Scenario",
            difficulty = scenario.complexity ?: "Standard",
            description = scenario.prompt ?: scenario.question.orEmpty(),
            targetService = scenario.useCase ?: "Hospital Wide"
        )
    }
}
