package com.qazan.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** The API returns `"meals": null` when nothing is found. */
@Serializable
data class MealListResponse(
    val meals: List<MealDto>? = null,
)

@Serializable
data class MealDto(
    @SerialName("idMeal") val id: String,
    @SerialName("strMeal") val name: String,
    @SerialName("strMealThumb") val thumbnailUrl: String? = null,
)

/**
 * Details are read as raw JSON objects, because the API keeps ingredients in forty numbered
 * fields (strIngredient1..20 and strMeasure1..20) instead of a list. The mapper collects them.
 */
@Serializable
data class MealDetailsResponse(
    val meals: List<JsonObject>? = null,
)
