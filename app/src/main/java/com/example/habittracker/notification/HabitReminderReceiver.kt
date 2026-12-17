package com.example.habittracker.notification

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.habittracker.HabitTrackerApplication
import com.example.habittracker.MainActivity
import com.example.habittracker.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != HabitReminderScheduler.ACTION_REMINDER) {
            return
        }

        val habitId = intent.getLongExtra(
            HabitReminderScheduler.EXTRA_HABIT_ID,
            -1L
        )

        if (habitId == -1L) return

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val application = context.applicationContext
                        as HabitTrackerApplication

                val container = application.container
                val habit = container.habitRepository.getHabitById(habitId)

                // Привычка могла быть удалена или архивирована.
                if (habit == null || habit.isArchived) {
                    return@launch
                }

                // Планируем следующее напоминание.
                container.reminderScheduler.scheduleNextReminder(habit)

                // Если уведомления запрещены, будильник всё равно
                // будет запланирован на следующий раз.
                val notificationManager =
                    NotificationManagerCompat.from(context)

                if (!notificationManager.areNotificationsEnabled()) return@launch

                val completePendingIntent = createCompletePendingIntent(
                    context = context,
                    habitId = habitId
                )
                val snoozePendingIntent = createSnoozePendingIntent(
                    context = context,
                    habitId = habitId
                )
                val contentIntent = Intent(
                    context,
                    MainActivity::class.java
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                    putExtra(
                        MainActivity.EXTRA_OPEN_HABIT_ID,
                        habitId
                    )
                }

                val contentPendingIntent = PendingIntent.getActivity(
                    context,
                    habitId.toInt(),
                    contentIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or
                            PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(
                    context,
                    HabitNotificationHelper.CHANNEL_ID
                )
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(habit.title)
                    .setContentText(habit.description.ifBlank { "Время выполнить привычку!" })
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .addAction(
                        0,
                        "Выполнено",
                        completePendingIntent
                    )
                    .addAction(
                        0,
                        "Отложить на 10 минут",
                        snoozePendingIntent
                    )
                    .setContentIntent(contentPendingIntent)
                    .build()

                showNotification(
                    notificationManager,
                    habitId.toInt(),
                    notification
                )

            } catch (exception: Exception) {
                Log.e(
                    "HabitReminderReceiver",
                    "Не удалось обработать напоминание",
                    exception
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun createCompletePendingIntent(
        context: Context,
        habitId: Long
    ): PendingIntent {
        val intent = Intent(
            context,
            HabitNotificationActionReceiver::class.java
        ).apply {
            action = HabitNotificationActionReceiver.ACTION_COMPLETE
            data = Uri.parse("habit-complete://habit/$habitId")
            putExtra(HabitReminderScheduler.EXTRA_HABIT_ID, habitId)
        }

        return PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createSnoozePendingIntent(
        context: Context,
        habitId: Long
    ): PendingIntent {
        val intent = Intent(
            context,
            HabitNotificationActionReceiver::class.java
        ).apply {
            action = HabitNotificationActionReceiver.ACTION_SNOOZE
            data = Uri.parse("habit-snooze://habit/$habitId")
            putExtra(HabitReminderScheduler.EXTRA_HABIT_ID, habitId)
        }

        return PendingIntent.getBroadcast(
            context,
            habitId.toInt() + 100_000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    private fun showNotification(
        notificationManager: NotificationManagerCompat,
        notificationId: Int,
        notification: android.app.Notification
    ) {
        notificationManager.notify(notificationId, notification)
    }
}
