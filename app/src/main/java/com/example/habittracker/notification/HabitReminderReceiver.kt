package com.example.habittracker.notification

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.habittracker.R

class HabitReminderReceiver : BroadcastReceiver() {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != HabitReminderScheduler.ACTION_REMINDER) {
            return
        }

        val habitId = intent.getLongExtra(
            HabitReminderScheduler.EXTRA_HABIT_ID,
            -1L
        )

        if (habitId == -1L) return

        val notification = NotificationCompat.Builder(
            context,
            HabitNotificationHelper.CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Время для привычки!")
            .setContentText("Не забудь выполнить запланированную привычку")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(habitId.toInt(), notification)
    }
}
