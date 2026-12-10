package com.example.athletiq.feature.wellness.domain.repository

import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.feature.wellness.domain.model.WellnessLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WellnessRepository {
    fun getWellnessLogs(startDate: LocalDate, endDate: LocalDate): Flow<List<WellnessLog>>
    suspend fun getWellnessLogForDate(date: LocalDate): WellnessLog?
    suspend fun saveWellnessLog(log: WellnessLog): Long

    suspend fun getDailyWellnessForDate(date: LocalDate): DailyWellnessEntity?
    suspend fun getDailyWellnessForDateForUser(username: String, date: LocalDate): DailyWellnessEntity?
    suspend fun saveDailyWellness(wellness: DailyWellnessEntity)
    fun observeDailyWellnessForDate(date: LocalDate): Flow<DailyWellnessEntity?>
    fun observeDailyWellnessForDateForUser(username: String, date: LocalDate): Flow<DailyWellnessEntity?>
    fun observeWellnessBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyWellnessEntity>>
    fun observeWellnessBetweenDatesForUser(username: String, startDate: LocalDate, endDate: LocalDate): Flow<List<DailyWellnessEntity>>
}