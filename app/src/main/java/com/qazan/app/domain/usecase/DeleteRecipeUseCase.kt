package com.qazan.app.domain.usecase

import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.repository.PhotoRepository
import com.qazan.app.domain.repository.RecipeRepository

/** Deletes a recipe together with its photo, so no unused files stay on the device. */
class DeleteRecipeUseCase(
    private val recipeRepository: RecipeRepository,
    private val photoRepository: PhotoRepository,
) {
    suspend operator fun invoke(recipe: Recipe): AppResult<Unit> {
        val result = recipeRepository.deleteRecipe(recipe.id)
        if (result is AppResult.Success) recipe.photoPath?.let { photoRepository.delete(it) }
        return result
    }
}
