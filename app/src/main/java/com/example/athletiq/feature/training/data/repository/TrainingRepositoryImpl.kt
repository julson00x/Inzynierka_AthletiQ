package com.example.athletiq.feature.training.data.repository

import com.example.athletiq.feature.training.data.local.dao.InjuryDao
import com.example.athletiq.feature.training.data.local.dao.WorkoutDao
import com.example.athletiq.feature.training.data.mapper.toDomain
import com.example.athletiq.feature.training.data.mapper.toEntity
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class TrainingRepositoryImpl @Inject constructor(
    private val workoutDao: WorkoutDao,
    private val injuryDao: InjuryDao
) : TrainingRepository {
    
    override fun getWeeklyMicrocycle(startDate: LocalDate, endDate: LocalDate): Flow<List<WorkoutSession>> {
        return workoutDao.getSessionsBetweenDates(startDate, endDate)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getWeeklyMicrocycleForUser(username: String, startDate: LocalDate, endDate: LocalDate): Flow<List<WorkoutSession>> {
        return workoutDao.getSessionsBetweenDatesForUser(username, startDate, endDate)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getSessionById(id: Long): WorkoutSession? {
        return workoutDao.getSessionById(id)?.toDomain()
    }

    override suspend fun saveSession(session: WorkoutSession): Long {
        return workoutDao.insertSession(session.toEntity())
    }

    override suspend fun deleteSession(id: Long): Boolean {
        return workoutDao.deleteSessionById(id) > 0
    }

    override fun getAllInjuryRecords(): Flow<List<InjuryRecord>> {
        return injuryDao.getAllInjuryRecords().map { list -> list.map { it.toDomain() } }
    }

    override fun getAllInjuryRecordsForUser(username: String): Flow<List<InjuryRecord>> {
        return injuryDao.getAllInjuryRecordsForUser(username).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getLatestActiveInjury(): InjuryRecord? {
        return injuryDao.getLatestActiveInjury()?.toDomain()
    }

    override suspend fun getLatestActiveInjuryForUser(username: String): InjuryRecord? {
        return injuryDao.getLatestActiveInjuryForUser(username)?.toDomain()
    }

    override suspend fun addInjuryRecord(injury: InjuryRecord): Long {
        return injuryDao.insertInjuryRecord(injury.toEntity())
    }

    override suspend fun markInjuryAsRecovered(id: Long): Boolean {
        return injuryDao.markInjuryAsRecovered(id) > 0
    }
}