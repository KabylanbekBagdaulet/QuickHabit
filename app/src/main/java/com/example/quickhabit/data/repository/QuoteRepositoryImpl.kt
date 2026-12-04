package com.example.quickhabit.data.repository

import com.example.quickhabit.data.local.QuoteDao
import com.example.quickhabit.data.mapper.toDomain
import com.example.quickhabit.data.mapper.toEntity
import com.example.quickhabit.data.remote.QuoteApi
import com.example.quickhabit.domain.model.Quote
import com.example.quickhabit.domain.repository.QuoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Кэш: экран всегда читает из Room, а сеть только обновляет Room
class QuoteRepositoryImpl(
    private val api: QuoteApi,
    private val dao: QuoteDao
) : QuoteRepository {

    override fun observeQuotes(): Flow<List<Quote>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun refresh() {
        // Сеть и база: поток для ввода-вывода (I/O)
        withContext(Dispatchers.IO) {
            val quotes = api.getQuotes().quotes
            dao.upsertAll(quotes.map { it.toEntity() })
        }
    }
}
