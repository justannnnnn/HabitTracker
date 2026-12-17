package com.example.habittracker.di

import android.content.Context
import androidx.room.Room
import com.example.habittracker.data.local.HabitDatabase
import com.example.habittracker.data.repository.HabitRepositoryImpl
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.notification.HabitReminderScheduler

class AppContainer(context: Context) {
    private val database = Room.databaseBuilder(
        context,
        HabitDatabase::class.java,
        "habit_tracker.db"
    ).build()

    val habitDao = database.habitDao()
    val habitCompletionDao = database.habitCompletionDao()
    val habitRepository: HabitRepository = HabitRepositoryImpl(
        habitDao = habitDao,
        completionDao = habitCompletionDao
    )
    val reminderScheduler = HabitReminderScheduler(context.applicationContext)
}