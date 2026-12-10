package com.example.athletiq.feature.training.data.mapper

import com.example.athletiq.feature.training.data.local.entity.InjuryRecordEntity
import com.example.athletiq.feature.training.data.local.entity.WorkoutSessionEntity
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.model.WorkoutSession

fun WorkoutSessionEntity.toDomain(): WorkoutSession {
    return WorkoutSession(
        id = id,
        username = username,
        title = title,
        type = type,
        scheduledDate = scheduledDate,
        plannedDurationMinutes = plannedDurationMinutes,
        location = location,
        startTime = startTime,
        isCompleted = isCompleted,
        rpeScore = rpeScore,
        actualDurationMinutes = actualDurationMinutes,
        completedAt = completedAt,
        description = description
    )
}

fun WorkoutSession.toEntity(): WorkoutSessionEntity {
    return WorkoutSessionEntity(
        id = id,
        username = username,
        title = title,
        type = type,
        scheduledDate = scheduledDate,
        plannedDurationMinutes = plannedDurationMinutes,
        location = location,
        startTime = startTime,
        isCompleted = isCompleted,
        rpeScore = rpeScore,
        actualDurationMinutes = actualDurationMinutes,
        completedAt = completedAt,
        description = description
    )
}

fun InjuryRecordEntity.toDomain(): InjuryRecord {
    return InjuryRecord(
        id = id,
        username = username,
        bodyPart = bodyPart,
        injuryDate = injuryDate,
        isRecovered = isRecovered,
        notes = notes
    )
}

fun InjuryRecord.toEntity(): InjuryRecordEntity {
    return InjuryRecordEntity(
        id = id,
        username = username,
        bodyPart = bodyPart,
        injuryDate = injuryDate,
        isRecovered = isRecovered,
        notes = notes
    )
}