package com.example.athletiq.feature.training.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

enum class WorkoutType {
    TENNIS_PRACTICE,
    TENNIS_MATCH,
    STRENGTH,
    CONDITIONING,
    MOBILITY,
    RECOVERY,
    MENTAL
}

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String = "",
    val title: String,
    val type: WorkoutType,
    val scheduledDate: LocalDate,
    val plannedDurationMinutes: Int,
    val location: String = "",
    val startTime: String = "",
    val isCompleted: Boolean = false,
    val rpeScore: Int = 6,
    val actualDurationMinutes: Int? = null,
    val completedAt: LocalDateTime? = null,
    val description: String? = null
)