package com.example.habittracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.domain.repository.SettingsRepository
import com.example.habittracker.notification.HabitReminderScheduler

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val habitRepository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(
                settingsRepository,
                habitRepository,
                reminderScheduler
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
