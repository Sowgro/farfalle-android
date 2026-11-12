package net.sowgro.farfalle

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun TabContent(tabContentViewModel: TabContentViewModel) {
    Column() {
        TextField(value = tabContentViewModel.webView.url ?: "", onValueChange = {})
        LinearProgressIndicator(progress = { tabContentViewModel.webView.progress.toFloat() / 100 })
        AndroidView( factory = { tabContentViewModel.webView })
    }
}