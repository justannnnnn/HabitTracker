package com.example.habittracker.presentation.habits

import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.util.TableInfo
import com.example.habittracker.HabitTrackerApplication
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.repository.HabitRepository

private val weekDays = listOf(
    "Пн" to 1,
    "Вт" to 2,
    "Ср" to 3,
    "Чт" to 4,
    "Пт" to 5,
    "Сб" to 6,
    "Вс" to 7
)

@Composable
fun HabitListScreen(
    repository: HabitRepository,
    onHabitClick: (Long) -> Unit,
    onArchiveClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onReminderDebugClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: HabitListViewModel = viewModel(
        factory = HabitListViewModelFactory(
            repository = repository,
            reminderScheduler = (context.applicationContext as HabitTrackerApplication)
                .container.reminderScheduler
        )
    )

    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить привычку"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Мои привычки",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onStatisticsClick
                    ) {
                        Text("Статистика")
                    }

                    OutlinedButton(
                        onClick = onArchiveClick
                    ) {
                        Text("Архив")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onReminderDebugClick
                ) {
                    Text("Отладка")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Настройки")
                }
            }

            Spacer(modifier = Modifier.size(16.dp))

            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                uiState.error != null -> {
                    Text(
                        text = uiState.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                uiState.habits.isEmpty() -> {
                    Text(
                        text = "Пока нет привычек. Добавь свою первую!",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = uiState.habits,
                            key = { it.id }
                        ) { habit ->
                            HabitCard(
                                habit = habit,
                                isCompleted = habit.id in uiState.completedHabitIds,
                                streak = uiState.streaks[habit.id] ?: 0,
                                onToggleCompletion = { viewModel.toggleCompletion(habit.id) },
                                onClick = { onHabitClick(habit.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddHabitDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, description, hour, minute, daysMask ->
                viewModel.addHabit(
                    title = title,
                    description = description,
                    reminderHour = hour,
                    reminderMinute = minute,
                    daysOfWeekMask = daysMask
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun HabitCard(
    habit: Habit,
    isCompleted: Boolean,
    streak: Int,
    onToggleCompletion: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.titleLarge
            )

            if (habit.description.isNotBlank()) {
                Spacer(modifier = Modifier.size(4.dp))

                Text(
                    text = habit.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = "Напоминание: ${
                    "%02d:%02d".format(
                        habit.reminderHour,
                        habit.reminderMinute
                    )
                }"
            )

            Text(
                text = "Дни: ${formatDays(habit.daysOfWeekMask)}"
            )

            Text(
                text = "Серия: $streak ${if (streak == 1) "день" else "дней"}"
            )

            Spacer(modifier = Modifier.size(8.dp))

            Button(
                onClick = onToggleCompletion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isCompleted) "Отменить выполнение" else "Выполнено"
                )
            }
        }
    }
}

@Composable
private fun AddHabitDialog(
    onDismiss: () -> Unit,
    onAdd: (
        String,
        String,
        Int,
        Int,
        Int
    ) -> Unit
) {
    val context = LocalContext.current

    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    var reminderHour by rememberSaveable { mutableIntStateOf(9) }
    var reminderMinute by rememberSaveable { mutableIntStateOf(0) }

    var daysMask by rememberSaveable { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Новая привычка")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Дни недели",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weekDays.take(4).forEach { (label, day) ->
                        DayChip(
                            label = label,
                            day = day,
                            daysMask = daysMask,
                            onDaysMaskChange = { daysMask = it }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weekDays.drop(4).forEach { (label, day) ->
                        DayChip(
                            label = label,
                            day = day,
                            daysMask = daysMask,
                            onDaysMaskChange = { daysMask = it }
                        )
                    }
                }

                Text(
                    text = "Время напоминания",
                    style = MaterialTheme.typography.titleSmall
                )

                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                reminderHour = hour
                                reminderMinute = minute
                            },
                            reminderHour,
                            reminderMinute,
                            true
                        ).show()
                    }
                ) {
                    Text(
                        text = "%02d:%02d".format(
                            reminderHour,
                            reminderMinute
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        title,
                        description,
                        reminderHour,
                        reminderMinute,
                        daysMask
                    )
                },
                enabled = title.isNotBlank() && daysMask != 0
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun DayChip(
    label: String,
    day: Int,
    daysMask: Int,
    onDaysMaskChange: (Int) -> Unit
) {
    val bit = 1 shl (day - 1)
    val selected = daysMask and bit != 0

    FilterChip(
        selected = selected,
        onClick = {
            onDaysMaskChange(
                if (selected) {
                    daysMask and bit.inv()
                } else {
                    daysMask or bit
                }
            )
        },
        label = { Text(label) }
    )
}

private fun formatDays(mask: Int): String {
    return weekDays
        .filter { (_, day) -> mask and (1 shl (day - 1)) != 0 }
        .joinToString(", ") { it.first }
}