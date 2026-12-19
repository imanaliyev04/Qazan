package com.qazan.app.presentation.common

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.qazan.app.R

/**
 * Asks for a runtime permission right before the feature that needs it.
 *
 * Allow runs [onGranted]. Deny shows [explanation] with a way to allow it later; closing that
 * dialog runs [onDeclined]. [content] receives the function that starts the request.
 */
@Composable
fun PermissionGate(
    permission: String,
    explanation: String,
    onGranted: () -> Unit,
    onDeclined: () -> Unit = {},
    content: @Composable (request: () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var isExplanationVisible by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        isExplanationVisible = !isGranted
        if (isGranted) onGranted()
    }

    content {
        if (context.hasPermission(permission)) onGranted() else launcher.launch(permission)
    }

    if (isExplanationVisible) {
        // After the second Deny the system stops showing its dialog; only Settings can help then.
        val canAskAgain = activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        ConfirmDialog(
            title = stringResource(R.string.permission_denied_title),
            text = explanation,
            confirmLabel = stringResource(
                if (canAskAgain) R.string.permission_allow else R.string.permission_open_settings,
            ),
            dismissLabel = stringResource(R.string.permission_not_now),
            onConfirm = {
                isExplanationVisible = false
                if (canAskAgain) launcher.launch(permission) else context.openAppSettings()
            },
            onDismiss = {
                isExplanationVisible = false
                onDeclined()
            },
        )
    }
}

private fun Context.hasPermission(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() {
    startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null),
        ),
    )
}
