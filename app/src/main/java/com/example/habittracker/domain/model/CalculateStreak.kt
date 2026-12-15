package com.example.habittracker.domain.model

import java.time.LocalDate

fun calculateStreak(
    daysOfWeekMask: Int,
    completedDates: Set<LocalDate>,
    today: LocalDate
): Int {
    if (daysOfWeekMask == 0 || completedDates.isEmpty()) return 0

    var date = today

    // Если сегодня запланированная привычка ещё не выполнена,
    // начинаем проверку с предыдущего запланированного дня.
    val todayBit = 1 shl (today.dayOfWeek.value - 1)
    if (daysOfWeekMask and todayBit != 0 && today !in completedDates) {
        date = date.minusDays(1)
    }

    var streak = 0
    while (true) {
        val bit = 1 shl (date.dayOfWeek.value - 1)
        if (daysOfWeekMask and bit != 0) {
            if (date !in completedDates) break
            streak++
        }
        date = date.minusDays(1)
    }

    return streak
}