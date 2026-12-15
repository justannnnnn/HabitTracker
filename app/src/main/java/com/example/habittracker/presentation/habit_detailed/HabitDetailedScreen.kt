package com.example.habittracker.presentation.habit_detailed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private val weekDays = listOf(
    "Пн" to 1,
    "Вт" to 2,
    "Ср" to 3,
    "Чт" to 4,
    "Пт" to 5,
    "Сб" to 6,
    "Вс" to 7
)

private data class HabitPeriodStats(
    val completed: Int,
    val planned: Int
) {
    val percentage: Int
        get() = if (planned == 0) 0 else completed * 100 / planned
}

private fun calculatePeriodStats(
    habit: Habit,
    completedDates: Set<LocalDate>,
    startDate: LocalDate,
    endDate: LocalDate,
    today: LocalDate
): HabitPeriodStats {
    val createdDate = Instant.ofEpochMilli(habit.createdAt)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    val actualStart = maxOf(startDate, createdDate)
    val actualEnd = minOf(endDate, today)

    var planned = 0
    var completed = 0

    var date = actualStart

    while (!date.isAfter(actualEnd)) {
        val dayMask = 1 shl (date.dayOfWeek.value - 1)

        if ((habit.daysOfWeekMask and dayMask) != 0) {
            planned++
            if (date in completedDates) {
                completed++
            }
        }

        date = date.plusDays(1)
    }

    return HabitPeriodStats(
        completed = completed,
        planned = planned
    )
}

@Composable
fun HabitDetailScreen(
    habitId: Long,
    repository: HabitRepository,
    onBack: () -> Unit
) {
    var refreshKey by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    val result by produceState<Result<Habit?>?>(
        initialValue = null,
        habitId,
        repository,
        refreshKey
    ) {
        value = runCatching { repository.getHabitById(habitId) }
    }

    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    val completions by repository
        .observeCompletions(habitId)
        .collectAsState(initial = emptyList())
    val completedDates = remember(completions) {
        completions.map { it.date }.toSet()
    }
    var isEditing by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 32.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack) {
            Text("Назад")
        }

        when {
            result == null -> {
                CircularProgressIndicator()
            }

            result?.isFailure == true -> {
                Text(
                    text = "Не удалось загрузить привычку",
                    color = MaterialTheme.colorScheme.error
                )
            }

            result?.getOrNull() == null -> {
                Text("Привычка не найдена")
            }

            else -> {
                val habit = result!!.getOrNull()!!

                if (isEditing) {
                    EditHabitDialog(
                        habit = habit,
                        onDismiss = {
                            isEditing = false
                        },
                        onSave = { title, description, hour, minute, daysMask ->
                            coroutineScope.launch {
                                repository.updateHabit(
                                    habit.copy(
                                        title = title,
                                        description = description,
                                        reminderHour = hour,
                                        reminderMinute = minute,
                                        daysOfWeekMask = daysMask,
                                        updatedAt = System.currentTimeMillis()
                                    )
                                )

                                isEditing = false
                                refreshKey++
                            }
                        }
                    )
                }

                if (showArchiveDialog) {
                    AlertDialog(
                        onDismissRequest = {
                            showArchiveDialog = false
                        },
                        title = {
                            Text("Архивировать привычку?")
                        },
                        text = {
                            Text(
                                "Привычка будет перемещена в архив. " +
                                        "История выполнения сохранится."
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    coroutineScope.launch {
                                        repository.setArchived(
                                            habitId = habit.id,
                                            isArchived = true
                                        )
                                        showArchiveDialog = false
                                        onBack()
                                    }
                                }
                            ) {
                                Text("В архив")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showArchiveDialog = false
                                }
                            ) {
                                Text("Отмена")
                            }
                        }
                    )
                }

                OutlinedButton(
                    onClick = { isEditing = true }
                ) {
                    Text("Редактировать")
                }

                OutlinedButton(
                    onClick = { showArchiveDialog = true }
                ) {
                    Text("В архив")
                }

                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.headlineMedium
                )

                if (habit.description.isNotBlank()) {
                    Text(
                        text = habit.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Расписание",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = formatDays(habit.daysOfWeekMask)
                )

                Text(
                    text = "Время напоминания: ${
                        "%02d:%02d".format(
                            habit.reminderHour,
                            habit.reminderMinute
                        )
                    }"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Статистика",
                    style = MaterialTheme.typography.titleLarge
                )


                val today = LocalDate.now()

                val weekStart = today.with(DayOfWeek.MONDAY)
                val monthStart = today.withDayOfMonth(1)

                val weekStats = calculatePeriodStats(
                    habit = habit,
                    completedDates = completedDates,
                    startDate = weekStart,
                    endDate = today,
                    today = today
                )

                val monthStats = calculatePeriodStats(
                    habit = habit,
                    completedDates = completedDates,
                    startDate = monthStart,
                    endDate = today,
                    today = today
                )

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "За неделю",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "${weekStats.completed} из ${weekStats.planned} выполнено",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            text = "${weekStats.percentage}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        HorizontalDivider()

                        Text(
                            text = "За месяц",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "${monthStats.completed} из ${monthStats.planned} выполнено",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            text = "${monthStats.percentage}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = "История выполнения",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            selectedMonth = selectedMonth.minusMonths(1)
                        }
                    ) {
                        Text("<")
                    }

                    Text(
                        text = selectedMonth.month
                            .getDisplayName(
                                java.time.format.TextStyle.FULL,
                                java.util.Locale("ru")
                            )
                            .replaceFirstChar { it.uppercase() } + " ${selectedMonth.year}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Button(
                        onClick = {
                            if (selectedMonth < YearMonth.now()) {
                                selectedMonth = selectedMonth.plusMonths(1)
                            }
                        },
                        enabled = selectedMonth < YearMonth.now()
                    ) {
                        Text(">")
                    }
                }

                val firstDay = selectedMonth.atDay(1)
                val daysInMonth = selectedMonth.lengthOfMonth()

                val offset = firstDay.dayOfWeek.value - 1
                val totalCells = ((offset + daysInMonth + 6) / 7) * 7

                val calendarDays = (0 until totalCells).map { index ->
                    val dayNumber = index - offset + 1

                    if (dayNumber in 1..daysInMonth) {
                        selectedMonth.atDay(dayNumber)
                    } else {
                        null
                    }
                }

                val weekDayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDayNames.forEach { day ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                calendarDays.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { date ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(3.dp)
                                    .size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (date != null) {
                                    val isCompleted = date in completedDates
                                    val isScheduled =
                                        (habit.daysOfWeekMask and (1 shl (date.dayOfWeek.value - 1))) != 0
                                    val isToday = date == LocalDate.now()

                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(
                                                color = when {
                                                    isCompleted -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.secondaryContainer
                                                    isScheduled -> MaterialTheme.colorScheme.surfaceVariant
                                                    else -> MaterialTheme.colorScheme.surface
                                                },
                                                shape = androidx.compose.foundation.shape.CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = date.dayOfMonth.toString(),
                                            color = if (isCompleted) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            fontSize = 14.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDays(mask: Int): String {
    return weekDays
        .filter { (_, day) -> mask and (1 shl (day - 1)) != 0 }
        .joinToString(", ") { it.first }
}