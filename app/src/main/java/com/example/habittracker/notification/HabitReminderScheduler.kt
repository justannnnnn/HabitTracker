package com.example.habittracker.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.usecase.calculateNextReminder
import java.time.LocalDateTime
import java.time.ZoneId

class HabitReminderScheduler(
    private val context: Context
) {
    private val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleNextReminder(habit: Habit) {
        cancelReminder(habit.id)

        if (habit.isArchived || habit.daysOfWeekMask == 0) {
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            Log.e(
                TAG,
                "Exact alarm permission is not granted. Habit ID: ${habit.id}"
            )
            return
        }

        val now = LocalDateTime.now()

        val nextReminder = calculateNextReminder(
            habit = habit,
            now = now
        ) ?: return

        val triggerAtMillis = nextReminder
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val pendingIntent = createPendingIntent(habit.id) ?: return

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )

            Log.d(
                TAG,
                "Exact alarm scheduled for habit ${habit.id} at $nextReminder"
            )
        } catch (exception: SecurityException) {
            Log.e(TAG, "Failed to schedule exact alarm", exception)
        }
    }

    fun cancelReminder(habitId: Long) {
        val pendingIntent = createPendingIntent(habitId) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun hasScheduledReminder(habitId: Long): Boolean {
        return createPendingIntent(
            habitId = habitId,
            flags = PendingIntent.FLAG_NO_CREATE or
                    PendingIntent.FLAG_IMMUTABLE
        ) != null
    }

    @SuppressLint("ScheduleExactAlarm")
    fun snoozeReminder(habitId: Long) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            Log.e(TAG, "Exact alarm permission is not granted")
            return
        }

        val triggerAtMillis = System.currentTimeMillis() + 10 * 60 * 1000L

        val pendingIntent = createPendingIntent(habitId) ?: return

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )

            Log.d(TAG, "Reminder snoozed for habit $habitId")
        } catch (exception: SecurityException) {
            Log.e(TAG, "Failed to snooze reminder", exception)
        }
    }

    private fun createPendingIntent(
        habitId: Long,
        flags: Int = PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
    ): PendingIntent? {
        val intent = Intent(context, HabitReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            data = Uri.parse("habit-reminder://habit/$habitId")
            putExtra(EXTRA_HABIT_ID, habitId)
        }

        return PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            intent,
            flags
        )
    }

    companion object {
        const val ACTION_REMINDER =
            "com.example.habittracker.ACTION_REMINDER"
        const val EXTRA_HABIT_ID = "extra_habit_id"

        private const val TAG = "HabitReminderScheduler"
    }
}

