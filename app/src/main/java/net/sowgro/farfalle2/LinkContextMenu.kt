package net.sowgro.farfalle2

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
internal fun LinkContextMenu(webView: WebView, onOpenLink: (String) -> Unit) {
    var link by remember(webView) { mutableStateOf<String?>(null) }
    DisposableEffect(webView) {
        // For linked images, hitTestResult.extra contains the image source.
        val hrefHandler = Handler(Looper.getMainLooper()) { message ->
            link = message.data.getString("url")?.takeIf { it.isNotBlank() }
            true
        }
        webView.setOnLongClickListener {
            val hit = webView.hitTestResult
            when (hit.type) {
                WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
                    link = hit.extra?.takeIf { it.isNotBlank() }
                    link != null
                }
                WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                    webView.requestFocusNodeHref(hrefHandler.obtainMessage())
                    true
                }
                else -> false
            }
        }
        onDispose { webView.setOnLongClickListener(null) }
    }

    val url = link ?: return
    Dialog(onDismissRequest = { link = null }) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = url,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.copy_link)) },
                    onClick = {
                        val clipboard = webView.context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText(null, url))
                        link = null
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.open_link_in_new_tab)) },
                    onClick = {
                        link = null
                        onOpenLink(url)
                    }
                )
            }
        }
    }
}
