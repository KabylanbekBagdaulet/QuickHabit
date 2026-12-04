package com.example.quickhabit.domain

import com.example.quickhabit.domain.model.Quote
import com.example.quickhabit.domain.repository.QuoteRepository
import kotlinx.coroutines.flow.Flow

class GetQuotesUseCase(private val repository: QuoteRepository) {
    operator fun invoke(): Flow<List<Quote>> = repository.observeQuotes()
}
