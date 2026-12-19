package com.qazan.app.data.mapper

import com.qazan.app.data.local.entity.CachedMealEntity
import com.qazan.app.data.local.entity.MealDetailsEntity
import com.qazan.app.data.remote.dto.MealDto
import com.qazan.app.domain.model.Meal
import com.qazan.app.domain.model.MealCategory
import com.qazan.app.domain.model.MealDetails
import com.qazan.app.domain.model.MealFilter
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val MAX_INGREDIENTS = 20

fun MealDto.toEntity(listKey: String, position: Int): CachedMealEntity = CachedMealEntity(
    listKey = listKey,
    mealId = id,
    position = position,
    name = name,
    thumbnailUrl = thumbnailUrl,
)

fun CachedMealEntity.toDomain(): Meal = Meal(id = mealId, name = name, thumbnailUrl = thumbnailUrl)

/** Returns null when the response has no id or name, so a broken record is never cached. */
fun JsonObject.toMealDetailsEntity(): MealDetailsEntity? {
    val id = text("idMeal") ?: return null
    val name = text("strMeal") ?: return null
    return MealDetailsEntity(
        id = id,
        name = name,
        thumbnailUrl = text("strMealThumb"),
        category = text("strCategory"),
        area = text("strArea"),
        instructions = text("strInstructions").orEmpty(),
        ingredients = (1..MAX_INGREDIENTS).mapNotNull { index ->
            text("strIngredient$index")?.let { ingredient ->
                listOfNotNull(ingredient, text("strMeasure$index")).joinToString(" – ")
            }
        },
    )
}

private fun JsonObject.text(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

fun MealDetailsEntity.toDomain(): MealDetails = MealDetails(
    id = id,
    name = name,
    thumbnailUrl = thumbnailUrl,
    category = category,
    area = area,
    instructions = instructions,
    ingredients = ingredients,
)

/** Name of the category in TheMealDB. */
val MealCategory.apiName: String
    get() = when (this) {
        MealCategory.CHICKEN -> "Chicken"
        MealCategory.BEEF -> "Beef"
        MealCategory.LAMB -> "Lamb"
        MealCategory.SEAFOOD -> "Seafood"
        MealCategory.PASTA -> "Pasta"
        MealCategory.VEGETARIAN -> "Vegetarian"
        MealCategory.BREAKFAST -> "Breakfast"
        MealCategory.DESSERT -> "Dessert"
    }

/** Key under which the result of this filter is cached. */
val MealFilter.cacheKey: String
    get() = when (this) {
        is MealFilter.ByCategory -> "category:${category.name}"
        is MealFilter.ByName -> "name:${query.lowercase()}"
    }
