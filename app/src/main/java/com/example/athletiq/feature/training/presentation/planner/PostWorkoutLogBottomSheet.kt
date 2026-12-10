package com.example.athletiq.feature.training.presentation.planner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.athletiq.feature.training.domain.model.WorkoutSession
import com.example.athletiq.ui.theme.*

fun getRpeDescriptionPolish(rpe: Int): String {
    return when (rpe) {
        1 -> "1 - Bardzo lekki (Odpoczynek)"
        2 -> "2 - Bardzo słaby wysiłek"
        3 -> "3 - Lekki (Spokojne przebieżki)"
        4 -> "4 - Umiarkowanie lekki"
        5 -> "5 - Umiarkowany (Średni trening)"
        6 -> "6 - Dość ciężki (Kontrolowany tempo)"
        7 -> "7 - Ciężki (Mocny trening)"
        8 -> "8 - Bardzo ciężki (Wysoka intensywność)"
        9 -> "9 - Ekstremalnie ciężki (Prawie max)"
        10 -> "10 - Maksymalny wysiłek (Do odmowy)"
        else -> "$rpe"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostWorkoutLogBottomSheet(
    session: WorkoutSession,
    onSaveLog: (rpeScore: Int, actualDuration: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var rpeScore by remember { mutableIntStateOf(session.rpeScore.coerceIn(1, 10)) }
    var actualDuration by remember { mutableIntStateOf(session.plannedDurationMinutes) }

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
            Text(
                text = "PODSUMOWANIE TRENINGU",
                style = MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = OnBackgroundLight
            )

            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = PrimaryBlue
            )

            // Section 1: RPE Scale (1-10) with Polish Level Description
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ODCZUWANA TRUDNOŚĆ TRENINGU (SKALA RPE 1–10)",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = getRpeDescriptionPolish(rpeScore),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (rpeScore >= 8) ZoneDanger else if (rpeScore >= 5) ZoneBuffer else ZoneSweetSpot,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Load: ${rpeScore * actualDuration} sRPE",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ZoneSweetSpot
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Slider(
                    value = rpeScore.toFloat(),
                    onValueChange = { rpeScore = it.toInt() },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = if (rpeScore >= 8) ZoneDanger else if (rpeScore >= 5) ZoneBuffer else ZoneSweetSpot,
                        activeTrackColor = if (rpeScore >= 8) ZoneDanger else if (rpeScore >= 5) ZoneBuffer else ZoneSweetSpot,
                        inactiveTrackColor = SurfaceVariantLight
                    )
                )
            }

            // Section 2: Actual Duration
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "RZECZYWISTY CZAS TRWANIA (MINUTY)",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = OnSurfaceVariantLight
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$actualDuration min",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundLight
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = actualDuration.toFloat(),
                    onValueChange = { actualDuration = it.toInt() },
                    valueRange = 15f..180f,
                    steps = ((180 - 15) / 15) - 1,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryBlue,
                        activeTrackColor = PrimaryBlue,
                        inactiveTrackColor = SurfaceVariantLight
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSaveLog(rpeScore, actualDuration)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text(
                    text = "Zapisz podsumowanie treningu",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}