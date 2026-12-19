package com.qazan.app.presentation.common

import androidx.annotation.StringRes
import com.qazan.app.R
import com.qazan.app.domain.common.AppError
import com.qazan.app.domain.model.MealCategory
import com.qazan.app.domain.model.RecipeCategory
import com.qazan.app.domain.model.SortOrder
import com.qazan.app.domain.model.ThemeMode

// Domain enums know nothing about Android resources, so their texts are chosen here.

@get:StringRes
val AppError.labelRes: Int
    get() = when (this) {
        AppError.NETWORK -> R.string.error_network
        AppError.SERVER -> R.string.error_server
        AppError.NOT_FOUND -> R.string.error_not_found
        AppError.UNAUTHORIZED -> R.string.error_unauthorized
        AppError.INVALID_CREDENTIALS -> R.string.error_invalid_credentials
        AppError.EMAIL_IN_USE -> R.string.error_email_in_use
        AppError.WEAK_PASSWORD -> R.string.error_weak_password
        AppError.TOO_MANY_REQUESTS -> R.string.error_too_many_requests
        AppError.UNKNOWN -> R.string.error_unknown
    }

@get:StringRes
val RecipeCategory.labelRes: Int
    get() = when (this) {
        RecipeCategory.BREAKFAST -> R.string.category_breakfast
        RecipeCategory.MAIN -> R.string.category_main
        RecipeCategory.SOUP -> R.string.category_soup
        RecipeCategory.SALAD -> R.string.category_salad
        RecipeCategory.BAKING -> R.string.category_baking
        RecipeCategory.DESSERT -> R.string.category_dessert
        RecipeCategory.DRINK -> R.string.category_drink
    }

@get:StringRes
val MealCategory.labelRes: Int
    get() = when (this) {
        MealCategory.CHICKEN -> R.string.meal_category_chicken
        MealCategory.BEEF -> R.string.meal_category_beef
        MealCategory.LAMB -> R.string.meal_category_lamb
        MealCategory.SEAFOOD -> R.string.meal_category_seafood
        MealCategory.PASTA -> R.string.meal_category_pasta
        MealCategory.VEGETARIAN -> R.string.meal_category_vegetarian
        MealCategory.BREAKFAST -> R.string.meal_category_breakfast
        MealCategory.DESSERT -> R.string.meal_category_dessert
    }

@get:StringRes
val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }

@get:StringRes
val SortOrder.labelRes: Int
    get() = when (this) {
        SortOrder.NEWEST -> R.string.settings_sort_newest
        SortOrder.TITLE -> R.string.settings_sort_title
        SortOrder.COOK_TIME -> R.string.settings_sort_time
    }
