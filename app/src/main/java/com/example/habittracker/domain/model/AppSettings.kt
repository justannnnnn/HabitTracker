package com.example.habittracker.domain.model

data class AppSettings(
    val quietHoursEnabled: Boolean = false,
    val quietHoursStart: Int = 22 * 60,
    val quietHoursEnd: Int = 8 * 60,
    val dailySummaryEnabled: Boolean = false,
    val dailySummaryTime: Int = 20 * 60
)