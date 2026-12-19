package com.qazan.app.domain.model

/** Short version of a dish from the online catalogue, used in lists. */
data class Meal(
    val id: String,
    val name: String,
    val thumbnailUrl: String?,
)

data class MealDetails(
    val id: String,
    val name: String,
    val thumbnailUrl: String?,
    val category: String?,
    val area: String?,
    val instructions: String,
    val ingredients: List<String>,
)

enum class MealCategory { CHICKEN, BEEF, LAMB, SEAFOOD, PASTA, VEGETARIAN, BREAKFAST, DESSERT }

sealed interface MealFilter {
    data class ByCategory(val category: MealCategory) : MealFilter
    data class ByName(val query: String) : MealFilter
}
