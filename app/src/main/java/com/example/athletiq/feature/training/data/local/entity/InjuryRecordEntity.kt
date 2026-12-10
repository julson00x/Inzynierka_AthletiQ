package com.example.athletiq.feature.training.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "injury_records")
data class InjuryRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String = "",
    val bodyPart: String,
    val injuryDate: LocalDate,
    val isRecovered: Boolean = false,
    val notes: String? = null
)