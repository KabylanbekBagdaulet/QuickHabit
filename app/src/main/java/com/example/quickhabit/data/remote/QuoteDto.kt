package com.example.quickhabit.data.remote

// Ответ https://dummyjson.com/quotes: { "quotes": [ { "id", "quote", "author" } ] }
data class QuotesResponse(
    val quotes: List<QuoteDto>
)

data class QuoteDto(
    val id: Int,
    val quote: String,
    val author: String
)
