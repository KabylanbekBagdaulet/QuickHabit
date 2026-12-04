package com.example.quickhabit.domain.model

// Чистая модель: никаких импортов Firebase или Android
data class Habit(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val streak: Int = 0,
    val reminderTime: String = "09:00",
    val doneToday: Boolean = false
)
