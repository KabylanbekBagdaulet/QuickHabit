package com.example.quickhabit.domain

import com.example.quickhabit.domain.model.Habit
import com.example.quickhabit.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow

class GetHabitsUseCase(private val repository: HabitRepository) {
    operator fun invoke(): Flow<List<Habit>> = repository.observeHabits()
}
