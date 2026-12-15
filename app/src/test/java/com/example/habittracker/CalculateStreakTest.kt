package com.example.habittracker

import com.example.habittracker.domain.model.calculateStreak
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CalculateStreakTest {

    @Test
    fun `all completed scheduled days produce correct streak`() {
        val today = LocalDate.of(2026, 1, 5)

        val result = calculateStreak(
            daysOfWeekMask = dayMask(1, 2, 3, 4, 5, 6, 7),
            completedDates = setOf(
                LocalDate.of(2026, 1, 3),
                LocalDate.of(2026, 1, 4),
                LocalDate.of(2026, 1, 5)
            ),
            today = today
        )

        assertEquals(3, result)
    }

    @Test
    fun `unscheduled days do not break streak`() {
        // Понедельник, среда, пятница.
        val result = calculateStreak(
            daysOfWeekMask = dayMask(1, 3, 5),
            completedDates = setOf(
                LocalDate.of(2026, 1, 5), // Пн
                LocalDate.of(2026, 1, 7), // Ср
                LocalDate.of(2026, 1, 9)  // Пт
            ),
            today = LocalDate.of(2026, 1, 10) // Сб
        )

        assertEquals(3, result)
    }

    @Test
    fun `missed scheduled day breaks streak`() {
        // Пятница пропущена, сегодня суббота.
        val result = calculateStreak(
            daysOfWeekMask = dayMask(1, 3, 5),
            completedDates = setOf(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 7)
            ),
            today = LocalDate.of(2026, 1, 10)
        )

        assertEquals(0, result)
    }

    @Test
    fun `incomplete scheduled today preserves previous streak`() {
        // Сегодня пятница, но привычка ещё не выполнена.
        val result = calculateStreak(
            daysOfWeekMask = dayMask(1, 3, 5),
            completedDates = setOf(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 7)
            ),
            today = LocalDate.of(2026, 1, 9)
        )

        assertEquals(2, result)
    }

    @Test
    fun `today outside schedule starts from previous scheduled day`() {
        val result = calculateStreak(
            daysOfWeekMask = dayMask(1, 3, 5),
            completedDates = setOf(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 7),
                LocalDate.of(2026, 1, 9)
            ),
            today = LocalDate.of(2026, 1, 10)
        )

        assertEquals(3, result)
    }

    @Test
    fun `empty schedule produces zero streak`() {
        val result = calculateStreak(
            daysOfWeekMask = 0,
            completedDates = setOf(LocalDate.of(2026, 1, 5)),
            today = LocalDate.of(2026, 1, 5)
        )

        assertEquals(0, result)
    }

    private fun dayMask(vararg days: Int): Int {
        return days.fold(0) { mask, day ->
            mask or (1 shl (day - 1))
        }
    }
}