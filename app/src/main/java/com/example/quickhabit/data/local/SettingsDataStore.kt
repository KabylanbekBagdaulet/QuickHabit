package com.example.quickhabit.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// Один файл настроек на всё приложение
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
