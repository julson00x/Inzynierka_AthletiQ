package com.example.athletiq.feature.training.presentation.injury

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.athletiq.feature.training.domain.model.InjuryRecord
import com.example.athletiq.feature.training.presentation.planner.DateSelectionSection
import com.example.athletiq.ui.theme.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

val bodyPartOptions = listOf(
    "Bark",
    "Łokieć",
    "Nadgarstek",
    "Kolano",
    "Staw skokowy",
    "Plecy / Kręgosłup",
    "Inne"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InjuryRegisterScreenRoot(
    viewModel: InjuryViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val injuries by viewModel.injuries.collectAsStateWithLifecycle()

    InjuryRegisterScreen(
        injuries = injuries,
        onAddInjury = viewModel::addInjury,
        onMarkAsRecovered = viewModel::markAsRecovered,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InjuryRegisterScreen(
    injuries: List<InjuryRecord>,
    onAddInjury: (String, LocalDate, String?) -> Unit,
    onMarkAsRecovered: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    var showAddInjurySheet by remember { mutableStateOf(false) }

    val today = remember { LocalDate.now() }
    val activeInjury = remember(injuries) {
        injuries.firstOrNull { !it.isRecovered && !it.injuryDate.isAfter(today) }
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "REJESTR KONTUZJI",
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = OnBackgroundLight
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz", tint = OnSurfaceVariantLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundLight)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // Header Status Card
                item {
                    val (cardBg, cardBorder, statusTitle, statusSubtitle) = if (activeInjury != null) {
                        val days = ChronoUnit.DAYS.between(activeInjury.injuryDate, today)
                        val penalty = if (days <= 30) "0.15" else "0.08"
                        Quadruple(
                            ZoneBuffer.copy(alpha = 0.15f),
                            ZoneBuffer,
                            "Aktywna ochrona po urazie: ${activeInjury.bodyPart}",
                            "Limit bezpieczeństwa ACWR obniżony o -$penalty. Dni od urazu: $days."
                        )
                    } else {
                        Quadruple(
                            ZoneSweetSpot.copy(alpha = 0.15f),
                            ZoneSweetSpot,
                            "Brak aktywnych ograniczeń zdrowotnych",
                            "Wszystkie progi treningowe działają w pełnym standardowym zakresie."
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = cardBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Healing,
                                contentDescription = null,
                                tint = cardBorder,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = statusTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = cardBorder
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = statusSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnBackgroundLight
                                )
                            }
                        }
                    }
                }

                // Add Injury Button
                item {
                    Button(
                        onClick = { showAddInjurySheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryTerracotta)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Zgłoś nową kontuzję",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                // Injury History Header
                item {
                    Text(
                        text = "HISTORIA URAZÓW I REGENERACJI",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                        color = OnSurfaceVariantLight
                    )
                }

                if (injuries.isEmpty()) {
                    item {
                        ZenCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Brak zarejestrowanych kontuzji w historii.",
                                color = OnSurfaceVariantLight,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(injuries, key = { it.id }) { injury ->
                        val days = ChronoUnit.DAYS.between(injury.injuryDate, today)
                        val (phaseLabel, phaseColor) = when {
                            injury.isRecovered -> "Wyleczona / Zakończona" to ZoneSweetSpot
                            days <= 30 -> "Faza ostra (0–30 dni)" to ZoneDanger
                            days <= 90 -> "Faza przebudowy (31–90 dni)" to ZoneBuffer
                            else -> "Zakończona (>90 dni)" to ZoneSweetSpot
                        }

                        ZenCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = injury.bodyPart.uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnBackgroundLight
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Data urazu: ${injury.injuryDate.dayOfMonth}.${injury.injuryDate.monthValue}.${injury.injuryDate.year}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariantLight
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = phaseColor.copy(alpha = 0.15f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, phaseColor)
                                    ) {
                                        Text(
                                            text = phaseLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = phaseColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (!injury.notes.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Opis: ${injury.notes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariantLight
                                        )
                                    }
                                }

                                if (!injury.isRecovered) {
                                    OutlinedButton(
                                        onClick = { onMarkAsRecovered(injury.id) },
                                        shape = CircleShape,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ZoneSweetSpot),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ZoneSweetSpot)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Wyleczona", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddInjurySheet) {
        var selectedBodyPart by remember { mutableStateOf(bodyPartOptions.first()) }
        var injuryDate by remember { mutableStateOf(LocalDate.now()) }
        var notes by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showAddInjurySheet = false },
            containerColor = SurfaceLight
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "ZGŁOŚ NOWĄ KONTUZJĘ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SecondaryTerracotta
                )

                Text(
                    text = "WYBIERZ PARTIĘ CIAŁA",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold),
                    color = OnSurfaceVariantLight
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bodyPartOptions.forEach { option ->
                        ZenChip(
                            selected = selectedBodyPart == option,
                            onClick = { selectedBodyPart = option },
                            label = option,
                            activeColor = SecondaryTerracotta
                        )
                    }
                }

                DateSelectionSection(
                    selectedDate = injuryDate,
                    onDateSelected = { injuryDate = it },
                    activeColor = SecondaryTerracotta
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Dodatkowy opis (opcjonalnie)", color = OnSurfaceVariantLight) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceVariantLight,
                        unfocusedContainerColor = SurfaceVariantLight,
                        focusedBorderColor = SecondaryTerracotta,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = OnBackgroundLight,
                        unfocusedTextColor = OnBackgroundLight
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        onAddInjury(selectedBodyPart, injuryDate, notes.ifBlank { null })
                        showAddInjurySheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryTerracotta)
                ) {
                    Text("Zapisz uraz w rejestrze", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)