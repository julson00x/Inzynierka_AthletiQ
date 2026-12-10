package com.example.athletiq.feature.profile.domain.model

enum class PlayerLevel(
    val polishLabel: String,
    val baselineDailyLoad: Float,
    val minSweetSpot: Float,
    val maxSweetSpot: Float,
    val dangerThreshold: Float
) {
    AMATEUR(
        polishLabel = "Tenisista Amator / Liga amatorska",
        baselineDailyLoad = 25f,
        minSweetSpot = 0.80f,
        maxSweetSpot = 1.25f,
        dangerThreshold = 1.40f
    ),
    PRO(
        polishLabel = "Zawodnik Wyczynowy / Turniejowy",
        baselineDailyLoad = 70f,
        minSweetSpot = 0.85f,
        maxSweetSpot = 1.35f,
        dangerThreshold = 1.50f
    )
}