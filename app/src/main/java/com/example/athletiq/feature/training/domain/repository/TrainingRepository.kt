package com.example.athletiq.feature.training.domain.repository

import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TrainingRepository {
    fun getWeeklyMicrocycle(startDate: LocalDate, endDate: LocalDate): Flow<List<WorkoutSession>>
    fun getWeeklyMicrocycleForUser(username: String, startDate: LocalDate, endDate: LocalDate): Flow<List<WorkoutSession>>
    suspend fun getSessionById(id: Long): WorkoutSession?
    suspend fun saveSession(session: WorkoutSession): Long
    suspend fun deleteSession(id: Long): Boolean

    fun getAllInjuryRecords(): Flow<List<InjuryRecord>>
    fun getAllInjuryRecordsForUser(username: String): Flow<List<InjuryRecord>>
    suspend fun getLatestActiveInjury(): InjuryRecord?
    suspend fun getLatestActiveInjuryForUser(username: String): InjuryRecord?
    suspend fun addInjuryRecord(injury: InjuryRecord): Long
    suspend fun markInjuryAsRecovered(id: Long): Boolean
}