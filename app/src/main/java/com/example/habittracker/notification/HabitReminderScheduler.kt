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
import java.time.LocalDateTime
import java.time.LocalTime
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
        val today = now.toLocalDate()

        val reminderTime = LocalTime.of(
            habit.reminderHour,
            habit.reminderMinute
        )

        val nextDate = (0L..7L)
            .asSequence()
            .map { today.plusDays(it) }
            .firstOrNull { date ->
                val dayMask = 1 shl (date.dayOfWeek.value - 1)
                val isScheduled = (habit.daysOfWeekMask and dayMask) != 0

                isScheduled &&
                        LocalDateTime.of(date, reminderTime).isAfter(now)
            } ?: return

        val triggerAtMillis = nextDate
            .atTime(reminderTime)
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
                "Exact alarm scheduled for habit ${habit.id} at $nextDate $reminderTime"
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

    private fun createPendingIntent(
        habitId: Long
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
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_REMINDER =
            "com.example.habittracker.ACTION_REMINDER"
        const val EXTRA_HABIT_ID = "extra_habit_id"

        private const val TAG = "HabitReminderScheduler"
    }
}

