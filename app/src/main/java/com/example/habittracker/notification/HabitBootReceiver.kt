package com.example.habittracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.habittracker.HabitTrackerApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HabitBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val supportedActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )

        if (intent.action !in supportedActions) return

        Log.d(TAG, "Received system event: ${intent.action}")

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val application = context.applicationContext as HabitTrackerApplication
                val container = application.container
                val habits = container.habitRepository
                    .observeActiveHabits()
                    .first()

                container.reminderScheduler.rescheduleAllReminders(habits)
                container.reminderScheduler.scheduleDailySummary()

                Log.d(
                    TAG,
                    "Restored reminders for ${habits.size} habits and daily summary"
                )
            } catch (exception: Exception) {
                Log.e(TAG, "Failed to restore reminders", exception)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "HabitBootReceiver"
    }
}