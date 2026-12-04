package com.example.quickhabit.presentation.detail

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quickhabit.R
import com.example.quickhabit.domain.DeleteHabitUseCase
import com.example.quickhabit.domain.GetHabitUseCase
import com.example.quickhabit.domain.RenameHabitUseCase
import com.example.quickhabit.domain.ToggleHabitUseCase
import com.example.quickhabit.domain.analytics.AnalyticsTracker
import com.example.quickhabit.domain.model.Habit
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

data class DetailUiState(
    val isLoading: Boolean = true,
    val habit: Habit? = null,
    @StringRes val error: Int? = null,
    // true: привычку удалили, экран нужно закрыть
    val isClosed: Boolean = false
)

// habitId приходит из маршрута detail/{habitId} через параметры Koin
@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModel(
    private val habitId: String,
    getHabit: GetHabitUseCase,
    private val toggleHabit: ToggleHabitUseCase,
    private val renameHabit: RenameHabitUseCase,
    private val deleteHabit: DeleteHabitUseCase,
    private val analytics: AnalyticsTracker
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)
    private val closed = MutableStateFlow(false)

    val uiState: StateFlow<DetailUiState> = reloadTrigger
        .flatMapLatest {
            combine(getHabit(habitId), closed) { habit, isClosed ->
                DetailUiState(isLoading = false, habit = habit, isClosed = isClosed)
            }
                .onStart { emit(DetailUiState(isLoading = true)) }
                .catch { e ->
                    Log.e("DetailViewModel", "habit flow failed", e)
                    emit(DetailUiState(isLoading = false, error = R.string.error_load_habit))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    init {
        analytics.screenView("habit_detail")
    }

    fun onToggleDone(done: Boolean) {
        viewModelScope.launch {
            try {
                toggleHabit(habitId, done)
                if (done) analytics.habitCompleted(habitId)
            } catch (e: Exception) {
                Log.e("DetailViewModel", "toggle failed", e)
            }
        }
    }

    fun onRename(name: String) {
        viewModelScope.launch {
            try {
                renameHabit(habitId, name)
            } catch (e: Exception) {
                Log.e("DetailViewModel", "rename failed", e)
            }
        }
    }

    fun onDelete() {
        // Сначала закрываем экран, чтобы не мигало «Habit not found»
        closed.value = true
        viewModelScope.launch {
            try {
                deleteHabit(habitId)
            } catch (e: Exception) {
                Log.e("DetailViewModel", "delete failed", e)
            }
        }
    }

    fun onRetry() {
        reloadTrigger.value++
    }
}
