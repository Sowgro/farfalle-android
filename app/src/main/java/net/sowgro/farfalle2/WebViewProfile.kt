package net.sowgro.farfalle2

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebView

/** A profile must create views and flush cookies from the same backing store. */
interface WebViewProfile {
    fun createWebView(context: Context): WebView
    fun flushCookies()
}

// Keep the platform store so existing cookies survive upgrades. Future named profiles
// must bind an isolated store before any WebView settings or navigation are applied.
object DefaultWebViewProfile : WebViewProfile {
    override fun createWebView(context: Context): WebView {
        CookieManager.getInstance().setAcceptCookie(true)
        return WebView(context)
    }

    override fun flushCookies() = CookieManager.getInstance().flush()
}
