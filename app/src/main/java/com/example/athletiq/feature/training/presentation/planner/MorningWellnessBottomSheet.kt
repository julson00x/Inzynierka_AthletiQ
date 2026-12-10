package com.example.athletiq.feature.training.presentation.planner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.athletiq.feature.training.data.local.entity.DailyWellnessEntity
import com.example.athletiq.ui.theme.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorningWellnessBottomSheet(
    selectedDate: LocalDate = LocalDate.now(),
    onSaveWellness: (DailyWellnessEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var sleepQuality by remember { mutableIntStateOf(4) }
    var soreness by remember { mutableIntStateOf(4) }
    var mood by remember { mutableIntStateOf(4) }
    var stress by remember { mutableIntStateOf(4) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Poranny raport samopoczucia",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = EditorialSerifFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = OnBackgroundLight
            )

            Text(
                text = "Oceń poranny stan organizmu (skala 1–5), aby system precyzyjnie dostosował progi obciążenia.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariantLight
            )

            // Sleep Quality - Sage Olive
            WellnessRatingCard(
                label = "Jakość snu",
                subtitle = "(1 = fatalny, 5 = świetny)",
                currentValue = sleepQuality,
                onValueSelected = { sleepQuality = it },
                activeColor = ZoneSweetSpot
            )

            // Soreness - Warm Ochre
            WellnessRatingCard(
                label = "Zmęczenie / bolesność mięśni",
                subtitle = "(1 = silny ból, 5 = pełna świeżość)",
                currentValue = soreness,
                onValueSelected = { soreness = it },
                activeColor = ZoneBuffer
            )

            // Mood - Peach Blossom Terracotta Pink
            WellnessRatingCard(
                label = "Nastrój",
                subtitle = "(1 = bardzo zły, 5 = świetny)",
                currentValue = mood,
                onValueSelected = { mood = it },
                activeColor = SecondaryTerracotta
            )

            // Stress - Earth Ochre Brown
            WellnessRatingCard(
                label = "Poziom stresu",
                subtitle = "(1 = bardzo wysoki stres, 5 = pełen spokój)",
                currentValue = stress,
                onValueSelected = { stress = it },
                activeColor = TertiaryEarth
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val wellness = DailyWellnessEntity(
                        date = selectedDate,
                        sleepQuality = sleepQuality,
                        muscleSoreness = soreness,
                        mood = mood,
                        stressLevel = stress
                    )
                    onSaveWellness(wellness)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text(
                    text = "Zapisz poranny raport",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun WellnessRatingCard(
    label: String,
    subtitle: String,
    currentValue: Int,
    onValueSelected: (Int) -> Unit,
    activeColor: Color
) {
    ZenCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundLight
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariantLight
                )
            }
            Text(
                text = "$currentValue / 5",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = activeColor
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { score ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clickable { onValueSelected(score) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (currentValue == score) activeColor else SurfaceVariantLight,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (currentValue == score) activeColor else OutlineSubtle)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (currentValue == score) Color.White else OnBackgroundLight
                        )
                    }
                }
            }
        }
    }
}