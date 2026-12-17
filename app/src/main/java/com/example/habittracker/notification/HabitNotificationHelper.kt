package com.example.habittracker.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object HabitNotificationHelper {
    const val CHANNEL_ID = "habit_reminders"
    private const val CHANNEL_NAME = "Напоминания о привычках"
    private const val CHANNEL_DESCRIPTION =
        "Уведомления о запланированных привычках"

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        notificationManager.createNotificationChannel(channel)
    }
}
