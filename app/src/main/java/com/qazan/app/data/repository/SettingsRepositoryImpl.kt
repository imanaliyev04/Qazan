package com.qazan.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.qazan.app.domain.model.SortOrder
import com.qazan.app.domain.model.ThemeMode
import com.qazan.app.domain.model.UserSettings
import com.qazan.app.domain.repository.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** DataStore already does its work on Dispatchers.IO, so no dispatcher is needed here. */
class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.data
        // An unreadable file means default settings, not a crash.
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { preferences ->
            val defaults = UserSettings()
            UserSettings(
                themeMode = ThemeMode.entries.find { it.name == preferences[THEME_KEY] }
                    ?: defaults.themeMode,
                sortOrder = SortOrder.entries.find { it.name == preferences[SORT_KEY] }
                    ?: defaults.sortOrder,
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_KEY] = mode.name }
    }

    override suspend fun setSortOrder(order: SortOrder) {
        dataStore.edit { it[SORT_KEY] = order.name }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_mode")
        val SORT_KEY = stringPreferencesKey("sort_order")
    }
}
