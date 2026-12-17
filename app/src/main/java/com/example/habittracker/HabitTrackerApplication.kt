package com.example.habittracker

import android.app.Application
import com.example.habittracker.di.AppContainer
import com.example.habittracker.notification.HabitNotificationHelper

class HabitTrackerApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        HabitNotificationHelper.createNotificationChannel(this)
    }
}