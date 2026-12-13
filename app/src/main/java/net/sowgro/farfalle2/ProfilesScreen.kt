package net.sowgro.farfalle2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun ProfilesScreen(modifier: Modifier, store: ProfileStore, onBack: () -> Unit, supported: Boolean = true) {
    var adding by rememberSaveable { mutableStateOf(false) }
    Column(modifier.background(MaterialTheme.colorScheme.background).fillMaxSize()) {
        ScreenHeader("Profiles", onBack)
        Button(enabled = supported, onClick = { adding = true }, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("Add profile")
        }
        LazyColumn(Modifier.selectableGroup()) {
            item {
                Text(
                    if (supported) "Each profile has its own tabs, bookmarks, settings and site data."
                    else "Update Android System WebView to use other profiles. Select Default to continue.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            items(store.profiles, key = { it.id }) { profile ->
                val selected = profile == store.active
                ListItem(
                    modifier = Modifier.selectable(
                        selected, enabled = supported || profile.isDefault, role = Role.RadioButton
                    ) {
                        store.select(profile)
                    },
                    headlineContent = {
                        Text(profile.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    trailingContent = { RadioButton(selected, onClick = null) }
                )
            }
        }
    }

    if (adding && supported) {
        var name by rememberSaveable { mutableStateOf("") }
        val valid = store.canCreate(name)
        val duplicate = name.isNotBlank() && !valid
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text("Add profile") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Profile name") },
                    isError = duplicate,
                    supportingText = if (duplicate) {
                        { Text("That name is already in use") }
                    } else null
                )
            },
            confirmButton = {
                TextButton(enabled = valid, onClick = {
                    store.create(name)
                    adding = false
                }) { Text("Create and switch") }
            },
            dismissButton = {
                TextButton(onClick = { adding = false }) { Text("Cancel") }
            }
        )
    }
}
