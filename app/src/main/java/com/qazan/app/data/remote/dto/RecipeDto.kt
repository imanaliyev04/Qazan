package com.qazan.app.data.remote.dto

/**
 * Firestore document users/{uid}/recipes/{id}.
 * Firestore creates the object through an empty constructor, so every field has a default value.
 */
data class RecipeDto(
    val title: String = "",
    val category: String = "",
    val ingredients: List<String> = emptyList(),
    val steps: String = "",
    val cookTimeMinutes: Int? = null,
    val photoPath: String? = null,
    val imageUrl: String? = null,
    val favorite: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
)
