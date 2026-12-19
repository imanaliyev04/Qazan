package com.qazan.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qazan.app.domain.model.ThemeMode
import com.qazan.app.domain.repository.AuthRepository
import com.qazan.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

sealed interface AppUiState {
    data object Loading : AppUiState
    data class Ready(val isSignedIn: Boolean, val themeMode: ThemeMode) : AppUiState
}

/** Decides where the app starts (sign in or recipes) and which theme it uses. */
class AppViewModel(
    authRepository: AuthRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<AppUiState> =
        combine(authRepository.currentUser, settingsRepository.settings) { user, settings ->
            AppUiState.Ready(isSignedIn = user != null, themeMode = settings.themeMode)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, AppUiState.Loading)
}
