package com.qazan.app.presentation.recipedetails

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qazan.app.R
import com.qazan.app.domain.model.Recipe
import com.qazan.app.presentation.common.ConfirmDialog
import com.qazan.app.presentation.common.ContentState
import com.qazan.app.presentation.common.DishDetails
import com.qazan.app.presentation.common.InfoView
import com.qazan.app.presentation.common.MessageEffect
import com.qazan.app.presentation.common.Messages
import com.qazan.app.presentation.common.QazanScaffold
import com.qazan.app.presentation.common.StateContent
import com.qazan.app.presentation.common.recipeSubtitle
import org.koin.androidx.compose.koinViewModel

@Composable
fun RecipeDetailsScreen(
    messages: Messages,
    onBack: () -> Unit,
    onEditClick: (String) -> Unit,
    viewModel: RecipeDetailsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val recipe = (state.content as? ContentState.Success)?.data
    MessageEffect(state.messageRes, messages, viewModel::onMessageShown)

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            messages.show(R.string.details_deleted)
            onBack()
        }
    }

    QazanScaffold(
        title = stringResource(R.string.details_title),
        messages = messages,
        onBack = onBack,
        actions = {
            if (recipe != null) {
                RecipeActions(
                    recipe = recipe,
                    onEditClick = { onEditClick(recipe.id) },
                    onDeleteConfirmed = { viewModel.onDeleteConfirmed(recipe) },
                )
            }
        },
    ) {
        StateContent(
            state = state.content,
            onRetry = viewModel::onRetry,
            empty = {
                InfoView(
                    icon = Icons.Outlined.SearchOff,
                    title = stringResource(R.string.details_missing_title),
                    text = stringResource(R.string.details_missing_text),
                )
            },
        ) { loadedRecipe ->
            DishDetails(
                title = loadedRecipe.title,
                subtitle = recipeSubtitle(loadedRecipe),
                image = loadedRecipe.image,
                ingredients = loadedRecipe.ingredients,
                steps = loadedRecipe.steps,
                extra = {
                    TimerCard(
                        recipeId = loadedRecipe.id,
                        minutes = timerMinutes(loadedRecipe),
                        timer = state.timer,
                        onStart = { viewModel.onStartTimer(loadedRecipe) },
                        onStop = viewModel::onStopTimer,
                    )
                },
            )
        }
    }
}

@Composable
private fun RecipeActions(recipe: Recipe, onEditClick: () -> Unit, onDeleteConfirmed: () -> Unit) {
    var isDialogVisible by rememberSaveable { mutableStateOf(false) }

    IconButton(onClick = onEditClick) {
        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.action_edit))
    }
    IconButton(onClick = { isDialogVisible = true }) {
        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
    }
    if (isDialogVisible) {
        ConfirmDialog(
            title = stringResource(R.string.details_delete_title),
            text = stringResource(R.string.details_delete_text, recipe.title),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                isDialogVisible = false
                onDeleteConfirmed()
            },
            onDismiss = { isDialogVisible = false },
        )
    }
}
