package net.sowgro.farfalle2

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.webkit.ProfileStore as WebKitProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/** A profile must create views and flush cookies from the same backing store. */
interface WebViewProfile {
    fun createWebView(context: Context): WebView
    fun flushCookies()
}

// Keep the platform store so existing cookies survive upgrades.
object DefaultWebViewProfile : WebViewProfile {
    override fun createWebView(context: Context): WebView {
        CookieManager.getInstance().setAcceptCookie(true)
        return WebView(context)
    }

    override fun flushCookies() = CookieManager.getInstance().flush()
}

fun supportsWebViewProfiles() =
    WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)

private class NamedWebViewProfile(private val id: String) : WebViewProfile {
    // Resolve the manager on the UI thread, before flushing on an IO thread.
    private val cookies = WebKitProfileStore.getInstance().getOrCreateProfile(id).cookieManager

    override fun createWebView(context: Context) = WebView(context).also {
        WebViewCompat.setProfile(it, id)
    }

    override fun flushCookies() = cookies.flush()
}

class BrowserSessions(private val context: Context) {
    private val browsers = mutableMapOf<String, BrowserState>()

    fun browserFor(profile: Profile, homepage: String): BrowserState =
        browsers.getOrPut(profile.id) {
            val webProfile = if (profile.isDefault) DefaultWebViewProfile else {
                check(supportsWebViewProfiles())
                NamedWebViewProfile(profile.id)
            }
            BrowserState(context, homepage, webProfile)
        }

    fun flushCookies() {
        browsers.values.forEach { it.flushCookies() }
    }

    fun destroy() {
        browsers.values.forEach { browser ->
            browser.tabs.forEach { it.webView.destroy() }
        }
        browsers.clear()
    }
}
