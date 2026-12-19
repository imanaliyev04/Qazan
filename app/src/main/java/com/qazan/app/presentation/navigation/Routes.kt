package com.qazan.app.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute

@Serializable
data object RecipesRoute

@Serializable
data object DiscoverRoute

@Serializable
data object SettingsRoute

@Serializable
data class RecipeDetailsRoute(val recipeId: String)

/** Without an id the screen creates a new recipe. */
@Serializable
data class EditRecipeRoute(val recipeId: String? = null)

@Serializable
data class MealDetailsRoute(val mealId: String)
