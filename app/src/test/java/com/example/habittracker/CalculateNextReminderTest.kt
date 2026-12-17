package com.example.habittracker

import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.usecase.calculateNextReminder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class CalculateNextReminderTest {

    private fun createHabit(
        daysOfWeekMask: Int,
        hour: Int = 12,
        minute: Int = 0,
        isArchived: Boolean = false
    ) = Habit(
        id = 1L,
        title = "Test habit",
        description = "",
        reminderHour = hour,
        reminderMinute = minute,
        daysOfWeekMask = daysOfWeekMask,
        isArchived = isArchived,
        createdAt = 0L,
        updatedAt = 0L
    )

    @Test
    fun `returns today when reminder time has not passed`() {
        // Thursday, December 17, 2026
        val habit = createHabit(
            daysOfWeekMask = 1 shl 3,
            hour = 14
        )

        val result = calculateNextReminder(
            habit = habit,
            now = LocalDateTime.of(2026, 12, 17, 13, 0)
        )

        assertEquals(
            LocalDateTime.of(2026, 12, 17, 14, 0),
            result
        )
    }

    @Test
    fun `returns next week when today's reminder has passed`() {
        val habit = createHabit(
            daysOfWeekMask = 1 shl 3,
            hour = 12
        )

        val result = calculateNextReminder(
            habit = habit,
            now = LocalDateTime.of(2026, 12, 17, 13, 0)
        )

        assertEquals(
            LocalDateTime.of(2026, 12, 24, 12, 0),
            result
        )
    }

    @Test
    fun `returns next day when today is not scheduled`() {
        val habit = createHabit(
            daysOfWeekMask = 1 shl 4,
            hour = 12
        )

        val result = calculateNextReminder(
            habit = habit,
            now = LocalDateTime.of(2026, 12, 17, 13, 0)
        )

        assertEquals(
            LocalDateTime.of(2026, 12, 18, 12, 0),
            result
        )
    }

    @Test
    fun `correctly handles transition to next month`() {
        val habit = createHabit(
            daysOfWeekMask = 1 shl 3,
            hour = 12
        )

        val result = calculateNextReminder(
            habit = habit,
            now = LocalDateTime.of(2026, 12, 31, 13, 0)
        )

        assertEquals(
            LocalDateTime.of(2027, 1, 7, 12, 0),
            result
        )
    }

    @Test
    fun `returns null for archived habit`() {
        val habit = createHabit(
            daysOfWeekMask = 1 shl 3,
            isArchived = true
        )

        val result = calculateNextReminder(
            habit = habit,
            now = LocalDateTime.of(2026, 12, 17, 10, 0)
        )

        assertNull(result)
    }

    @Test
    fun `returns null when no days are scheduled`() {
        val habit = createHabit(daysOfWeekMask = 0)

        val result = calculateNextReminder(
            habit = habit,
            now = LocalDateTime.of(2026, 12, 17, 10, 0)
        )

        assertNull(result)
    }

    @Test
    fun `does not return reminder at the current time`() {
        val habit = createHabit(
            daysOfWeekMask = 1 shl 3,
            hour = 13
        )

        val result = calculateNextReminder(
            habit = habit,
            now = LocalDateTime.of(2026, 12, 17, 13, 0)
        )

        assertEquals(
            LocalDateTime.of(2026, 12, 24, 13, 0),
            result
        )
    }
}