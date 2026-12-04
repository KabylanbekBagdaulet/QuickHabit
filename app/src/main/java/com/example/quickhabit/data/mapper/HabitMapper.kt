package com.example.quickhabit.data.mapper

import com.example.quickhabit.data.firestore.HabitDocument
import com.example.quickhabit.domain.model.Habit

fun HabitDocument.toDomain(): Habit = Habit(
    id = id,
    name = name,
    description = description,
    streak = streak,
    reminderTime = reminderTime,
    doneToday = doneToday
)
