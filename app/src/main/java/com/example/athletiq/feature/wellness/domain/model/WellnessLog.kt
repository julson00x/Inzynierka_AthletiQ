package com.example.athletiq.feature.wellness.domain.model

import java.time.LocalDate

data class WellnessLog(
    val id: Long = 0,
    val date: LocalDate,
    val rpeScore: Int,
    val actualDurationMinutes: Int,
    val readinessScore: Int,
    val sleepQuality: Int,
    val muscleSoreness: Int,
    val notes: String? = null,
    val relatedWorkoutId: Long? = null
)