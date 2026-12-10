package com.example.athletiq.feature.exercises.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ExerciseCategory {
    TENNIS, STRENGTH, CONDITIONING, MOBILITY, MENTAL
}

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: ExerciseCategory,
    val targetMuscleOrSkill: String,
    val instructions: String,
    val mediaUrl: String? = null
)