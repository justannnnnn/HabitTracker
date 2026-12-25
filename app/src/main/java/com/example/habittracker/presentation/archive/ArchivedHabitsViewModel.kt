package com.example.habittracker.presentation.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.notification.HabitReminderScheduler
import kotlinx.coroutines.launch

class ArchivedHabitsViewModel(
    private val repository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler
) : ViewModel() {

    val archivedHabits = repository.observeArchivedHabits()

    fun restoreHabit(habit: Habit) {
        viewModelScope.launch {
            repository.setArchived(habit.id, false)

            reminderScheduler.scheduleNextReminder(
                habit.copy(isArchived = false)
            )
        }
    }
}