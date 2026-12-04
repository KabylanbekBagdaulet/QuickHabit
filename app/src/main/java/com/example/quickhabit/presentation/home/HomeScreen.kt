package com.example.quickhabit.presentation.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quickhabit.presentation.components.EmptyState
import com.example.quickhabit.presentation.components.ErrorState
import com.example.quickhabit.presentation.components.FilterChipRow
import com.example.quickhabit.presentation.components.HabitCard
import com.example.quickhabit.presentation.components.HabitNameDialog
import com.example.quickhabit.presentation.components.LoadingState
import com.example.quickhabit.presentation.preview.sampleHabits
import com.example.quickhabit.presentation.theme.QuickHabitTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onHabitClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onQuotesClick: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onFilterSelected = viewModel::onFilterSelected,
        onToggle = viewModel::onToggleHabit,
        onHabitClick = onHabitClick,
        onSettingsClick = onSettingsClick,
        onQuotesClick = onQuotesClick,
        onRetry = viewModel::onRetry,
        onAddHabit = viewModel::onAddHabit
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onFilterSelected: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onHabitClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onQuotesClick: () -> Unit,
    onRetry: () -> Unit,
    onAddHabit: (String) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "QuickHabit",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = onQuotesClick) {
                        Icon(Icons.Default.Star, contentDescription = "Motivation quotes")
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add habit")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            if (showAddDialog) {
                HabitNameDialog(
                    title = "New habit",
                    confirmText = "Add",
                    onDismiss = { showAddDialog = false },
                    onConfirm = { name ->
                        onAddHabit(name)
                        showAddDialog = false
                    }
                )
            }
            when {
                uiState.isLoading -> LoadingState(modifier = Modifier.fillMaxSize())
                uiState.error != null -> ErrorState(
                    message = uiState.error,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
                else -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    FilterChipRow(
                        filters = habitFilters,
                        selected = uiState.selectedFilter,
                        doneCount = uiState.doneCount,
                        totalCount = uiState.totalCount,
                        onSelect = onFilterSelected
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    when {
                        uiState.totalCount == 0 -> EmptyState(
                            title = "No habits yet",
                            subtitle = "Add your first habit",
                            buttonText = "Add habit",
                            onButtonClick = { showAddDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                        uiState.habits.isEmpty() -> EmptyState(
                            title = "No habits here",
                            subtitle = "Try another filter",
                            buttonText = "Show all",
                            onButtonClick = { onFilterSelected("All") },
                            modifier = Modifier.weight(1f)
                        )
                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.habits, key = { it.id }) { habit ->
                                HabitCard(
                                    habit = habit,
                                    onCheckedChange = { isChecked -> onToggle(habit.id, isChecked) },
                                    onClick = { onHabitClick(habit.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---- Previews ----

@Composable
private fun HomePreviewHost(uiState: HomeUiState) {
    QuickHabitTheme {
        HomeScreen(
            uiState = uiState,
            onFilterSelected = {},
            onToggle = { _, _ -> },
            onHabitClick = {},
            onSettingsClick = {},
            onQuotesClick = {},
            onRetry = {},
            onAddHabit = {}
        )
    }
}

private val previewState = HomeUiState(
    habits = sampleHabits,
    doneCount = sampleHabits.count { it.doneToday },
    totalCount = sampleHabits.size
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeContentPreview() = HomePreviewHost(previewState)

@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeContentDarkPreview() = HomePreviewHost(previewState)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeLoadingPreview() = HomePreviewHost(HomeUiState(isLoading = true))

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeErrorPreview() = HomePreviewHost(HomeUiState(error = "Could not load habits"))
