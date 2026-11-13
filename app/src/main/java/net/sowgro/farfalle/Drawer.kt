package net.sowgro.farfalle

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource

@Composable
fun Drawer(
    tabs: MutableList<TabContentViewModel>,
    selectedTab: TabContentViewModel,
    setSelectedTab: (TabContentViewModel) -> Unit,
    onShowTabs: () -> Unit
) {
    Column() {
        val context = LocalContext.current

        DrawerActions(currentTab = selectedTab, browserControl = object : BrowserControl {
            override fun focusSearch() {}
            override fun showTabs() { onShowTabs() }
        })
        Row() {
            tabs.forEach {
                TabSelector(
                    title = it.webView.title ?: "NO TITLE",
                    preview = null,
                    onClick = { setSelectedTab(it) }
                )
            }
            IconButton(
                onClick = { tabs.add(TabContentViewModel(context)) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.add_24px),
                    contentDescription = "New"
                )
            }
        }
    }
}

interface BrowserControl {
    fun focusSearch()
    fun showTabs()
}

@Composable
fun DrawerActions(browserControl: BrowserControl, currentTab: TabContentViewModel) {
    val context = LocalContext.current

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row() {
            IconButton(
                onClick = { currentTab.webView.goBack() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back_24px),
                    contentDescription = "Back"
                )
            }

            IconButton(
                onClick = { currentTab.webView.goForward() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_forward_24px),
                    contentDescription = "Forward"
                )
            }

            IconButton(
                onClick = { currentTab.webView.reload() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.refresh_24px),
                    contentDescription = "Refresh"
                )
            }
        }

        Row() {
            IconButton(
                onClick = { browserControl.showTabs() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.keyboard_arrow_up),
                    contentDescription = "Expand"
                )
            }

            IconButton(
                onClick = { browserControl.focusSearch() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.search_24px),
                    contentDescription = "New"
                )
            }

            IconButton(
                onClick = { Toast.makeText(context, "Not Implemented", Toast.LENGTH_SHORT).show() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.menu_24px),
                    contentDescription = "Menu"
                )
            }
        }
    }
}