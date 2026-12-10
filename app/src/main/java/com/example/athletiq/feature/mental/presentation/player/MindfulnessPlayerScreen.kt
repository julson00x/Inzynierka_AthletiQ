package com.example.athletiq.feature.mental.presentation.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.athletiq.feature.training.presentation.planner.DateSelectionSection
import com.example.athletiq.ui.theme.*
import java.time.LocalDate

data class MentalVisualization(
    val id: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val textGuide: String,
    val isRecoveryCategory: Boolean = false
)

val sampleMentalVisualizations = listOf(
    MentalVisualization(
        id = "1",
        title = "Przedmeczowa Wizualizacja",
        category = "Wizualizacja • Przed Meczami",
        durationMinutes = 15,
        textGuide = "1. Usiądź w cichym miejscu i zamknij oczy.\n2. Wyobraź sobie pierwszy serwis trafiający idealnie w narożnik karo.\n3. Poczuj pewność chwytu i spokojny rytm oddechu.\n4. Zobacz siebie przy stanie 30-40 – zachowaj zimną krew i wykonaj as serwisowy.",
        isRecoveryCategory = false
    ),
    MentalVisualization(
        id = "2",
        title = "Strefa Skupienia i Oddech (4-4-4-4)",
        category = "Kontrola Oddechu • Regeneracja",
        durationMinutes = 10,
        textGuide = "1. Wdech nosem przez 4 sekundy.\n2. Wstrzymaj oddech na 4 sekundy.\n3. Wydech ustami przez 4 sekundy.\n4. Wstrzymaj oddech na 4 sekundy.\nPowtarzaj ten cykl przez 10 minut, aby zresetować układ nerwowy.",
        isRecoveryCategory = true
    ),
    MentalVisualization(
        id = "3",
        title = "Bojowe Nastawienie i Odporność",
        category = "Pewność Siebie",
        durationMinutes = 12,
        textGuide = "1. Przypomnij sobie mecz, w którym wygrałeś po trudnym pojedynku.\n2. Poczuj siłę w nogach i dynamikę przy każdym dojściu do piłki.\n3. Powtarzaj w myślach: 'Każdy punkt to nowa szansa, kontroluję swoją grę'.",
        isRecoveryCategory = false
    ),
    MentalVisualization(
        id = "4",
        title = "Wyciszenie i Reset Po Meczu",
        category = "Regeneracja Po Treningu",
        durationMinutes = 10,
        textGuide = "1. Wykonaj powolny wdech i wydech.\n2. Odpuść napięcie z barków i ramion.\n3. Przeanalizuj 3 dobre zagrania z dzisiejszego meczu. Odrzuć błędy i skup się na odpoczynku.",
        isRecoveryCategory = true
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindfulnessPlayerScreenRoot(
    viewModel: MindfulnessPlayerViewModel = hiltViewModel()
) {
    val topGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFDCE6F0), // Bleached sky blue
            Color(0xFFF4E3DF)  // Powdered peach blossom pink
        )
    )

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Medytacje i mental",
                        fontSize = 30.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        color = OnBackgroundLight
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFDCE6F0))
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(topGradient)
        ) {
            MindfulnessPlayerScreen(
                onScheduleToCalendar = { routine, targetDate, onSuccess ->
                    viewModel.scheduleMentalSessionToCalendar(routine, targetDate, onSuccess)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MindfulnessPlayerScreen(
    onScheduleToCalendar: (MentalVisualization, LocalDate, () -> Unit) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedRoutineForScheduling by remember { mutableStateOf<MentalVisualization?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Introductory Peach Blossom Card with Lotus Flower (Icons.Rounded.Spa)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFF4E4E1),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD9A69F).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFB86B63).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = Color(0xFFB86B63),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Wizualizacje i medytacje tekstowe",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFFB86B63)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kształtuj odporność psychiczną i opanowanie na korcie.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBackgroundLight
                        )
                    }
                }
            }
        }

        if (successMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ZoneSweetSpot.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZoneSweetSpot),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = successMessage!!,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = ZoneSweetSpot,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(sampleMentalVisualizations, key = { it.id }) { routine ->
            val accentColor = if (routine.isRecoveryCategory) ZoneSweetSpot else Color(0xFFB86B63)
            val buttonBgColor = if (routine.isRecoveryCategory) ZoneSweetSpot.copy(alpha = 0.14f) else Color(0xFFF2DFDB)
            val buttonTextColor = if (routine.isRecoveryCategory) ZoneSweetSpot else Color(0xFF8C5151)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
                    // Left 4.dp Accent Vertical Strip
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(accentColor)
                    )
                    
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = routine.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = routine.title,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold,
                            color = OnBackgroundLight
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${routine.durationMinutes} min • Trening mentalny",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantLight
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = routine.textGuide,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnBackgroundLight
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Soft Peach / Sage Filled Button
                        Button(
                            onClick = {
                                selectedRoutineForScheduling = routine
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = buttonBgColor)
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = buttonTextColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Dodaj do kalendarza",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = buttonTextColor
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedRoutineForScheduling != null) {
        val routine = selectedRoutineForScheduling!!
        var chosenDate by remember { mutableStateOf(LocalDate.now()) }

        ModalBottomSheet(
            onDismissRequest = { selectedRoutineForScheduling = null },
            containerColor = SurfaceLight
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "WYBIERZ DATĘ SESJI MENTALNEJ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OnBackgroundLight
                )

                Text(
                    text = routine.title,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )

                DateSelectionSection(
                    selectedDate = chosenDate,
                    onDateSelected = { chosenDate = it },
                    activeColor = PrimaryBlue
                )

                Spacer(modifier = Modifier.height(8.dp))

                ZenButton(
                    onClick = {
                        onScheduleToCalendar(routine, chosenDate) {
                            successMessage = "Dodano sesję '${routine.title}' na dzień ${chosenDate.dayOfMonth}.${chosenDate.monthValue}!"
                            selectedRoutineForScheduling = null
                        }
                    },
                    text = "Potwierdź dodanie"
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F5F1)
@Composable
fun MindfulnessPlayerScreenPreview() {
    AthletiQTheme {
        MindfulnessPlayerScreen()
    }
}