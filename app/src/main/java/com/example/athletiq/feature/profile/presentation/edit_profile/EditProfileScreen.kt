package com.example.athletiq.feature.profile.presentation.edit_profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.athletiq.feature.profile.domain.model.UserProfile
import com.example.athletiq.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
    currentProfile: UserProfile,
    onSaveProfile: (sport: String, skillLevel: String, availability: Set<String>, goals: Set<String>, injuries: Set<String>) -> Unit,
    onBackClick: () -> Unit
) {
    var selectedSport by remember { mutableStateOf(currentProfile.sport.ifBlank { "Tenis" }) }
    var selectedSkillLevel by remember { mutableStateOf(currentProfile.skillLevel) }
    var selectedAvailability by remember { mutableStateOf(currentProfile.trainingAvailability) }
    var selectedGoals by remember { mutableStateOf(currentProfile.primaryGoals) }

    Scaffold(
        containerColor = SurfaceLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edytuj profil sportowy",
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundLight
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz", tint = OnSurfaceVariantLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        },
        bottomBar = {
            Surface(
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = {
                            onSaveProfile(
                                selectedSport,
                                selectedSkillLevel,
                                selectedAvailability,
                                selectedGoals,
                                currentProfile.injuryHistory // Preserve existing injuries without editing here
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SecondaryTerracotta
                        )
                    ) {
                        Text(
                            text = "Zapisz zmiany",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Sport
            val sports = listOf("Tenis", "Piłka nożna", "Bieganie", "Koszykówka", "Siłownia", "Inny")
            Column {
                Text(
                    "GŁÓWNY SPORT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sports.forEach { sport ->
                        ZenChip(
                            selected = selectedSport == sport,
                            onClick = { selectedSport = sport },
                            label = sport,
                            activeColor = PrimaryBlue
                        )
                    }
                }
            }

            // Training Availability
            val days = listOf("Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek", "Sobota", "Niedziela")
            Column {
                Text(
                    "DOSTĘPNOŚĆ CZASOWA",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = ZoneSweetSpot
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    days.forEach { day ->
                        val isSelected = selectedAvailability.contains(day)
                        ZenChip(
                            selected = isSelected,
                            onClick = {
                                selectedAvailability = if (isSelected) selectedAvailability - day else selectedAvailability + day
                            },
                            label = day,
                            activeColor = ZoneSweetSpot
                        )
                    }
                }
            }

            // Goals
            val goals = listOf("Zwiększenie zwrotności", "Profilaktyka kontuzji", "Wytrzymałość meczowa", "Większa siła i moc")
            Column {
                Text(
                    "CELE TRENINGOWE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = SecondaryTerracotta
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    goals.forEach { goal ->
                        val isSelected = selectedGoals.contains(goal)
                        ZenChip(
                            selected = isSelected,
                            onClick = {
                                selectedGoals = if (isSelected) selectedGoals - goal else selectedGoals + goal
                            },
                            label = goal,
                            activeColor = SecondaryTerracotta
                        )
                    }
                }
            }
        }
    }
}