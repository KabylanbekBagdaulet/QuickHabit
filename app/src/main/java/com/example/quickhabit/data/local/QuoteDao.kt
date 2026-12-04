package com.example.quickhabit.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    // Flow: при любом изменении таблицы приходит новый список
    @Query("SELECT * FROM quotes ORDER BY id")
    fun observeAll(): Flow<List<QuoteEntity>>

    // Вставить новые или обновить существующие (по id)
    @Upsert
    suspend fun upsertAll(quotes: List<QuoteEntity>)
}
