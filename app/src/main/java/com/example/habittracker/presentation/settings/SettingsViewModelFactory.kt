package com.example.habittracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.habittracker.data.backup.HabitBackupManager
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.domain.repository.SettingsRepository
import com.example.habittracker.notification.HabitReminderScheduler

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository,
    private val habitRepository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler,
    private val backupManager: HabitBackupManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(
                settingsRepository,
                habitRepository,
                reminderScheduler,
                backupManager
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
