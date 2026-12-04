package com.example.quickhabit.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quickhabit.domain.repository.AuthRepository
import com.example.quickhabit.domain.repository.PushTokenRepository
import com.example.quickhabit.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val darkTheme: Boolean? = null,
    val isSignedIn: Boolean = false
)

// Состояние всего приложения: тема из DataStore и вошёл ли пользователь при запуске
class AppViewModel(
    authRepository: AuthRepository,
    settingsRepository: SettingsRepository,
    pushTokens: PushTokenRepository
) : ViewModel() {

    private val signedIn = authRepository.currentUserId != null

    val uiState: StateFlow<AppUiState> = settingsRepository.darkTheme
        .map { dark -> AppUiState(darkTheme = dark, isSignedIn = signedIn) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppUiState(isSignedIn = signedIn))

    init {
        // Сессия сохранилась: обновляем FCM-токен в users/{uid}
        if (signedIn) viewModelScope.launch { pushTokens.saveCurrentToken() }
    }
}
