package com.example.athletiq.navigation

import kotlinx.serialization.Serializable

@Serializable data object AuthRoute
@Serializable data object LoginRoute
@Serializable data object ProfileCreationRoute

@Serializable 
data class OnboardingRoute(
    val username: String,
    val email: String = "",
    val password: String,
    val firstName: String,
    val lastName: String,
    val dob: String
)

@Serializable data object TrainingPlannerRoute
@Serializable data object StatisticsRoute
@Serializable data object ExerciseLibraryRoute
@Serializable data object ProfileRoute
@Serializable 
data class AddWorkoutRoute(
    val selectedDateIso: String = ""
)
@Serializable data object MindfulnessPlayerRoute
@Serializable data object InjuryRegisterRoute