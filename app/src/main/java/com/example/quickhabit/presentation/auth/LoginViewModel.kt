package com.example.quickhabit.presentation.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quickhabit.domain.analytics.AnalyticsTracker
import com.example.quickhabit.domain.repository.AuthRepository
import com.example.quickhabit.domain.repository.PushTokenRepository
import com.google.firebase.FirebaseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    @StringRes val error: Int? = null,
    val success: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val pushTokens: PushTokenRepository,
    analytics: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        analytics.screenView("login")
    }

    fun signIn(email: String, password: String) =
        submit { authRepository.signIn(email.trim(), password) }

    fun signUp(email: String, password: String) =
        submit { authRepository.signUp(email.trim(), password) }

    private fun submit(action: suspend () -> Unit) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                action()
                pushTokens.saveCurrentToken()
                _uiState.update { it.copy(isLoading = false, success = true) }
            } catch (e: FirebaseException) {
                _uiState.update { it.copy(isLoading = false, error = e.toUserMessage()) }
            }
        }
    }
}
