package com.example.habittracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.backup.HabitBackupManager
import com.example.habittracker.domain.model.AppSettings
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.domain.repository.SettingsRepository
import com.example.habittracker.notification.HabitReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val habitRepository: HabitRepository,
    private val reminderScheduler: HabitReminderScheduler,
    private val backupManager: HabitBackupManager
) : ViewModel() {
    val settings: StateFlow<AppSettings> =
        settingsRepository.observeSettings()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AppSettings()
            )

    val backupInProgress = MutableStateFlow(false)
    val backupMessage = MutableStateFlow<String?>(null)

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

    fun exportBackup(outputStream: OutputStream) {
        viewModelScope.launch {
            backupInProgress.value = true
            backupMessage.value = null

            try {
                withContext(Dispatchers.IO) {
                    outputStream.use {
                        backupManager.exportBackup(it)
                    }
                }

                backupMessage.value = "Резервная копия успешно создана"
            } catch (exception: Exception) {
                android.util.Log.e(
                    "SettingsViewModel",
                    "Backup export failed",
                    exception
                )
                backupMessage.value = "Не удалось создать резервную копию"
            } finally {
                backupInProgress.value = false
            }
        }
    }

    fun importBackup(inputStream: InputStream) {
        viewModelScope.launch {
            backupInProgress.value = true
            backupMessage.value = null

            try {
                withContext(Dispatchers.IO) {
                    // Сохраняем текущие активные привычки.
                    val oldHabits = habitRepository
                        .observeActiveHabits()
                        .first()

                    // Сначала проверяем файл и восстанавливаем данные.
                    backupManager.importBackup(inputStream)

                    // Только после успешного импорта отменяем старые напоминания.
                    oldHabits.forEach { habit ->
                        reminderScheduler.cancelReminder(habit.id)
                    }

                    // Регистрируем напоминания восстановленных привычек.
                    val restoredHabits = habitRepository
                        .observeActiveHabits()
                        .first()

                    reminderScheduler.rescheduleAllReminders(restoredHabits)
                    reminderScheduler.scheduleDailySummary()
                }

                backupMessage.value = "Данные успешно восстановлены"
            } catch (exception: Exception) {
                android.util.Log.e(
                    "SettingsViewModel",
                    "Backup import failed",
                    exception
                )
                backupMessage.value =
                    "Не удалось восстановить данные. Проверьте файл."
            } finally {
                backupInProgress.value = false
            }
        }
    }

    fun clearBackupMessage() {
        backupMessage.value = null
    }
}