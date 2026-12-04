package com.example.quickhabit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quickhabit.presentation.AppViewModel
import com.example.quickhabit.presentation.navigation.AppNavHost
import com.example.quickhabit.presentation.navigation.Routes
import com.example.quickhabit.presentation.theme.QuickHabitTheme
import org.koin.androidx.compose.koinViewModel

// Single Activity: только тема и NavHost, без бизнес-логики
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = koinViewModel()
            val state by appViewModel.uiState.collectAsStateWithLifecycle()
            // Тема из настроек; если не выбрана, как в системе
            val darkTheme = state.darkTheme ?: isSystemInDarkTheme()

            QuickHabitTheme(darkTheme = darkTheme) {
                AppNavHost(startDestination = if (state.isSignedIn) Routes.HOME else Routes.LOGIN)
            }
        }
    }
}
