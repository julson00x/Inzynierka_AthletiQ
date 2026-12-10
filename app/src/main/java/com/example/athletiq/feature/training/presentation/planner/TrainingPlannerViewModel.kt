package com.example.athletiq.feature.training.presentation.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.profile.data.repository.UserPreferencesRepository
import com.example.athletiq.feature.profile.domain.model.UserProfile
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import com.example.athletiq.feature.wellness.domain.repository.WellnessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

data class TrainingPlannerUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentWeek: List<LocalDate> = emptyList(),
    val allWorkoutsForWeek: List<WorkoutSession> = emptyList(),
    val allWorkoutsFor28Days: List<WorkoutSession> = emptyList(),
    val workoutsForSelectedDate: List<WorkoutSession> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val todayWellness: DailyWellnessEntity? = null,
    val latestActiveInjury: InjuryRecord? = null
)

@HiltViewModel
class TrainingPlannerViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository,
    private val wellnessRepository: WellnessRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<TrainingPlannerUiState> = combine(
        _selectedDate,
        userPreferencesRepository.userProfile
    ) { date, profile ->
        Pair(date, profile)
    }.flatMapLatest { (date, profile) ->
        val today = LocalDate.now()
        val startOfWeek = date.with(DayOfWeek.MONDAY)
        val endOfWeek = date.with(DayOfWeek.SUNDAY)
        val chronicStartDate = startOfWeek.minusDays(21)
        val weekDates = (0..6).map { startOfWeek.plusDays(it.toLong()) }

        combine(
            trainingRepository.getWeeklyMicrocycleForUser(profile.username, chronicStartDate, endOfWeek),
            wellnessRepository.observeDailyWellnessForDateForUser(profile.username, date),
            trainingRepository.getAllInjuryRecordsForUser(profile.username)
        ) { workouts28Days, wellness, injuries ->
            val activeInjury = injuries.firstOrNull { !it.isRecovered && !it.injuryDate.isAfter(today) }
            val workoutsThisWeek = workouts28Days.filter { 
                !it.scheduledDate.isBefore(startOfWeek) && !it.scheduledDate.isAfter(endOfWeek) 
            }

            TrainingPlannerUiState(
                selectedDate = date,
                currentWeek = weekDates,
                allWorkoutsForWeek = workoutsThisWeek,
                allWorkoutsFor28Days = workouts28Days,
                workoutsForSelectedDate = workoutsThisWeek.filter { it.scheduledDate == date },
                userProfile = profile,
                todayWellness = wellness,
                latestActiveInjury = activeInjury
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TrainingPlannerUiState()
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun previousWeek() {
        _selectedDate.value = _selectedDate.value.minusWeeks(1)
    }

    fun nextWeek() {
        _selectedDate.value = _selectedDate.value.plusWeeks(1)
    }

    fun toggleWorkoutCompletion(session: WorkoutSession, isCompleted: Boolean) {
        viewModelScope.launch {
            val updated = session.copy(
                isCompleted = isCompleted,
                completedAt = if (isCompleted) LocalDateTime.now() else null
            )
            trainingRepository.saveSession(updated)
        }
    }

    fun savePostWorkoutLog(session: WorkoutSession, rpeScore: Int, actualDurationMinutes: Int) {
        viewModelScope.launch {
            val updated = session.copy(
                isCompleted = true,
                rpeScore = rpeScore,
                actualDurationMinutes = actualDurationMinutes,
                completedAt = LocalDateTime.now()
            )
            trainingRepository.saveSession(updated)
        }
    }

    fun saveDailyWellness(wellness: DailyWellnessEntity) {
        viewModelScope.launch {
            val username = userPreferencesRepository.userProfile.first().username
            wellnessRepository.saveDailyWellness(wellness.copy(username = username))
        }
    }

    fun updateWorkoutSession(updatedSession: WorkoutSession) {
        viewModelScope.launch {
            trainingRepository.saveSession(updatedSession)
        }
    }

    fun deleteWorkoutSession(sessionId: Long) {
        viewModelScope.launch {
            trainingRepository.deleteSession(sessionId)
        }
    }
}