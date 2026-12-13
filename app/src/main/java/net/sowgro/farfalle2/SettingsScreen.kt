package net.sowgro.farfalle2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.net.URI

@Composable
fun SettingsScreen(
    modifier: Modifier,
    settings: Settings,
    onSave: (Settings) -> Unit,
    onBack: () -> Unit
) {
    Box (
        modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Row(
                modifier = Modifier.heightIn(min = 64.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.arrow_back_24px), contentDescription = "Back")
                }
                Text(
                    "Settings",
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            PageSetting("Homepage", settings.homepage) {
                onSave(settings.copy(homepage = it))
            }
            PageSetting("New tab page", settings.newTabPage) {
                onSave(settings.copy(newTabPage = it))
            }
        }
    }
}

@Composable
private fun PageSetting(title: String, value: String, onSave: (String) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    ListItem(
        modifier = Modifier.clickable { editing = true },
        headlineContent = { Text(title) },
        supportingContent = { Text(value, maxLines = 1, overflow = TextOverflow.Ellipsis) }
    )

    if (editing) {
        var draft by rememberSaveable { mutableStateOf(value) }
        val url = pageUrl(draft)
        val focus = remember { FocusRequester() }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(title) },
            text = {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("URL") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    isError = url == null,
                    supportingText = {
                        if (url == null) Text("Enter an HTTPS address or about:blank")
                    }
                )
                LaunchedEffect(focus) { focus.requestFocus() }
            },
            confirmButton = {
                TextButton(
                    enabled = url != null,
                    onClick = {
                        if (url != null) {
                            onSave(url)
                            editing = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text("Cancel") }
            }
        )
    }
}

internal fun pageUrl(input: String): String? {
    val value = input.trim()
    if (value == "about:blank") return value
    val url = if (value.contains("://")) value else "https://$value"
    val uri = runCatching { URI(url) }.getOrNull() ?: return null
    return url.takeIf {
        uri.scheme.equals("https", ignoreCase = true) && uri.host != null && uri.port <= 65535
    }
}
