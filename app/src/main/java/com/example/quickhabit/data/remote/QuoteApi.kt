package com.example.quickhabit.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface QuoteApi {
    @GET("quotes")
    suspend fun getQuotes(@Query("limit") limit: Int = 20): QuotesResponse
}
