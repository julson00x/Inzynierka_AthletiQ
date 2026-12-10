package com.example.athletiq.feature.profile.domain.model

data class UserProfile(
    val username: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val dob: String = "",
    val sport: String = "Tenis",
    val skillLevel: String = "",
    val playerLevel: PlayerLevel = PlayerLevel.AMATEUR,
    val trainingAvailability: Set<String> = emptySet(),
    val primaryGoals: Set<String> = emptySet(),
    val injuryHistory: Set<String> = emptySet(),
    val avatarUri: String? = null
)