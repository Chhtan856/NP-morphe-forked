/*
 * Copyright 2026 Morphe.
 */
package app.morphe.manager.ui.screen.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat

class InAppBrowserActivity : ComponentActivity() {

    companion object {
        const val EXTRA_INITIAL_URL = "initial_url"
        const val EXTRA_PACKAGE_NAME = "package_name"
        const val EXTRA_APP_NAME = "app_name"
        const val EXTRA_REQUESTED_VERSION = "requested_version"
        const val EXTRA_STANDALONE = "standalone"
        const val EXTRA_RETURN_ON_DOWNLOAD = "return_on_download"
    }

    private var packageName: String? = null
    private var appName: String? = null
    private var requestedVersion: String? = null
    private var returnOnDownload: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME)
        appName = intent.getStringExtra(EXTRA_APP_NAME)
        requestedVersion = intent.getStringExtra(EXTRA_REQUESTED_VERSION)
        returnOnDownload = intent.getBooleanExtra(EXTRA_RETURN_ON_DOWNLOAD, false)

        val viaIntent = Intent().apply {
            setPackage("mark.via.gp")
            setComponent(android.content.ComponentName("mark.via.gp", "mark.via.Shell"))
            putExtra(Intent.EXTRA_TITLE, getString(R.string.npmorphe_browser_opening_in_via))
            putExtra("initial_url", intent.getStringExtra(EXTRA_INITIAL_URL))
            putExtra("package_name", packageName)
            putExtra("app_name", appName)
            putExtra("requested_version", requestedVersion)
            putExtra("return_on_download", returnOnDownload)
        }
        startActivity(viaIntent)
        finish()
    }

    private fun openExternal() {
        val viaIntent = Intent().apply {
            setPackage("mark.via.gp")
            setComponent(android.content.ComponentName("mark.via.gp", "mark.via.Shell"))
            putExtra(Intent.EXTRA_TITLE, getString(R.string.npmorphe_browser_opening_in_via))
        }
        runCatching { startActivity(viaIntent) }
            .onFailure { Toast.makeText(this, R.string.npmorphe_browser_external_failed, Toast.LENGTH_SHORT).show() }
    }

    private fun handleScheme(uri: Uri): Boolean {
        if (uri.scheme?.lowercase(Locale.ROOT) in setOf("http", "https", "about", "data", "javascript")) return false
        val viaIntent = Intent().apply {
            setPackage("mark.via.gp")
            setComponent(android.content.ComponentName("mark.via.gp", "mark.via.Shell"))
        }
        return runCatching { startActivity(viaIntent); true }.getOrDefault(true)
    }

    fun intent(context: Context, initialUrl: String, packageName: String?, appName: String?, requestedVersion: String?,
               isStandalone: Boolean, returnOnDownload: Boolean = false) =
            Intent(context, InAppBrowserActivity::class.java).apply {
                putExtra(EXTRA_INITIAL_URL, initialUrl)
                putExtra(EXTRA_PACKAGE_NAME, packageName)
                putExtra(EXTRA_APP_NAME, appName)
                putExtra(EXTRA_REQUESTED_VERSION, requestedVersion)
                putExtra(EXTRA_STANDALONE, isStandalone)
                putExtra(EXTRA_RETURN_ON_DOWNLOAD, returnOnDownload)
            }
}
