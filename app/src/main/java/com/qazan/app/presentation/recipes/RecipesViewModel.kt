package com.qazan.app.presentation.recipes

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.common.appErrorOrUnknown
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.repository.RecipeRepository
import com.qazan.app.domain.repository.SettingsRepository
import com.qazan.app.domain.usecase.ObserveRecipesUseCase
import com.qazan.app.domain.usecase.ToggleFavoriteUseCase
import com.qazan.app.presentation.common.ContentState
import com.qazan.app.presentation.common.labelRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecipesUiState(
    val content: ContentState<List<Recipe>> = ContentState.Loading,
    val query: String = "",
    val isSyncFailed: Boolean = false,
    @StringRes val messageRes: Int? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class RecipesViewModel(
    private val observeRecipes: ObserveRecipesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val recipeRepository: RecipeRepository,
    private val settingsRepository: SettingsRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private data class Status(val isSyncFailed: Boolean = false, val messageRes: Int? = null)

    private val query = savedStateHandle.getStateFlow(KEY_QUERY, "")
    private val retries = MutableStateFlow(0)
    private val status = MutableStateFlow(Status())
    private var syncJob: Job? = null

    val uiState: StateFlow<RecipesUiState> = combine(
        retries.flatMapLatest { recipesContent() },
        query,
        status,
    ) { content, query, status ->
        RecipesUiState(
            content = content,
            query = query,
            isSyncFailed = status.isSyncFailed,
            messageRes = status.messageRes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = RecipesUiState(query = query.value),
    )

    init {
        startSync()
    }

    private fun recipesContent(): Flow<ContentState<List<Recipe>>> {
        val sortOrder = settingsRepository.settings.map { it.sortOrder }.distinctUntilChanged()
        return combine(query, sortOrder, ::Pair)
            .flatMapLatest { (query, order) -> observeRecipes(query, order) }
            .map<List<Recipe>, ContentState<List<Recipe>>> { recipes ->
                if (recipes.isEmpty()) ContentState.Empty else ContentState.Success(recipes)
            }
            .catch { emit(ContentState.Error(it.appErrorOrUnknown())) }
    }

    private fun startSync() {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            recipeRepository.syncWithCloud()
                .catch { status.update { it.copy(isSyncFailed = true) } }
                .collect { status.update { it.copy(isSyncFailed = false) } }
        }
    }

    fun onQueryChange(value: String) {
        savedStateHandle[KEY_QUERY] = value
    }

    fun onRetry() {
        retries.update { it + 1 }
        startSync()
    }

    fun onFavoriteClick(recipe: Recipe) {
        viewModelScope.launch {
            val result = toggleFavorite(recipe)
            if (result is AppResult.Failure) {
                status.update { it.copy(messageRes = result.error.labelRes) }
            }
        }
    }

    fun onMessageShown() = status.update { it.copy(messageRes = null) }

    private companion object {
        const val KEY_QUERY = "query"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
