package com.example.habittracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.habittracker.HabitTrackerApplication
import com.example.habittracker.MainActivity
import com.example.habittracker.domain.model.Habit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitDailySummaryReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != HabitReminderScheduler.ACTION_DAILY_SUMMARY) {
            return
        }

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val application =
                    context.applicationContext as HabitTrackerApplication

                val container = application.container

                // Сразу планируем следующую сводку.
                container.reminderScheduler.scheduleDailySummary()

                val today = LocalDate.now()

                val habits = container.habitRepository
                    .observeActiveHabits()
                    .first()

                val completions = container.habitRepository
                    .observeAllCompletions()
                    .first()

                val completedHabitIds = completions
                    .filter { it.date == today }
                    .map { it.habitId }
                    .toSet()

                val missedHabits = habits.filter { habit ->
                    isScheduledToday(habit, today) &&
                            habit.id !in completedHabitIds
                }

                if (missedHabits.isEmpty()) {
                    Log.d(TAG, "No missed habits today")
                    return@launch
                }

                val notificationManager =
                    NotificationManagerCompat.from(context)

                if (!notificationManager.areNotificationsEnabled()) {
                    return@launch
                }

                val notification = createNotification(
                    context = context,
                    habits = missedHabits
                )

                notificationManager.notify(
                    HabitReminderScheduler.DAILY_SUMMARY_NOTIFICATION_ID,
                    notification
                )

                Log.d(
                    TAG,
                    "Daily summary sent. Missed habits: ${missedHabits.size}"
                )
            } catch (exception: Exception) {
                Log.e(TAG, "Failed to create daily summary", exception)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun isScheduledToday(
        habit: Habit,
        date: LocalDate
    ): Boolean {
        val dayMask = 1 shl (date.dayOfWeek.value - 1)
        return (habit.daysOfWeekMask and dayMask) != 0
    }

    private fun createNotification(
        context: Context,
        habits: List<Habit>
    ): android.app.Notification {
        val contentIntent = Intent(
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val contentPendingIntent =
            android.app.PendingIntent.getActivity(
                context,
                2_000_001,
                contentIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                        android.app.PendingIntent.FLAG_IMMUTABLE
            )

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle("Сегодня остались невыполненные привычки")

        habits.forEach { habit ->
            inboxStyle.addLine(habit.title)
        }

        return NotificationCompat.Builder(
            context,
            HabitNotificationHelper.SUMMARY_CHANNEL_ID
        )
            .setSmallIcon(com.example.habittracker.R.drawable.ic_launcher_foreground)
            .setContentTitle("Ежедневная сводка")
            .setContentText(
                "Не выполнено привычек: ${habits.size}"
            )
            .setStyle(inboxStyle)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    companion object {
        private const val TAG = "HabitDailySummaryReceiver"
    }
}
