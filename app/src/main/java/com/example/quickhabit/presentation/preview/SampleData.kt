package com.example.quickhabit.presentation.preview

import com.example.quickhabit.domain.model.Habit

// Данные только для @Preview, в приложении не используются
val sampleHabits = listOf(
    Habit("1", "Drink water", "Drink 8 glasses of water every day.", 5, "09:00", true),
    Habit("2", "Read 20 pages", "Read a book before bed to unwind.", 12, "21:30", false),
    Habit("3", "Morning workout", "At least 15 minutes of exercise after waking up.", 3, "07:00", true),
    Habit("4", "Meditate", "Ten minutes of quiet breathing.", 8, "08:00", false),
    Habit("5", "Study Kotlin", "One small Compose exercise every day.", 20, "18:00", true)
)
