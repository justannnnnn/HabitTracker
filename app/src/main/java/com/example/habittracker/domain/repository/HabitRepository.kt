package com.example.habittracker.domain.repository

import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface HabitRepository {

    fun observeActiveHabits(): Flow<List<Habit>>

    fun observeArchivedHabits(): Flow<List<Habit>>

    fun observeHabitById(habitId: Long): Flow<Habit?>

    fun observeCompletions(habitId: Long): Flow<List<HabitCompletion>>

    suspend fun getHabitById(habitId: Long): Habit?

    suspend fun addHabit(habit: Habit): Long

    suspend fun updateHabit(habit: Habit)

    suspend fun setArchived(
        habitId: Long,
        isArchived: Boolean
    )

    suspend fun setCompleted(
        habitId: Long,
        date: LocalDate,
        isCompleted: Boolean
    )

    fun observeAllCompletions(): Flow<List<HabitCompletion>>
}