package com.example.quickhabit.domain

import com.example.quickhabit.domain.repository.HabitRepository

class RenameHabitUseCase(private val repository: HabitRepository) {
    suspend operator fun invoke(id: String, name: String) {
        val clean = name.trim()
        if (clean.isNotEmpty()) repository.rename(id, clean)
    }
}
