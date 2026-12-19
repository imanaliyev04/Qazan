package com.qazan.app.presentation.editrecipe

import android.Manifest
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qazan.app.R
import com.qazan.app.domain.model.RecipeCategory
import com.qazan.app.domain.model.RecipeField
import com.qazan.app.presentation.common.DishImage
import com.qazan.app.presentation.common.FormField
import com.qazan.app.presentation.common.InfoView
import com.qazan.app.presentation.common.MessageEffect
import com.qazan.app.presentation.common.Messages
import com.qazan.app.presentation.common.PermissionGate
import com.qazan.app.presentation.common.QazanScaffold
import com.qazan.app.presentation.common.StateContent
import com.qazan.app.presentation.common.labelRes
import com.qazan.app.presentation.theme.MaxContentWidth
import com.qazan.app.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

private const val MAX_TIME_DIGITS = 4

@Composable
fun EditRecipeScreen(
    messages: Messages,
    onBack: () -> Unit,
    viewModel: EditRecipeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MessageEffect(state.messageRes, messages, viewModel::onMessageShown)
    CameraEffect(
        cameraUri = state.cameraUri,
        onOpened = viewModel::onCameraOpened,
        onMissing = { viewModel.onCameraMissing(R.string.edit_no_camera) },
        onResult = viewModel::onPhotoResult,
    )
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            messages.show(R.string.edit_saved)
            onBack()
        }
    }

    QazanScaffold(
        title = stringResource(if (state.isNew) R.string.edit_title_new else R.string.edit_title_existing),
        messages = messages,
        onBack = onBack,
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
        ) { form ->
            RecipeFormContent(
                form = form,
                invalidFields = state.invalidFields,
                isSaving = state.isSaving,
                onFormChange = viewModel::onFormChange,
                onTakePhoto = viewModel::onTakePhoto,
                onRemovePhoto = viewModel::onRemovePhoto,
                onSave = viewModel::onSave,
            )
        }
    }
}

/** Opens the camera app when the ViewModel has prepared a file for the photo. */
@Composable
private fun CameraEffect(
    cameraUri: String?,
    onOpened: () -> Unit,
    onMissing: () -> Unit,
    onResult: (Boolean) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
        onResult,
    )
    LaunchedEffect(cameraUri) {
        if (cameraUri != null) {
            onOpened()
            try {
                launcher.launch(cameraUri.toUri())
            } catch (_: ActivityNotFoundException) {
                onMissing()
            }
        }
    }
}

@Composable
private fun RecipeFormContent(
    form: RecipeForm,
    invalidFields: Set<RecipeField>,
    isSaving: Boolean,
    onFormChange: (RecipeForm, RecipeField?) -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .widthIn(max = MaxContentWidth)
            .fillMaxWidth()
            .padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        PhotoPicker(form = form, onTakePhoto = onTakePhoto, onRemovePhoto = onRemovePhoto)
        FormField(
            value = form.title,
            onValueChange = { onFormChange(form.copy(title = it), RecipeField.TITLE) },
            label = stringResource(R.string.edit_field_title),
            error = stringResource(R.string.edit_error_title)
                .takeIf { RecipeField.TITLE in invalidFields },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )
        CategoryPicker(
            selected = form.category,
            onSelect = { onFormChange(form.copy(category = it), null) },
        )
        FormField(
            value = form.cookTime,
            onValueChange = { text ->
                val digits = text.filter { it.isDigit() }.take(MAX_TIME_DIGITS)
                onFormChange(form.copy(cookTime = digits), RecipeField.COOK_TIME)
            },
            label = stringResource(R.string.edit_field_time),
            error = stringResource(R.string.edit_error_time)
                .takeIf { RecipeField.COOK_TIME in invalidFields },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
            ),
        )
        FormField(
            value = form.ingredients,
            onValueChange = { onFormChange(form.copy(ingredients = it), RecipeField.INGREDIENTS) },
            label = stringResource(R.string.edit_field_ingredients),
            hint = stringResource(R.string.edit_field_ingredients_hint),
            error = stringResource(R.string.edit_error_ingredients)
                .takeIf { RecipeField.INGREDIENTS in invalidFields },
            singleLine = false,
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        FormField(
            value = form.steps,
            onValueChange = { onFormChange(form.copy(steps = it), RecipeField.STEPS) },
            label = stringResource(R.string.edit_field_steps),
            error = stringResource(R.string.edit_error_steps)
                .takeIf { RecipeField.STEPS in invalidFields },
            singleLine = false,
            minLines = 4,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth(), enabled = !isSaving) {
            Text(stringResource(R.string.edit_save))
        }
    }
}

@Composable
private fun PhotoPicker(form: RecipeForm, onTakePhoto: () -> Unit, onRemovePhoto: () -> Unit) {
    DishImage(
        image = form.photoPath ?: form.imageUrl,
        contentDescription = stringResource(R.string.edit_photo_description),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        PermissionGate(
            permission = Manifest.permission.CAMERA,
            explanation = stringResource(R.string.permission_camera_text),
            onGranted = onTakePhoto,
        ) { request ->
            OutlinedButton(onClick = request) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.padding(end = Spacing.s),
                )
                Text(
                    stringResource(
                        if (form.photoPath == null) R.string.edit_photo_take else R.string.edit_photo_retake,
                    ),
                )
            }
        }
        if (form.photoPath != null) {
            TextButton(onClick = onRemovePhoto) { Text(stringResource(R.string.edit_photo_remove)) }
        }
    }
}

@Composable
private fun CategoryPicker(selected: RecipeCategory, onSelect: (RecipeCategory) -> Unit) {
    Text(
        text = stringResource(R.string.edit_field_category),
        style = MaterialTheme.typography.titleMedium,
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        items(items = RecipeCategory.entries, key = { it.name }) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category.labelRes)) },
            )
        }
    }
}
