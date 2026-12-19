package com.qazan.app.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qazan.app.R
import com.qazan.app.domain.model.SortOrder
import com.qazan.app.domain.model.ThemeMode
import com.qazan.app.presentation.common.ConfirmDialog
import com.qazan.app.presentation.common.Messages
import com.qazan.app.presentation.common.QazanScaffold
import com.qazan.app.presentation.common.SectionTitle
import com.qazan.app.presentation.common.labelRes
import com.qazan.app.presentation.theme.MaxContentWidth
import com.qazan.app.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(messages: Messages, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    QazanScaffold(title = stringResource(R.string.settings_title), messages = messages) {
        SettingsContent(
            state = state,
            onThemeChange = viewModel::onThemeChange,
            onSortChange = viewModel::onSortChange,
            onSignOut = viewModel::onSignOut,
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .widthIn(max = MaxContentWidth)
            .fillMaxWidth()
            .padding(Spacing.m),
    ) {
        OptionGroup(
            title = stringResource(R.string.settings_theme),
            options = ThemeMode.entries,
            selected = state.settings.themeMode,
            label = { stringResource(it.labelRes) },
            onSelect = onThemeChange,
        )
        OptionGroup(
            title = stringResource(R.string.settings_sort),
            options = SortOrder.entries,
            selected = state.settings.sortOrder,
            label = { stringResource(it.labelRes) },
            onSelect = onSortChange,
        )
        AccountSection(email = state.email, onSignOut = onSignOut)
    }
}

/** A titled group of radio buttons. The whole row is clickable, not only the circle. */
@Composable
private fun <T> OptionGroup(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    SectionTitle(title)
    Column(
        modifier = Modifier
            .selectableGroup()
            .padding(bottom = Spacing.l),
    ) {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = option == selected,
                        onClick = { onSelect(option) },
                        role = Role.RadioButton,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Text(
                    text = label(option),
                    modifier = Modifier.padding(start = Spacing.m),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun AccountSection(email: String, onSignOut: () -> Unit) {
    var isDialogVisible by rememberSaveable { mutableStateOf(false) }

    SectionTitle(stringResource(R.string.settings_account))
    Text(
        text = email,
        modifier = Modifier.padding(vertical = Spacing.s),
        style = MaterialTheme.typography.bodyLarge,
    )
    OutlinedButton(onClick = { isDialogVisible = true }) {
        Text(stringResource(R.string.settings_sign_out))
    }
    if (isDialogVisible) {
        ConfirmDialog(
            title = stringResource(R.string.settings_sign_out_title),
            text = stringResource(R.string.settings_sign_out_text),
            confirmLabel = stringResource(R.string.settings_sign_out),
            onConfirm = {
                isDialogVisible = false
                onSignOut()
            },
            onDismiss = { isDialogVisible = false },
        )
    }
}
