package com.example.quickhabit.domain

import com.example.quickhabit.domain.repository.QuoteRepository

class RefreshQuotesUseCase(private val repository: QuoteRepository) {
    suspend operator fun invoke() = repository.refresh()
}
