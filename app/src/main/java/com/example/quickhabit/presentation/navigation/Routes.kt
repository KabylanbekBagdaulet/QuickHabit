package com.example.quickhabit.presentation.navigation

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val QUOTES = "quotes"
    const val HABIT_ID_ARG = "habitId"
    const val DETAIL = "detail/{$HABIT_ID_ARG}"

    fun detail(habitId: String) = "detail/$habitId"
}
