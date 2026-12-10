package com.example.athletiq.feature.mental.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MindfulnessPlayerViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository
) : ViewModel() {

    fun scheduleMentalSessionToCalendar(
        routine: MentalVisualization,
        targetDate: LocalDate,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val session = WorkoutSession(
                title = routine.title,
                type = WorkoutType.MENTAL,
                scheduledDate = targetDate,
                plannedDurationMinutes = routine.durationMinutes,
                location = "Wizualizacja",
                startTime = "19:00 - 19:15"
            )
            trainingRepository.saveSession(session)
            onSuccess()
        }
    }
}