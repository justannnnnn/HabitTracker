package com.example.habittracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.AppSettings
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.domain.repository.SettingsRepository
import com.example.habittracker.notification.HabitReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val habitRepository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler
) : ViewModel() {

    val settings: StateFlow<AppSettings> =
        settingsRepository.observeSettings()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AppSettings()
            )

    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            try {
                settingsRepository.saveSettings(settings)

                val habits = habitRepository
                    .observeActiveHabits()
                    .first()

                reminderScheduler.rescheduleAllReminders(habits)
                reminderScheduler.scheduleDailySummary()
            } catch (exception: Exception) {
                android.util.Log.e(
                    "SettingsViewModel",
                    "Failed to update settings and reminders",
                    exception
                )
            }
        }
    }
}
