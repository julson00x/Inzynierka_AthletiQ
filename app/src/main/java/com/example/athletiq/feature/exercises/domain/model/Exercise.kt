package com.example.athletiq.feature.exercises.domain.model

import com.example.athletiq.feature.exercises.data.local.entity.ExerciseCategory

data class Exercise(
    val id: Long = 0,
    val title: String,
    val category: ExerciseCategory,
    val targetMuscleOrSkill: String,
    val instructions: String,
    val mediaUrl: String? = null
)