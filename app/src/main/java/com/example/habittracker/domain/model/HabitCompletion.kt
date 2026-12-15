package com.example.habittracker.domain.model

import java.time.LocalDate

data class HabitCompletion(
    val habitId: Long,
    val date: LocalDate,
    val completedAt: Long
)