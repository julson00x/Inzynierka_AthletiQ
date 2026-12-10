package com.example.athletiq.feature.training.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.athletiq.feature.profile.data.repository.UserPreferencesRepository
import com.example.athletiq.feature.recommendations.domain.usecase.AcwrZone
import com.example.athletiq.feature.recommendations.domain.usecase.CalculateAcwrUseCase
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.domain.repository.TrainingRepository
import com.example.athletiq.feature.wellness.domain.repository.WellnessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

enum class TimePeriod(val label: String, val daysCount: Int) {
    DAYS_7("Ostatnie 7 dni", 7),
    DAYS_28("Ostatnie 28 dni", 28)
}

data class AcwrDayPoint(
    val date: LocalDate,
    val acwrValue: Float,
    val zone: AcwrZone
)

data class SrpeDayPoint(
    val date: LocalDate,
    val loadAu: Float
)

data class WellnessDayPoint(
    val date: LocalDate,
    val totalScore: Int? // null if no report recorded for this day
)

data class StatisticsUiState(
    val period: TimePeriod = TimePeriod.DAYS_7,
    val averageAcwr: Float = 0f,
    val totalSrpeAu: Float = 0f,
    val averageWellnessScore: Float = 0f,
    val acwrHistory: List<AcwrDayPoint> = emptyList(),
    val srpeHistory: List<SrpeDayPoint> = emptyList(),
    val wellnessHistory: List<WellnessDayPoint> = emptyList(),
    val minSweetSpot: Float = 0.80f,
    val maxSweetSpot: Float = 1.25f,
    val dangerThreshold: Float = 1.40f,
    val isLoading: Boolean = false,
    val hasData: Boolean = false
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val trainingRepository: TrainingRepository,
    private val wellnessRepository: WellnessRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(TimePeriod.DAYS_7)
    private val calculateAcwrUseCase = CalculateAcwrUseCase()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<StatisticsUiState> = combine(
        _selectedPeriod,
        userPreferencesRepository.userProfile
    ) { period, profile ->
        Pair(period, profile)
    }.flatMapLatest { (period, profile) ->
        val today = LocalDate.now()
        // Align end date with current week Sunday so 7-day view equals current week (Pn-Nd)
        val currentWeekSunday = today.plusDays((7 - today.dayOfWeek.value).toLong())
        val startDate = currentWeekSunday.minusDays((period.daysCount - 1).toLong())
        val fetchStartDate = currentWeekSunday.minusDays(60) // 60 days of history for EWMA calculation

        combine(
            trainingRepository.getWeeklyMicrocycleForUser(profile.username, fetchStartDate, currentWeekSunday),
            wellnessRepository.observeWellnessBetweenDatesForUser(profile.username, fetchStartDate, currentWeekSunday),
            trainingRepository.getAllInjuryRecordsForUser(profile.username)
        ) { workouts60Days, wellness60Days, injuries ->
            val activeInjury = injuries.firstOrNull { !it.isRecovered && !it.injuryDate.isAfter(today) }
            val acwrDayPoints = mutableListOf<AcwrDayPoint>()
            val srpeDayPoints = mutableListOf<SrpeDayPoint>()
            val wellnessDayPoints = mutableListOf<WellnessDayPoint>()

            val physicalWorkouts = workouts60Days.filter {
                it.type != WorkoutType.MENTAL && it.type != WorkoutType.RECOVERY
            }.groupBy { it.scheduledDate }

            val wellnessMap = wellness60Days.associateBy { it.date }

            for (i in 0 until period.daysCount) {
                val date = startDate.plusDays(i.toLong())
                
                // Daily sRPE
                val dailySessions = physicalWorkouts[date] ?: emptyList()
                val dailySrpe = dailySessions.filter { it.isCompleted }.sumOf {
                    (it.rpeScore) * (it.actualDurationMinutes ?: it.plannedDurationMinutes)
                }.toFloat()
                srpeDayPoints.add(SrpeDayPoint(date, dailySrpe))

                // Daily Wellness
                val wellness = wellnessMap[date]
                val score = wellness?.let {
                    it.sleepQuality + it.muscleSoreness + it.mood + it.stressLevel
                }
                wellnessDayPoints.add(WellnessDayPoint(date, score))

                // ACWR Result for this day
                val acwrRes = calculateAcwrUseCase(
                    currentDate = date,
                    allWorkouts = workouts60Days,
                    userLevel = profile.playerLevel,
                    latestActiveInjury = activeInjury,
                    todayWellness = wellness
                )
                acwrDayPoints.add(AcwrDayPoint(date, acwrRes.acwrValue, acwrRes.zone))
            }

            val recordedWellnessScores = wellnessDayPoints.mapNotNull { it.totalScore }
            val hasData = srpeDayPoints.any { it.loadAu > 0f } || recordedWellnessScores.isNotEmpty()
            val avgAcwr = if (acwrDayPoints.isNotEmpty()) acwrDayPoints.map { it.acwrValue }.average().toFloat() else 1.0f
            val totalAu = srpeDayPoints.sumOf { it.loadAu.toDouble() }.toFloat()
            val avgWellness = if (recordedWellnessScores.isNotEmpty()) recordedWellnessScores.average().toFloat() else 0f

            // Latest thresholds
            val latestRes = calculateAcwrUseCase(
                currentDate = today,
                allWorkouts = workouts60Days,
                userLevel = profile.playerLevel,
                latestActiveInjury = activeInjury,
                todayWellness = wellnessMap[today]
            )

            StatisticsUiState(
                period = period,
                averageAcwr = avgAcwr,
                totalSrpeAu = totalAu,
                averageWellnessScore = avgWellness,
                acwrHistory = acwrDayPoints,
                srpeHistory = srpeDayPoints,
                wellnessHistory = wellnessDayPoints,
                minSweetSpot = profile.playerLevel.minSweetSpot,
                maxSweetSpot = latestRes.adjustedSweetSpotMax,
                dangerThreshold = latestRes.adjustedDangerThreshold,
                hasData = hasData
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState(isLoading = true)
    )

    fun selectPeriod(period: TimePeriod) {
        _selectedPeriod.value = period
    }
}