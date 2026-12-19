package com.qazan.app.domain.usecase

import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.MealDetails
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.model.RecipeCategory
import com.qazan.app.domain.repository.RecipeRepository

/** Copies a dish from the catalogue into the user's own recipes, where it can be edited. */
class SaveMealToRecipesUseCase(
    private val recipeRepository: RecipeRepository,
    private val now: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(meal: MealDetails): AppResult<Unit> {
        val time = now()
        return recipeRepository.saveRecipe(
            Recipe(
                id = recipeIdFor(meal.id),
                title = meal.name,
                category = meal.recipeCategory(),
                ingredients = meal.ingredients,
                steps = meal.instructions,
                cookTimeMinutes = null,
                photoPath = null,
                imageUrl = meal.thumbnailUrl,
                isFavorite = false,
                createdAt = time,
                updatedAt = time,
            )
        )
    }

    private fun MealDetails.recipeCategory(): RecipeCategory = when (category) {
        "Breakfast" -> RecipeCategory.BREAKFAST
        "Dessert" -> RecipeCategory.DESSERT
        else -> RecipeCategory.MAIN
    }

    companion object {
        /** A fixed id means that saving the same dish twice does not create a duplicate. */
        fun recipeIdFor(mealId: String): String = "mealdb-$mealId"
    }
}
