package com.qazan.app.presentation.recipedetails

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.common.appErrorOrUnknown
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.model.TimerState
import com.qazan.app.domain.repository.CookingTimer
import com.qazan.app.domain.repository.RecipeRepository
import com.qazan.app.domain.usecase.DeleteRecipeUseCase
import com.qazan.app.presentation.common.ContentState
import com.qazan.app.presentation.common.labelRes
import com.qazan.app.presentation.navigation.RecipeDetailsRoute
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecipeDetailsUiState(
    val content: ContentState<Recipe> = ContentState.Loading,
    val timer: TimerState = TimerState.Idle,
    val isDeleted: Boolean = false,
    @StringRes val messageRes: Int? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDetailsViewModel(
    private val recipeRepository: RecipeRepository,
    private val deleteRecipe: DeleteRecipeUseCase,
    private val cookingTimer: CookingTimer,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private data class Status(
        val isDeleting: Boolean = false,
        val isDeleted: Boolean = false,
        val messageRes: Int? = null,
    )

    private val recipeId = savedStateHandle.toRoute<RecipeDetailsRoute>().recipeId
    private val retries = MutableStateFlow(0)
    private val status = MutableStateFlow(Status())

    val uiState: StateFlow<RecipeDetailsUiState> = combine(
        retries.flatMapLatest { recipeContent() },
        cookingTimer.state,
        status,
    ) { content, timer, status ->
        RecipeDetailsUiState(
            // While deleting, the row disappears first; Loading hides a short "not found".
            content = if (status.isDeleting) ContentState.Loading else content,
            timer = timer,
            isDeleted = status.isDeleted,
            messageRes = status.messageRes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = RecipeDetailsUiState(),
    )

    private fun recipeContent(): Flow<ContentState<Recipe>> =
        recipeRepository.observeRecipe(recipeId)
            .map<Recipe?, ContentState<Recipe>> { recipe ->
                if (recipe == null) ContentState.Empty else ContentState.Success(recipe)
            }
            .catch { emit(ContentState.Error(it.appErrorOrUnknown())) }

    fun onRetry() = retries.update { it + 1 }

    fun onDeleteConfirmed(recipe: Recipe) {
        status.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            when (val result = deleteRecipe(recipe)) {
                is AppResult.Success -> status.update { it.copy(isDeleted = true) }
                is AppResult.Failure -> status.update {
                    it.copy(isDeleting = false, messageRes = result.error.labelRes)
                }
            }
        }
    }

    fun onStartTimer(recipe: Recipe) =
        cookingTimer.start(recipe.id, recipe.title, timerMinutes(recipe))

    fun onStopTimer() = cookingTimer.stop()

    fun onMessageShown() = status.update { it.copy(messageRes = null) }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private const val DEFAULT_TIMER_MINUTES = 10

fun timerMinutes(recipe: Recipe): Int = recipe.cookTimeMinutes ?: DEFAULT_TIMER_MINUTES
