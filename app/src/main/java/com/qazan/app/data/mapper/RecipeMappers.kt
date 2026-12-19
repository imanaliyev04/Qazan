package com.qazan.app.data.mapper

import com.qazan.app.data.local.entity.RecipeEntity
import com.qazan.app.data.remote.dto.RecipeDto
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.model.RecipeCategory

fun RecipeEntity.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    category = RecipeCategory.entries.find { it.name == category } ?: RecipeCategory.MAIN,
    ingredients = ingredients,
    steps = steps,
    cookTimeMinutes = cookTimeMinutes,
    photoPath = photoPath,
    imageUrl = imageUrl,
    isFavorite = isFavorite,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Recipe.toEntity(ownerId: String): RecipeEntity = RecipeEntity(
    ownerId = ownerId,
    id = id,
    title = title,
    category = category.name,
    ingredients = ingredients,
    steps = steps,
    cookTimeMinutes = cookTimeMinutes,
    photoPath = photoPath,
    imageUrl = imageUrl,
    isFavorite = isFavorite,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Recipe.toDto(): RecipeDto = RecipeDto(
    title = title,
    category = category.name,
    ingredients = ingredients,
    steps = steps,
    cookTimeMinutes = cookTimeMinutes,
    photoPath = photoPath,
    imageUrl = imageUrl,
    favorite = isFavorite,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun RecipeDto.toEntity(ownerId: String, id: String): RecipeEntity = RecipeEntity(
    ownerId = ownerId,
    id = id,
    title = title,
    category = category,
    ingredients = ingredients,
    steps = steps,
    cookTimeMinutes = cookTimeMinutes,
    photoPath = photoPath,
    imageUrl = imageUrl,
    isFavorite = favorite,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
