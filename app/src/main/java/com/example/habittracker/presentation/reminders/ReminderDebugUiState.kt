package com.example.habittracker.presentation.reminders

data class ReminderDebugItem(
    val habitId: Long,
    val title: String,
    val daysOfWeekMask: Int,
    val reminderHour: Int,
    val reminderMinute: Int,
    val isArchived: Boolean,
    val nextReminder: String?,
    val isScheduled: Boolean
)

data class ReminderDebugUiState(
    val reminders: List<ReminderDebugItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)
