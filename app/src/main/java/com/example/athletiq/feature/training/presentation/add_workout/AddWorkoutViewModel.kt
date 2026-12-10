package com.example.athletiq.feature.training.presentation.add_workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.profile.data.repository.UserPreferencesRepository
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AddWorkoutUiState(
    val title: String = "",
    val type: WorkoutType = WorkoutType.TENNIS_PRACTICE,
    val date: LocalDate = LocalDate.now(),
    val durationMinutes: Int = 60,
    val location: String = "",
    val startTime: String = "",
    val isSaved: Boolean = false
)

@HiltViewModel
class AddWorkoutViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddWorkoutUiState())
    val uiState: StateFlow<AddWorkoutUiState> = _uiState.asStateFlow()

    fun initDate(selectedDateIso: String) {
        if (selectedDateIso.isNotBlank()) {
            try {
                val date = LocalDate.parse(selectedDateIso)
                _uiState.update { it.copy(date = date) }
            } catch (_: Exception) {}
        }
    }

    fun resetState() {
        _uiState.value = AddWorkoutUiState()
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateType(type: WorkoutType) {
        _uiState.update { current ->
            val isDefaultTitle = current.title.isBlank() || 
                current.title == "Dzień regeneracji" || 
                current.title == "Sesja mentalna"

            val newTitle = when {
                type == WorkoutType.RECOVERY && isDefaultTitle -> "Dzień regeneracji"
                type == WorkoutType.MENTAL && isDefaultTitle -> "Sesja mentalna"
                type != WorkoutType.RECOVERY && type != WorkoutType.MENTAL && isDefaultTitle -> ""
                else -> current.title
            }

            val newDuration = when (type) {
                WorkoutType.RECOVERY -> 0
                WorkoutType.MENTAL -> if (current.durationMinutes == 60 || current.durationMinutes == 0) 15 else current.durationMinutes
                else -> if (current.durationMinutes == 0) 60 else current.durationMinutes
            }

            current.copy(
                type = type,
                title = newTitle,
                durationMinutes = newDuration
            )
        }
    }

    fun updateDate(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun updateDuration(durationMinutes: Int) {
        _uiState.update { it.copy(durationMinutes = durationMinutes) }
    }

    fun updateLocation(location: String) {
        _uiState.update { it.copy(location = location) }
    }

    fun updateStartTime(startTime: String) {
        _uiState.update { it.copy(startTime = startTime) }
    }

    fun saveSession() {
        val current = _uiState.value
        val titleToSave = current.title.ifBlank {
            when (current.type) {
                WorkoutType.RECOVERY -> "Dzień regeneracji"
                WorkoutType.MENTAL -> "Sesja mentalna"
                else -> return
            }
        }

        viewModelScope.launch {
            val username = userPreferencesRepository.userProfile.first().username
            val session = WorkoutSession(
                username = username,
                title = titleToSave,
                type = current.type,
                scheduledDate = current.date,
                plannedDurationMinutes = current.durationMinutes,
                location = if (current.type == WorkoutType.RECOVERY || current.type == WorkoutType.MENTAL) "" else current.location,
                startTime = if (current.type == WorkoutType.RECOVERY) "" else current.startTime
            )
            trainingRepository.saveSession(session)
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}