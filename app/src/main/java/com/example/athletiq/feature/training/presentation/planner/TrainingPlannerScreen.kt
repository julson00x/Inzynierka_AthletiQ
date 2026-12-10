package com.example.athletiq.feature.training.presentation.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.athletiq.feature.recommendations.domain.usecase.AcwrResult
import com.example.athletiq.feature.recommendations.domain.usecase.AcwrZone
import com.example.athletiq.feature.recommendations.domain.usecase.CalculateAcwrUseCase
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import com.example.athletiq.ui.theme.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

fun formatMonthYearPolish(date: LocalDate): String {
    val monthNamePl = when (date.monthValue) {
        1 -> "Styczeń"
        2 -> "Luty"
        3 -> "Marzec"
        4 -> "Kwiecień"
        5 -> "Maj"
        6 -> "Czerwiec"
        7 -> "Lipiec"
        8 -> "Sierpień"
        9 -> "Wrzesień"
        10 -> "Październik"
        11 -> "Listopad"
        12 -> "Grudzień"
        else -> ""
    }
    return "$monthNamePl ${date.year}"
}

fun formatFullDatePolish(date: LocalDate): String {
    val dayNamePl = when (date.dayOfWeek.value) {
        1 -> "Poniedziałek"
        2 -> "Wtorek"
        3 -> "Środa"
        4 -> "Czwartek"
        5 -> "Piątek"
        6 -> "Sobota"
        else -> "Niedziela"
    }
    val monthGenitivePl = when (date.monthValue) {
        1 -> "stycznia"
        2 -> "lutego"
        3 -> "marca"
        4 -> "kwietnia"
        5 -> "maja"
        6 -> "czerwca"
        7 -> "lipca"
        8 -> "sierpnia"
        9 -> "września"
        10 -> "października"
        11 -> "listopada"
        12 -> "grudnia"
        else -> ""
    }
    return "$dayNamePl, ${date.dayOfMonth} $monthGenitivePl"
}

@Composable
fun TrainingPlannerScreenRoot(
    viewModel: TrainingPlannerViewModel = hiltViewModel(),
    onNavigateToAddWorkout: (LocalDate) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrainingPlannerScreen(
        uiState = uiState,
        onDateSelected = viewModel::selectDate,
        onNextWeek = viewModel::nextWeek,
        onPreviousWeek = viewModel::previousWeek,
        onToggleWorkoutCompletion = viewModel::toggleWorkoutCompletion,
        onSavePostWorkoutLog = { session, rpe, duration ->
            viewModel.savePostWorkoutLog(session, rpe, duration)
        },
        onSaveDailyWellness = viewModel::saveDailyWellness,
        onUpdateWorkout = viewModel::updateWorkoutSession,
        onDeleteWorkout = viewModel::deleteWorkoutSession,
        onAddWorkoutClick = { onNavigateToAddWorkout(uiState.selectedDate) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingPlannerScreen(
    uiState: TrainingPlannerUiState,
    onDateSelected: (LocalDate) -> Unit,
    onNextWeek: () -> Unit,
    onPreviousWeek: () -> Unit,
    onToggleWorkoutCompletion: (WorkoutSession, Boolean) -> Unit,
    onSavePostWorkoutLog: (WorkoutSession, Int, Int) -> Unit = { _, _, _ -> },
    onSaveDailyWellness: (DailyWellnessEntity) -> Unit = {},
    onUpdateWorkout: (WorkoutSession) -> Unit = {},
    onDeleteWorkout: (Long) -> Unit = {},
    onAddWorkoutClick: () -> Unit
) {
    var selectedSessionForEdit by remember { mutableStateOf<WorkoutSession?>(null) }
    var selectedSessionForMonitoring by remember { mutableStateOf<WorkoutSession?>(null) }
    var showTopDatePicker by remember { mutableStateOf(false) }
    var showMorningWellnessSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val monthYearText = formatMonthYearPolish(uiState.selectedDate)
    val formattedSelectedDate = formatFullDatePolish(uiState.selectedDate)

    val calculateAcwrUseCase = remember { CalculateAcwrUseCase() }
    val acwrResult = remember(
        uiState.allWorkoutsFor28Days,
        uiState.selectedDate,
        uiState.userProfile.playerLevel,
        uiState.latestActiveInjury,
        uiState.todayWellness
    ) {
        calculateAcwrUseCase(
            currentDate = uiState.selectedDate,
            allWorkouts = uiState.allWorkoutsFor28Days,
            userLevel = uiState.userProfile.playerLevel,
            latestActiveInjury = uiState.latestActiveInjury,
            todayWellness = uiState.todayWellness
        )
    }

    val daysWithWorkouts = remember(uiState.allWorkoutsForWeek) {
        uiState.allWorkoutsForWeek.map { it.scheduledDate }.toSet()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header with Van Gogh Sky & Peach Blossom Gradient
            val headerGradient = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFDCE6F0), // Bleached sky blue
                    Color(0xFFF3E2DE)  // Powdered peach blossom pink
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(headerGradient)
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showTopDatePicker = true }
                            .padding(vertical = 4.dp, horizontal = 6.dp)
                    ) {
                        Text(
                            text = monthYearText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            ),
                            color = PrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Row {
                        IconButton(onClick = onPreviousWeek, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Week", tint = OnSurfaceVariantLight)
                        }
                        IconButton(onClick = onNextWeek, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Week", tint = OnSurfaceVariantLight)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Plan treningowy",
                    fontSize = 30.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackgroundLight
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Days Strip (Pn Wt Śr Cz Pt So Nd) with Terracotta Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    uiState.currentWeek.forEach { date ->
                        val isSelected = date == uiState.selectedDate
                        val hasWorkout = daysWithWorkouts.contains(date)
                        val dayName = when (date.dayOfWeek.value) {
                            1 -> "Pn"
                            2 -> "Wt"
                            3 -> "Śr"
                            4 -> "Cz"
                            5 -> "Pt"
                            6 -> "So"
                            else -> "Nd"
                        }
                        
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onDateSelected(date) }
                                .padding(vertical = 4.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) OnBackgroundLight else OnSurfaceVariantLight
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimaryBlue else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${date.dayOfMonth}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                                    color = if (isSelected) Color.White else OnSurfaceVariantLight
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            // Terracotta Dot for Days with Workouts
                            if (hasWorkout) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(SecondaryTerracotta)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(5.dp))
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Day Subheader & Peach Blossom "Raport Wellness" Button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formattedSelectedDate,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = OnBackgroundLight
                        )

                        // Peach Blossom "Raport Wellness" Button with WbSunny icon
                        val isWellnessFilled = uiState.todayWellness != null
                        Surface(
                            onClick = { showMorningWellnessSheet = true },
                            shape = CircleShape,
                            color = if (isWellnessFilled) ZoneSweetSpot.copy(alpha = 0.15f) else Color(0xFFF2DFDB),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isWellnessFilled) ZoneSweetSpot else Color(0xFFC98A82)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.WbSunny,
                                    contentDescription = null,
                                    tint = if (isWellnessFilled) ZoneSweetSpot else Color(0xFF9E5A52),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isWellnessFilled) "Raport Wellness ✓" else "Raport Wellness",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isWellnessFilled) ZoneSweetSpot else Color(0xFF9E5A52)
                                )
                            }
                        }
                    }
                }

                // Element 1: Active Injury Protection Compact Banner (Topmost under date subheader)
                if (acwrResult.activeInjuryProtectionText != null) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ZoneBuffer.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ZoneBuffer.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(ZoneBuffer.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = ZoneBuffer, modifier = Modifier.size(14.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = acwrResult.activeInjuryProtectionText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ZoneBuffer
                                )
                            }
                        }
                    }
                }

                // Element 2: ACWR Biometric Hero Card
                item {
                    AcwrHeroCard(acwrResult = acwrResult)
                }

                // Workouts List or Empty State
                if (uiState.workoutsForSelectedDate.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp, horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Brak planowanych treningów na ten dzień.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariantLight
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.workoutsForSelectedDate, key = { it.id }) { session ->
                        WorkoutSessionCard(
                            session = session,
                            onToggleCompletion = { isCompleted ->
                                if (session.type == WorkoutType.RECOVERY || session.type == WorkoutType.MENTAL) {
                                    onToggleWorkoutCompletion(session, isCompleted)
                                    if (isCompleted) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                message = "Ukończono sesję regeneracyjną – Twój bufor bezpieczeństwa ACWR wzrósł",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                } else {
                                    if (isCompleted) {
                                        selectedSessionForMonitoring = session
                                    } else {
                                        onToggleWorkoutCompletion(session, false)
                                    }
                                }
                            },
                            onClick = { selectedSessionForEdit = session }
                        )
                    }
                }

                // Element 3: Add Activity Button (Terracotta Pink `#E6C8C1`)
                item {
                    Button(
                        onClick = onAddWorkoutClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE6C8C1)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color(0xFF2B1E1C),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Dodaj aktywność",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF2B1E1C)
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
        )
    }

    if (showMorningWellnessSheet) {
        MorningWellnessBottomSheet(
            selectedDate = uiState.selectedDate,
            onSaveWellness = { wellness ->
                onSaveDailyWellness(wellness)
                showMorningWellnessSheet = false
            },
            onDismiss = { showMorningWellnessSheet = false }
        )
    }

    if (showTopDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showTopDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            onDateSelected(picked)
                        }
                        showTopDatePicker = false
                    }
                ) {
                    Text("Wybierz", color = PrimaryBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTopDatePicker = false }) {
                    Text("Anuluj", color = OnSurfaceVariantLight)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = "WYBIERZ DATĘ",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                        color = OnSurfaceVariantLight,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                headline = {
                    val selectedMillis = datePickerState.selectedDateMillis
                    val headlineText = if (selectedMillis != null) {
                        val date = Instant.ofEpochMilli(selectedMillis).atZone(ZoneId.systemDefault()).toLocalDate()
                        formatFullDatePolish(date)
                    } else "Wybierz dzień z kalendarza"
                    Text(
                        text = headlineText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryBlue,
                        modifier = Modifier.padding(start = 24.dp, bottom = 12.dp)
                    )
                }
            )
        }
    }

    if (selectedSessionForEdit != null) {
        EditWorkoutBottomSheet(
            session = selectedSessionForEdit!!,
            onSaveUpdate = { updated ->
                onUpdateWorkout(updated)
                selectedSessionForEdit = null
            },
            onDelete = { sessionId ->
                onDeleteWorkout(sessionId)
                selectedSessionForEdit = null
            },
            onCompleteWorkout = { session ->
                if (session.type == WorkoutType.RECOVERY || session.type == WorkoutType.MENTAL) {
                    onToggleWorkoutCompletion(session, true)
                    selectedSessionForEdit = null
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Ukończono sesję regeneracyjną – Twój bufor bezpieczeństwa ACWR wzrósł",
                            duration = SnackbarDuration.Short
                        )
                    }
                } else {
                    selectedSessionForMonitoring = session
                }
            },
            onDismiss = { selectedSessionForEdit = null }
        )
    }

    if (selectedSessionForMonitoring != null) {
        PostWorkoutLogBottomSheet(
            session = selectedSessionForMonitoring!!,
            onSaveLog = { rpeScore, actualDuration ->
                onSavePostWorkoutLog(
                    selectedSessionForMonitoring!!,
                    rpeScore,
                    actualDuration
                )
                selectedSessionForMonitoring = null
            },
            onDismiss = { selectedSessionForMonitoring = null }
        )
    }
}

@Composable
fun AcwrHeroCard(acwrResult: AcwrResult) {
    val (zoneColor, zoneIcon) = when (acwrResult.zone) {
        AcwrZone.UNDER_TRAINING -> ZoneUnderTraining to Icons.Default.Info
        AcwrZone.SWEET_SPOT -> ZoneSweetSpot to Icons.Default.Check
        AcwrZone.BUFFER_ZONE -> ZoneBuffer to Icons.Default.Warning
        AcwrZone.DANGER_ZONE -> ZoneDanger to Icons.Default.Warning
    }

    val cardGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFF6EBE8), // Powder pink tone
            Color(0xFFF1ECE5)  // Creamy beige
        )
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(
            modifier = Modifier
                .background(cardGradient)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "OBCIĄŻENIE ACWR",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold),
                        color = OnSurfaceVariantLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "%.2f".format(acwrResult.acwrValue),
                        fontSize = 26.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundLight
                    )
                }

                // Zone Badge
                Surface(
                    shape = CircleShape,
                    color = zoneColor.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, zoneColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(zoneIcon, contentDescription = null, tint = zoneColor, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = acwrResult.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = zoneColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar Visualizing Sweet Spot Range
            val progress = (acwrResult.acwrValue / 2.0f).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = zoneColor,
                trackColor = OutlineSubtle.copy(alpha = 0.4f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = acwrResult.message,
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundLight
            )
        }
    }
}

@Composable
fun WorkoutSessionCard(
    session: WorkoutSession,
    onToggleCompletion: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val (typeColor, typeName) = when (session.type) {
        WorkoutType.TENNIS_PRACTICE -> SecondaryTerracotta to "Trening"
        WorkoutType.TENNIS_MATCH -> ZoneDanger to "Mecz"
        WorkoutType.STRENGTH -> PrimaryBlue to "Siłowy"
        WorkoutType.CONDITIONING -> TertiaryEarth to "Kondycja"
        WorkoutType.MOBILITY -> ZoneSweetSpot to "Mobilność"
        WorkoutType.RECOVERY -> PrimaryBlue to "Regeneracja"
        WorkoutType.MENTAL -> PrimaryBlue to "Mental"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceLight,
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(typeColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (session.type) {
                            WorkoutType.TENNIS_PRACTICE, WorkoutType.TENNIS_MATCH -> Icons.Default.DateRange
                            WorkoutType.RECOVERY, WorkoutType.MENTAL -> Icons.Rounded.WbSunny
                            else -> Icons.Default.Info
                        },
                        contentDescription = null,
                        tint = typeColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = session.title,
                        fontSize = 17.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        color = OnBackgroundLight
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val detailText = buildString {
                        if (session.startTime.isNotBlank()) append("${session.startTime} • ")
                        append(typeName)
                        if (session.plannedDurationMinutes > 0) append(" • ${session.plannedDurationMinutes} min")
                    }
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantLight
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Completion Toggle Button
            FilterChip(
                selected = session.isCompleted,
                onClick = { onToggleCompletion(!session.isCompleted) },
                label = {
                    Text(
                        text = if (session.isCompleted) "Ukończono" else "Ukończ",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                },
                leadingIcon = if (session.isCompleted) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                } else null,
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ZoneSweetSpot.copy(alpha = 0.18f),
                    selectedLabelColor = ZoneSweetSpot,
                    selectedLeadingIconColor = ZoneSweetSpot,
                    containerColor = SurfaceLight,
                    labelColor = OnSurfaceVariantLight
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = session.isCompleted,
                    selectedBorderColor = ZoneSweetSpot,
                    borderColor = OutlineSubtle
                )
            )
        }
    }
}