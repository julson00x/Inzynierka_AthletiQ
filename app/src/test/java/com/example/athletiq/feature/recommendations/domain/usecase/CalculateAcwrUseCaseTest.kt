package com.example.athletiq.feature.recommendations.domain.usecase

import com.example.athletiq.feature.profile.domain.model.PlayerLevel
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class CalculateAcwrUseCaseTest {

    private lateinit var useCase: CalculateAcwrUseCase
    private val today = LocalDate.now()

    @Before
    fun setUp() {
        useCase = CalculateAcwrUseCase()
    }

    @Test
    fun calculateAcwr_noWorkouts_returnsUnderTrainingZone() {
        val result = useCase(
            currentDate = today,
            allWorkouts = emptyList(),
            userLevel = PlayerLevel.AMATEUR
        )

        assertEquals(AcwrZone.UNDER_TRAINING, result.zone)
        assertEquals("Niskie obciążenie", result.title)
        assertTrue(result.acwrValue < PlayerLevel.AMATEUR.minSweetSpot)
    }

    @Test
    fun calculateAcwr_extremeHighLoadSpike_returnsDangerZone() {
        // Low baseline load for 21 days (90 AU/day)
        val lowLoadWorkouts = (0..20).map { dayOffset ->
            WorkoutSession(
                id = dayOffset.toLong(),
                title = "Lekki trucht",
                type = WorkoutType.CONDITIONING,
                scheduledDate = today.minusDays((27 - dayOffset).toLong()),
                plannedDurationMinutes = 30,
                actualDurationMinutes = 30,
                rpeScore = 3, // 90 AU
                isCompleted = true
            )
        }

        // Extreme spike in acute load over the last 7 days (1200 AU/day)
        val spikeWorkouts = (21..27).map { dayOffset ->
            WorkoutSession(
                id = dayOffset.toLong(),
                title = "Ciężki mecz ligowy RPE 10",
                type = WorkoutType.TENNIS_MATCH,
                scheduledDate = today.minusDays((27 - dayOffset).toLong()),
                plannedDurationMinutes = 120,
                actualDurationMinutes = 120,
                rpeScore = 10, // 1200 AU
                isCompleted = true
            )
        }

        val result = useCase(
            currentDate = today,
            allWorkouts = lowLoadWorkouts + spikeWorkouts,
            userLevel = PlayerLevel.AMATEUR
        )

        // Acute load spiked rapidly relative to chronic baseline
        assertTrue(result.acwrValue > PlayerLevel.AMATEUR.dangerThreshold)
        assertEquals(AcwrZone.DANGER_ZONE, result.zone)
        assertEquals("Strefa zagrożenia", result.title)
    }

    @Test
    fun calculateAcwr_activeInjury_lowersThresholdsAndAddsProtectionText() {
        val activeInjury = InjuryRecord(
            id = 1,
            username = "rafal",
            bodyPart = "Bark",
            injuryDate = today.minusDays(10),
            isRecovered = false,
            notes = "Uraz stożka rotatorów"
        )

        val resultWithInjury = useCase(
            currentDate = today,
            allWorkouts = emptyList(),
            userLevel = PlayerLevel.AMATEUR,
            latestActiveInjury = activeInjury
        )

        val resultWithoutInjury = useCase(
            currentDate = today,
            allWorkouts = emptyList(),
            userLevel = PlayerLevel.AMATEUR,
            latestActiveInjury = null
        )

        // Lower threshold due to 0.15 penalty
        assertTrue(resultWithInjury.adjustedSweetSpotMax < resultWithoutInjury.adjustedSweetSpotMax)
        assertTrue(resultWithInjury.adjustedDangerThreshold < resultWithoutInjury.adjustedDangerThreshold)
        assertNotNull(resultWithInjury.activeInjuryProtectionText)
        assertTrue(resultWithInjury.activeInjuryProtectionText!!.contains("Bark"))
    }

    @Test
    fun calculateAcwr_poorMorningWellness_lowersThresholds() {
        val poorWellness = DailyWellnessEntity(
            date = today,
            username = "rafal",
            sleepQuality = 1,
            muscleSoreness = 1,
            mood = 2,
            stressLevel = 2 // Total score = 6 <= 10
        )

        val resultPoor = useCase(
            currentDate = today,
            allWorkouts = emptyList(),
            userLevel = PlayerLevel.AMATEUR,
            todayWellness = poorWellness
        )

        val resultNormal = useCase(
            currentDate = today,
            allWorkouts = emptyList(),
            userLevel = PlayerLevel.AMATEUR,
            todayWellness = null
        )

        assertTrue(resultPoor.adjustedDangerThreshold < resultNormal.adjustedDangerThreshold)
    }

    @Test
    fun calculateAcwr_completedMentalAndRecoverySessions_addsThresholdBonus() {
        val recoverySessions = listOf(
            WorkoutSession(
                id = 1,
                title = "Wyciszenie mentalne",
                type = WorkoutType.MENTAL,
                scheduledDate = today,
                plannedDurationMinutes = 15,
                isCompleted = true
            ),
            WorkoutSession(
                id = 2,
                title = "Rozciąganie regeneracyjne",
                type = WorkoutType.RECOVERY,
                scheduledDate = today.minusDays(1),
                plannedDurationMinutes = 30,
                isCompleted = true
            )
        )

        val resultWithRecovery = useCase(
            currentDate = today,
            allWorkouts = recoverySessions,
            userLevel = PlayerLevel.AMATEUR
        )

        val resultWithoutRecovery = useCase(
            currentDate = today,
            allWorkouts = emptyList(),
            userLevel = PlayerLevel.AMATEUR
        )

        // Mental bonus = 2 * 0.03 = +0.06 bonus threshold
        assertTrue(resultWithRecovery.adjustedSweetSpotMax > resultWithoutRecovery.adjustedSweetSpotMax)
    }
}