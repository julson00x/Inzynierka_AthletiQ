package com.example.athletiq.feature.training.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_wellness")
data class DailyWellnessEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String = "",
    val date: LocalDate,
    val sleepQuality: Int,
    val muscleSoreness: Int,
    val mood: Int,
    val stressLevel: Int
)