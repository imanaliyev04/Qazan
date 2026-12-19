package com.qazan.app.domain.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class SortOrder { NEWEST, TITLE, COOK_TIME }

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sortOrder: SortOrder = SortOrder.NEWEST,
)

data class User(
    val id: String,
    val email: String,
)
