package com.qazan.app.presentation.editrecipe

import android.os.Parcelable
import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.qazan.app.domain.common.appErrorOrUnknown
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.model.RecipeCategory
import com.qazan.app.domain.model.RecipeDraft
import com.qazan.app.domain.model.RecipeField
import com.qazan.app.domain.repository.PhotoRepository
import com.qazan.app.domain.repository.RecipeRepository
import com.qazan.app.domain.usecase.SaveRecipeResult
import com.qazan.app.domain.usecase.SaveRecipeUseCase
import com.qazan.app.presentation.common.ContentState
import com.qazan.app.presentation.common.labelRes
import com.qazan.app.presentation.navigation.EditRecipeRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize

/** Parcelable, because the form must survive when the system kills the app behind the camera. */
@Parcelize
data class RecipeForm(
    val title: String = "",
    val category: RecipeCategory = RecipeCategory.MAIN,
    val cookTime: String = "",
    val ingredients: String = "",
    val steps: String = "",
    val photoPath: String? = null,
    val originalPhotoPath: String? = null,
    val imageUrl: String? = null,
) : Parcelable

data class EditRecipeUiState(
    val isNew: Boolean = true,
    val content: ContentState<RecipeForm> = ContentState.Loading,
    val invalidFields: Set<RecipeField> = emptySet(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    /** Not null when the camera app should be opened to write a photo to this address. */
    val cameraUri: String? = null,
    @StringRes val messageRes: Int? = null,
)

class EditRecipeViewModel(
    private val recipeRepository: RecipeRepository,
    private val photoRepository: PhotoRepository,
    private val saveRecipe: SaveRecipeUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val recipeId: String? = savedStateHandle.toRoute<EditRecipeRoute>().recipeId

    private val _uiState = MutableStateFlow(EditRecipeUiState(isNew = recipeId == null))
    val uiState: StateFlow<EditRecipeUiState> = _uiState.asStateFlow()

    private val form: RecipeForm?
        get() = (_uiState.value.content as? ContentState.Success)?.data

    init {
        val savedForm = savedStateHandle.get<RecipeForm>(KEY_FORM)
        when {
            savedForm != null -> showForm(savedForm)
            recipeId == null -> showForm(RecipeForm())
            else -> loadRecipe(recipeId)
        }
    }

    private fun loadRecipe(id: String) {
        _uiState.update { it.copy(content = ContentState.Loading) }
        viewModelScope.launch {
            val content = recipeRepository.observeRecipe(id)
                .map<Recipe?, ContentState<RecipeForm>> { recipe ->
                    if (recipe == null) ContentState.Empty else ContentState.Success(recipe.toForm())
                }
                .catch { emit(ContentState.Error(it.appErrorOrUnknown())) }
                .first()
            _uiState.update { it.copy(content = content) }
        }
    }

    private fun showForm(form: RecipeForm) {
        savedStateHandle[KEY_FORM] = form
        _uiState.update { it.copy(content = ContentState.Success(form)) }
    }

    fun onRetry() {
        recipeId?.let { loadRecipe(it) }
    }

    /** [field] is the field the user has just changed; its error message goes away. */
    fun onFormChange(form: RecipeForm, field: RecipeField? = null) {
        showForm(form)
        if (field != null) _uiState.update { it.copy(invalidFields = it.invalidFields - field) }
    }

    fun onTakePhoto() {
        viewModelScope.launch {
            val target = photoRepository.createTarget()
            savedStateHandle[KEY_PENDING_PHOTO] = target.path
            _uiState.update { it.copy(cameraUri = target.contentUri) }
        }
    }

    fun onCameraOpened() = _uiState.update { it.copy(cameraUri = null) }

    fun onCameraMissing(@StringRes messageRes: Int) {
        onPhotoResult(isTaken = false)
        _uiState.update { it.copy(messageRes = messageRes) }
    }

    fun onPhotoResult(isTaken: Boolean) {
        val path = savedStateHandle.remove<String>(KEY_PENDING_PHOTO) ?: return
        val currentForm = form
        if (isTaken && currentForm != null) {
            deleteUnsavedPhoto(currentForm)
            showForm(currentForm.copy(photoPath = path))
        } else {
            deletePhoto(path)
        }
    }

    fun onRemovePhoto() {
        val currentForm = form ?: return
        deleteUnsavedPhoto(currentForm)
        showForm(currentForm.copy(photoPath = null))
    }

    fun onSave() {
        val currentForm = form ?: return
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            when (val result = saveRecipe(currentForm.toDraft(), recipeId)) {
                is SaveRecipeResult.Saved -> {
                    currentForm.originalPhotoPath
                        ?.takeIf { it != currentForm.photoPath }
                        ?.let { photoRepository.delete(it) }
                    _uiState.update { it.copy(isSaved = true) }
                }
                is SaveRecipeResult.Invalid ->
                    _uiState.update { it.copy(isSaving = false, invalidFields = result.fields) }
                is SaveRecipeResult.Failed ->
                    _uiState.update { it.copy(isSaving = false, messageRes = result.error.labelRes) }
            }
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(messageRes = null) }

    /** The original photo is kept until Save, because the user may still leave without saving. */
    private fun deleteUnsavedPhoto(form: RecipeForm) {
        form.photoPath?.takeIf { it != form.originalPhotoPath }?.let { deletePhoto(it) }
    }

    private fun deletePhoto(path: String) {
        viewModelScope.launch { photoRepository.delete(path) }
    }

    private fun Recipe.toForm(): RecipeForm = RecipeForm(
        title = title,
        category = category,
        cookTime = cookTimeMinutes?.toString().orEmpty(),
        ingredients = ingredients.joinToString("\n"),
        steps = steps,
        photoPath = photoPath,
        originalPhotoPath = photoPath,
        imageUrl = imageUrl,
    )

    private fun RecipeForm.toDraft(): RecipeDraft = RecipeDraft(
        title = title,
        category = category,
        ingredients = ingredients,
        steps = steps,
        cookTime = cookTime,
        photoPath = photoPath,
    )

    private companion object {
        const val KEY_FORM = "form"
        const val KEY_PENDING_PHOTO = "pending_photo"
    }
}
