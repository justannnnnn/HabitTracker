package com.example.habittracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.habittracker.data.local.entity.HabitCompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCompletionDao {
    @Query(
        """
        SELECT * FROM habit_completions
        WHERE habitId = :habitId
        ORDER BY dateEpochDay DESC
        """
    )
    fun observeCompletions(
        habitId: Long
    ): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions ORDER BY dateEpochDay DESC")
    fun observeAllCompletions(): Flow<List<HabitCompletionEntity>>

    @Query(
        """
        SELECT * FROM habit_completions
        WHERE habitId = :habitId
        AND dateEpochDay = :dateEpochDay
        LIMIT 1
        """
    )
    suspend fun getCompletion(
        habitId: Long,
        dateEpochDay: Long
    ): HabitCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(
        completion: HabitCompletionEntity
    )

    @Query(
        """
        DELETE FROM habit_completions
        WHERE habitId = :habitId
        AND dateEpochDay = :dateEpochDay
        """
    )
    suspend fun deleteCompletion(
        habitId: Long,
        dateEpochDay: Long
    )

    @Query("DELETE FROM habit_completions")
    suspend fun deleteAllCompletions()

    @Insert
    suspend fun insertCompletions(
        completions: List<HabitCompletionEntity>
    )
}