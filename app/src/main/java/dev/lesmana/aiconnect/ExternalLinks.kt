// Opens a link that a page in the WebView handed to Android, such as the intent: address that starts the
// TensorPass app, in the safest form Android allows.
package dev.lesmana.aiconnect

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URISyntaxException

sealed interface LaunchResult {
    data object Launched : LaunchResult
    data class Fallback(val url: String) : LaunchResult
    data class Failed(val reason: String) : LaunchResult
}

object ExternalLinks {
    fun launch(context: Context, url: String): LaunchResult {
        val intent = try {
            if (url.startsWith("intent:", ignoreCase = true)) {
                Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
            } else {
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
        } catch (e: URISyntaxException) {
            return LaunchResult.Failed("Bad address: ${e.reason}")
        }
        // Any page can write an intent: address, so it may only reach activities that accept links from
        // browsers, and never name a component or a selector of its choice.
        intent.addCategory(Intent.CATEGORY_BROWSABLE)
        intent.component = null
        intent.selector = null

        return try {
            context.startActivity(intent)
            LaunchResult.Launched
        } catch (e: ActivityNotFoundException) {
            val fallback = intent.getStringExtra("browser_fallback_url")
            if (fallback != null && LinkRouting.normalise(fallback) != null) {
                LaunchResult.Fallback(fallback)
            } else {
                LaunchResult.Failed("No app on this phone opens it")
            }
        }
    }

    fun openInBrowser(context: Context, url: String): LaunchResult =
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
            LaunchResult.Launched
        } catch (e: ActivityNotFoundException) {
            LaunchResult.Failed("No browser installed")
        }
}
