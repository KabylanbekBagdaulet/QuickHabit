package com.example.quickhabit.presentation.home

import androidx.annotation.StringRes
import com.example.quickhabit.domain.model.Habit

val habitFilters = listOf("All", "Done", "Not done")

data class HomeUiState(
    val habits: List<Habit> = emptyList(),
    val selectedFilter: String = "All",
    val doneCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = false,
    @StringRes val error: Int? = null
)
