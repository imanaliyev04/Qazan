package com.qazan.app.presentation.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qazan.app.domain.common.appErrorOrUnknown
import com.qazan.app.domain.model.Meal
import com.qazan.app.domain.model.MealCategory
import com.qazan.app.domain.model.MealFilter
import com.qazan.app.domain.repository.MealRepository
import com.qazan.app.presentation.common.ContentState
import com.qazan.app.presentation.common.RefreshState
import com.qazan.app.presentation.common.cachedContent
import com.qazan.app.presentation.common.toRefreshState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class DiscoverUiState(
    val content: ContentState<List<Meal>> = ContentState.Loading,
    val query: String = "",
    val category: MealCategory = MealCategory.CHICKEN,
    /** True when the list comes from the cache because the last request failed. */
    val isOffline: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class DiscoverViewModel(private val mealRepository: MealRepository) : ViewModel() {

    private data class Controls(
        val query: String = "",
        val category: MealCategory = MealCategory.CHICKEN,
        /** Grows on every retry, which makes the request different and starts it again. */
        val attempt: Int = 0,
    )

    private data class Request(val filter: MealFilter, val attempt: Int)

    private data class Result(val meals: List<Meal>, val refresh: RefreshState)

    private val controls = MutableStateFlow(Controls())

    /** Typing is debounced, so the API is called once per word and not once per letter. */
    private val results: Flow<Result> = controls
        .debounce { if (it.query.isBlank()) 0L else SEARCH_DELAY_MILLIS }
        .map { Request(it.filter(), it.attempt) }
        .distinctUntilChanged()
        .flatMapLatest { request -> loadMeals(request.filter) }

    val uiState: StateFlow<DiscoverUiState> =
        combine(controls, results) { controls, result ->
            DiscoverUiState(
                content = cachedContent(result.meals.takeIf { it.isNotEmpty() }, result.refresh),
                query = controls.query,
                category = controls.category,
                isOffline = result.meals.isNotEmpty() && result.refresh is RefreshState.Failed,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DiscoverUiState(),
        )

    /** Shows the cache at once and updates it from the API at the same time. */
    private fun loadMeals(filter: MealFilter): Flow<Result> {
        val refresh = flow {
            emit(RefreshState.Running)
            emit(mealRepository.refreshMeals(filter).toRefreshState())
        }
        return combine(mealRepository.observeMeals(filter), refresh, ::Result)
            .catch { emit(Result(emptyList(), RefreshState.Failed(it.appErrorOrUnknown()))) }
    }

    /** Text in the search field is stronger than the chosen category. */
    private fun Controls.filter(): MealFilter =
        if (query.isBlank()) MealFilter.ByCategory(category) else MealFilter.ByName(query.trim())

    fun onQueryChange(value: String) = controls.update { it.copy(query = value) }

    fun onCategoryChange(value: MealCategory) = controls.update { it.copy(category = value) }

    fun onRetry() = controls.update { it.copy(attempt = it.attempt + 1) }

    private companion object {
        const val SEARCH_DELAY_MILLIS = 400L
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
