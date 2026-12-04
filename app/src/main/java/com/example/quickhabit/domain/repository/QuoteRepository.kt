package com.example.quickhabit.domain.repository

import com.example.quickhabit.domain.model.Quote
import kotlinx.coroutines.flow.Flow

interface QuoteRepository {
    // Цитаты из локальной базы (Room): работают и без интернета
    fun observeQuotes(): Flow<List<Quote>>
    // Загрузить свежие цитаты из сети и сохранить в базу
    suspend fun refresh()
}
