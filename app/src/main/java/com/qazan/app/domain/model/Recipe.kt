package com.qazan.app.domain.model

enum class RecipeCategory { BREAKFAST, MAIN, SOUP, SALAD, BAKING, DESSERT, DRINK }

data class Recipe(
    val id: String,
    val title: String,
    val category: RecipeCategory,
    val ingredients: List<String>,
    val steps: String,
    val cookTimeMinutes: Int?,
    /** Photo taken on this device. */
    val photoPath: String?,
    /** Picture from the web, for recipes saved from the catalogue. */
    val imageUrl: String?,
    val isFavorite: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val image: String? get() = photoPath ?: imageUrl
}

/** What the user typed in the form, before validation. */
data class RecipeDraft(
    val title: String,
    val category: RecipeCategory,
    val ingredients: String,
    val steps: String,
    val cookTime: String,
    val photoPath: String?,
)

enum class RecipeField { TITLE, INGREDIENTS, STEPS, COOK_TIME }
