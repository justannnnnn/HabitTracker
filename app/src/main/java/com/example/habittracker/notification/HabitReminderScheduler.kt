
package com.example.habittracker.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.habittracker.domain.model.Habit
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import androidx.core.net.toUri

class HabitReminderScheduler(
    private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleNextReminder(habit: Habit) {
        cancelReminder(habit.id)
        if (habit.isArchived || habit.daysOfWeekMask == 0) {
            return
        }

        val now = LocalDateTime.now()
        val reminderTime = LocalTime.of(
            habit.reminderHour,
            habit.reminderMinute
        )

        val nextDate = (0L..7L)
            .asSequence()
            .map { LocalDate.now().plusDays(it) }
            .firstOrNull { date ->
                val dayMask = 1 shl (date.dayOfWeek.value - 1)
                val isScheduled =
                    (habit.daysOfWeekMask and dayMask) != 0

                isScheduled && LocalDateTime.of(date, reminderTime).isAfter(now)
            } ?: return

        val triggerAtMillis = nextDate
            .atTime(reminderTime)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val pendingIntent = createPendingIntent(habit.id) ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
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
        val intent = Intent(ACTION_REMINDER).apply {
            setPackage(context.packageName)
            data = "habit-reminder://habit/$habitId".toUri()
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
        const val ACTION_REMINDER = "com.example.habittracker.ACTION_REMINDER"
        const val EXTRA_HABIT_ID = "extra_habit_id"
    }
}
