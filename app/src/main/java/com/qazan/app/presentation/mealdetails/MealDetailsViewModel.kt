package com.qazan.app.presentation.mealdetails

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.qazan.app.R
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.MealDetails
import com.qazan.app.domain.repository.MealRepository
import com.qazan.app.domain.repository.RecipeRepository
import com.qazan.app.domain.usecase.SaveMealToRecipesUseCase
import com.qazan.app.presentation.common.ContentState
import com.qazan.app.presentation.common.RefreshState
import com.qazan.app.presentation.common.cachedContent
import com.qazan.app.presentation.common.labelRes
import com.qazan.app.presentation.common.toRefreshState
import com.qazan.app.presentation.navigation.MealDetailsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MealDetailsUiState(
    val content: ContentState<MealDetails> = ContentState.Loading,
    val isInMyRecipes: Boolean = false,
    @StringRes val messageRes: Int? = null,
)

class MealDetailsViewModel(
    private val mealRepository: MealRepository,
    recipeRepository: RecipeRepository,
    private val saveMealToRecipes: SaveMealToRecipesUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val mealId = savedStateHandle.toRoute<MealDetailsRoute>().mealId
    private val refresh = MutableStateFlow<RefreshState>(RefreshState.Running)
    private val messageRes = MutableStateFlow<Int?>(null)

    private val isInMyRecipes = recipeRepository
        .observeRecipe(SaveMealToRecipesUseCase.recipeIdFor(mealId))
        .map { it != null }
        .catch { emit(false) }

    val uiState: StateFlow<MealDetailsUiState> = combine(
        mealRepository.observeMeal(mealId).catch { emit(null) },
        refresh,
        isInMyRecipes,
        messageRes,
    ) { meal, refresh, isInMyRecipes, messageRes ->
        MealDetailsUiState(
            content = cachedContent(meal, refresh),
            isInMyRecipes = isInMyRecipes,
            messageRes = messageRes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MealDetailsUiState(),
    )

    init {
        loadMeal()
    }

    private fun loadMeal() {
        refresh.value = RefreshState.Running
        viewModelScope.launch {
            refresh.value = mealRepository.refreshMeal(mealId).toRefreshState()
        }
    }

    fun onRetry() = loadMeal()

    fun onSaveClick(meal: MealDetails) {
        viewModelScope.launch {
            messageRes.value = when (val result = saveMealToRecipes(meal)) {
                is AppResult.Success -> R.string.meal_saved
                is AppResult.Failure -> result.error.labelRes
            }
        }
    }

    fun onMessageShown() = messageRes.update { null }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
