package com.example.athletiq.feature.training.presentation.add_workout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.presentation.planner.formatFullDatePolish
import com.example.athletiq.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutScreenRoot(
    viewModel: AddWorkoutViewModel = hiltViewModel(),
    selectedDateIso: String = "",
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(selectedDateIso) {
        if (selectedDateIso.isNotBlank()) {
            viewModel.initDate(selectedDateIso)
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    AddWorkoutScreen(
        uiState = uiState,
        onTitleChange = viewModel::updateTitle,
        onTypeChange = viewModel::updateType,
        onDurationChange = viewModel::updateDuration,
        onLocationChange = viewModel::updateLocation,
        onStartTimeChange = viewModel::updateStartTime,
        onDateChange = viewModel::updateDate,
        onSaveClick = viewModel::saveSession,
        onBackClick = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddWorkoutScreen(
    uiState: AddWorkoutUiState,
    onTitleChange: (String) -> Unit,
    onTypeChange: (WorkoutType) -> Unit,
    onDurationChange: (Int) -> Unit,
    onLocationChange: (String) -> Unit,
    onStartTimeChange: (String) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val isRecovery = uiState.type == WorkoutType.RECOVERY
    val isMental = uiState.type == WorkoutType.MENTAL

    val ctaText = when {
        isRecovery -> "Zapisz dzień regeneracji"
        isMental -> "Zapisz sesję mentalną"
        else -> "Zapisz trening"
    }

    val topGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFDCE6F0),
            BackgroundLight
        )
    )

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Zaplanuj trening",
                        style = MaterialTheme.typography.headlineLarge,
                        color = OnBackgroundLight
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz", tint = OnSurfaceVariantLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFDCE6F0))
            )
        },
        bottomBar = {
            Surface(
                color = BackgroundLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = onSaveClick,
                        enabled = uiState.title.isNotBlank() || isRecovery || isMental,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            disabledContainerColor = SurfaceVariantLight
                        )
                    ) {
                        Text(
                            text = ctaText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(topGradient)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Category Chips
            Column {
                Text(
                    "KATEGORIA",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = OnSurfaceVariantLight
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorkoutType.entries.forEach { type ->
                        val (plName, categoryColor) = when (type) {
                            WorkoutType.TENNIS_PRACTICE -> "Trening tenisowy" to SecondaryTerracotta
                            WorkoutType.TENNIS_MATCH -> "Mecz tenisowy" to SecondaryTerracotta
                            WorkoutType.STRENGTH -> "Trening motoryczny" to PrimaryBlue
                            WorkoutType.CONDITIONING -> "Kondycja" to TertiaryEarth
                            WorkoutType.MOBILITY -> "Mobilność" to ZoneSweetSpot
                            WorkoutType.RECOVERY -> "Regeneracja" to ZoneSweetSpot
                            WorkoutType.MENTAL -> "Sesja mentalna" to ZoneSweetSpot
                        }
                        ZenChip(
                            selected = uiState.type == type,
                            onClick = { onTypeChange(type) },
                            label = plName,
                            activeColor = categoryColor
                        )
                    }
                }
            }

            // Title Field
            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChange,
                label = { Text("Tytuł treningu", color = OnSurfaceVariantLight) },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = PrimaryBlue) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceLight,
                    unfocusedContainerColor = SurfaceLight,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = OnBackgroundLight,
                    unfocusedTextColor = OnBackgroundLight
                )
            )

            // Date Card (Single row with DatePicker dialog)
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DATA TRENINGU",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                                color = OnSurfaceVariantLight
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatFullDatePolish(uiState.date),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnBackgroundLight
                            )
                        }
                    }

                    TextButton(onClick = { showDatePicker = true }) {
                        Text("Zmień datę", color = PrimaryBlue, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Recovery Info Card if RECOVERY
            if (isRecovery) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ZoneSweetSpot.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZoneSweetSpot.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ZoneSweetSpot.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = ZoneSweetSpot, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Całodniowy odpoczynek bez obciążenia fizycznego (0 AU). Wspiera regenerację i zwiększa bezpieczny limit ACWR.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = OnBackgroundLight
                        )
                    }
                }
            }

            // Mental Info Card if MENTAL
            if (isMental) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ZoneSweetSpot.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZoneSweetSpot.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ZoneSweetSpot.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = ZoneSweetSpot, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Sesja mentalna nie generuje obciążenia fizycznego (0 AU) i poprawia wskaźnik regeneracji.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = OnBackgroundLight
                        )
                    }
                }
            }

            // Location (Hidden for RECOVERY and MENTAL)
            if (!isRecovery && !isMental) {
                OutlinedTextField(
                    value = uiState.location,
                    onValueChange = onLocationChange,
                    label = { Text("Lokalizacja (np. Kort miejski / Siłownia)", color = OnSurfaceVariantLight) },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceLight,
                        unfocusedContainerColor = SurfaceLight,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = OnBackgroundLight,
                        unfocusedTextColor = OnBackgroundLight
                    )
                )
            }

            // Start Time (Hidden for RECOVERY)
            if (!isRecovery) {
                OutlinedTextField(
                    value = uiState.startTime,
                    onValueChange = onStartTimeChange,
                    label = { Text("Godzina (np. 09:00 - 10:30)", color = OnSurfaceVariantLight) },
                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceLight,
                        unfocusedContainerColor = SurfaceLight,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = OnBackgroundLight,
                        unfocusedTextColor = OnBackgroundLight
                    )
                )
            }

            // Duration Slider (Hidden for RECOVERY)
            if (!isRecovery) {
                ZenCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "PLANOWANY CZAS TRWANIA",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                            color = OnSurfaceVariantLight
                        )
                        Text(
                            "${uiState.durationMinutes} MIN",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Slider(
                        value = uiState.durationMinutes.toFloat(),
                        onValueChange = { onDurationChange(it.toInt()) },
                        valueRange = 15f..180f,
                        steps = ((180 - 15) / 15) - 1,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryBlue,
                            activeTrackColor = PrimaryBlue,
                            inactiveTrackColor = SurfaceVariantLight
                        )
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            onDateChange(picked)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Wybierz", color = PrimaryBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Anuluj", color = OnSurfaceVariantLight)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = "WYBIERZ DATĘ TRENINGU",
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
}