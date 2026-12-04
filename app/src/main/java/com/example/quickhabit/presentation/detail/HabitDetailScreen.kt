package com.example.quickhabit.presentation.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quickhabit.R
import com.example.quickhabit.domain.model.Habit
import com.example.quickhabit.presentation.components.EmptyState
import com.example.quickhabit.presentation.components.ErrorState
import com.example.quickhabit.presentation.components.HabitAvatar
import com.example.quickhabit.presentation.components.HabitNameDialog
import com.example.quickhabit.presentation.components.InfoCard
import com.example.quickhabit.presentation.components.LoadingState
import com.example.quickhabit.presentation.components.StreakPill
import com.example.quickhabit.presentation.timer.HabitTimerSection
import com.example.quickhabit.presentation.timer.TimerViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun HabitDetailRoute(
    habitId: String,
    onBack: () -> Unit,
    viewModel: DetailViewModel = koinViewModel(parameters = { parametersOf(habitId) }),
    timerViewModel: TimerViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Привычку удалили: возвращаемся назад
    LaunchedEffect(uiState.isClosed) { if (uiState.isClosed) onBack() }

    HabitDetailScreen(
        uiState = uiState,
        onToggleDone = viewModel::onToggleDone,
        onRename = viewModel::onRename,
        onDelete = viewModel::onDelete,
        onRetry = viewModel::onRetry,
        onBack = onBack,
        timerContent = { habit -> HabitTimerSection(habitName = habit.name, viewModel = timerViewModel) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    uiState: DetailUiState,
    onToggleDone: (Boolean) -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    timerContent: @Composable (Habit) -> Unit = {}
) {
    val habit = uiState.habit
    var showRenameDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = habit?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (habit != null) {
                        IconButton(onClick = { showRenameDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.rename_habit))
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when {
            uiState.isLoading || uiState.isClosed -> LoadingState(modifier = contentModifier)
            uiState.error != null -> ErrorState(message = stringResource(uiState.error), onRetry = onRetry, modifier = contentModifier)
            habit == null -> EmptyState(
                title = stringResource(R.string.habit_not_found),
                subtitle = stringResource(R.string.habit_removed),
                buttonText = stringResource(R.string.back),
                onButtonClick = onBack,
                modifier = contentModifier
            )
            else -> Column(
                modifier = contentModifier
                    // Прокрутка: в альбомной ориентации ничего не обрезается
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HabitAvatar(name = habit.name, size = 96.dp, textStyle = MaterialTheme.typography.displaySmall)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                StreakPill(days = habit.streak)
                Spacer(modifier = Modifier.height(24.dp))
                InfoCard(icon = Icons.Default.Notifications, label = stringResource(R.string.reminder), value = habit.reminderTime)
                Spacer(modifier = Modifier.height(8.dp))
                InfoCard(icon = Icons.Default.Info, label = stringResource(R.string.about), value = habit.description)
                Spacer(modifier = Modifier.height(16.dp))
                timerContent(habit)
                Button(
                    onClick = { onToggleDone(!habit.doneToday) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text(
                        text = stringResource(if (habit.doneToday) R.string.done_for_today else R.string.mark_as_done),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.delete_habit))
                }
            }
        }
    }

    if (showRenameDialog && habit != null) {
        HabitNameDialog(
            title = stringResource(R.string.rename_habit),
            confirmText = stringResource(R.string.save),
            initialName = habit.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = { name ->
                onRename(name)
                showRenameDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_habit_question)) },
            text = { Text(stringResource(R.string.cannot_undo)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
