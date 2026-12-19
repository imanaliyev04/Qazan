package com.qazan.app.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.qazan.app.R
import com.qazan.app.domain.model.Recipe

/** For example "Soup · 40 min", or just "Soup" when the time is unknown. */
@Composable
fun recipeSubtitle(recipe: Recipe): String {
    val category = stringResource(recipe.category.labelRes)
    val time = recipe.cookTimeMinutes?.let { stringResource(R.string.recipe_minutes, it) }
    return listOfNotNull(category, time).joinToString(" · ")
}
