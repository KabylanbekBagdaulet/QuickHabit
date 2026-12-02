package com.example.quickhabit.di

import com.example.quickhabit.analytics.AnalyticsTracker
import com.example.quickhabit.push.PushTokenSaver
import com.example.quickhabit.data.repository.AuthRepositoryImpl
import com.example.quickhabit.data.repository.HabitRepositoryImpl
import com.example.quickhabit.domain.AddHabitUseCase
import com.example.quickhabit.domain.DeleteHabitUseCase
import com.example.quickhabit.domain.FilterHabitsUseCase
import com.example.quickhabit.domain.GetHabitsUseCase
import com.example.quickhabit.domain.ToggleHabitUseCase
import com.example.quickhabit.domain.repository.AuthRepository
import com.example.quickhabit.domain.repository.HabitRepository
import com.example.quickhabit.notification.NotificationHelper
import com.example.quickhabit.ui.auth.LoginViewModel
import com.example.quickhabit.ui.home.HomeViewModel
import com.example.quickhabit.ui.timer.TimerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<HabitRepository> { HabitRepositoryImpl(get(), get()) }
    factory { GetHabitsUseCase(get()) }
    factory { ToggleHabitUseCase(get()) }
    factory { FilterHabitsUseCase() }
    factory { AddHabitUseCase(get()) }
    factory { DeleteHabitUseCase(get()) }
    single { AnalyticsTracker(get()) }
    single { PushTokenSaver(get(), get(), get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get()) }
    single { NotificationHelper(androidContext()) }
    viewModel { TimerViewModel(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    viewModel { LoginViewModel(get(), get()) }
}
