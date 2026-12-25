package com.example.habittracker.domain.usecase

import com.example.habittracker.domain.model.Habit
import java.time.LocalDateTime
import java.time.LocalTime

fun calculateNextReminder(
    habit: Habit,
    now: LocalDateTime,
    skipToday: Boolean = false
): LocalDateTime? {
    if (habit.isArchived || habit.daysOfWeekMask == 0) {
        return null
    }

    val reminderTime = LocalTime.of(
        habit.reminderHour,
        habit.reminderMinute
    )

    val startOffset = if (skipToday) 1L else 0L

    return (startOffset..7L)
        .asSequence()
        .map { dayOffset -> now.toLocalDate().plusDays(dayOffset) }
        .map { date -> LocalDateTime.of(date, reminderTime) }
        .firstOrNull { dateTime ->
            val dayMask = 1 shl (dateTime.dayOfWeek.value - 1)
            (habit.daysOfWeekMask and dayMask) != 0 && dateTime.isAfter(now)
        }
}