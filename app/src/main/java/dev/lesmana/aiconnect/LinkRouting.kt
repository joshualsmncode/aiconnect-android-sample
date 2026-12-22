// Decides where a navigation that a page asks for inside the in-app WebView should go. Pure Kotlin, so the
// rules run in plain JVM unit tests.
package dev.lesmana.aiconnect

import java.net.URI

/** Where a page's navigation goes. */
enum class LinkTarget { STAY_IN_WEBVIEW, HAND_TO_ANDROID }

object LinkRouting {
    /** The TensorPass app on Google Play, which holds AI Wallet on Android. */
    const val TENSORPASS_PACKAGE = "app.tensorpass.aiwallet"

    // Android's WebView adds "; wv)" inside the Chrome user agent. AI Connect's walletRoute.ts matches the same
    // token to tell a web view from Chrome, so this mirrors what the SDK will decide about our page.
    private val WEBVIEW_USER_AGENT = Regex(""";\s*wv\)""")

    // Schemes the WebView can load itself. Everything else (intent:, market:, mailto:, tel: and app schemes)
    // only means something to Android, which a WebView does not ask unless we do it for it.
    private val WEB_SCHEMES = setOf("http", "https", "about", "data", "blob")

    // Google Play's web page is a dead end inside a WebView: the Play Store app is where installs happen.
    private val PLAY_HOSTS = setOf("play.google.com", "market.android.com")

    fun target(url: String): LinkTarget {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return LinkTarget.STAY_IN_WEBVIEW
        val scheme = uri.scheme?.lowercase() ?: return LinkTarget.STAY_IN_WEBVIEW
        if (scheme !in WEB_SCHEMES) {
            return LinkTarget.HAND_TO_ANDROID
        }
        val host = uri.host?.lowercase()
        return if (host in PLAY_HOSTS) LinkTarget.HAND_TO_ANDROID else LinkTarget.STAY_IN_WEBVIEW
    }

    fun isAndroidWebView(userAgent: String): Boolean = WEBVIEW_USER_AGENT.containsMatchIn(userAgent)

    /** Only https pages are opened, since AI Connect's site key works on https origins and localhost. */
    fun normalise(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return null
        }
        val withScheme = if ("://" in trimmed) trimmed else "https://$trimmed"
        val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
        return if (uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrEmpty()) withScheme else null
    }
}
