// Tells the kind of browser from its package name. An app cannot read another browser's user agent, so for a
// Custom Tab or the default browser the package is the best signal the app has of what AI Connect will see.
package dev.lesmana.aiconnect

object BrowserPackages {
    // Browsers built on Chromium, whose user agent carries "Chrome/" and no "; wv)".
    private val CHROMIUM = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "com.google.android.apps.chrome",
        "com.sec.android.app.sbrowser",
        "com.sec.android.app.sbrowser.beta",
        "com.microsoft.emmx",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.brave.browser",
        "com.vivaldi.browser",
        "com.kiwibrowser.browser",
        "com.mi.globalbrowser",
        "com.heytap.browser",
    )

    /** The kind of browser, or null when the package is unknown and the app cannot tell. */
    fun kindOf(packageName: String?): AndroidBrowser? = when {
        packageName == null -> null
        packageName in CHROMIUM -> AndroidBrowser.CHROMIUM
        packageName.startsWith("org.mozilla.") -> AndroidBrowser.FIREFOX
        else -> null
    }
}
