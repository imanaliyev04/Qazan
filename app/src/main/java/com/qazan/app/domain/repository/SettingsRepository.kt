package com.qazan.app.domain.repository

import com.qazan.app.domain.model.SortOrder
import com.qazan.app.domain.model.ThemeMode
import com.qazan.app.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setSortOrder(order: SortOrder)
}
