package com.example.quickhabit.presentation.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quickhabit.presentation.auth.LoginRoute
import com.example.quickhabit.presentation.detail.HabitDetailRoute
import com.example.quickhabit.presentation.home.HomeRoute
import com.example.quickhabit.presentation.quotes.QuotesRoute
import com.example.quickhabit.presentation.settings.SettingsRoute

@Composable
fun AppNavHost(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            val context = LocalContext.current
            val goHome: () -> Unit = {
                navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
            }
            // Разрешение на уведомления просим после входа; при любом ответе идём дальше
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { goHome() }

            LoginRoute(onLoggedIn = {
                val needAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                if (needAsk) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else goHome()
            })
        }

        composable(Routes.HOME) {
            HomeRoute(
                onHabitClick = { id -> navController.navigate(Routes.detail(id)) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onQuotesClick = { navController.navigate(Routes.QUOTES) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.HABIT_ID_ARG) { type = NavType.StringType })
        ) { entry ->
            val habitId = entry.arguments?.getString(Routes.HABIT_ID_ARG).orEmpty()
            HabitDetailRoute(habitId = habitId, onBack = { navController.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            SettingsRoute(
                onBack = { navController.popBackStack() },
                onSignedOut = {
                    navController.navigate(Routes.LOGIN) { popUpTo(navController.graph.id) { inclusive = true } }
                }
            )
        }

        composable(Routes.QUOTES) {
            QuotesRoute(onBack = { navController.popBackStack() })
        }
    }
}
