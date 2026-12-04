package com.example.quickhabit.domain

import com.example.quickhabit.domain.model.Habit
import com.example.quickhabit.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetHabitUseCase(private val repository: HabitRepository) {
    // Одна привычка по id; null, если её удалили
    operator fun invoke(id: String): Flow<Habit?> =
        repository.observeHabits().map { list -> list.find { it.id == id } }
}
