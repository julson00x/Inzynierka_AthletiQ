package com.example.athletiq.feature.wellness.data.mapper

import com.example.athletiq.feature.training.data.local.entity.WellnessLogEntity
import com.example.athletiq.feature.wellness.domain.model.WellnessLog

fun WellnessLogEntity.toDomain(): WellnessLog {
    return WellnessLog(
        id = id,
        date = date,
        rpeScore = rpeScore,
        actualDurationMinutes = actualDurationMinutes,
        readinessScore = readinessScore,
        sleepQuality = sleepQuality,
        muscleSoreness = muscleSoreness,
        notes = notes,
        relatedWorkoutId = relatedWorkoutId
    )
}

fun WellnessLog.toEntity(): WellnessLogEntity {
    return WellnessLogEntity(
        id = id,
        date = date,
        rpeScore = rpeScore,
        actualDurationMinutes = actualDurationMinutes,
        readinessScore = readinessScore,
        sleepQuality = sleepQuality,
        muscleSoreness = muscleSoreness,
        notes = notes,
        relatedWorkoutId = relatedWorkoutId
    )
}