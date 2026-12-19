package com.qazan.app.domain.repository

import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

/** Recipes of the signed-in user. The local database is the single source of truth. */
interface RecipeRepository {
    fun observeRecipes(): Flow<List<Recipe>>
    fun observeRecipe(id: String): Flow<Recipe?>

    /** Creates the recipe, or replaces the one with the same id. */
    suspend fun saveRecipe(recipe: Recipe): AppResult<Unit>
    suspend fun deleteRecipe(id: String): AppResult<Unit>

    /** Copies cloud changes into the local database for as long as the Flow is collected. */
    fun syncWithCloud(): Flow<Unit>
}
