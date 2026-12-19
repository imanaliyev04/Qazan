package com.qazan.app.domain.usecase

import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.model.SortOrder
import com.qazan.app.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Filters recipes by title or ingredient and sorts them. Favorites always come first. */
class ObserveRecipesUseCase(private val recipeRepository: RecipeRepository) {

    operator fun invoke(query: String, sortOrder: SortOrder): Flow<List<Recipe>> {
        val text = query.trim()
        return recipeRepository.observeRecipes().map { recipes ->
            recipes
                .filter { it.matches(text) }
                .sortedWith(compareByDescending<Recipe> { it.isFavorite }.then(sortOrder.comparator()))
        }
    }

    private fun Recipe.matches(text: String): Boolean =
        text.isEmpty() ||
            title.contains(text, ignoreCase = true) ||
            ingredients.any { it.contains(text, ignoreCase = true) }

    private fun SortOrder.comparator(): Comparator<Recipe> = when (this) {
        SortOrder.NEWEST -> compareByDescending { it.createdAt }
        SortOrder.TITLE -> compareBy { it.title.lowercase() }
        SortOrder.COOK_TIME -> compareBy { it.cookTimeMinutes ?: Int.MAX_VALUE }
    }
}
