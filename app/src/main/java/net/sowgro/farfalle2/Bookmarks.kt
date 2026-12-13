package net.sowgro.farfalle2

import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.content.edit

class BookmarkStore(private val preferences: SharedPreferences) {
    private val titles = mutableStateMapOf<String, String>().apply {
        preferences.all.forEach { (url, title) ->
            if (title is String) put(url, title)
        }
    }

    val bookmarks: Map<String, String> get() = titles

    fun save(url: String, title: String?) {
        val label = title?.takeIf { it.isNotBlank() } ?: url
        preferences.edit { putString(url, label) }
        titles[url] = label
    }

    fun remove(url: String) {
        preferences.edit { remove(url) }
        titles.remove(url)
    }
}

