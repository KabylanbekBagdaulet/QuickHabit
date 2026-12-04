package com.example.quickhabit.presentation.home

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quickhabit.R
import com.example.quickhabit.domain.AddHabitUseCase
import com.example.quickhabit.domain.FilterHabitsUseCase
import com.example.quickhabit.domain.GetHabitsUseCase
import com.example.quickhabit.domain.ToggleHabitUseCase
import com.example.quickhabit.domain.analytics.AnalyticsTracker
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    getHabits: GetHabitsUseCase,
    private val toggleHabit: ToggleHabitUseCase,
    private val filterHabits: FilterHabitsUseCase,
    private val addHabit: AddHabitUseCase,
    private val analytics: AnalyticsTracker
) : ViewModel() {

    private val selectedFilter = MutableStateFlow("All")
    private val reloadTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = reloadTrigger
        .flatMapLatest {
            combine(getHabits(), selectedFilter) { all, filter ->
                HomeUiState(
                    habits = filterHabits(all, filter),
                    selectedFilter = filter,
                    doneCount = all.count { it.doneToday },
                    totalCount = all.size,
                    isLoading = false
                )
            }
                .onStart { emit(HomeUiState(isLoading = true)) }
                .catch { e ->
                    Log.e("HomeViewModel", "habits flow failed", e)
                    emit(HomeUiState(isLoading = false, error = e.toUserMessage()))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(isLoading = true))

    init {
        analytics.screenView("home")
    }

    fun onFilterSelected(filter: String) {
        selectedFilter.value = filter
    }

    fun onToggleHabit(id: String, done: Boolean) {
        viewModelScope.launch {
            try {
                toggleHabit(id, done)
                if (done) analytics.habitCompleted(id)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "toggle failed", e)
            }
        }
    }

    fun onAddHabit(name: String) {
        viewModelScope.launch {
            try {
                addHabit(name)
                if (name.isNotBlank()) analytics.habitCreated(name.trim().length)
            } catch (e: Exception) {
                Log.e("HomeViewModel", "add failed", e)
            }
        }
    }

    fun onRetry() {
        reloadTrigger.value++
    }
}

@StringRes
private fun Throwable.toUserMessage(): Int = when ((this as? FirebaseFirestoreException)?.code) {
    FirebaseFirestoreException.Code.UNAVAILABLE -> R.string.error_no_connection
    FirebaseFirestoreException.Code.PERMISSION_DENIED -> R.string.error_no_access
    else -> R.string.error_load_habits
}
