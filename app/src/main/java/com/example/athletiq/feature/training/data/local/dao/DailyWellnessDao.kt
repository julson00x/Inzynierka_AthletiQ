package com.example.athletiq.feature.training.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailyWellnessDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyWellness(wellness: DailyWellnessEntity): Long

    @Query("SELECT * FROM daily_wellness WHERE date = :date LIMIT 1")
    suspend fun getDailyWellnessForDate(date: LocalDate): DailyWellnessEntity?

    @Query("SELECT * FROM daily_wellness WHERE (username = '' OR LOWER(username) = LOWER(:username)) AND date = :date LIMIT 1")
    suspend fun getDailyWellnessForDateForUser(username: String, date: LocalDate): DailyWellnessEntity?

    @Query("SELECT * FROM daily_wellness WHERE date = :date LIMIT 1")
    fun observeDailyWellnessForDate(date: LocalDate): Flow<DailyWellnessEntity?>

    @Query("SELECT * FROM daily_wellness WHERE (username = '' OR LOWER(username) = LOWER(:username)) AND date = :date LIMIT 1")
    fun observeDailyWellnessForDateForUser(username: String, date: LocalDate): Flow<DailyWellnessEntity?>

    @Query("SELECT * FROM daily_wellness WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getWellnessBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyWellnessEntity>>

    @Query("SELECT * FROM daily_wellness WHERE (username = '' OR LOWER(username) = LOWER(:username)) AND date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getWellnessBetweenDatesForUser(username: String, startDate: LocalDate, endDate: LocalDate): Flow<List<DailyWellnessEntity>>
}