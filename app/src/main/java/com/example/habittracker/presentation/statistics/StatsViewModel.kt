
package com.example.habittracker.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.repository.HabitRepository
import com.example.habittracker.domain.usecase.HabitPeriodStats
import com.example.habittracker.domain.usecase.calculatePeriodStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class HabitStatisticsItem(
    val habit: Habit,
    val weekStats: HabitPeriodStats,
    val monthStats: HabitPeriodStats
)

data class StatsUiState(
    val habits: List<HabitStatisticsItem> = emptyList(),
    val weekCompleted: Int = 0,
    val weekPlanned: Int = 0,
    val monthCompleted: Int = 0,
    val monthPlanned: Int = 0,
    val isLoading: Boolean = true
) {
    val weekPercentage: Int
        get() = if (weekPlanned == 0) 0
        else weekCompleted * 100 / weekPlanned

    val monthPercentage: Int
        get() = if (monthPlanned == 0) 0
        else monthCompleted * 100 / monthPlanned
}

class StatsViewModel(
    repository: HabitRepository
) : ViewModel() {
    val uiState: StateFlow<StatsUiState> =
        combine(
            repository.observeActiveHabits(),
            repository.observeAllCompletions()
        ) { habits, completions ->

            val today = LocalDate.now()
            val weekStart = today.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
            )
            val monthStart = today.withDayOfMonth(1)

            val items = habits.map { habit ->

                val createdDate = Instant.ofEpochMilli(habit.createdAt)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                val completedDates = completions
                    .filter { it.habitId == habit.id }
                    .map { it.date }
                    .toSet()

                val weekStats = calculatePeriodStats(
                    daysOfWeekMask = habit.daysOfWeekMask,
                    completedDates = completedDates,
                    createdDate = createdDate,
                    startDate = weekStart,
                    endDate = today,
                    today = today
                )

                val monthStats = calculatePeriodStats(
                    daysOfWeekMask = habit.daysOfWeekMask,
                    completedDates = completedDates,
                    createdDate = createdDate,
                    startDate = monthStart,
                    endDate = today,
                    today = today
                )

                HabitStatisticsItem(
                    habit = habit,
                    weekStats = weekStats,
                    monthStats = monthStats
                )
            }

            StatsUiState(
                habits = items,
                weekCompleted = items.sumOf { it.weekStats.completed },
                weekPlanned = items.sumOf { it.weekStats.planned },
                monthCompleted = items.sumOf { it.monthStats.completed },
                monthPlanned = items.sumOf { it.monthStats.planned },
                isLoading = false
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState()
        )
}
