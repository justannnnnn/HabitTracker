package com.example.habittracker

import com.example.habittracker.domain.usecase.calculatePeriodStats
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class CalculateHabitPeriodStatsTest {

    private val monday = LocalDate.of(2026, 12, 14)
    private val wednesday = LocalDate.of(2026, 12, 16)
    private val friday = LocalDate.of(2026, 12, 18)

    private fun maskOf(vararg days: DayOfWeek): Int =
        days.fold(0) { mask, day ->
            mask or (1 shl (day.value - 1))
        }

    @Test
    fun `counts only scheduled days`() {
        val stats = calculatePeriodStats(
            daysOfWeekMask = maskOf(
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.FRIDAY
            ),
            completedDates = setOf(monday, LocalDate.of(2026, 12, 15), wednesday),
            createdDate = monday,
            startDate = monday,
            endDate = friday,
            today = friday
        )

        assertEquals(2, stats.completed)
        assertEquals(3, stats.planned)
    }

    @Test
    fun `does not count future days`() {
        val sunday = LocalDate.of(2026, 12, 20)

        val stats = calculatePeriodStats(
            daysOfWeekMask = maskOf(
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.FRIDAY
            ),
            completedDates = setOf(monday, wednesday, friday),
            createdDate = monday,
            startDate = monday,
            endDate = sunday,
            today = wednesday
        )

        assertEquals(2, stats.completed)
        assertEquals(2, stats.planned)
    }

    @Test
    fun `does not count days before habit creation`() {
        val stats = calculatePeriodStats(
            daysOfWeekMask = maskOf(
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.FRIDAY
            ),
            completedDates = setOf(monday, wednesday, friday),
            createdDate = wednesday,
            startDate = monday,
            endDate = friday,
            today = friday
        )

        assertEquals(2, stats.completed)
        assertEquals(2, stats.planned)
    }

    @Test
    fun `calculates percentage using integer division`() {
        val stats = calculatePeriodStats(
            daysOfWeekMask = maskOf(
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.FRIDAY
            ),
            completedDates = setOf(monday, wednesday),
            createdDate = monday,
            startDate = monday,
            endDate = friday,
            today = friday
        )

        assertEquals(66, stats.percentage)
    }

    @Test
    fun `returns zero when schedule is empty`() {
        val stats = calculatePeriodStats(
            daysOfWeekMask = 0,
            completedDates = setOf(monday, wednesday),
            createdDate = monday,
            startDate = monday,
            endDate = friday,
            today = friday
        )

        assertEquals(0, stats.completed)
        assertEquals(0, stats.planned)
        assertEquals(0, stats.percentage)
    }

    @Test
    fun `returns zero when period ends before habit creation`() {
        val tuesday = LocalDate.of(2026, 12, 15)

        val stats = calculatePeriodStats(
            daysOfWeekMask = maskOf(
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.FRIDAY
            ),
            completedDates = setOf(monday),
            createdDate = wednesday,
            startDate = monday,
            endDate = tuesday,
            today = friday
        )

        assertEquals(0, stats.completed)
        assertEquals(0, stats.planned)
        assertEquals(0, stats.percentage)
    }

    @Test
    fun `counts all completed scheduled days`() {
        val stats = calculatePeriodStats(
            daysOfWeekMask = maskOf(
                DayOfWeek.MONDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.FRIDAY
            ),
            completedDates = setOf(monday, wednesday, friday),
            createdDate = monday,
            startDate = monday,
            endDate = friday,
            today = friday
        )

        assertEquals(3, stats.completed)
        assertEquals(3, stats.planned)
        assertEquals(100, stats.percentage)
    }
}