package com.example.athletiq.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.profile.data.repository.UserPreferencesRepository
import com.example.athletiq.feature.profile.domain.model.PlayerLevel
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class OnboardingState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val dob: String = "",
    val sport: String = "Tenis",
    val skillLevel: String = "",
    val playerLevel: PlayerLevel = PlayerLevel.AMATEUR,
    val hadInjuryInLast3Months: Boolean = false,
    val injuryBodyPart: String = "Bark",
    val injuryDate: LocalDate = LocalDate.now(),
    val selectedGoals: Set<String> = emptySet(),
    val selectedInjuries: Set<String> = emptySet(),
    val selectedAvailability: Set<String> = emptySet(),
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    fun setProfileData(username: String, email: String, password: String, firstName: String, lastName: String, dob: String) {
        _state.update { 
            it.copy(
                username = username,
                email = email,
                password = password,
                firstName = firstName,
                lastName = lastName,
                dob = dob
            ) 
        }
    }

    fun updateSkillLevel(skillLevel: String) {
        _state.update { it.copy(skillLevel = skillLevel) }
    }

    fun updatePlayerLevel(playerLevel: PlayerLevel) {
        _state.update { it.copy(playerLevel = playerLevel) }
    }

    fun updateInjuryStatus(hadInjury: Boolean) {
        _state.update { it.copy(hadInjuryInLast3Months = hadInjury) }
    }

    fun updateInjuryBodyPart(bodyPart: String) {
        _state.update { it.copy(injuryBodyPart = bodyPart) }
    }

    fun updateInjuryDate(date: LocalDate) {
        _state.update { it.copy(injuryDate = date) }
    }

    fun toggleGoal(goal: String) {
        _state.update { 
            val newGoals = if (it.selectedGoals.contains(goal)) {
                it.selectedGoals - goal
            } else {
                it.selectedGoals + goal
            }
            it.copy(selectedGoals = newGoals)
        }
    }

    fun toggleAvailability(day: String) {
        _state.update { 
            val newAvailability = if (it.selectedAvailability.contains(day)) {
                it.selectedAvailability - day
            } else {
                it.selectedAvailability + day
            }
            it.copy(selectedAvailability = newAvailability)
        }
    }

    fun saveOnboardingData() {
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val currentState = _state.value
            
            userPreferencesRepository.saveOnboardingData(
                username = currentState.username,
                email = currentState.email,
                password = currentState.password,
                firstName = currentState.firstName,
                lastName = currentState.lastName,
                dob = currentState.dob,
                sport = "Tenis",
                skillLevel = currentState.skillLevel,
                playerLevel = currentState.playerLevel,
                trainingAvailability = currentState.selectedAvailability,
                primaryGoals = currentState.selectedGoals,
                injuryHistory = currentState.selectedInjuries
            )

            if (currentState.hadInjuryInLast3Months) {
                val record = InjuryRecord(
                    username = currentState.username,
                    bodyPart = currentState.injuryBodyPart,
                    injuryDate = currentState.injuryDate,
                    isRecovered = false,
                    notes = "Uraz podany podczas rejestracji"
                )
                trainingRepository.addInjuryRecord(record)
            }

            _state.update { it.copy(isSaving = false, saved = true) }
        }
    }
}