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
import com.riza.mywallet.data.model.FinanceWorkspace
import com.riza.mywallet.data.model.WalletCategoryType
import com.riza.mywallet.domain.parser.TargetFinanceApps
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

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
        val FINANCE_WORKSPACES = stringPreferencesKey("finance_workspaces")
        val WALLET_TYPES = stringPreferencesKey("wallet_types")
    }

    companion object {
        val DEFAULT_WORKSPACES = listOf(
            FinanceWorkspace("PERSONAL", "Personal"),
            FinanceWorkspace("RZ_GROUP", "RZ Group"),
        )
        val DEFAULT_WALLET_TYPES = listOf(
            WalletCategoryType("CASH", "Cash"),
            WalletCategoryType("BANK", "Bank"),
            WalletCategoryType("E_WALLET", "E-Wallet"),
            WalletCategoryType("SAVINGS", "Tabungan"),
            WalletCategoryType("BUSINESS_CAPITAL", "Modal Bisnis"),
        )
    }

    val followSystemTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.FOLLOW_SYSTEM_THEME] ?: true
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    val activeScopeFilter: Flow<FinanceScope?> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_SCOPE_FILTER]?.takeIf { it.isNotBlank() }?.let { FinanceScope(it) }
    }

    val workspaces: Flow<List<FinanceWorkspace>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.FINANCE_WORKSPACES]
        if (raw.isNullOrBlank()) {
            DEFAULT_WORKSPACES
        } else {
            runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val id = obj.optString("id").trim()
                        val name = obj.optString("name").trim()
                        if (id.isNotBlank() && name.isNotBlank()) {
                            add(FinanceWorkspace(id, name))
                        }
                    }
                }.ifEmpty { DEFAULT_WORKSPACES }
            }.getOrDefault(DEFAULT_WORKSPACES)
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

    val walletTypes: Flow<List<WalletCategoryType>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.WALLET_TYPES]
        if (raw.isNullOrBlank()) {
            DEFAULT_WALLET_TYPES
        } else {
            runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val id = obj.optString("id").trim()
                        val name = obj.optString("name").trim()
                        if (id.isNotBlank() && name.isNotBlank()) {
                            add(WalletCategoryType(id, name))
                        }
                    }
                }.ifEmpty { DEFAULT_WALLET_TYPES }
            }.getOrDefault(DEFAULT_WALLET_TYPES)
        }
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

    suspend fun saveWorkspaces(list: List<FinanceWorkspace>) {
        val arr = JSONArray()
        list.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("name", w.name)
                },
            )
        }
        context.dataStore.edit { prefs ->
            prefs[Keys.FINANCE_WORKSPACES] = arr.toString()
        }
    }

    suspend fun saveWalletTypes(list: List<WalletCategoryType>) {
        val arr = JSONArray()
        list.forEach { wt ->
            arr.put(
                JSONObject().apply {
                    put("id", wt.id)
                    put("name", wt.name)
                },
            )
        }
        context.dataStore.edit { prefs ->
            prefs[Keys.WALLET_TYPES] = arr.toString()
        }
    }
}
