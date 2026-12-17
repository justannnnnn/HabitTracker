package com.example.habittracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.habittracker.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query(
        """
        SELECT * FROM habits
        WHERE isArchived = 0
        ORDER BY reminderHour, reminderMinute
        """
    )
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query(
        """
        SELECT * FROM habits
        WHERE isArchived = 1
        ORDER BY updatedAt DESC
        """
    )
    fun observeArchivedHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun observeHabitById(habitId: Long): Flow<HabitEntity?>

    @Query("SELECT * FROM habits WHERE id = :habitId")
    suspend fun getHabitById(habitId: Long): HabitEntity?

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query(
        """
        UPDATE habits
        SET isArchived = :isArchived,
            updatedAt = :updatedAt
        WHERE id = :habitId
        """
    )
    suspend fun setArchived(
        habitId: Long,
        isArchived: Boolean,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()

    @Insert
    suspend fun insertHabits(habits: List<HabitEntity>)
}