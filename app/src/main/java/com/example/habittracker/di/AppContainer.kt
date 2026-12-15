package com.example.habittracker.di

import android.content.Context
import androidx.room.Room
import com.example.habittracker.data.local.HabitDatabase

class AppContainer(context: Context) {
    private val database = Room.databaseBuilder(
        context,
        HabitDatabase::class.java,
        "habit_tracker.db"
    ).build()

    val habitDao = database.habitDao()
    val habitCompletionDao = database.habitCompletionDao()
}