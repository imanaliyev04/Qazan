package com.qazan.app.domain.usecase

import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.model.RecipeCategory
import com.qazan.app.domain.repository.PhotoRepository
import com.qazan.app.domain.repository.PhotoTarget
import com.qazan.app.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeRecipeRepository(vararg recipes: Recipe) : RecipeRepository {
    val stored = MutableStateFlow(recipes.toList())

    override fun observeRecipes(): Flow<List<Recipe>> = stored

    override fun observeRecipe(id: String): Flow<Recipe?> =
        stored.map { recipes -> recipes.find { it.id == id } }

    override suspend fun saveRecipe(recipe: Recipe): AppResult<Unit> {
        stored.update { recipes -> recipes.filter { it.id != recipe.id } + recipe }
        return AppResult.Success(Unit)
    }

    override suspend fun deleteRecipe(id: String): AppResult<Unit> {
        stored.update { recipes -> recipes.filter { it.id != id } }
        return AppResult.Success(Unit)
    }

    override fun syncWithCloud(): Flow<Unit> = emptyFlow()
}

class FakePhotoRepository : PhotoRepository {
    val deleted = mutableListOf<String>()

    override suspend fun createTarget() = PhotoTarget(path = "photo.jpg", contentUri = "content://photo")

    override suspend fun delete(path: String) {
        deleted += path
    }
}

fun recipe(
    id: String,
    title: String = id,
    ingredients: List<String> = listOf("Salt"),
    cookTimeMinutes: Int? = null,
    photoPath: String? = null,
    isFavorite: Boolean = false,
    createdAt: Long = 0,
) = Recipe(
    id = id,
    title = title,
    category = RecipeCategory.MAIN,
    ingredients = ingredients,
    steps = "Cook it",
    cookTimeMinutes = cookTimeMinutes,
    photoPath = photoPath,
    imageUrl = null,
    isFavorite = isFavorite,
    createdAt = createdAt,
    updatedAt = createdAt,
)
