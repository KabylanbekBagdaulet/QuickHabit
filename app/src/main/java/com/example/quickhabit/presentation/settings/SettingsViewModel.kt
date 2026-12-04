package com.example.quickhabit.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quickhabit.domain.analytics.AnalyticsTracker
import com.example.quickhabit.domain.repository.AuthRepository
import com.example.quickhabit.domain.repository.PushTokenRepository
import com.example.quickhabit.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    // null: тема как в системе
    val darkTheme: Boolean? = null,
    val signedOut: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val pushTokens: PushTokenRepository,
    analytics: AnalyticsTracker
) : ViewModel() {

    private val signedOut = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> =
        combine(settingsRepository.darkTheme, signedOut) { dark, out ->
            SettingsUiState(darkTheme = dark, signedOut = out)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    init {
        analytics.screenView("settings")
    }

    // Сохраняем в DataStore: после перезапуска тема останется
    fun onDarkThemeChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkTheme(enabled) }
    }

    fun onSignOut() {
        viewModelScope.launch {
            // Токен убираем, пока пользователь ещё вошёл (правила пускают только владельца)
            pushTokens.clear()
            authRepository.signOut()
            signedOut.value = true
        }
    }
}
