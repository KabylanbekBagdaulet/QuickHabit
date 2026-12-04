# QuickHabit

QuickHabit is a minimalist Android habit tracker built with Kotlin and Jetpack Compose. You sign in, add your daily habits, tick them off, rename or delete them, and run a short focus timer. Habits are stored in the cloud (Firebase Firestore), so they follow your account to any device. A separate **Motivation** screen loads quotes from a public REST API and keeps them in a local Room database, so it still works offline.

This is the final project of the Android Development course (KBTU, Fall 2026). It grew from SIS2 (idea and sketches) through SIS3 (Compose UI), SIS4 (MVVM), SIS5 (Retrofit), SIS6 (Koin DI) and SIS7 (Firebase).

## Features

- **Account**: sign up, sign in and sign out with Firebase Authentication (email and password). The session is kept after the app is closed. Readable error messages and a loading state on the login screen.
- **Habits (full CRUD)**: create (+ button), read (live list), update (tick as done, rename) and delete (with a confirmation dialog). Data lives in Firestore at `users/{uid}/habits` and is protected by owner-only security rules.
- **Live list**: the list listens to Firestore with `snapshots()`, so changes made in the Firebase console appear in the app at once.
- **Filters**: All / Done / Not done, with counters.
- **Habit detail**: opened by id (`detail/{habitId}`), with streak, reminder time, description, focus timer, rename and delete.
- **Motivation quotes**: loaded with Retrofit + Gson from `https://dummyjson.com/quotes`, cached in Room, shown offline with an "Offline" label.
- **Settings**: dark theme switch saved in DataStore (kept after restart), sign out.
- **Notifications**: focus timer notification and push notifications (Firebase Cloud Messaging) with the runtime `POST_NOTIFICATIONS` permission. If the permission is denied, the app explains that the timer works only on screen.
- **Analytics**: `habit_created`, `habit_completed` and `screen_view` events (no personal data).
- **Screen states**: every data screen has Loading, Empty and Error + Retry states.

## Screens

| Route | Screen | ViewModel |
|---|---|---|
| `login` | Sign in / create account | `LoginViewModel` |
| `home` | Habit list with filters and the add dialog | `HomeViewModel` |
| `detail/{habitId}` | One habit: done, rename, delete, timer | `DetailViewModel` |
| `quotes` | Motivation quotes (Retrofit + Room) | `QuotesViewModel` |
| `settings` | Dark theme, sign out | `SettingsViewModel` |

## Architecture

Clean Architecture with three layers and MVVM in the presentation layer. Dependencies point inwards: `presentation` and `data` depend on `domain`, and `domain` depends on nothing (no `android.*`, Room, Retrofit or Firebase imports). Koin builds every object in `di/`.

```mermaid
flowchart TB
    subgraph presentation["presentation/ (Compose + ViewModels)"]
        UI["Screens (composables)"] -- "events up" --> VM["ViewModels<br/>StateFlow of UiState"]
        VM -- "state down" --> UI
    end
    subgraph domain["domain/ (pure Kotlin)"]
        UC["Use cases"]
        RI["Repository interfaces"]
        M["Models: Habit, Quote"]
    end
    subgraph data["data/"]
        RImpl["Repository implementations"]
        MAP["Mappers"]
        FS["Firestore<br/>HabitDocument"]
        API["Retrofit<br/>QuoteApi + DTOs"]
        ROOM["Room<br/>QuoteEntity, QuoteDao"]
        DS["DataStore<br/>settings"]
        FB["Firebase Auth, FCM, Analytics"]
    end
    DI["di/ (Koin modules)"]

    VM --> UC
    UC --> RI
    RImpl -. implements .-> RI
    RImpl --> MAP
    RImpl --> FS
    RImpl --> API
    RImpl --> ROOM
    RImpl --> DS
    RImpl --> FB
    DI -. provides .-> VM
    DI -. provides .-> RImpl
```

**Unidirectional data flow**: composables only receive state and send events up. No composable calls a repository, DAO, API or `Firebase.*`. `MainActivity` only sets the theme and hosts the `NavHost`.

**Caching (quotes)**: the Quotes screen always reads from Room (`QuoteDao.observeAll(): Flow`). The network only refreshes Room (`QuoteRepositoryImpl.refresh()` on `Dispatchers.IO`). With no internet the saved quotes stay on screen.

### Trace one tap: ticking a habit as done

1. `HabitCard` (`presentation/components/HabitCard.kt`): the `Checkbox` calls `onCheckedChange(true)`. `HomeScreen` turns it into `onToggle(habit.id, true)`.
2. `HomeRoute` passed `viewModel::onToggleHabit`, so `HomeViewModel.onToggleHabit(id, true)` runs and launches a coroutine in `viewModelScope`.
3. It calls `ToggleHabitUseCase` (domain), which calls the `HabitRepository` interface.
4. Koin gave the ViewModel `HabitRepositoryImpl` (data), which runs `users/{uid}/habits/{id}.update("doneToday", true).await()` in Firestore.
5. Firestore checks the security rules (`request.auth.uid == userId`) and saves the change.
6. `observeHabits()` listens with `snapshots()`, gets the new list, maps `HabitDocument` to `Habit` and emits it.
7. `HomeViewModel.uiState` (`combine` + `stateIn`) emits a new `HomeUiState`; `HomeRoute` collects it with `collectAsStateWithLifecycle()` and Compose redraws the card. An analytics event `habit_completed` is logged.

## Project structure

```text
app/src/main/java/com/example/quickhabit/
├── MainActivity.kt                 # single Activity: theme + AppNavHost
├── QuickHabitApplication.kt        # startKoin
├── di/
│   ├── AppModule.kt                # repositories, use cases, ViewModels
│   ├── DatabaseModule.kt           # Room database, DAO, DataStore
│   ├── FirebaseModule.kt           # Auth, Firestore, Analytics, Messaging
│   └── NetworkModule.kt            # OkHttp, Retrofit, QuoteApi
├── domain/
│   ├── model/                      # Habit, Quote
│   ├── repository/                 # HabitRepository, AuthRepository, QuoteRepository,
│   │                               # SettingsRepository, PushTokenRepository
│   ├── analytics/AnalyticsTracker.kt
│   ├── notification/Notifier.kt
│   └── *UseCase.kt                 # Add, Get, GetHabit, Toggle, Rename, Delete, Filter,
│                                   # GetQuotes, RefreshQuotes
├── data/
│   ├── firestore/HabitDocument.kt  # Firestore model (@DocumentId, @ServerTimestamp)
│   ├── remote/                     # QuoteApi (Retrofit), QuoteDto
│   ├── local/                      # QuoteEntity, QuoteDao, AppDatabase, SettingsDataStore
│   ├── mapper/                     # HabitMapper, QuoteMapper
│   ├── repository/                 # *RepositoryImpl
│   ├── push/                       # PushService (FirebaseMessagingService), FcmTokenRepository
│   ├── analytics/                  # FirebaseAnalyticsTracker
│   └── notification/               # NotificationHelper (channels, POST_NOTIFICATIONS check)
└── presentation/
    ├── AppViewModel.kt             # theme from DataStore, start destination
    ├── navigation/                 # Routes, AppNavHost
    ├── auth/  home/  detail/  quotes/  settings/  timer/   # screen + ViewModel + UiState
    ├── components/                 # HabitCard, FilterChipRow, StateViews, HabitNameDialog, ...
    ├── preview/SampleData.kt       # data for @Preview only
    └── theme/                      # Color, Theme, Type (own green Material 3 scheme)
```

## Requirements map

| ID | Requirement | Where |
|---|---|---|
| AR-1 | `presentation/`, `domain/`, `data/`, `di/` packages | project tree above |
| AR-2 | Clean domain (no Android / Room / Retrofit / Firebase) | `domain/` |
| AR-3 | Repository interfaces in domain, implementations in data | `domain/repository/HabitRepository.kt` ↔ `data/repository/HabitRepositoryImpl.kt` |
| AR-4 | Use cases called by ViewModels | `domain/*UseCase.kt`, `presentation/home/HomeViewModel.kt` |
| AR-5 | One ViewModel per screen with one `StateFlow<UiState>` | `presentation/*/*ViewModel.kt` |
| AR-6 | UDF: composables get state and send events | `presentation/home/HomeScreen.kt` (`HomeRoute` / `HomeScreen`) |
| AR-7 | Everything from Koin | `di/*.kt`, `QuickHabitApplication.kt` |
| AR-8 | DTO / entity → domain mappers | `data/mapper/HabitMapper.kt`, `data/mapper/QuoteMapper.kt` |
| AR-9 | Single Activity with NavHost only | `MainActivity.kt`, `presentation/navigation/AppNavHost.kt` |
| AR-10 | Service in the manifest | `data/push/PushService.kt`, `AndroidManifest.xml` |
| FN-2 | Full CRUD | `data/repository/HabitRepositoryImpl.kt` (`add`, `observeHabits`, `setDone`, `rename`, `delete`) |
| FN-3 | 5 screens, route with argument | `presentation/navigation/Routes.kt` (`detail/{habitId}`) |
| FN-4 | Retrofit + JSON (Gson) | `data/remote/QuoteApi.kt`, `di/NetworkModule.kt` |
| FN-5 | Loading / Empty / Error + Retry | `presentation/components/StateViews.kt`, used in Home, Detail, Quotes |
| FN-6 | Room with a `Flow` DAO | `data/local/QuoteDao.kt`, `data/local/AppDatabase.kt` |
| FN-7 | DataStore setting | `data/repository/SettingsRepositoryImpl.kt` (dark theme) |
| FN-8 | API cache in Room, works offline | `data/repository/QuoteRepositoryImpl.kt`, `presentation/quotes/QuotesViewModel.kt` |
| FN-9 | State survives rotation | ViewModels + `rememberSaveable` in dialogs and forms |
| FN-10 | `viewModelScope`, `Dispatchers.IO` | `presentation/*/*ViewModel.kt`, `data/repository/QuoteRepositoryImpl.kt` |
| FN-11 | `stateIn` + `catch` | `presentation/home/HomeViewModel.kt`, `presentation/quotes/QuotesViewModel.kt` |
| FN-12 | Runtime permission (notifications) | `presentation/timer/HabitTimerSection.kt`, `presentation/navigation/AppNavHost.kt` |
| FN-13 | Firebase Auth, session kept | `data/repository/AuthRepositoryImpl.kt`, `presentation/AppViewModel.kt` |
| FN-14 | Firestore under `users/{uid}`, owner-only rules | `data/repository/HabitRepositoryImpl.kt`, rules below |
| UI-2 | `LazyColumn` / `LazyRow` with keys, `Scaffold` + `TopAppBar` | `presentation/home/HomeScreen.kt`, `presentation/quotes/QuotesScreen.kt` |
| UI-3 | Own Material 3 theme | `presentation/theme/` |
| UI-10 | Hoisted state | `HabitNameDialog`, `HomeScreen`, `HabitDetailScreen` |
| CQ-1 | `data class`, `sealed` UI state | `presentation/timer/TimerUiState.kt`, `*UiState` classes |

## Setup

1. Clone: `git clone https://github.com/KabylanbekBagdaulet/QuickHabit.git` and open the folder in Android Studio.
2. **Firebase**:
   - Create a Firebase project and add an Android app with the package `com.example.quickhabit`.
   - Download `google-services.json` and put it into `app/`.
   - Authentication → Sign-in method → enable **Email/Password**.
   - Firestore → create a database in **production mode** and publish these rules:

     ```
     rules_version = '2';
     service cloud.firestore {
       match /databases/{database}/documents {
         match /users/{userId}/{document=**} {
           allow read, write: if request.auth != null && request.auth.uid == userId;
         }
       }
     }
     ```
3. **API key**: not needed. The quotes API (`https://dummyjson.com/quotes`) is public.
4. Let Gradle sync, start an emulator with Google Play (API 24+, API 33+ to see the permission dialog) and press **Run**.

A ready debug APK is attached to [GitHub Releases](https://github.com/KabylanbekBagdaulet/QuickHabit/releases).

## Libraries

| Library | Used for |
|---|---|
| Jetpack Compose, Material 3, Navigation Compose | UI and navigation |
| Lifecycle ViewModel, `collectAsStateWithLifecycle` | MVVM and state |
| Kotlin Coroutines + Flow | async work, live data |
| Koin 4 | dependency injection |
| Retrofit 2 + Gson converter, OkHttp logging | REST API |
| Room 2.8 (KSP) | local database / cache |
| DataStore Preferences | user settings |
| Firebase BoM: Auth, Firestore, Cloud Messaging, Analytics | backend |

## Screenshots

| Screen | Light | Dark |
|---|---|---|
| Home | TODO | ![Home dark](screenshots/final_home_dark.png) |
| Habit Detail | ![Detail light](screenshots/final_detail_light.png) | ![Detail dark](screenshots/final_detail_dark.png) |
| Settings | ![Settings light](screenshots/final_settings_light.png) | ![Settings dark](screenshots/final_settings_dark.png) |
| Motivation | TODO | TODO |

## Demo video

TODO: add a link to the 2-minute demo video.

## AI usage

See [AI_USAGE.md](AI_USAGE.md).
