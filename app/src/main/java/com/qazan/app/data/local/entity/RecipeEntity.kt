package com.qazan.app.data.local.entity

import androidx.room.Entity

/** The owner is part of the key, so two accounts on one device never see each other's recipes. */
@Entity(tableName = "recipes", primaryKeys = ["ownerId", "id"])
data class RecipeEntity(
    val ownerId: String,
    val id: String,
    val title: String,
    val category: String,
    val ingredients: List<String>,
    val steps: String,
    val cookTimeMinutes: Int?,
    val photoPath: String?,
    val imageUrl: String?,
    val isFavorite: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)
