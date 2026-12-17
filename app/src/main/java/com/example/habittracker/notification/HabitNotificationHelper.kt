package com.example.habittracker.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object HabitNotificationHelper {

    const val CHANNEL_ID = "habit_reminders"
    const val SUMMARY_CHANNEL_ID = "habit_daily_summary"

    private const val CHANNEL_NAME = "Напоминания о привычках"
    private const val CHANNEL_DESCRIPTION =
        "Уведомления о запланированных привычках"

    private const val SUMMARY_CHANNEL_NAME = "Ежедневная сводка"
    private const val SUMMARY_CHANNEL_DESCRIPTION =
        "Список невыполненных привычек за день"

    fun createNotificationChannel(context: Context) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        val reminderChannel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
        }

        val summaryChannel = NotificationChannel(
            SUMMARY_CHANNEL_ID,
            SUMMARY_CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = SUMMARY_CHANNEL_DESCRIPTION
        }

        notificationManager.createNotificationChannel(reminderChannel)
        notificationManager.createNotificationChannel(summaryChannel)
    }
}