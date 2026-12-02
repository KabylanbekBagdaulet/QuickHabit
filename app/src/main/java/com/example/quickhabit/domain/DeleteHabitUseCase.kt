package com.example.quickhabit.domain

import com.example.quickhabit.domain.repository.HabitRepository

class DeleteHabitUseCase(private val repository: HabitRepository) {
    suspend operator fun invoke(id: String) {
        repository.delete(id)
    }
}
