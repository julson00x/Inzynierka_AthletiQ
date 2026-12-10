package com.example.athletiq.feature.wellness.data.repository

import com.example.athletiq.feature.training.data.local.dao.DailyWellnessDao
import com.example.athletiq.feature.training.data.local.dao.WellnessDao
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.feature.wellness.data.mapper.toDomain
import com.example.athletiq.feature.wellness.data.mapper.toEntity
import com.example.athletiq.feature.wellness.domain.model.WellnessLog
import com.example.athletiq.feature.wellness.domain.repository.WellnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class WellnessRepositoryImpl @Inject constructor(
    private val wellnessDao: WellnessDao,
    private val dailyWellnessDao: DailyWellnessDao
) : WellnessRepository {
    
    override fun getWellnessLogs(startDate: LocalDate, endDate: LocalDate): Flow<List<WellnessLog>> {
        return wellnessDao.getWellnessLogsBetweenDates(startDate, endDate)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getWellnessLogForDate(date: LocalDate): WellnessLog? {
        return wellnessDao.getWellnessLogForDate(date)?.toDomain()
    }

    override suspend fun saveWellnessLog(log: WellnessLog): Long {
        return wellnessDao.insertLog(log.toEntity())
    }

    override suspend fun getDailyWellnessForDate(date: LocalDate): DailyWellnessEntity? {
        return dailyWellnessDao.getDailyWellnessForDate(date)
    }

    override suspend fun getDailyWellnessForDateForUser(username: String, date: LocalDate): DailyWellnessEntity? {
        return dailyWellnessDao.getDailyWellnessForDateForUser(username, date)
    }

    override suspend fun saveDailyWellness(wellness: DailyWellnessEntity) {
        dailyWellnessDao.insertDailyWellness(wellness)
    }

    override fun observeDailyWellnessForDate(date: LocalDate): Flow<DailyWellnessEntity?> {
        return dailyWellnessDao.observeDailyWellnessForDate(date)
    }

    override fun observeDailyWellnessForDateForUser(username: String, date: LocalDate): Flow<DailyWellnessEntity?> {
        return dailyWellnessDao.observeDailyWellnessForDateForUser(username, date)
    }

    override fun observeWellnessBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyWellnessEntity>> {
        return dailyWellnessDao.getWellnessBetweenDates(startDate, endDate)
    }

    override fun observeWellnessBetweenDatesForUser(username: String, startDate: LocalDate, endDate: LocalDate): Flow<List<DailyWellnessEntity>> {
        return dailyWellnessDao.getWellnessBetweenDatesForUser(username, startDate, endDate)
    }
}