package com.example.athletiq.feature.onboarding.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.athletiq.feature.profile.domain.model.PlayerLevel
import com.example.athletiq.feature.training.presentation.injury.bodyPartOptions
import com.example.athletiq.feature.training.presentation.planner.DateSelectionSection
import com.example.athletiq.ui.theme.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreenRoot(
    viewModel: OnboardingViewModel = hiltViewModel(),
    username: String = "",
    email: String = "",
    password: String = "",
    firstName: String = "",
    lastName: String = "",
    dob: String = "",
    onNavigateToTrainingPlanner: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.setProfileData(username, email, password, firstName, lastName, dob)
    }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            onNavigateToTrainingPlanner()
        }
    }

    OnboardingScreen(
        state = state,
        onPlayerLevelChange = viewModel::updatePlayerLevel,
        onSkillLevelChange = viewModel::updateSkillLevel,
        onInjuryStatusChange = viewModel::updateInjuryStatus,
        onInjuryBodyPartChange = viewModel::updateInjuryBodyPart,
        onInjuryDateChange = viewModel::updateInjuryDate,
        onGoalToggle = viewModel::toggleGoal,
        onAvailabilityToggle = viewModel::toggleAvailability,
        onSaveClick = viewModel::saveOnboardingData
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onPlayerLevelChange: (PlayerLevel) -> Unit,
    onSkillLevelChange: (String) -> Unit,
    onInjuryStatusChange: (Boolean) -> Unit,
    onInjuryBodyPartChange: (String) -> Unit,
    onInjuryDateChange: (LocalDate) -> Unit,
    onGoalToggle: (String) -> Unit,
    onAvailabilityToggle: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    val goalsList = listOf(
        "Zwiększenie zwrotności",
        "Profilaktyka kontuzji",
        "Wytrzymałość meczowa",
        "Większa siła i moc"
    )

    val daysList = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "KWESTIONARIUSZ GRACZA",
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = OnBackgroundLight
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundLight)
            )
        },
        bottomBar = {
            Surface(
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ZenButton(
                        onClick = onSaveClick,
                        text = if (state.isSaving) "Zapisywanie..." else "Rozpocznij przygodę z AthletiQ",
                        enabled = !state.isSaving
                    )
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Player Level (ACWR Calibration)
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "POZIOM ZAAWANSOWANIA (ACWR)",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Wybierz poziom, aby system ustalił optymalną dawkę obciążenia tygodniowego.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariantLight
                )
                Spacer(modifier = Modifier.height(12.dp))

                PlayerLevel.entries.forEach { level ->
                    val isSelected = state.playerLevel == level
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) PrimaryContainerBlue else SurfaceLight,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) PrimaryBlue else OutlineSubtle),
                        onClick = { onPlayerLevelChange(level) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = level.polishLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) PrimaryBlue else OnBackgroundLight
                            )
                        }
                    }
                }
            }

            // Injury Status in last 3 months
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "KONTUZJE W OSTATNICH 3 MIESIĄCACH",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = SecondaryTerracotta
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Czy w ciągu ostatnich 90 dni miałeś uraz, który ograniczał Twoją grę?",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariantLight
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ZenChip(
                        selected = state.hadInjuryInLast3Months,
                        onClick = { onInjuryStatusChange(true) },
                        label = "Tak, miałem uraz",
                        activeColor = SecondaryTerracotta,
                        modifier = Modifier.weight(1f)
                    )
                    ZenChip(
                        selected = !state.hadInjuryInLast3Months,
                        onClick = { onInjuryStatusChange(false) },
                        label = "Nie, brak urazów",
                        activeColor = ZoneSweetSpot,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (state.hadInjuryInLast3Months) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "WYBIERZ PARTIĘ CIAŁA",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = OnSurfaceVariantLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        bodyPartOptions.forEach { part ->
                            ZenChip(
                                selected = state.injuryBodyPart == part,
                                onClick = { onInjuryBodyPartChange(part) },
                                label = part,
                                activeColor = SecondaryTerracotta
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    DateSelectionSection(
                        selectedDate = state.injuryDate,
                        onDateSelected = onInjuryDateChange,
                        activeColor = SecondaryTerracotta
                    )
                }
            }

            // Training Goals
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CELE TRENINGOWE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = OnSurfaceVariantLight
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    goalsList.forEach { goal ->
                        val isSelected = state.selectedGoals.contains(goal)
                        ZenChip(
                            selected = isSelected,
                            onClick = { onGoalToggle(goal) },
                            label = goal,
                            activeColor = ZoneSweetSpot
                        )
                    }
                }
            }

            // Availability
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "DOSTĘPNOŚĆ NA TRENINGI",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = OnSurfaceVariantLight
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    daysList.forEach { day ->
                        val isSelected = state.selectedAvailability.contains(day)
                        val dayPl = when (day) {
                            "Monday" -> "Poniedziałek"
                            "Tuesday" -> "Wtorek"
                            "Wednesday" -> "Środa"
                            "Thursday" -> "Czwartek"
                            "Friday" -> "Piątek"
                            "Saturday" -> "Sobota"
                            else -> "Niedziela"
                        }
                        ZenChip(
                            selected = isSelected,
                            onClick = { onAvailabilityToggle(day) },
                            label = dayPl,
                            activeColor = PrimaryBlue
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F5F1)
@Composable
fun OnboardingScreenPreview() {
    AthletiQTheme {
        OnboardingScreen(
            state = OnboardingState(),
            onPlayerLevelChange = {},
            onSkillLevelChange = {},
            onInjuryStatusChange = {},
            onInjuryBodyPartChange = {},
            onInjuryDateChange = {},
            onGoalToggle = {},
            onAvailabilityToggle = {},
            onSaveClick = {}
        )
    }
}