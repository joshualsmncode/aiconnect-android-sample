// The home screen: one address, three ways to open it, and the phone's facts that decide AI Connect's route.
package dev.lesmana.aiconnect.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.lesmana.aiconnect.Diagnostics
import dev.lesmana.aiconnect.LinkRouting

private const val DEFAULT_URL = "https://tensorpass.app"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    diagnostics: Diagnostics,
    onOpenCustomTab: (String) -> Unit,
    onOpenWebView: (String) -> Unit,
    onOpenBrowser: (String) -> Unit,
) {
    var input by rememberSaveable { mutableStateOf(DEFAULT_URL) }
    val url = LinkRouting.normalise(input)

    Scaffold(topBar = { TopAppBar(title = { Text("AI Connect on Android") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Open a page that uses AI Connect three ways and compare what its chat offers you.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Page address") },
                singleLine = true,
                isError = url == null,
                supportingText = { if (url == null) Text("An https address, like tensorpass.app") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                modifier = Modifier.fillMaxWidth(),
            )
            RouteCard(
                title = "Custom Tab",
                expectation = "Runs in your browser's engine and user agent. In a Chromium browser the chat should " +
                    "offer Use TensorPass, which hands over to the TensorPass app and comes back to this tab.",
                action = "Open in Custom Tab",
                enabled = url != null,
                onClick = { url?.let(onOpenCustomTab) },
            )
            RouteCard(
                title = "In-app WebView",
                expectation = "The user agent carries \"; wv)\", which AI Connect reads as a web view. Its README " +
                    "says the connect window then links to the AI Wallet page instead of offering Use TensorPass.",
                action = "Open in WebView",
                enabled = url != null,
                onClick = { url?.let(onOpenWebView) },
            )
            RouteCard(
                title = "Default browser",
                expectation = "The baseline: the page as a visitor who taps a link outside any app sees it.",
                action = "Open in browser",
                enabled = url != null,
                onClick = { url?.let(onOpenBrowser) },
            )
            DiagnosticsCard(diagnostics)
        }
    }
}

@Composable
private fun RouteCard(title: String, expectation: String, action: String, enabled: Boolean, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(expectation, style = MaterialTheme.typography.bodySmall)
            Button(onClick = onClick, enabled = enabled) { Text(action) }
        }
    }
}

@Composable
private fun DiagnosticsCard(diagnostics: Diagnostics) {
    val clipboard = LocalClipboardManager.current
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("This phone", style = MaterialTheme.typography.titleMedium)
            Text(diagnostics.asText(), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(diagnostics.asText())) }) {
                Text("Copy for the test notes")
            }
        }
    }
}
