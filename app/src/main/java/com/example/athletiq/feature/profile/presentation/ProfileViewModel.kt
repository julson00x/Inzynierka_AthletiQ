package com.example.athletiq.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.profile.data.repository.UserPreferencesRepository
import com.example.athletiq.feature.profile.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = userPreferencesRepository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val allUsers: StateFlow<List<UserProfile>> = userPreferencesRepository.allUsers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateProfile(
        sport: String,
        skillLevel: String,
        availability: Set<String>,
        goals: Set<String>,
        injuries: Set<String>
    ) {
        viewModelScope.launch {
            userPreferencesRepository.updateProfileDetails(
                sport = sport,
                skillLevel = skillLevel,
                trainingAvailability = availability,
                primaryGoals = goals,
                injuryHistory = injuries
            )
        }
    }

    fun updateAvatarUri(uriString: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateAvatarUri(uriString)
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            userPreferencesRepository.logout()
            onLoggedOut()
        }
    }
}