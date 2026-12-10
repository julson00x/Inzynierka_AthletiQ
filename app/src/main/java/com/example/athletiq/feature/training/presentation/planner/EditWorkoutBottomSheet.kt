package com.example.athletiq.feature.training.presentation.planner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import com.example.athletiq.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditWorkoutBottomSheet(
    session: WorkoutSession,
    onSaveUpdate: (updatedSession: WorkoutSession) -> Unit,
    onDelete: (sessionId: Long) -> Unit,
    onCompleteWorkout: (WorkoutSession) -> Unit = {},
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(session.title) }
    var location by remember { mutableStateOf(session.location) }
    var startTime by remember { mutableStateOf(session.startTime) }
    var durationMinutes by remember { mutableStateOf(session.plannedDurationMinutes) }
    var selectedDate by remember { mutableStateOf(session.scheduledDate) }
    var workoutType by remember { mutableStateOf(session.type) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SZCZEGÓŁY & EDYCJA TRENINGU",
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OnBackgroundLight
                )

                IconButton(
                    onClick = {
                        onDelete(session.id)
                        onDismiss()
                    }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Usuń trening", tint = SecondaryTerracotta)
                }
            }

            // Complete Workout Button (If physical & not completed yet)
            if (workoutType != WorkoutType.MENTAL && !session.isCompleted) {
                Button(
                    onClick = {
                        onDismiss()
                        onCompleteWorkout(session)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Oznacz jako ukończony (Ankieta sRPE)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                }
            }

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tytuł treningu", color = OnSurfaceVariantLight) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceVariantLight,
                    unfocusedContainerColor = SurfaceVariantLight,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = OnBackgroundLight,
                    unfocusedTextColor = OnBackgroundLight
                )
            )

            // Location
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Lokalizacja", color = OnSurfaceVariantLight) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceVariantLight,
                    unfocusedContainerColor = SurfaceVariantLight,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = OnBackgroundLight,
                    unfocusedTextColor = OnBackgroundLight
                )
            )

            // Time
            OutlinedTextField(
                value = startTime,
                onValueChange = { startTime = it },
                label = { Text("Godzina (np. 09:00 - 10:30)", color = OnSurfaceVariantLight) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceVariantLight,
                    unfocusedContainerColor = SurfaceVariantLight,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = OnBackgroundLight,
                    unfocusedTextColor = OnBackgroundLight
                )
            )

            // Date Picker (Nearest 7 Days + Full Calendar Picker Button)
            DateSelectionSection(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it },
                activeColor = PrimaryBlue
            )

            // Duration Slider
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "PLANOWANY CZAS TRWANIA",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold),
                        color = OnSurfaceVariantLight
                    )
                    Text(
                        "$durationMinutes MIN",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryBlue
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = durationMinutes.toFloat(),
                    onValueChange = { durationMinutes = it.toInt() },
                    valueRange = 15f..180f,
                    steps = ((180 - 15) / 15) - 1,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryBlue,
                        activeTrackColor = PrimaryBlue,
                        inactiveTrackColor = SurfaceVariantLight
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDelete(session.id)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryTerracotta),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryTerracotta)
                ) {
                    Text("Usuń", style = MaterialTheme.typography.titleMedium)
                }

                Button(
                    onClick = {
                        val updated = session.copy(
                            title = title,
                            location = location,
                            startTime = startTime,
                            plannedDurationMinutes = durationMinutes,
                            scheduledDate = selectedDate,
                            type = workoutType
                        )
                        onSaveUpdate(updated)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Zapisz", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DateSelectionSection(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    activeColor: Color = PrimaryBlue
) {
    var showFullCalendarPicker by remember { mutableStateOf(false) }
    val today = remember { LocalDate.now() }
    val next7Days = remember { (0..6).map { today.plusDays(it.toLong()) } }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DATA TRENINGU",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold),
                color = activeColor
            )

            TextButton(onClick = { showFullCalendarPicker = true }) {
                Text("Otwórz kalendarz", color = activeColor, style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            next7Days.forEach { dateVal ->
                val dayShort = when (dateVal.dayOfWeek.value) {
                    1 -> "Pn"
                    2 -> "Wt"
                    3 -> "Śr"
                    4 -> "Cz"
                    5 -> "Pt"
                    6 -> "So"
                    else -> "Nd"
                }
                val labelText = "$dayShort ${dateVal.dayOfMonth}.${dateVal.monthValue}"
                ZenChip(
                    selected = selectedDate == dateVal,
                    onClick = { onDateSelected(dateVal) },
                    label = labelText,
                    activeColor = activeColor
                )
            }
        }

        if (showFullCalendarPicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
            DatePickerDialog(
                onDismissRequest = { showFullCalendarPicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val picked = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                                onDateSelected(picked)
                            }
                            showFullCalendarPicker = false
                        }
                    ) {
                        Text("Wybierz", color = activeColor)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFullCalendarPicker = false }) {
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
                            color = activeColor,
                            modifier = Modifier.padding(start = 24.dp, bottom = 12.dp)
                        )
                    }
                )
            }
        }
    }
}