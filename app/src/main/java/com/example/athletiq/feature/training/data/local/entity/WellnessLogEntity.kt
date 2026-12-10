package com.example.athletiq.feature.training.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "wellness_logs")
data class WellnessLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    // sRPE (Session Rating of Perceived Exertion) 1-10
    val rpeScore: Int,
    // Actual duration in minutes to calculate Training Load = RPE * Duration
    val actualDurationMinutes: Int,
    // Daily Readiness/Fatigue Score 1-10 (1 = Exhausted, 10 = Fresh)
    val readinessScore: Int,
    val sleepQuality: Int, // 1-10
    val muscleSoreness: Int, // 1-10
    val notes: String? = null,
    // Optional: link to a specific workout if this log is immediately post-workout
    val relatedWorkoutId: Long? = null
)