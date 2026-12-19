package com.qazan.app.domain.usecase

import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.repository.RecipeRepository

class ToggleFavoriteUseCase(
    private val recipeRepository: RecipeRepository,
    private val now: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(recipe: Recipe): AppResult<Unit> =
        recipeRepository.saveRecipe(recipe.copy(isFavorite = !recipe.isFavorite, updatedAt = now()))
}
