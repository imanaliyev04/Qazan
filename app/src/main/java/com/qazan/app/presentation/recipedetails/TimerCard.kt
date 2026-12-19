package com.qazan.app.presentation.recipedetails

import android.Manifest
import android.os.Build
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.qazan.app.R
import com.qazan.app.domain.model.TimerState
import com.qazan.app.presentation.common.PermissionGate
import com.qazan.app.presentation.theme.Spacing
import java.util.Locale

/** Countdown for this recipe. It grows smoothly when the timer starts. */
@Composable
fun TimerCard(
    recipeId: String,
    minutes: Int,
    timer: TimerState,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .animateContentSize()
                .fillMaxWidth()
                .padding(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Timer, contentDescription = null)
                Text(
                    text = stringResource(R.string.timer_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (timer is TimerState.Running && timer.recipeId == recipeId) {
                Text(
                    text = formatTime(timer.remainingSeconds),
                    style = MaterialTheme.typography.displaySmall,
                )
                OutlinedButton(onClick = onStop) { Text(stringResource(R.string.timer_stop)) }
            } else {
                if (timer is TimerState.Running) {
                    Text(
                        text = stringResource(R.string.timer_other_running, timer.recipeTitle),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                NotificationGate(onStart = onStart) { request ->
                    Button(onClick = request) {
                        Text(stringResource(R.string.timer_start, minutes))
                    }
                }
            }
        }
    }
}

/**
 * Notifications need a runtime permission since Android 13. Without it the timer still works, but
 * the countdown is visible only on this screen.
 */
@Composable
private fun NotificationGate(onStart: () -> Unit, content: @Composable (request: () -> Unit) -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        PermissionGate(
            permission = Manifest.permission.POST_NOTIFICATIONS,
            explanation = stringResource(R.string.timer_permission_text),
            onGranted = onStart,
            onDeclined = onStart,
            content = content,
        )
    } else {
        content(onStart)
    }
}

private fun formatTime(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", minutes, seconds)
    }
}
