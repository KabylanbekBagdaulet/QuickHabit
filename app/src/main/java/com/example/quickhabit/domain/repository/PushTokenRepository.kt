package com.example.quickhabit.domain.repository

interface PushTokenRepository {
    suspend fun saveCurrentToken()
    suspend fun save(token: String)
    suspend fun clear()
}
