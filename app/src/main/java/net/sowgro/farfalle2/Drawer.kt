package net.sowgro.farfalle2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController

@Composable
fun Drawer(
    tabs: List<TabContentViewModel>,
    onNewTab: () -> Unit,
    onRemoveTab: (TabContentViewModel) -> Unit,
    selectedTab: TabContentViewModel,
    setSelectedTab: (TabContentViewModel) -> Unit,
    onShowTabs: () -> Unit,
    navController: NavController
) {
    Column() {
        DrawerActions(currentTab = selectedTab, browserControl = object : BrowserControl {
            override fun focusSearch() { selectedTab.urlFocusRequester.requestFocus() }
            override fun showTabs() { onShowTabs() }
        }, navController = navController)
        TabSelector(tabs, onNewTab, onRemoveTab, selectedTab, setSelectedTab)
    }
}

interface BrowserControl {
    fun focusSearch()
    fun showTabs()
}

@Composable
fun DrawerActions(
    browserControl: BrowserControl,
    currentTab: TabContentViewModel,
    navController: NavController
) {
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
                    contentDescription = "Focus URL"
                )
            }

            Box {
                var expanded by remember { mutableStateOf(false) }

                IconButton(
                    onClick = { expanded = !expanded }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.menu_24px),
                        contentDescription = "Menu"
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        onClick = {
                            expanded = false
                            navController.navigate(Screen.Settings.name)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Profiles") },
                        onClick = {
                            expanded = false
                            navController.navigate(Screen.Profiles.name)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Bookmarks") },
                        onClick = {
                            expanded = false
                            navController.navigate(Screen.Bookmarks.name)
                        }
                    )
                }
            }

        }
    }
}
