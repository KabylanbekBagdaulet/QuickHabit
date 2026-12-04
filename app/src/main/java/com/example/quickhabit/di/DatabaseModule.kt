package com.example.quickhabit.di

import androidx.room.Room
import com.example.quickhabit.data.local.AppDatabase
import com.example.quickhabit.data.local.settingsDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "quickhabit.db").build()
    }
    single { get<AppDatabase>().quoteDao() }
    single { androidContext().settingsDataStore }
}
