package com.example.quickhabit.domain

import com.example.quickhabit.domain.repository.HabitRepository

class AddHabitUseCase(private val repository: HabitRepository) {
    suspend operator fun invoke(name: String) {
        val clean = name.trim()
        if (clean.isNotEmpty()) repository.add(clean)
    }
}
