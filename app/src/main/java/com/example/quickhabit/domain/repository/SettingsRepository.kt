package com.example.quickhabit.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    // null: пользователь не выбирал, берём тему системы
    val darkTheme: Flow<Boolean?>
    suspend fun setDarkTheme(enabled: Boolean)
}
