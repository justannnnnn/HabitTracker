package com.example.habittracker.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.habittracker.domain.model.AppSettings
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.repository.SettingsRepository
import com.example.habittracker.domain.usecase.calculateNextReminder
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class HabitReminderScheduler(
    private val context: Context,
    private val settingsRepository: SettingsRepository
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    @SuppressLint("ScheduleExactAlarm")
    suspend fun scheduleNextReminder(
        habit: Habit,
        skipToday: Boolean = false
    ) {
        cancelReminder(habit.id)

        if (habit.isArchived || habit.daysOfWeekMask == 0) return
        if (!canScheduleExactAlarms()) return

        val settings = settingsRepository.observeSettings().first()
        val now = LocalDateTime.now()

        val nextReminder = calculateNextReminder(
            habit = habit,
            now = now,
            skipToday = skipToday
        ) ?: return

        val adjustedReminder = moveOutOfQuietHours(
            dateTime = nextReminder,
            settings = settings
        )

        scheduleAlarm(
            triggerAtMillis = adjustedReminder
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
            pendingIntent = createPendingIntent(habit.id) ?: return
        )

        Log.d(
            TAG,
            "Reminder scheduled for habit ${habit.id} at $adjustedReminder"
        )
    }

    suspend fun rescheduleAllReminders(habits: List<Habit>) {
        habits.forEach { habit ->
            scheduleNextReminder(habit)
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    suspend fun scheduleDailySummary() {
        cancelDailySummary()

        val settings = settingsRepository.observeSettings().first()

        if (!settings.dailySummaryEnabled) {
            Log.d(TAG, "Daily summary is disabled")
            return
        }

        if (!canScheduleExactAlarms()) return

        val now = LocalDateTime.now()
        val summaryTime = LocalTime.of(
            settings.dailySummaryTime / 60,
            settings.dailySummaryTime % 60
        )

        var summaryDateTime = LocalDateTime.of(
            LocalDate.now(),
            summaryTime
        )

        if (!summaryDateTime.isAfter(now)) {
            summaryDateTime = summaryDateTime.plusDays(1)
        }

        scheduleAlarm(
            triggerAtMillis = summaryDateTime
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
            pendingIntent = createDailySummaryPendingIntent() ?: return
        )

        Log.d(TAG, "Daily summary scheduled for $summaryDateTime")
    }

    fun cancelDailySummary() {
        val pendingIntent = createDailySummaryPendingIntent(
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    @SuppressLint("ScheduleExactAlarm")
    fun snoozeReminder(habitId: Long) {
        if (!canScheduleExactAlarms()) {
            Log.e(TAG, "Exact alarm permission is not granted")
            return
        }

        val triggerAtMillis = System.currentTimeMillis() + 10 * 60 * 1000L
        val pendingIntent = createPendingIntent(habitId) ?: return

        scheduleAlarm(
            triggerAtMillis = triggerAtMillis,
            pendingIntent = pendingIntent
        )

        Log.d(TAG, "Reminder snoozed for habit $habitId")
    }

    fun cancelReminder(habitId: Long) {
        val pendingIntent = createPendingIntent(
            habitId = habitId,
            flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun hasScheduledReminder(habitId: Long): Boolean {
        return createPendingIntent(
            habitId = habitId,
            flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) != null
    }

    private fun moveOutOfQuietHours(
        dateTime: LocalDateTime,
        settings: AppSettings
    ): LocalDateTime {
        if (!settings.quietHoursEnabled) return dateTime

        val start = settings.quietHoursStart
        val end = settings.quietHoursEnd

        // Одинаковое время начала и окончания означает,
        // что тихий интервал не задан.
        if (start == end) return dateTime

        val currentMinutes = dateTime.hour * 60 + dateTime.minute

        val isInsideQuietHours = if (start < end) {
            currentMinutes >= start && currentMinutes < end
        } else {
            currentMinutes >= start || currentMinutes < end
        }

        if (!isInsideQuietHours) return dateTime

        val endTime = LocalTime.of(end / 60, end % 60)

        val endDate = when {
            start < end -> dateTime.toLocalDate()
            currentMinutes >= start -> dateTime.toLocalDate().plusDays(1)
            else -> dateTime.toLocalDate()
        }

        return LocalDateTime.of(endDate, endTime)
    }

    private fun canScheduleExactAlarms(): Boolean {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            Log.e(TAG, "Exact alarm permission is not granted")
            return false
        }

        return true
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleAlarm(
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } catch (exception: SecurityException) {
            Log.e(TAG, "Failed to schedule exact alarm", exception)
        }
    }

    private fun createPendingIntent(
        habitId: Long,
        flags: Int = PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
    ): PendingIntent? {
        val intent = Intent(
            context,
            HabitReminderReceiver::class.java
        ).apply {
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

    private fun createDailySummaryPendingIntent(
        flags: Int = PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
    ): PendingIntent? {
        val intent = Intent(
            context,
            HabitDailySummaryReceiver::class.java
        ).apply {
            action = ACTION_DAILY_SUMMARY
            data = Uri.parse("habit-summary://daily")
        }

        return PendingIntent.getBroadcast(
            context,
            DAILY_SUMMARY_REQUEST_CODE,
            intent,
            flags
        )
    }

    companion object {
        const val ACTION_REMINDER =
            "com.example.habittracker.ACTION_REMINDER"

        const val EXTRA_HABIT_ID = "extra_habit_id"

        const val ACTION_DAILY_SUMMARY =
            "com.example.habittracker.ACTION_DAILY_SUMMARY"

        const val DAILY_SUMMARY_NOTIFICATION_ID = 2_000_000

        private const val DAILY_SUMMARY_REQUEST_CODE = 987_654
        private const val TAG = "HabitReminderScheduler"
    }
}