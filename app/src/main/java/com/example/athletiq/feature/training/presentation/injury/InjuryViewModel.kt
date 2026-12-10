package com.example.athletiq.feature.training.presentation.injury

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.profile.data.repository.UserPreferencesRepository
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class InjuryViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val injuries: StateFlow<List<InjuryRecord>> = userPreferencesRepository.userProfile
        .flatMapLatest { profile ->
            trainingRepository.getAllInjuryRecordsForUser(profile.username)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addInjury(bodyPart: String, injuryDate: LocalDate, notes: String?) {
        viewModelScope.launch {
            val username = userPreferencesRepository.userProfile.first().username
            val record = InjuryRecord(
                username = username,
                bodyPart = bodyPart,
                injuryDate = injuryDate,
                isRecovered = false,
                notes = notes
            )
            trainingRepository.addInjuryRecord(record)
        }
    }

    fun markAsRecovered(id: Long) {
        viewModelScope.launch {
            trainingRepository.markInjuryAsRecovered(id)
        }
    }
}