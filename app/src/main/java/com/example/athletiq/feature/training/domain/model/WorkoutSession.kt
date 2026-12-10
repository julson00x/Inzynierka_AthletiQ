package com.example.athletiq.feature.training.domain.model

import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import java.time.LocalDate
import java.time.LocalDateTime

data class WorkoutSession(
    val id: Long = 0,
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