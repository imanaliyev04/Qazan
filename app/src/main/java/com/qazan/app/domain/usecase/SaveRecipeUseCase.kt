package com.qazan.app.domain.usecase

import com.qazan.app.domain.common.AppError
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.common.appErrorOrUnknown
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.model.RecipeDraft
import com.qazan.app.domain.model.RecipeField
import com.qazan.app.domain.repository.RecipeRepository
import java.util.UUID
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

sealed interface SaveRecipeResult {
    data object Saved : SaveRecipeResult
    data class Invalid(val fields: Set<RecipeField>) : SaveRecipeResult
    data class Failed(val error: AppError) : SaveRecipeResult
}

/** Validates the form, then creates a new recipe or updates the existing one. */
class SaveRecipeUseCase(
    private val recipeRepository: RecipeRepository,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    suspend operator fun invoke(draft: RecipeDraft, existingId: String?): SaveRecipeResult {
        val invalidFields = validate(draft)
        if (invalidFields.isNotEmpty()) return SaveRecipeResult.Invalid(invalidFields)

        return when (val existing = existingId?.let { findRecipe(it) }) {
            null -> save(draft.toNewRecipe())
            is AppResult.Failure -> SaveRecipeResult.Failed(existing.error)
            is AppResult.Success -> save(existing.data.updatedWith(draft))
        }
    }

    private fun validate(draft: RecipeDraft): Set<RecipeField> = buildSet {
        if (draft.title.isBlank()) add(RecipeField.TITLE)
        if (draft.ingredientLines().isEmpty()) add(RecipeField.INGREDIENTS)
        if (draft.steps.isBlank()) add(RecipeField.STEPS)
        if (draft.cookTime.isNotBlank() && draft.cookTimeMinutes() !in COOK_TIME_RANGE) {
            add(RecipeField.COOK_TIME)
        }
    }

    private suspend fun findRecipe(id: String): AppResult<Recipe> =
        recipeRepository.observeRecipe(id)
            .map { recipe ->
                if (recipe == null) AppResult.Failure(AppError.NOT_FOUND) else AppResult.Success(recipe)
            }
            .catch { emit(AppResult.Failure(it.appErrorOrUnknown())) }
            .first()

    private suspend fun save(recipe: Recipe): SaveRecipeResult =
        when (val result = recipeRepository.saveRecipe(recipe)) {
            is AppResult.Success -> SaveRecipeResult.Saved
            is AppResult.Failure -> SaveRecipeResult.Failed(result.error)
        }

    private fun RecipeDraft.toNewRecipe(): Recipe {
        val time = now()
        return Recipe(
            id = newId(),
            title = title.trim(),
            category = category,
            ingredients = ingredientLines(),
            steps = steps.trim(),
            cookTimeMinutes = cookTimeMinutes(),
            photoPath = photoPath,
            imageUrl = null,
            isFavorite = false,
            createdAt = time,
            updatedAt = time,
        )
    }

    private fun Recipe.updatedWith(draft: RecipeDraft): Recipe = copy(
        title = draft.title.trim(),
        category = draft.category,
        ingredients = draft.ingredientLines(),
        steps = draft.steps.trim(),
        cookTimeMinutes = draft.cookTimeMinutes(),
        photoPath = draft.photoPath,
        updatedAt = now(),
    )

    private fun RecipeDraft.ingredientLines(): List<String> =
        ingredients.lines().map { it.trim() }.filter { it.isNotEmpty() }

    private fun RecipeDraft.cookTimeMinutes(): Int? = cookTime.trim().toIntOrNull()

    private companion object {
        val COOK_TIME_RANGE = 1..1440
    }
}
