package com.qazan.app.presentation.discover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qazan.app.R
import com.qazan.app.domain.model.Meal
import com.qazan.app.domain.model.MealCategory
import com.qazan.app.presentation.common.DishCard
import com.qazan.app.presentation.common.InfoView
import com.qazan.app.presentation.common.Messages
import com.qazan.app.presentation.common.NoticeBanner
import com.qazan.app.presentation.common.QazanScaffold
import com.qazan.app.presentation.common.SearchField
import com.qazan.app.presentation.common.StateContent
import com.qazan.app.presentation.common.labelRes
import com.qazan.app.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun DiscoverScreen(
    messages: Messages,
    onMealClick: (String) -> Unit,
    viewModel: DiscoverViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    QazanScaffold(
        title = stringResource(R.string.discover_title),
        messages = messages,
        actions = {
            IconButton(onClick = viewModel::onRetry) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.action_refresh),
                )
            }
        },
    ) {
        DiscoverContent(
            state = state,
            onQueryChange = viewModel::onQueryChange,
            onCategoryChange = viewModel::onCategoryChange,
            onRetry = viewModel::onRetry,
            onMealClick = onMealClick,
        )
    }
}

@Composable
private fun DiscoverContent(
    state: DiscoverUiState,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (MealCategory) -> Unit,
    onRetry: () -> Unit,
    onMealClick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SearchField(
            initialQuery = state.query,
            placeholder = stringResource(R.string.discover_search),
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = Spacing.m),
        )
        // Categories do not affect a search by name, so they are hidden while searching.
        AnimatedVisibility(visible = state.query.isBlank()) {
            CategoryRow(selected = state.category, onSelect = onCategoryChange)
        }
        NoticeBanner(
            visible = state.isOffline,
            text = stringResource(R.string.discover_offline),
            onRetry = onRetry,
            modifier = Modifier.padding(start = Spacing.m, top = Spacing.s, end = Spacing.m),
        )
        StateContent(
            state = state.content,
            onRetry = onRetry,
            empty = {
                InfoView(
                    icon = Icons.Outlined.SearchOff,
                    title = stringResource(R.string.discover_empty_title),
                    text = stringResource(R.string.discover_empty_text),
                )
            },
        ) { meals ->
            MealList(meals, onMealClick)
        }
    }
}

@Composable
private fun CategoryRow(selected: MealCategory, onSelect: (MealCategory) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(start = Spacing.m, top = Spacing.s, end = Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        items(items = MealCategory.entries, key = { it.name }) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category.labelRes)) },
            )
        }
    }
}

@Composable
private fun MealList(meals: List<Meal>, onMealClick: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        items(items = meals, key = { it.id }) { meal ->
            DishCard(
                title = meal.name,
                image = meal.thumbnailUrl,
                onClick = { onMealClick(meal.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}
