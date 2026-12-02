package com.example.quickhabit.domain.repository

import com.example.quickhabit.domain.model.Habit
import kotlinx.coroutines.flow.Flow

// R4
interface HabitRepository {

    fun observeHabits(): Flow<List<Habit>>

    suspend fun add(name: String)

    suspend fun setDone(id: String, done: Boolean)

    suspend fun delete(id: String)
}
