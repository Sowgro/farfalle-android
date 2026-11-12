package net.sowgro.farfalle

import android.content.Context
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class TabContentViewModel(context: Context, url: String = "https://google.com/") {
    val webView = WebView(context).apply {
        settings.javaScriptEnabled = true
        webViewClient = WebViewClient()
        webChromeClient = WebChromeClient()
        loadUrl(url)
    }
}