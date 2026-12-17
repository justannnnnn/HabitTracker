package com.example.habittracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.habittracker.HabitTrackerApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitNotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(
            HabitReminderScheduler.EXTRA_HABIT_ID,
            -1L
        )

        if (habitId == -1L) return

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_COMPLETE -> {
                        val application =
                            context.applicationContext as HabitTrackerApplication

                        application.container.habitRepository.setCompleted(
                            habitId = habitId,
                            date = java.time.LocalDate.now(),
                            isCompleted = true
                        )

                        Log.d(TAG, "Habit $habitId marked as completed")
                    }

                    ACTION_SNOOZE -> {
                        val application =
                            context.applicationContext as HabitTrackerApplication

                        application.container.reminderScheduler
                            .snoozeReminder(habitId)

                        Log.d(TAG, "Habit $habitId snoozed for 10 minutes")
                    }
                }
                NotificationManagerCompat.from(context).cancel(habitId.toInt())
            } catch (exception: Exception) {
                Log.e(TAG, "Failed to process notification action", exception)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_COMPLETE = "com.example.habittracker.ACTION_COMPLETE"
        const val ACTION_SNOOZE = "com.example.habittracker.ACTION_SNOOZE"
        private const val TAG = "HabitNotificationAction"
    }
}

