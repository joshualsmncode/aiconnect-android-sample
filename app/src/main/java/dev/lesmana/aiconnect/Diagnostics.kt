// Reads the facts that decide which AI Connect route a page gets on this phone, so a test run can be
// written down next to its result.
package dev.lesmana.aiconnect

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.browser.customtabs.CustomTabsClient
import androidx.webkit.WebViewCompat

data class Diagnostics(
    val tensorPassApp: String?,
    val customTabsBrowser: String?,
    val webView: String?,
    val android: String,
    val device: String,
) {
    fun asText(): String = buildString {
        appendLine("TensorPass app: ${tensorPassApp ?: "not installed"}")
        appendLine("Custom Tabs browser: ${customTabsBrowser ?: "none"}")
        appendLine("WebView: ${webView ?: "unknown"}")
        appendLine("Android: $android")
        append("Device: $device")
    }
}

fun readDiagnostics(context: Context): Diagnostics {
    val pm = context.packageManager
    val tensorPass = try {
        @Suppress("DEPRECATION")
        val info = pm.getPackageInfo(LinkRouting.TENSORPASS_PACKAGE, 0)
        "installed, version ${info.versionName}"
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }
    val webView = WebViewCompat.getCurrentWebViewPackage(context)?.let { "${it.packageName} ${it.versionName}" }
    return Diagnostics(
        tensorPassApp = tensorPass,
        customTabsBrowser = CustomTabsClient.getPackageName(context, null),
        webView = webView,
        android = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        device = "${Build.MANUFACTURER} ${Build.MODEL}",
    )
}
