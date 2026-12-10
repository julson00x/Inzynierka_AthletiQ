package com.example.athletiq.feature.exercises.data.mapper

import com.example.athletiq.feature.exercises.data.local.entity.ExerciseEntity
import com.example.athletiq.feature.exercises.domain.model.Exercise

fun ExerciseEntity.toDomain(): Exercise {
    return Exercise(
        id = id,
        title = title,
        category = category,
        targetMuscleOrSkill = targetMuscleOrSkill,
        instructions = instructions,
        mediaUrl = mediaUrl
    )
}

fun Exercise.toEntity(): ExerciseEntity {
    return ExerciseEntity(
        id = id,
        title = title,
        category = category,
        targetMuscleOrSkill = targetMuscleOrSkill,
        instructions = instructions,
        mediaUrl = mediaUrl
    )
}