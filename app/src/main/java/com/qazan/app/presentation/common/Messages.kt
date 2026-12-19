package com.qazan.app.presentation.common

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * One Snackbar host for the whole app. It lives above the NavHost, so "Recipe saved" stays visible
 * after the form closes.
 */
@Stable
class Messages(
    val hostState: SnackbarHostState,
    private val scope: CoroutineScope,
    private val context: Context,
) {
    fun show(@StringRes messageRes: Int) {
        scope.launch {
            hostState.currentSnackbarData?.dismiss()
            hostState.showSnackbar(context.getString(messageRes))
        }
    }
}

@Composable
fun rememberMessages(): Messages {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    return remember(scope, context) { Messages(SnackbarHostState(), scope, context) }
}

/** Shows the message from a UiState once and tells the ViewModel to clear it. */
@Composable
fun MessageEffect(@StringRes messageRes: Int?, messages: Messages, onShown: () -> Unit) {
    LaunchedEffect(messageRes) {
        if (messageRes != null) {
            messages.show(messageRes)
            onShown()
        }
    }
}
