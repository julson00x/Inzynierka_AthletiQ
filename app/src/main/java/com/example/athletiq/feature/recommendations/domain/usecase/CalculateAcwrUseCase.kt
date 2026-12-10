package com.example.athletiq.feature.recommendations.domain.usecase

import com.example.athletiq.feature.profile.domain.model.PlayerLevel
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

enum class AcwrZone {
    UNDER_TRAINING, // rawAcwr < minSweetSpot
    SWEET_SPOT,     // minSweetSpot..adjustedSweetSpotMax
    BUFFER_ZONE,    // adjustedSweetSpotMax..adjustedDangerThreshold
    DANGER_ZONE     // >= adjustedDangerThreshold
}

data class AcwrResult(
    val acwrValue: Float,
    val ewmaAcute: Float,
    val ewmaChronic: Float,
    val zone: AcwrZone,
    val title: String,
    val message: String,
    val adjustedSweetSpotMax: Float,
    val adjustedDangerThreshold: Float,
    val activeInjuryProtectionText: String? = null
)

class CalculateAcwrUseCase @Inject constructor() {

    operator fun invoke(
        currentDate: LocalDate,
        allWorkouts: List<WorkoutSession>,
        userLevel: PlayerLevel = PlayerLevel.AMATEUR,
        latestActiveInjury: InjuryRecord? = null,
        todayWellness: DailyWellnessEntity? = null
    ): AcwrResult {
        val physicalWorkouts = allWorkouts.filter {
            it.type != WorkoutType.MENTAL && it.type != WorkoutType.RECOVERY
        }.groupBy { it.scheduledDate }

        // Constants for EWMA
        val lambdaAcute = 2f / 8f
        val lambdaChronic = 2f / 29f

        var ewmaAcute = userLevel.baselineDailyLoad
        var ewmaChronic = userLevel.baselineDailyLoad

        // Day by day loop for the 28-day window
        val startDate = currentDate.minusDays(27)
        for (i in 0..27) {
            val date = startDate.plusDays(i.toLong())
            val dailySessions = physicalWorkouts[date] ?: emptyList()
            // Only completed workouts contribute to physical training load
            val dailyLoad = dailySessions.filter { it.isCompleted }.sumOf {
                (it.rpeScore) * (it.actualDurationMinutes ?: it.plannedDurationMinutes)
            }.toFloat()

            ewmaAcute = (dailyLoad * lambdaAcute) + ((1f - lambdaAcute) * ewmaAcute)
            ewmaChronic = (dailyLoad * lambdaChronic) + ((1f - lambdaChronic) * ewmaChronic)
        }

        // Apply realistic chronic floor for sparse workout histories
        val effectiveChronic = maxOf(ewmaChronic, userLevel.baselineDailyLoad * 0.8f)
        val rawAcwr = if (effectiveChronic > 0f) ewmaAcute / effectiveChronic else 1.0f

        // Base Thresholds from PlayerLevel
        val minSweetSpot = userLevel.minSweetSpot
        var adjustedSweetSpotMax = userLevel.maxSweetSpot
        var adjustedDangerThreshold = userLevel.dangerThreshold

        // Modifier A - Injury Protection
        var activeInjuryProtectionText: String? = null
        if (latestActiveInjury != null && !latestActiveInjury.isRecovered && !latestActiveInjury.injuryDate.isAfter(currentDate)) {
            val daysSinceInjury = ChronoUnit.DAYS.between(latestActiveInjury.injuryDate, currentDate)
            val penalty = when {
                daysSinceInjury <= 30 -> 0.15f
                daysSinceInjury in 31..90 -> 0.08f
                else -> 0f
            }
            if (penalty > 0f) {
                adjustedSweetSpotMax -= penalty
                adjustedDangerThreshold -= penalty
                activeInjuryProtectionText = "Aktywna ochrona: ${latestActiveInjury.bodyPart} (limit obniżony o ${"%.2f".format(penalty)})"
            }
        }

        // Modifier B - Morning Wellness (totalScore range 4-20)
        if (todayWellness != null) {
            val totalScore = todayWellness.sleepQuality + todayWellness.muscleSoreness + todayWellness.mood + todayWellness.stressLevel
            when {
                totalScore <= 10 -> {
                    adjustedSweetSpotMax -= 0.15f
                    adjustedDangerThreshold -= 0.15f
                }
                totalScore in 11..13 -> {
                    adjustedSweetSpotMax -= 0.08f
                    adjustedDangerThreshold -= 0.08f
                }
                totalScore >= 18 -> {
                    adjustedDangerThreshold += 0.05f
                }
            }
        }

        // Modifier C - Mental & Recovery Sessions (last 3 days)
        val mentalRecoveryStartDate = currentDate.minusDays(2)
        val mentalRecoveryCount = allWorkouts.count { session ->
            (session.type == WorkoutType.MENTAL || session.type == WorkoutType.RECOVERY) &&
                    session.isCompleted &&
                    !session.scheduledDate.isBefore(mentalRecoveryStartDate) &&
                    !session.scheduledDate.isAfter(currentDate)
        }
        val mentalBonus = (mentalRecoveryCount * 0.03f).coerceAtMost(0.09f)
        adjustedSweetSpotMax += mentalBonus
        adjustedDangerThreshold += mentalBonus

        // Threshold Bounds Protection
        adjustedSweetSpotMax = maxOf(adjustedSweetSpotMax, minSweetSpot + 0.05f)
        adjustedDangerThreshold = maxOf(adjustedDangerThreshold, adjustedSweetSpotMax + 0.05f)

        // Classify Zone (Clean Polish Titles)
        val (zone, title, message) = when {
            rawAcwr < minSweetSpot -> Triple(
                AcwrZone.UNDER_TRAINING,
                "Niskie obciążenie",
                "Twoje obciążenie mocno spadło. Zadbaj o regularność, aby nie stracić formy!"
            )
            rawAcwr <= adjustedSweetSpotMax -> Triple(
                AcwrZone.SWEET_SPOT,
                "Strefa optymalna",
                "Świetna robota! Twój plan treningowy jest bezpieczny i efektywny."
            )
            rawAcwr <= adjustedDangerThreshold -> Triple(
                AcwrZone.BUFFER_ZONE,
                "Strefa podwyższonego ryzyka",
                "Uwaga: Zwiększasz intensywność. Monitoruj swoje zmęczenie."
            )
            else -> Triple(
                AcwrZone.DANGER_ZONE,
                "Strefa zagrożenia",
                "Zwolnij! Ryzyko kontuzji drastycznie wzrosło. Zaplanuj dzień regeneracji."
            )
        }

        return AcwrResult(
            acwrValue = rawAcwr,
            ewmaAcute = ewmaAcute,
            ewmaChronic = ewmaChronic,
            zone = zone,
            title = title,
            message = message,
            adjustedSweetSpotMax = adjustedSweetSpotMax,
            adjustedDangerThreshold = adjustedDangerThreshold,
            activeInjuryProtectionText = activeInjuryProtectionText
        )
    }
}