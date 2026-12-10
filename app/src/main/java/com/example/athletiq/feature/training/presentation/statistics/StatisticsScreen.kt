package com.example.athletiq.feature.training.presentation.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.athletiq.feature.recommendations.domain.usecase.AcwrZone
import com.example.athletiq.ui.theme.*
import java.time.LocalDate

fun formatDateLabel(date: LocalDate, index: Int, totalDays: Int): String? {
    return if (totalDays <= 7) {
        "${date.dayOfMonth}.${date.monthValue}"
    } else {
        if (index % 4 == 0 || index == totalDays - 1) {
            "${date.dayOfMonth}.${date.monthValue}"
        } else null
    }
}

@Composable
fun StatisticsScreenRoot(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatisticsScreen(
        uiState = uiState,
        onPeriodSelected = viewModel::selectPeriod
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    uiState: StatisticsUiState,
    onPeriodSelected: (TimePeriod) -> Unit
) {
    val topGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFDCE6F0), // Bleached sky blue
            Color(0xFFF4E3DF), // Powdered peach blossom pink
            BackgroundLight
        )
    )

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Analiza obciążeń",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(topGradient)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // Period Filter Selector
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TimePeriod.entries.forEach { period ->
                            ZenChip(
                                selected = uiState.period == period,
                                onClick = { onPeriodSelected(period) },
                                label = period.label,
                                activeColor = PrimaryBlue,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Summary KPI Row (3 Equal Height Cards with 18.sp Un-truncated values)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // KPI 1: ŚR. ACWR
                        KpiSummaryCard(
                            title = "ŚR. ACWR",
                            value = "%.2f".format(uiState.averageAcwr),
                            accentColor = PrimaryBlue,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )

                        // KPI 2: SUMA sRPE
                        KpiSummaryCard(
                            title = "SUMA sRPE",
                            value = "%.0f AU".format(uiState.totalSrpeAu),
                            accentColor = ZoneSweetSpot,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )

                        // KPI 3: WELLNESS
                        KpiSummaryCard(
                            title = "WELLNESS",
                            value = if (uiState.averageWellnessScore > 0f) "%.1f/20".format(uiState.averageWellnessScore) else "-",
                            accentColor = SecondaryTerracotta,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }

                // Empty State Notice if no data
                if (!uiState.hasData) {
                    item {
                        ZenCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Brak wystarczających danych do wygenerowania wykresów. Ukończ pierwszy trening lub wypełnij poranny raport Wellness.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariantLight
                                )
                            }
                        }
                    }
                }

                // Chart 1: ACWR Trend with Safety Zones
                item {
                    ZenCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Trend ACWR i strefy bezpieczeństwa",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            color = OnBackgroundLight
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        AcwrTrendChart(
                            acwrHistory = uiState.acwrHistory,
                            minSweetSpot = uiState.minSweetSpot,
                            maxSweetSpot = uiState.maxSweetSpot,
                            dangerThreshold = uiState.dangerThreshold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    }
                }

                // Chart 2: Daily sRPE Load Bar Chart
                item {
                    ZenCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Dzienne obciążenie sRPE [AU]",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            color = OnBackgroundLight
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SrpeBarChart(
                            srpeHistory = uiState.srpeHistory,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }
                }

                // Chart 3: Morning Wellness Score History Line Chart
                item {
                    ZenCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Historia samopoczucia (Wellness)",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            color = OnBackgroundLight
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        WellnessLineChart(
                            wellnessHistory = uiState.wellnessHistory,
                            period = uiState.period,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KpiSummaryCard(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceLight,
        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp, fontWeight = FontWeight.Bold),
                color = OnSurfaceVariantLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun AcwrTrendChart(
    acwrHistory: List<AcwrDayPoint>,
    minSweetSpot: Float,
    maxSweetSpot: Float,
    dangerThreshold: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxY = 2.0f
        val minY = 0.0f
        val paddingLeft = 45f

        fun getY(value: Float): Float {
            val clamped = value.coerceIn(minY, maxY)
            return height - ((clamped - minY) / (maxY - minY) * height)
        }

        // Draw Sweet Spot Band Background (Sage Olive 0.22f)
        val sweetSpotTopY = getY(maxSweetSpot)
        val sweetSpotBottomY = getY(minSweetSpot)
        drawRect(
            color = Color(0xFF637348).copy(alpha = 0.22f),
            topLeft = Offset(paddingLeft, sweetSpotTopY),
            size = Size(width - paddingLeft, sweetSpotBottomY - sweetSpotTopY)
        )

        // Draw Danger Line (Dashed Terracotta 0.75f)
        val dangerY = getY(dangerThreshold)
        drawLine(
            color = ZoneDanger.copy(alpha = 0.75f),
            start = Offset(paddingLeft, dangerY),
            end = Offset(width, dangerY),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )

        // Y-Axis Label Markings
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#5A626A")
            textSize = 24f
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText("0,80", 0f, sweetSpotBottomY + 8f, paint)
        drawContext.canvas.nativeCanvas.drawText("1,25", 0f, sweetSpotTopY + 8f, paint)
        drawContext.canvas.nativeCanvas.drawText("1,50", 0f, dangerY + 8f, paint)

        if (acwrHistory.size >= 2) {
            val chartWidth = width - paddingLeft
            val stepX = chartWidth / (acwrHistory.size - 1)
            val path = Path()

            acwrHistory.forEachIndexed { index, point ->
                val x = paddingLeft + index * stepX
                val y = getY(point.acwrValue)
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            // Draw ACWR Line
            drawPath(
                path = path,
                color = PrimaryBlue,
                style = Stroke(width = 4f)
            )

            // Draw Data Points
            acwrHistory.forEachIndexed { index, point ->
                val x = paddingLeft + index * stepX
                val y = getY(point.acwrValue)
                drawCircle(
                    color = PrimaryBlue,
                    radius = 5f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun SrpeBarChart(
    srpeHistory: List<SrpeDayPoint>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxLoad = (srpeHistory.maxOfOrNull { it.loadAu } ?: 100f).coerceAtLeast(100f)
        val drawingAreaHeight = height * 0.75f // Slices max load to 75% height

        // Draw 2 Horizontal Helper Grid Lines
        val gridPaint = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        drawLine(
            color = OutlineSubtle.copy(alpha = 0.25f),
            start = Offset(0f, height * 0.25f),
            end = Offset(width, height * 0.25f),
            strokeWidth = 1.5f,
            pathEffect = gridPaint
        )
        drawLine(
            color = OutlineSubtle.copy(alpha = 0.25f),
            start = Offset(0f, height * 0.60f),
            end = Offset(width, height * 0.60f),
            strokeWidth = 1.5f,
            pathEffect = gridPaint
        )

        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#1E242B")
            textSize = 24f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }

        val dayLabelPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#5A626A")
            textSize = 21f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }

        if (srpeHistory.isNotEmpty()) {
            val totalBars = srpeHistory.size
            val barWidth = (width / totalBars) * 0.55f
            val spacing = width / totalBars

            srpeHistory.forEachIndexed { index, point ->
                val centerX = index * spacing + spacing / 2f
                val barLeft = centerX - barWidth / 2f

                if (point.loadAu > 0f) {
                    val barHeight = (point.loadAu / maxLoad) * drawingAreaHeight
                    val barTop = height - 30f - barHeight

                    drawRoundRect(
                        color = PrimaryBlue,
                        topLeft = Offset(barLeft, barTop),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(8f, 8f)
                    )

                    // Draw value label above bar
                    drawContext.canvas.nativeCanvas.drawText(
                        "%.0f".format(point.loadAu),
                        centerX,
                        barTop - 8f,
                        textPaint
                    )
                } else {
                    // Rest day subtle dot
                    drawCircle(
                        color = PrimaryBlue.copy(alpha = 0.35f),
                        radius = 4f,
                        center = Offset(centerX, height - 34f)
                    )
                }

                // Draw X-axis Date Label
                val dateLabel = formatDateLabel(point.date, index, totalBars)
                if (dateLabel != null) {
                    drawContext.canvas.nativeCanvas.drawText(dateLabel, centerX, height - 4f, dayLabelPaint)
                }
            }
        }
    }
}

@Composable
fun WellnessLineChart(
    wellnessHistory: List<WellnessDayPoint>,
    period: TimePeriod,
    modifier: Modifier = Modifier
) {
    if (wellnessHistory.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Brak zarejestrowanych raportów Wellness w tym okresie.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariantLight
            )
        }
        return
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val minScore = 4f
        val maxScore = 20f
        val drawingAreaHeight = height * 0.70f

        fun getY(score: Int): Float {
            val clamped = score.toFloat().coerceIn(minScore, maxScore)
            return (height - 30f) - ((clamped - minScore) / (maxScore - minScore) * drawingAreaHeight)
        }

        // Draw Good Wellness Band (14–20 Pts) in Sage Olive 0.08f
        val goodBandTopY = getY(20)
        val goodBandBottomY = getY(14)
        drawRect(
            color = Color(0xFF637348).copy(alpha = 0.08f),
            topLeft = Offset(0f, goodBandTopY),
            size = Size(width, goodBandBottomY - goodBandTopY)
        )

        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#8C5151")
            textSize = 24f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }

        val dayLabelPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#5A626A")
            textSize = 21f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }

        val totalDays = wellnessHistory.size
        val spacing = width / totalDays

        // Map valid recorded points with calculated X & Y coordinates
        val recordedPoints = mutableListOf<Triple<Offset, Int, LocalDate>>()

        wellnessHistory.forEachIndexed { index, point ->
            val centerX = index * spacing + spacing / 2f

            // Draw X-axis Date Label
            val dateLabel = formatDateLabel(point.date, index, totalDays)
            if (dateLabel != null) {
                drawContext.canvas.nativeCanvas.drawText(dateLabel, centerX, height - 4f, dayLabelPaint)
            }

            if (point.totalScore != null) {
                val y = getY(point.totalScore)
                recordedPoints.add(Triple(Offset(centerX, y), point.totalScore, point.date))
            }
        }

        // 1. Draw Area Gradient & Connecting Line FIRST (so lines stay in the background)
        if (recordedPoints.size >= 2) {
            val linePath = Path()
            val fillPath = Path()

            recordedPoints.forEachIndexed { index, (offset, _, _) ->
                if (index == 0) {
                    linePath.moveTo(offset.x, offset.y)
                    fillPath.moveTo(offset.x, height - 30f)
                    fillPath.lineTo(offset.x, offset.y)
                } else {
                    linePath.lineTo(offset.x, offset.y)
                    fillPath.lineTo(offset.x, offset.y)
                }
            }

            val lastPoint = recordedPoints.last().first
            fillPath.lineTo(lastPoint.x, height - 30f)
            fillPath.close()

            // Draw Area Gradient under Line
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SecondaryTerracotta.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    startY = getY(20),
                    endY = height - 30f
                )
            )

            // Draw Connecting Line
            drawPath(
                path = linePath,
                color = SecondaryTerracotta,
                style = Stroke(width = 4f)
            )
        }

        // 2. Draw Data Points AND Foreground Pill Badges for Score Values (IN FRONT OF LINE)
        recordedPoints.forEach { (offset, score, _) ->
            // White outer circle
            drawCircle(
                color = Color.White,
                radius = 8f,
                center = offset
            )

            // Terracotta inner point (radius 6f)
            drawCircle(
                color = SecondaryTerracotta,
                radius = 6f,
                center = offset
            )

            // Draw Foreground Pill Badge behind text so the number is 100% IN FRONT of any line
            val badgeWidth = 36f
            val badgeHeight = 22f
            val badgeLeft = offset.x - badgeWidth / 2f
            val badgeTop = offset.y - 32f

            drawRoundRect(
                color = SurfaceLight,
                topLeft = Offset(badgeLeft, badgeTop),
                size = Size(badgeWidth, badgeHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )

            drawRoundRect(
                color = SecondaryTerracotta.copy(alpha = 0.4f),
                topLeft = Offset(badgeLeft, badgeTop),
                size = Size(badgeWidth, badgeHeight),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 1.5f)
            )

            // Draw crisp score text inside the pill badge (IN FRONT OF LINE)
            drawContext.canvas.nativeCanvas.drawText(
                "$score",
                offset.x,
                badgeTop + 16f,
                textPaint
            )
        }
    }
}