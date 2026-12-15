package com.example.habittracker.presentation.habits

import com.example.habittracker.domain.model.Habit

data class HabitListUiState(
    val habits: List<Habit> = emptyList(),
    val completedHabitIds: Set<Long> = emptySet(),
    val streaks: Map<Long, Int> = emptyMap(),
    val isLoading: Boolean = true,
    val error: String? = null
)