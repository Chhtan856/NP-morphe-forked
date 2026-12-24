/*
 * Copyright 2026 Morphe.
 */
package app.morphe.manager.ui.screen.home

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.morphe.manager.R

/** Launches VIA browser for APK download preview. */
@Composable
internal fun DialogHostScope.ApkDownloadBrowserDialog(
    initialUrl: String,
    appName: String? = null,
    packageName: String? = null,
    requestedVersion: String? = null,
    isStandalone: Boolean = false,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        onDismiss()
    }

    var launched by remember(initialUrl, appName, packageName, requestedVersion, isStandalone) {
        mutableStateOf(false)
    }

    LaunchedEffect(initialUrl, appName, packageName, requestedVersion, isStandalone) {
        if (!launched) {
            launched = true
            launcher.launch(
                android.content.Intent(android.content.Intent.ACTION_VIEW)
                    .apply {
                        setPackage("mark.via.gp")
                        setComponent(android.content.ComponentName("mark.via.gp", "mark.via.Shell"))
                        putExtra("initial_url", initialUrl)
                        putExtra("package_name", packageName)
                        putExtra("app_name", appName)
                        putExtra("requested_version", requestedVersion)
                        putExtra("return_on_download", true)
                        putExtra(Intent.EXTRA_TITLE, context.getString(R.string.npmorphe_browser_opening_in_via))
                    }
            )
        }
    }
}
