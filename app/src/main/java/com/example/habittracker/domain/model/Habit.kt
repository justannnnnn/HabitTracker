package com.example.habittracker.domain.model

data class Habit(
    val id: Long,
    val title: String,
    val description: String,
    val reminderHour: Int,
    val reminderMinute: Int,
    val daysOfWeekMask: Int,
    val isArchived: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)