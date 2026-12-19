package com.qazan.app.presentation.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qazan.app.R
import com.qazan.app.domain.model.Recipe
import com.qazan.app.presentation.common.DishCard
import com.qazan.app.presentation.common.InfoView
import com.qazan.app.presentation.common.MessageEffect
import com.qazan.app.presentation.common.Messages
import com.qazan.app.presentation.common.NoticeBanner
import com.qazan.app.presentation.common.QazanScaffold
import com.qazan.app.presentation.common.SearchField
import com.qazan.app.presentation.common.StateContent
import com.qazan.app.presentation.common.recipeSubtitle
import com.qazan.app.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun RecipesScreen(
    messages: Messages,
    onRecipeClick: (String) -> Unit,
    onAddClick: () -> Unit,
    viewModel: RecipesViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MessageEffect(state.messageRes, messages, viewModel::onMessageShown)

    QazanScaffold(
        title = stringResource(R.string.recipes_title),
        messages = messages,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.recipes_add))
            }
        },
    ) {
        RecipesContent(
            state = state,
            onQueryChange = viewModel::onQueryChange,
            onRetry = viewModel::onRetry,
            onRecipeClick = onRecipeClick,
            onFavoriteClick = viewModel::onFavoriteClick,
        )
    }
}

@Composable
private fun RecipesContent(
    state: RecipesUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onFavoriteClick: (Recipe) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SearchField(
            initialQuery = state.query,
            placeholder = stringResource(R.string.recipes_search),
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = Spacing.m),
        )
        NoticeBanner(
            visible = state.isSyncFailed,
            text = stringResource(R.string.recipes_sync_failed),
            onRetry = onRetry,
            modifier = Modifier.padding(start = Spacing.m, top = Spacing.s, end = Spacing.m),
        )
        StateContent(
            state = state.content,
            onRetry = onRetry,
            empty = { EmptyRecipes(isSearching = state.query.isNotBlank()) },
        ) { recipes ->
            RecipeList(recipes, onRecipeClick, onFavoriteClick)
        }
    }
}

@Composable
private fun RecipeList(
    recipes: List<Recipe>,
    onRecipeClick: (String) -> Unit,
    onFavoriteClick: (Recipe) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // The extra space at the bottom keeps the last row above the add button.
        contentPadding = PaddingValues(
            start = Spacing.m,
            top = Spacing.m,
            end = Spacing.m,
            bottom = 88.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        items(items = recipes, key = { it.id }) { recipe ->
            DishCard(
                title = recipe.title,
                subtitle = recipeSubtitle(recipe),
                image = recipe.image,
                onClick = { onRecipeClick(recipe.id) },
                modifier = Modifier.animateItem(),
                trailing = {
                    FavoriteButton(
                        isFavorite = recipe.isFavorite,
                        onClick = { onFavoriteClick(recipe) },
                    )
                },
            )
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = stringResource(
                if (isFavorite) R.string.recipe_favorite_remove else R.string.recipe_favorite_add,
            ),
            tint = MaterialTheme.colorScheme.tertiary,
        )
    }
}

@Composable
private fun EmptyRecipes(isSearching: Boolean) {
    if (isSearching) {
        InfoView(
            icon = Icons.Outlined.SearchOff,
            title = stringResource(R.string.recipes_not_found_title),
            text = stringResource(R.string.recipes_not_found_text),
        )
    } else {
        InfoView(
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            title = stringResource(R.string.recipes_empty_title),
            text = stringResource(R.string.recipes_empty_text),
        )
    }
}
