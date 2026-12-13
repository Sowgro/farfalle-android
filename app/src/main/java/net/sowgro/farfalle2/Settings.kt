package net.sowgro.farfalle2

import android.content.SharedPreferences
import androidx.core.content.edit

private const val DEFAULT_PAGE = "https://google.com/"

data class Settings(
    val homepage: String = DEFAULT_PAGE,
    val newTabPage: String = DEFAULT_PAGE
)

class SettingsStore(private val preferences: SharedPreferences) {
    fun load() = Settings(
        homepage = preferences.getString("homepage", null) ?: DEFAULT_PAGE,
        newTabPage = preferences.getString("newTabPage", null) ?: DEFAULT_PAGE
    )

    fun save(settings: Settings) {
        preferences.edit {
            putString("homepage", settings.homepage)
            putString("newTabPage", settings.newTabPage)
        }
    }
}
