package net.sowgro.farfalle2

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import java.util.UUID

// The default profile retains the original bookmark preferences on upgrade.
private val defaultProfile = Profile("bookmarks", "Default")
private const val ACTIVE = "active"

data class Profile(val id: String, val name: String) {
    val isDefault get() = this == defaultProfile

    fun settingsStore(context: Context): SettingsStore {
        val file = if (isDefault) "settings" else "settings_$id"
        return SettingsStore(context.getSharedPreferences(file, Context.MODE_PRIVATE))
    }

    fun bookmarkStore(context: Context) =
        BookmarkStore(context.getSharedPreferences(id, Context.MODE_PRIVATE))
}

class ProfileStore(private val preferences: SharedPreferences) {
    var profiles by mutableStateOf(
        listOf(defaultProfile) + preferences.all.mapNotNull { (id, name) ->
            if (id.startsWith("bookmarks_") && name is String) Profile(id, name) else null
        }.sortedBy { it.name.lowercase() }
    )
        private set

    var active by mutableStateOf(
        profiles.find { it.id == preferences.getString(ACTIVE, null) } ?: defaultProfile
    )
        private set

    fun canCreate(name: String) = name.isNotBlank() &&
        profiles.none { it.name.equals(name.trim(), ignoreCase = true) }

    fun create(name: String) {
        require(canCreate(name))
        val profile = Profile("bookmarks_${UUID.randomUUID()}", name.trim())
        preferences.edit {
            putString(profile.id, profile.name)
            putString(ACTIVE, profile.id)
        }
        profiles = profiles + profile
        active = profile
    }

    fun select(profile: Profile) {
        require(profile in profiles)
        preferences.edit { putString(ACTIVE, profile.id) }
        active = profile
    }
}
