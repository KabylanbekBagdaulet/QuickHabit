package com.example.quickhabit.data.mapper

import com.example.quickhabit.data.local.QuoteEntity
import com.example.quickhabit.data.remote.QuoteDto
import com.example.quickhabit.domain.model.Quote

// Сеть -> база
fun QuoteDto.toEntity(): QuoteEntity = QuoteEntity(id = id, text = quote, author = author)

// База -> domain
fun QuoteEntity.toDomain(): Quote = Quote(id = id, text = text, author = author)
