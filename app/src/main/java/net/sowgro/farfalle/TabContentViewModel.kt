package net.sowgro.farfalle

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.ImageBitmap

class TabContentViewModel(
    context: Context,
    startUrl: String = "https://google.com/"
) {
    var loadingProgress: Int by mutableStateOf(0)
    var url: String? by mutableStateOf(null)
    var title: String? by mutableStateOf(null)
    var preview: ImageBitmap? by mutableStateOf(null)
    val urlFocusRequester = FocusRequester()

    @SuppressLint("SetJavaScriptEnabled")
    val webView = WebView(context).apply {
        settings.javaScriptEnabled = true
        webViewClient = object : WebViewClient() {
            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                this@TabContentViewModel.url = url;
                super.doUpdateVisitedHistory(view, url, isReload)
            }
        }
        webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                this@TabContentViewModel.title = title
                super.onReceivedTitle(view, title)
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                this@TabContentViewModel.loadingProgress = newProgress;
                super.onProgressChanged(view, newProgress)
            }
        }
        loadUrl(startUrl)
    }
}