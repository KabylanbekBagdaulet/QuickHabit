package com.example.quickhabit.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.example.quickhabit.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private val darkThemeKey = booleanPreferencesKey("dark_theme")

    override val darkTheme: Flow<Boolean?> = dataStore.data
        // Файл не прочитался: работаем с настройками по умолчанию
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[darkThemeKey] }

    override suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[darkThemeKey] = enabled }
    }
}
