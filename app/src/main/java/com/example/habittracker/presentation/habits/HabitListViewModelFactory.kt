package com.example.habittracker.presentation.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.notification.HabitReminderScheduler

class HabitListViewModelFactory(
    private val repository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitListViewModel::class.java)) {
            return HabitListViewModel(
                repository = repository,
                reminderScheduler = reminderScheduler
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}