package com.example.habittracker.presentation.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek

@Composable
fun ReminderDebugScreen(
    viewModel: ReminderDebugViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        Text(
            text = "Отладка напоминаний",
            style = MaterialTheme.typography.headlineSmall
        )

        when {
            uiState.isLoading -> {
                Text(
                    text = "Загрузка...",
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            uiState.error != null -> {
                Text(
                    text = uiState.error ?: "Неизвестная ошибка",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            uiState.reminders.isEmpty() -> {
                Text(
                    text = "Привычек пока нет",
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.reminders,
                        key = { it.habitId }
                    ) { reminder ->
                        ReminderDebugCard(reminder)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderDebugCard(
    reminder: ReminderDebugItem
) {
    val days = listOf(
        DayOfWeek.MONDAY to "Пн",
        DayOfWeek.TUESDAY to "Вт",
        DayOfWeek.WEDNESDAY to "Ср",
        DayOfWeek.THURSDAY to "Чт",
        DayOfWeek.FRIDAY to "Пт",
        DayOfWeek.SATURDAY to "Сб",
        DayOfWeek.SUNDAY to "Вс"
    )

    val selectedDays = days.mapIndexedNotNull { index, (day, label) ->
        if ((reminder.daysOfWeekMask and (1 shl index)) != 0) {
            label
        } else {
            null
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = reminder.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text("ID: ${reminder.habitId}")
            Text("Дни: ${selectedDays.joinToString(", ").ifBlank { "Не выбраны" }}")

            Text(
                text = "Время: %02d:%02d".format(
                    reminder.reminderHour,
                    reminder.reminderMinute
                )
            )

            Text(
                text = if (reminder.isArchived) {
                    "Статус: в архиве"
                } else {
                    "Статус: активна"
                }
            )

            Text(
                text = if (reminder.isScheduled) "Будильник создан" else "Будильник не найден",
                color = if (reminder.isScheduled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )

            Text(
                text = "Следующее срабатывание: ${
                    reminder.nextReminder ?: "Не запланировано"
                }"
            )
        }
    }
}
