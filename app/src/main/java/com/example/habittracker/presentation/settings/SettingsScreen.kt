package com.example.habittracker.presentation.settings

import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.di.AppContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appContainer: AppContainer,
    onBack: () -> Unit
) {
    val viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(
            settingsRepository = appContainer.settingsRepository,
            habitRepository = appContainer.habitRepository,
            reminderScheduler = appContainer.reminderScheduler
        )
    )

    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(top = 32.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Тихие часы",
                style = MaterialTheme.typography.titleLarge
            )

            SettingSwitch(
                title = "Включить тихие часы",
                description = "Не отправлять обычные напоминания в выбранный период",
                checked = settings.quietHoursEnabled,
                onCheckedChange = {
                    viewModel.updateSettings(
                        settings.copy(quietHoursEnabled = it)
                    )
                }
            )

            if (settings.quietHoursEnabled) {
                TimeSetting(
                    title = "Начало",
                    minutes = settings.quietHoursStart,
                    onClick = {
                        showTimePicker(
                            context = context,
                            minutes = settings.quietHoursStart
                        ) { minutes ->
                            viewModel.updateSettings(
                                settings.copy(quietHoursStart = minutes)
                            )
                        }
                    }
                )

                TimeSetting(
                    title = "Окончание",
                    minutes = settings.quietHoursEnd,
                    onClick = {
                        showTimePicker(
                            context = context,
                            minutes = settings.quietHoursEnd
                        ) { minutes ->
                            viewModel.updateSettings(
                                settings.copy(quietHoursEnd = minutes)
                            )
                        }
                    }
                )
            }

            HorizontalDivider()

            Text(
                text = "Ежедневная сводка",
                style = MaterialTheme.typography.titleLarge
            )

            SettingSwitch(
                title = "Включить сводку",
                description = "Получать список невыполненных привычек за день",
                checked = settings.dailySummaryEnabled,
                onCheckedChange = {
                    viewModel.updateSettings(
                        settings.copy(dailySummaryEnabled = it)
                    )
                }
            )

            if (settings.dailySummaryEnabled) {
                TimeSetting(
                    title = "Время сводки",
                    minutes = settings.dailySummaryTime,
                    onClick = {
                        showTimePicker(
                            context = context,
                            minutes = settings.dailySummaryTime
                        ) { minutes ->
                            viewModel.updateSettings(
                                settings.copy(dailySummaryTime = minutes)
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun TimeSetting(
    title: String,
    minutes: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title)
        Text(
            text = formatTime(minutes),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

private fun formatTime(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60

    return "%02d:%02d".format(hours, remainingMinutes)
}

private fun showTimePicker(
    context: android.content.Context,
    minutes: Int,
    onTimeSelected: (Int) -> Unit
) {
    TimePickerDialog(
        context,
        { _, hour, minute ->
            onTimeSelected(hour * 60 + minute)
        },
        minutes / 60,
        minutes % 60,
        true
    ).show()
}
