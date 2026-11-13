package net.sowgro.farfalle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun TabContent(tabContentViewModel: TabContentViewModel) {
    Column() {
        TextField(
            value = tabContentViewModel.webView.url ?: "",
            onValueChange = {},
            maxLines = 1,
            placeholder = { Text("Enter URL or search") },
            modifier = Modifier.fillMaxWidth(),
        )
        LinearProgressIndicator(
            progress = { tabContentViewModel.webView.progress.toFloat() / 100 },
            modifier = Modifier.fillMaxWidth()
        )
        key(tabContentViewModel) {
            AndroidView(
                factory = { tabContentViewModel.webView },
                modifier = Modifier.height(600.dp)
            )
        }
    }
}