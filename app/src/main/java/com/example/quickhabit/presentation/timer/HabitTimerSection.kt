package com.example.quickhabit.presentation.timer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quickhabit.R

private const val TIMER_SECONDS = 10

@Composable
fun HabitTimerSection(habitName: String, viewModel: TimerViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var notificationsDenied by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsDenied = !granted
        viewModel.start(habitName, TIMER_SECONDS)
    }

    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(stringResource(R.string.focus_timer), style = MaterialTheme.typography.titleMedium)

        when (val s = state) {
            is TimerUiState.Idle -> Button(modifier = Modifier.fillMaxWidth(), onClick = {
                val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notificationsDenied = false
                    viewModel.start(habitName, TIMER_SECONDS)
                }
            }) { Text(stringResource(R.string.timer_start, TIMER_SECONDS)) }

            is TimerUiState.Running -> {
                Text(stringResource(R.string.timer_left, s.secondsLeft))
                OutlinedButton(onClick = viewModel::cancel) { Text(stringResource(R.string.cancel)) }
            }

            is TimerUiState.Finished -> {
                Text(stringResource(R.string.time_is_up))
                Button(onClick = viewModel::cancel) { Text(stringResource(R.string.ok)) }
            }
        }

        if (notificationsDenied) {
            Text(
                stringResource(R.string.notifications_off),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}