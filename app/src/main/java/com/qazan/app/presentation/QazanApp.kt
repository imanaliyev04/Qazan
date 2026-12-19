package com.qazan.app.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qazan.app.domain.model.ThemeMode
import com.qazan.app.presentation.common.LoadingView
import com.qazan.app.presentation.navigation.QazanNavHost
import com.qazan.app.presentation.theme.QazanTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun QazanApp(viewModel: AppViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    QazanTheme(darkTheme = uiState.isDarkTheme()) {
        Surface(color = MaterialTheme.colorScheme.background) {
            when (val state = uiState) {
                AppUiState.Loading -> LoadingView()
                is AppUiState.Ready -> QazanNavHost(isSignedIn = state.isSignedIn)
            }
        }
    }
}

@Composable
private fun AppUiState.isDarkTheme(): Boolean = when ((this as? AppUiState.Ready)?.themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
}
