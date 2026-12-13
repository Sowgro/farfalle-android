package net.sowgro.farfalle2

import android.content.SharedPreferences
import android.webkit.URLUtil
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

@Composable
fun BookmarksScreen(
    modifier: Modifier,
    store: BookmarkStore,
    currentUrl: String?,
    currentTitle: String?,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
    profileName: String? = null
) {
    val bookmarks = store.bookmarks

    Box (
        modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
    ) {
        Column() {
            ScreenHeader(profileName?.let { "Bookmarks · $it" } ?: "Bookmarks", onBack)
            if (currentUrl != null && URLUtil.isNetworkUrl(currentUrl)) {
                val saved = currentUrl in bookmarks
                Button(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    enabled = !saved,
                    onClick = { store.save(currentUrl, currentTitle) }
                ) {
                    Text(if (saved) "Page bookmarked" else "Bookmark this page")
                }
            }
            if (bookmarks.isEmpty()) {
                Text("No bookmarks yet", modifier = Modifier.padding(16.dp))
            }
            LazyColumn {
                val entries = bookmarks.toList().sortedBy { it.second.lowercase() }
                items(entries, key = { it.first }) { (url, title) ->
                    ListItem(
                        modifier = Modifier.clickable { onOpen(url) },
                        headlineContent = {
                            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        supportingContent = if (title == url) null else {
                            { Text(url, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        },
                        trailingContent = {
                            TextButton(onClick = { store.remove(url) }) { Text("Remove") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.heightIn(min = 64.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.arrow_back_24px), contentDescription = "Back")
        }
        Text(
            title,
            modifier = Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
