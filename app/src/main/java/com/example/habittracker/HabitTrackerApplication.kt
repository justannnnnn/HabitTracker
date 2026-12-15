package com.example.habittracker

import android.app.Application
import com.example.habittracker.di.AppContainer

class HabitTrackerApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(context = applicationContext)
    }
}