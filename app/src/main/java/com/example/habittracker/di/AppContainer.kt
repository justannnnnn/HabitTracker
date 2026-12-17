package com.example.habittracker.di

import android.content.Context
import androidx.room.Room
import com.example.habittracker.data.backup.HabitBackupManager
import com.example.habittracker.data.local.HabitDatabase
import com.example.habittracker.data.repository.HabitRepositoryImpl
import com.example.habittracker.data.repository.SettingsRepositoryImpl
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.domain.repository.SettingsRepository
import com.example.habittracker.notification.HabitReminderScheduler

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = Room.databaseBuilder(
        appContext,
        HabitDatabase::class.java,
        "habit_tracker.db"
    ).build()

    val habitDao = database.habitDao()
    val habitCompletionDao = database.habitCompletionDao()
    val habitRepository: HabitRepository = HabitRepositoryImpl(
        habitDao = habitDao,
        completionDao = habitCompletionDao
    )
    val settingsRepository: SettingsRepository =
        SettingsRepositoryImpl(appContext)

    val reminderScheduler = HabitReminderScheduler(
        context = appContext,
        settingsRepository = settingsRepository
    )
    val backupManager = HabitBackupManager(
        database = database,
        settingsRepository = settingsRepository
    )
}