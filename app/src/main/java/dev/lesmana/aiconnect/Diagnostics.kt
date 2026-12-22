// Reads the facts that decide which AI Connect route a page gets on this phone, and the route each way of
// opening the page should get, so a test run can be written down next to its result.
package dev.lesmana.aiconnect

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.webkit.WebSettings
import androidx.browser.customtabs.CustomTabsClient
import androidx.webkit.WebViewCompat

data class Diagnostics(
    val tensorPassApp: String?,
    val customTabsBrowser: String?,
    val defaultBrowser: String?,
    val webView: String?,
    val webViewUserAgent: String,
    val android: String,
    val device: String,
) {
    // The route each way should get, by the SDK's rule, or null when the browser's package is unknown.
    val customTabRoute: WalletRoute? = BrowserPackages.kindOf(customTabsBrowser)?.let(LinkRouting::routeOf)
    val browserRoute: WalletRoute? = BrowserPackages.kindOf(defaultBrowser)?.let(LinkRouting::routeOf)
    val webViewRoute: WalletRoute? = LinkRouting.androidBrowserOf(webViewUserAgent)?.let(LinkRouting::routeOf)

    fun asText(): String = buildString {
        appendLine("TensorPass app: ${tensorPassApp ?: "not installed"}")
        appendLine("Custom Tabs browser: ${customTabsBrowser ?: "none"}")
        appendLine("Default browser: ${defaultBrowser ?: "none set"}")
        appendLine("WebView: ${webView ?: "unknown"}")
        appendLine("Route, Custom Tab: ${customTabRoute?.label ?: "can't tell"}")
        appendLine("Route, WebView: ${webViewRoute?.label ?: "can't tell"}")
        appendLine("Route, default browser: ${browserRoute?.label ?: "can't tell"}")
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
    // With no default browser chosen, Android resolves a link to its chooser, whose package is "android".
    val viewLink = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE)
    @Suppress("DEPRECATION")
    val defaultBrowser = pm.resolveActivity(viewLink, PackageManager.MATCH_DEFAULT_ONLY)
        ?.activityInfo?.packageName?.takeIf { it != "android" }
    val webView = WebViewCompat.getCurrentWebViewPackage(context)?.let { "${it.packageName} ${it.versionName}" }
    return Diagnostics(
        tensorPassApp = tensorPass,
        customTabsBrowser = CustomTabsClient.getPackageName(context, null),
        defaultBrowser = defaultBrowser,
        webView = webView,
        webViewUserAgent = WebSettings.getDefaultUserAgent(context),
        android = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        device = "${Build.MANUFACTURER} ${Build.MODEL}",
    )
}
