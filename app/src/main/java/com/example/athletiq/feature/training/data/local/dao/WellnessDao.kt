package com.example.athletiq.feature.training.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.athletiq.feature.training.data.local.entity.WellnessLogEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WellnessDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WellnessLogEntity): Long

    // Fetch wellness data to render Vico Charts and feed the Recommendations Engine
    @Query("SELECT * FROM wellness_logs WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getWellnessLogsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<WellnessLogEntity>>

    // Useful for checking if the athlete has logged their morning readiness today
    @Query("SELECT * FROM wellness_logs WHERE date = :date LIMIT 1")
    suspend fun getWellnessLogForDate(date: LocalDate): WellnessLogEntity?
}