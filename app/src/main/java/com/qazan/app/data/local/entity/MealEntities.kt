package com.qazan.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One row of a cached catalogue list. [listKey] tells which category or search it belongs to. */
@Entity(tableName = "cached_meals", primaryKeys = ["listKey", "mealId"])
data class CachedMealEntity(
    val listKey: String,
    val mealId: String,
    val position: Int,
    val name: String,
    val thumbnailUrl: String?,
)

@Entity(tableName = "meal_details")
data class MealDetailsEntity(
    @PrimaryKey val id: String,
    val name: String,
    val thumbnailUrl: String?,
    val category: String?,
    val area: String?,
    val instructions: String,
    val ingredients: List<String>,
)
