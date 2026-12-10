package com.example.athletiq.feature.training.domain.model

import java.time.LocalDate

data class InjuryRecord(
    val id: Long = 0,
    val username: String = "",
    val bodyPart: String,
    val injuryDate: LocalDate,
    val isRecovered: Boolean = false,
    val notes: String? = null
)