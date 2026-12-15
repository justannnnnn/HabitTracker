package com.example.habittracker.data.repository

import com.example.habittracker.data.local.dao.HabitCompletionDao
import com.example.habittracker.data.local.dao.HabitDao
import com.example.habittracker.data.local.entity.HabitCompletionEntity
import com.example.habittracker.data.local.entity.HabitEntity
import com.example.habittracker.domain.model.Habit
import com.example.habittracker.domain.model.HabitCompletion
import com.example.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class HabitRepositoryImpl(
    private val habitDao: HabitDao,
    private val completionDao: HabitCompletionDao
) : HabitRepository {

    override fun observeActiveHabits(): Flow<List<Habit>> {
        return habitDao.observeActiveHabits().map { habits ->
            habits.map { it.toDomain() }
        }
    }

    override fun observeArchivedHabits(): Flow<List<Habit>> {
        return habitDao.observeArchivedHabits().map { habits ->
            habits.map { it.toDomain() }
        }
    }

    override fun observeHabitById(habitId: Long): Flow<Habit?> {
        return habitDao.observeHabitById(habitId).map { habit ->
            habit?.toDomain()
        }
    }

    override fun observeCompletions(
        habitId: Long
    ): Flow<List<HabitCompletion>> {
        return completionDao.observeCompletions(habitId).map { completions ->
            completions.map { it.toDomain() }
        }
    }

    override suspend fun getHabitById(habitId: Long): Habit? {
        return habitDao.getHabitById(habitId)?.toDomain()
    }

    override suspend fun addHabit(habit: Habit): Long {
        return habitDao.insertHabit(habit.toEntity())
    }

    override suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit.toEntity())
    }

    override suspend fun setArchived(
        habitId: Long,
        isArchived: Boolean
    ) {
        habitDao.setArchived(
            habitId = habitId,
            isArchived = isArchived
        )
    }

    override suspend fun setCompleted(
        habitId: Long,
        date: LocalDate,
        isCompleted: Boolean
    ) {
        if (isCompleted) {
            completionDao.insertCompletion(
                HabitCompletionEntity(
                    habitId = habitId,
                    dateEpochDay = date.toEpochDay()
                )
            )
        } else {
            completionDao.deleteCompletion(
                habitId = habitId,
                dateEpochDay = date.toEpochDay()
            )
        }
    }

    override fun observeAllCompletions(): Flow<List<HabitCompletion>> {
        return completionDao.observeAllCompletions().map { completions ->
            completions.map { it.toDomain() }
        }
    }
}

private fun HabitEntity.toDomain(): Habit {
    return Habit(
        id = id,
        title = title,
        description = description,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        daysOfWeekMask = daysOfWeekMask,
        isArchived = isArchived,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun Habit.toEntity(): HabitEntity {
    return HabitEntity(
        id = id,
        title = title,
        description = description,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        daysOfWeekMask = daysOfWeekMask,
        isArchived = isArchived,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

private fun HabitCompletionEntity.toDomain(): HabitCompletion {
    return HabitCompletion(
        habitId = habitId,
        date = LocalDate.ofEpochDay(dateEpochDay),
        completedAt = completedAt
    )
}