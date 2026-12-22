// The in-app WebView: loads the page, hands links that only Android understands to Android, and shows what
// AI Connect can see from inside a web view.
package dev.lesmana.aiconnect.ui

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.lesmana.aiconnect.ExternalLinks
import dev.lesmana.aiconnect.LaunchResult
import dev.lesmana.aiconnect.LinkRouting
import dev.lesmana.aiconnect.LinkTarget

// Asks the page whether a wallet is injected. In Chrome on a computer AI Wallet's extension adds
// window.aiwallet; inside an Android WebView nothing should.
private const val WALLET_PROBE =
    "(function () { return typeof window.aiwallet === 'undefined' ? 'absent' : 'present'; })()"

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen(url: String, onClose: () -> Unit) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    var userAgentIsWebView by remember { mutableStateOf<Boolean?>(null) }
    var wallet by remember { mutableStateOf("checking") }
    var lastHandOff by remember { mutableStateOf<String?>(null) }

    BackHandler {
        val view = webView
        if (view != null && view.canGoBack()) view.goBack() else onClose()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("In-app WebView") },
                navigationIcon = { TextButton(onClick = onClose) { Text("Close") } },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    val agent = when (userAgentIsWebView) {
                        true -> "web view (\"; wv)\" found)"
                        false -> "browser (no \"; wv)\")"
                        null -> "checking"
                    }
                    Text("AI Connect sees: $agent", style = MaterialTheme.typography.labelMedium)
                    Text("window.aiwallet: $wallet", style = MaterialTheme.typography.labelMedium)
                    lastHandOff?.let { Text("Last link handed to Android: $it", style = MaterialTheme.typography.labelSmall) }
                }
            }
            AndroidView(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        // AI Connect keeps the conversation in sessionStorage and its bindings in localStorage.
                        settings.domStorageEnabled = true
                        userAgentIsWebView = LinkRouting.isAndroidWebView(settings.userAgentString)
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                val target = request.url.toString()
                                if (LinkRouting.target(target) == LinkTarget.STAY_IN_WEBVIEW) {
                                    return false
                                }
                                lastHandOff = target.substringBefore('#').take(80)
                                when (val result = ExternalLinks.launch(view.context, target)) {
                                    is LaunchResult.Fallback -> view.loadUrl(result.url)
                                    is LaunchResult.Failed -> lastHandOff = "$lastHandOff (${result.reason})"
                                    LaunchResult.Launched -> Unit
                                }
                                return true
                            }

                            override fun onPageFinished(view: WebView, url: String?) {
                                view.evaluateJavascript(WALLET_PROBE) { result -> wallet = result.trim('"') }
                            }
                        }
                        loadUrl(url)
                        webView = this
                    }
                },
                onRelease = { it.destroy() },
            )
        }
    }
}
