package com.example.habittracker.domain.usecase

import com.example.habittracker.domain.model.Habit
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class HabitPeriodStats(
    val completed: Int,
    val planned: Int
) {
    val percentage: Int
        get() = if (planned == 0) 0 else completed * 100 / planned
}

fun calculatePeriodStats(
    daysOfWeekMask: Int,
    completedDates: Set<LocalDate>,
    createdDate: LocalDate,
    startDate: LocalDate,
    endDate: LocalDate,
    today: LocalDate
): HabitPeriodStats {

    val actualStart = maxOf(startDate, createdDate)
    val actualEnd = minOf(endDate, today)

    var planned = 0
    var completed = 0

    var date = actualStart

    while (!date.isAfter(actualEnd)) {
        val dayMask = 1 shl (date.dayOfWeek.value - 1)

        if ((daysOfWeekMask and dayMask) != 0) {
            planned++

            if (date in completedDates) {
                completed++
            }
        }

        date = date.plusDays(1)
    }

    return HabitPeriodStats(
        completed = completed,
        planned = planned
    )
}