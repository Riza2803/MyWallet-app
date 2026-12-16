package com.riza.mywallet.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.riza.mywallet.data.model.FinanceScope
import com.riza.mywallet.domain.parser.TargetFinanceApps
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mywallet_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FOLLOW_SYSTEM_THEME = booleanPreferencesKey("follow_system_theme")
        val ACTIVE_SCOPE_FILTER = stringPreferencesKey("active_scope_filter")
        val ENABLED_NOTIF_PACKAGES = stringSetPreferencesKey("enabled_notif_packages")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_COLOR_HEX = stringPreferencesKey("profile_color_hex")
        val PROFILE_IMAGE_PATH = stringPreferencesKey("profile_image_path")
    }

    val followSystemTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.FOLLOW_SYSTEM_THEME] ?: true
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    val activeScopeFilter: Flow<FinanceScope?> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_SCOPE_FILTER]?.let { raw ->
            runCatching { FinanceScope.valueOf(raw) }.getOrNull()
        }
    }

    val enabledNotificationPackages: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.ENABLED_NOTIF_PACKAGES] ?: TargetFinanceApps.DEFAULT_PACKAGE_SET
    }

    val profileName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PROFILE_NAME]?.takeIf { it.isNotBlank() } ?: "Riza"
    }

    val profileColorHex: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PROFILE_COLOR_HEX]?.takeIf { it.isNotBlank() } ?: "#0A84FF"
    }

    val profileImagePath: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PROFILE_IMAGE_PATH] ?: ""
    }

    suspend fun setThemePreference(followSystem: Boolean, darkMode: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FOLLOW_SYSTEM_THEME] = followSystem
            prefs[Keys.DARK_MODE] = darkMode
        }
    }

    suspend fun setActiveScopeFilter(scope: FinanceScope?) {
        context.dataStore.edit { prefs ->
            if (scope == null) {
                prefs.remove(Keys.ACTIVE_SCOPE_FILTER)
            } else {
                prefs[Keys.ACTIVE_SCOPE_FILTER] = scope.name
            }
        }
    }

    suspend fun setEnabledNotificationPackages(packages: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ENABLED_NOTIF_PACKAGES] = packages
        }
    }

    suspend fun setProfile(name: String, colorHex: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_NAME] = name.trim().ifBlank { "Riza" }
            prefs[Keys.PROFILE_COLOR_HEX] = colorHex
        }
    }

    suspend fun setProfileImagePath(path: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_IMAGE_PATH] = path
        }
    }
}
