package dev.lesmana.aiconnect

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkRoutingTest {
    @Test
    fun webPagesStayInTheWebView() {
        assertEquals(LinkTarget.STAY_IN_WEBVIEW, LinkRouting.target("https://tensorpass.app/docs"))
        assertEquals(LinkTarget.STAY_IN_WEBVIEW, LinkRouting.target("http://localhost:4605/?module=popup"))
        assertEquals(LinkTarget.STAY_IN_WEBVIEW, LinkRouting.target("about:blank"))
    }

    @Test
    fun appLinksGoToAndroid() {
        val intentLink = "intent://open#Intent;scheme=example;package=app.tensorpass.aiwallet;end"
        assertEquals(LinkTarget.HAND_TO_ANDROID, LinkRouting.target(intentLink))
        assertEquals(LinkTarget.HAND_TO_ANDROID, LinkRouting.target("market://details?id=app.tensorpass.aiwallet"))
        assertEquals(LinkTarget.HAND_TO_ANDROID, LinkRouting.target("mailto:someone@example.com"))
    }

    @Test
    fun googlePlayPagesGoToThePlayStoreApp() {
        val play = "https://play.google.com/store/apps/details?id=app.tensorpass.aiwallet"
        assertEquals(LinkTarget.HAND_TO_ANDROID, LinkRouting.target(play))
    }

    @Test
    fun aMalformedAddressStaysWhereItIs() {
        assertEquals(LinkTarget.STAY_IN_WEBVIEW, LinkRouting.target("https://exa mple.com"))
    }

    @Test
    fun webViewUserAgentIsRecognised() {
        val webView = "Mozilla/5.0 (Linux; Android 15; Pixel 8 Build/AP4A; wv) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Version/4.0 Chrome/131.0.0.0 Mobile Safari/537.36"
        val chrome = "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
        assertTrue(LinkRouting.isAndroidWebView(webView))
        assertFalse(LinkRouting.isAndroidWebView(chrome))
    }

    @Test
    fun addressesAreNormalisedToHttps() {
        assertEquals("https://tensorpass.app", LinkRouting.normalise("tensorpass.app"))
        assertEquals("https://tensorpass.app/docs", LinkRouting.normalise("  https://tensorpass.app/docs "))
        assertNull(LinkRouting.normalise("http://tensorpass.app"))
        assertNull(LinkRouting.normalise(""))
    }
}
