package com.qazan.app.presentation.theme

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** The only spacing values used in the app. */
object Spacing {
    val xs = 4.dp
    val s = 8.dp
    val m = 16.dp
    val l = 24.dp
    val xl = 32.dp
}

/** Forms and texts do not get wider than this, so they stay readable in landscape. */
val MaxContentWidth = 640.dp

@Composable
fun QazanTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val window = LocalActivity.current?.window
    if (window != null) {
        // The theme can be chosen in Settings, so status bar icons follow it and not the device.
        SideEffect {
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = QazanTypography,
        content = content,
    )
}
