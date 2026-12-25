package com.example.habittracker.presentation.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.model.calculateStreak
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.notification.HabitReminderScheduler
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class HabitListViewModel(
    private val repository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler
) : ViewModel() {
    private val _uiState = MutableStateFlow(HabitListUiState())
    val uiState: StateFlow<HabitListUiState> = _uiState.asStateFlow()

    init { observeHabits() }

    private fun observeHabits() {
        viewModelScope.launch {
            combine(
                repository.observeActiveHabits(),
                repository.observeAllCompletions()
            ) { habits, completions ->

                val today = LocalDate.now()

                val completedHabitIds = completions
                    .filter { it.date == today }
                    .map { it.habitId }
                    .toSet()

                val completionDates = completions
                    .groupBy { it.habitId }
                    .mapValues { (_, items) ->
                        items.map { it.date }.toSet()
                    }

                val streaks = habits.associate { habit ->
                    habit.id to calculateStreak(
                        daysOfWeekMask = habit.daysOfWeekMask,
                        completedDates = completionDates[habit.id].orEmpty(),
                        today = today
                    )
                }

                HabitListUiState(
                    habits = habits,
                    completedHabitIds = completedHabitIds,
                    streaks = streaks,
                    isLoading = false
                )
            }
                .onStart {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Не удалось загрузить привычки"
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }


    fun addHabit(
        title: String,
        description: String,
        reminderHour: Int,
        reminderMinute: Int,
        daysOfWeekMask: Int
    ) {
        if (title.isBlank() || daysOfWeekMask == 0) return
        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()

                val habit = Habit(
                    id = 0,
                    title = title.trim(),
                    description = description.trim(),
                    reminderHour = reminderHour,
                    reminderMinute = reminderMinute,
                    daysOfWeekMask = daysOfWeekMask,
                    isArchived = false,
                    createdAt = now,
                    updatedAt = now
                )

                val newHabitId = repository.addHabit(habit)
                reminderScheduler.scheduleNextReminder(
                    habit.copy(id = newHabitId)
                )

            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = exception.message ?: "Не удалось сохранить привычку"
                )
            }
        }
    }


    fun toggleCompletion(habitId: Long) {
        viewModelScope.launch {
            try {
                val today = LocalDate.now()
                val isCompleted = habitId in _uiState.value.completedHabitIds
                val newIsCompleted = !isCompleted

                repository.setCompleted(
                    habitId = habitId,
                    date = today,
                    isCompleted = newIsCompleted
                )

                val habit = repository.getHabitById(habitId)

                if (habit != null) {
                    reminderScheduler.scheduleNextReminder(
                        habit = habit,
                        skipToday = newIsCompleted
                    )
                }

            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = exception.message ?: "Не удалось изменить выполнение"
                )
            }
        }
    }
}