package com.example.athletiq.feature.training.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.athletiq.feature.training.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WorkoutDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity): Int

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long): Int

    @Query("SELECT COUNT(*) FROM workout_sessions")
    suspend fun getWorkoutCount(): Int

    // Used to display the weekly microcycle
    @Query("SELECT * FROM workout_sessions WHERE scheduledDate BETWEEN :startDate AND :endDate ORDER BY scheduledDate ASC")
    fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE (username = '' OR LOWER(username) = LOWER(:username)) AND scheduledDate BETWEEN :startDate AND :endDate ORDER BY scheduledDate ASC")
    fun getSessionsBetweenDatesForUser(username: String, startDate: LocalDate, endDate: LocalDate): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): WorkoutSessionEntity?
}