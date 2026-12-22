// Opens a page in a Custom Tab: the user's browser drawn over this app, with the browser's cookies, its
// extensions' absence and its own user agent. This is the path most Android apps use for web content.
package dev.lesmana.aiconnect

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

object CustomTabs {
    fun open(context: Context, url: String): LaunchResult {
        val intent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setUrlBarHidingEnabled(false)
            .build()
        return try {
            // With no Custom Tabs provider installed, launchUrl falls back to a plain browser intent.
            intent.launchUrl(context, Uri.parse(url))
            LaunchResult.Launched
        } catch (e: ActivityNotFoundException) {
            LaunchResult.Failed("No browser installed")
        }
    }
}
