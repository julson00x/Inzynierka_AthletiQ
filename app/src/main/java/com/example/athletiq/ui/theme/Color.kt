package com.example.athletiq.ui.theme

import androidx.compose.ui.graphics.Color

// Heritage Tennis & Van Gogh ("Souvenir de Mauve") Palette

// Base Backgrounds & Surfaces (Warm Sand & Creamy Parchment)
val BackgroundLight = Color(0xFFF8F5F1)
val SurfaceLight = Color(0xFFF1ECE5)
val SurfaceVariantLight = Color(0xFFE6DDD2)

// Typography & Content Colors
val OnBackgroundLight = Color(0xFF1E242B) // Deep warm graphite
val OnSurfaceVariantLight = Color(0xFF5A626A) // Muted slate
val OutlineSubtle = Color(0xFFD9C2AB).copy(alpha = 0.45f) // Sand beige border

// Accent & Brand Colors (Van Gogh Muted Sky Blue, Terracotta, Warm Earth)
val PrimaryBlue = Color(0xFF4A7296)
val PrimaryContainerBlue = Color(0xFFD6E2EC)
val SecondaryTerracotta = Color(0xFF8C5151)
val TertiaryEarth = Color(0xFF8C6746)

// ACWR Scientific Zone Colors (Muted Fine-Art Tones)
val ZoneUnderTraining = Color(0xFF6B90BF)
val ZoneSweetSpot = Color(0xFF637348)
val ZoneBuffer = Color(0xFFC29B61)
val ZoneDanger = Color(0xFF9E4747)

// Legacy Aliases mapped to Heritage Palette for backward compatibility
val VelvetMidnight = BackgroundLight
val SmokedCharcoal = SurfaceLight
val ObsidianElevated = SurfaceLight
val HairlineBorder = OutlineSubtle

val MindfulViolet = PrimaryBlue
val MindfulVioletLight = PrimaryContainerBlue
val SereneCyan = PrimaryBlue
val SereneCyanLight = PrimaryContainerBlue
val MindfulEmerald = ZoneSweetSpot
val MindfulEmeraldLight = ZoneSweetSpot

val CautionAmber = ZoneBuffer
val SoftCrimson = ZoneDanger

val CrispWhite = OnBackgroundLight
val MutedCoolGray = OnSurfaceVariantLight
val DeepGray = OnSurfaceVariantLight