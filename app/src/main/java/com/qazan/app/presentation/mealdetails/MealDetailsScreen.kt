package com.qazan.app.presentation.mealdetails

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qazan.app.R
import com.qazan.app.presentation.common.DishDetails
import com.qazan.app.presentation.common.InfoView
import com.qazan.app.presentation.common.MessageEffect
import com.qazan.app.presentation.common.Messages
import com.qazan.app.presentation.common.QazanScaffold
import com.qazan.app.presentation.common.StateContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun MealDetailsScreen(
    messages: Messages,
    onBack: () -> Unit,
    viewModel: MealDetailsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MessageEffect(state.messageRes, messages, viewModel::onMessageShown)

    QazanScaffold(
        title = stringResource(R.string.discover_title),
        messages = messages,
        onBack = onBack,
    ) {
        StateContent(
            state = state.content,
            onRetry = viewModel::onRetry,
            empty = {
                InfoView(
                    icon = Icons.Outlined.SearchOff,
                    title = stringResource(R.string.discover_empty_title),
                    text = stringResource(R.string.error_not_found),
                )
            },
        ) { meal ->
            DishDetails(
                title = meal.name,
                subtitle = listOfNotNull(meal.category, meal.area).joinToString(" · "),
                image = meal.thumbnailUrl,
                ingredients = meal.ingredients,
                steps = meal.instructions,
                extra = {
                    Button(
                        onClick = { viewModel.onSaveClick(meal) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isInMyRecipes,
                    ) {
                        Text(
                            stringResource(
                                if (state.isInMyRecipes) R.string.meal_already_saved else R.string.meal_save,
                            ),
                        )
                    }
                },
            )
        }
    }
}
