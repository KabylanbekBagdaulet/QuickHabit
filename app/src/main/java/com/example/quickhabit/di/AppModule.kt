package com.example.quickhabit.di

import com.example.quickhabit.data.analytics.FirebaseAnalyticsTracker
import com.example.quickhabit.data.notification.NotificationHelper
import com.example.quickhabit.data.push.FcmTokenRepository
import com.example.quickhabit.data.repository.AuthRepositoryImpl
import com.example.quickhabit.data.repository.HabitRepositoryImpl
import com.example.quickhabit.data.repository.QuoteRepositoryImpl
import com.example.quickhabit.data.repository.SettingsRepositoryImpl
import com.example.quickhabit.domain.AddHabitUseCase
import com.example.quickhabit.domain.DeleteHabitUseCase
import com.example.quickhabit.domain.FilterHabitsUseCase
import com.example.quickhabit.domain.GetHabitUseCase
import com.example.quickhabit.domain.GetHabitsUseCase
import com.example.quickhabit.domain.GetQuotesUseCase
import com.example.quickhabit.domain.RefreshQuotesUseCase
import com.example.quickhabit.domain.RenameHabitUseCase
import com.example.quickhabit.domain.ToggleHabitUseCase
import com.example.quickhabit.domain.analytics.AnalyticsTracker
import com.example.quickhabit.domain.notification.Notifier
import com.example.quickhabit.domain.repository.AuthRepository
import com.example.quickhabit.domain.repository.HabitRepository
import com.example.quickhabit.domain.repository.PushTokenRepository
import com.example.quickhabit.domain.repository.QuoteRepository
import com.example.quickhabit.domain.repository.SettingsRepository
import com.example.quickhabit.presentation.AppViewModel
import com.example.quickhabit.presentation.auth.LoginViewModel
import com.example.quickhabit.presentation.detail.DetailViewModel
import com.example.quickhabit.presentation.home.HomeViewModel
import com.example.quickhabit.presentation.quotes.QuotesViewModel
import com.example.quickhabit.presentation.settings.SettingsViewModel
import com.example.quickhabit.presentation.timer.TimerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Репозитории: интерфейс из domain, реализация из data
    single<HabitRepository> { HabitRepositoryImpl(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<QuoteRepository> { QuoteRepositoryImpl(get(), get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<PushTokenRepository> { FcmTokenRepository(get(), get(), get()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
    single<Notifier> { NotificationHelper(androidContext()) }

    // Use case-ы
    factory { GetHabitsUseCase(get()) }
    factory { GetHabitUseCase(get()) }
    factory { AddHabitUseCase(get()) }
    factory { ToggleHabitUseCase(get()) }
    factory { RenameHabitUseCase(get()) }
    factory { DeleteHabitUseCase(get()) }
    factory { FilterHabitsUseCase() }
    factory { GetQuotesUseCase(get()) }
    factory { RefreshQuotesUseCase(get()) }

    // ViewModel-и: по одной на экран
    viewModel { AppViewModel(get(), get(), get()) }
    viewModel { LoginViewModel(get(), get(), get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get()) }
    viewModel { params -> DetailViewModel(params.get(), get(), get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get(), get(), get()) }
    viewModel { QuotesViewModel(get(), get(), get()) }
    viewModel { TimerViewModel(get()) }
}
