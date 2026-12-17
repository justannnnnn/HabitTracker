package com.example.habittracker.presentation.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.domain.usecase.calculateNextReminder
import com.example.habittracker.notification.HabitReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ReminderDebugViewModel(
    repository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler
) : ViewModel() {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    val uiState = combine(
        repository.observeActiveHabits(),
        repository.observeArchivedHabits()
    ) { activeHabits, archivedHabits ->

        val now = LocalDateTime.now()

        val items = (activeHabits + archivedHabits).map { habit ->
            val nextReminder = if (habit.isArchived) {
                null
            } else {
                calculateNextReminder(habit, now)
            }

            ReminderDebugItem(
                habitId = habit.id,
                title = habit.title,
                daysOfWeekMask = habit.daysOfWeekMask,
                reminderHour = habit.reminderHour,
                reminderMinute = habit.reminderMinute,
                isArchived = habit.isArchived,
                nextReminder = nextReminder?.format(dateFormatter),
                isScheduled = !habit.isArchived &&
                        reminderScheduler.hasScheduledReminder(habit.id)
            )
        }

        ReminderDebugUiState(
            reminders = items,
            isLoading = false
        )
    }
        .catch { exception ->
            emit(
                ReminderDebugUiState(
                    isLoading = false,
                    error = exception.message
                        ?: "Не удалось загрузить напоминания"
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReminderDebugUiState()
        )
}