package dev.lesmana.aiconnect

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// The same user agents walletRoute.ts sorts, so the labels on the home screen follow the SDK.
class WalletRouteTest {
    private val chrome = "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Mobile Safari/537.36"
    private val webView = "Mozilla/5.0 (Linux; Android 15; Pixel 8 Build/AP4A; wv) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Version/4.0 Chrome/131.0.0.0 Mobile Safari/537.36"
    private val samsung = "Mozilla/5.0 (Linux; Android 14; SM-S921B) AppleWebKit/537.36 (KHTML, like Gecko) " +
        "SamsungBrowser/27.0 Chrome/125.0.0.0 Mobile Safari/537.36"
    private val firefox = "Mozilla/5.0 (Android 15; Mobile; rv:133.0) Gecko/133.0 Firefox/133.0"
    private val desktop = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Safari/537.36"

    @Test
    fun androidBrowsersAreSortedAsTheSdkDoes() {
        assertEquals(AndroidBrowser.CHROMIUM, LinkRouting.androidBrowserOf(chrome))
        assertEquals(AndroidBrowser.CHROMIUM, LinkRouting.androidBrowserOf(samsung))
        assertEquals(AndroidBrowser.WEBVIEW, LinkRouting.androidBrowserOf(webView))
        assertEquals(AndroidBrowser.FIREFOX, LinkRouting.androidBrowserOf(firefox))
        assertNull(LinkRouting.androidBrowserOf(desktop))
    }

    @Test
    fun onlyChromiumGetsTheHandOver() {
        assertEquals(WalletRoute.USE_TENSORPASS, LinkRouting.routeOf(AndroidBrowser.CHROMIUM))
        assertEquals(WalletRoute.FIREFOX_ADD_ON, LinkRouting.routeOf(AndroidBrowser.FIREFOX))
        assertEquals(WalletRoute.WALLET_PAGE, LinkRouting.routeOf(AndroidBrowser.WEBVIEW))
        assertEquals(WalletRoute.WALLET_PAGE, LinkRouting.routeOf(AndroidBrowser.OTHER))
    }

    @Test
    fun browserPackagesAreKnownOrLeftOpen() {
        assertEquals(AndroidBrowser.CHROMIUM, BrowserPackages.kindOf("com.android.chrome"))
        assertEquals(AndroidBrowser.CHROMIUM, BrowserPackages.kindOf("com.sec.android.app.sbrowser"))
        assertEquals(AndroidBrowser.FIREFOX, BrowserPackages.kindOf("org.mozilla.firefox"))
        assertNull(BrowserPackages.kindOf("com.example.browser"))
        assertNull(BrowserPackages.kindOf(null))
    }
}
