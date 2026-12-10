package com.example.athletiq.feature.profile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.athletiq.feature.profile.domain.model.PlayerLevel

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val email: String = "",
    val password: String,
    val firstName: String,
    val lastName: String,
    val dob: String,
    val sport: String = "Tenis",
    val skillLevel: String = "",
    val playerLevel: PlayerLevel = PlayerLevel.AMATEUR,
    val trainingAvailability: Set<String> = emptySet(),
    val primaryGoals: Set<String> = emptySet(),
    val injuryHistory: Set<String> = emptySet(),
    val avatarUri: String? = null
)