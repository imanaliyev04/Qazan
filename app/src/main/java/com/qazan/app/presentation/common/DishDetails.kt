package com.qazan.app.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.qazan.app.R
import com.qazan.app.presentation.theme.MaxContentWidth
import com.qazan.app.presentation.theme.Spacing

/** Layout shared by an own recipe and a dish from the catalogue. [extra] goes under the title. */
@Composable
fun DishDetails(
    title: String,
    subtitle: String,
    image: String?,
    ingredients: List<String>,
    steps: String,
    modifier: Modifier = Modifier,
    extra: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .widthIn(max = MaxContentWidth)
            .fillMaxWidth()
            .padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        DishImage(
            image = image,
            contentDescription = title,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        extra()
        SectionTitle(stringResource(R.string.details_ingredients))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            ingredients.forEach { Text(text = "• $it", style = MaterialTheme.typography.bodyLarge) }
        }
        SectionTitle(stringResource(R.string.details_steps))
        Text(text = steps, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}
