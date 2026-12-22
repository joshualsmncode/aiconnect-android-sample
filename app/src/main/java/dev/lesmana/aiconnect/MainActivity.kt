// The single activity: a home screen that opens one AI Connect page three ways, and the in-app WebView.
package dev.lesmana.aiconnect

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.lesmana.aiconnect.ui.HomeScreen
import dev.lesmana.aiconnect.ui.WebViewScreen
import dev.lesmana.aiconnect.ui.theme.SampleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SampleTheme {
                SampleApp()
            }
        }
    }
}

@Composable
private fun SampleApp() {
    val context = LocalContext.current
    var webViewUrl by rememberSaveable { mutableStateOf<String?>(null) }
    var diagnostics by remember { mutableStateOf(readDiagnostics(context)) }

    // Read again on every return, since the tester may have just installed the TensorPass app.
    LifecycleResumeEffect(Unit) {
        diagnostics = readDiagnostics(context)
        onPauseOrDispose { }
    }

    fun report(result: LaunchResult) {
        if (result is LaunchResult.Failed) {
            Toast.makeText(context, result.reason, Toast.LENGTH_LONG).show()
        }
    }

    val url = webViewUrl
    if (url == null) {
        HomeScreen(
            diagnostics = diagnostics,
            onOpenCustomTab = { report(CustomTabs.open(context, it)) },
            onOpenWebView = { webViewUrl = it },
            onOpenBrowser = { report(ExternalLinks.openInBrowser(context, it)) },
        )
    } else {
        WebViewScreen(url = url, onClose = { webViewUrl = null })
    }
}
