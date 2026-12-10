package com.example.athletiq.feature.exercises.presentation.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.athletiq.feature.exercises.data.local.entity.ExerciseCategory
import com.example.athletiq.feature.exercises.domain.model.Exercise
import com.example.athletiq.ui.theme.*

@Composable
fun ExerciseLibraryScreenRoot(
    viewModel: ExerciseLibraryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExerciseLibraryScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::updateSearchQuery,
        onCategorySelect = viewModel::selectCategory
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(
    uiState: ExerciseLibraryUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (ExerciseCategory?) -> Unit
) {
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    val sheetState = rememberModalBottomSheetState()

    val physicalCategories = listOf(
        ExerciseCategory.TENNIS,
        ExerciseCategory.STRENGTH,
        ExerciseCategory.CONDITIONING,
        ExerciseCategory.MOBILITY
    )

    val filteredExercises = remember(uiState.exercises) {
        uiState.exercises.filter { it.category != ExerciseCategory.MENTAL }
    }

    val topGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFDCE6F0), // Bleached sky blue
            BackgroundLight
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(topGradient)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Title Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                "Baza ćwiczeń",
                style = MaterialTheme.typography.headlineLarge,
                color = OnBackgroundLight
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar with EarthOchre Icon Tint
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            placeholder = { Text("Szukaj ćwiczeń i schematów...", color = OnSurfaceVariantLight) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Szukaj", tint = TertiaryEarth) },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceLight,
                unfocusedContainerColor = SurfaceLight,
                focusedBorderColor = TertiaryEarth,
                unfocusedBorderColor = OutlineSubtle,
                focusedTextColor = OnBackgroundLight,
                unfocusedTextColor = OnBackgroundLight
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic Van Gogh Category Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                ZenChip(
                    selected = uiState.selectedCategory == null,
                    onClick = { onCategorySelect(null) },
                    label = "Wszystkie",
                    activeColor = OnBackgroundLight
                )
            }
            items(physicalCategories) { category ->
                val (color, plLabel) = when (category) {
                    ExerciseCategory.TENNIS -> SecondaryTerracotta to "Tenis"
                    ExerciseCategory.STRENGTH -> PrimaryBlue to "Siłowe"
                    ExerciseCategory.CONDITIONING -> TertiaryEarth to "Kondycja"
                    ExerciseCategory.MOBILITY -> ZoneSweetSpot to "Mobilność"
                    else -> PrimaryBlue to "Inne"
                }
                ZenChip(
                    selected = uiState.selectedCategory == category,
                    onClick = { onCategorySelect(category) },
                    label = plLabel,
                    activeColor = color
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // List of Exercises
        if (filteredExercises.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nie znaleziono ćwiczeń.", color = OnSurfaceVariantLight, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredExercises, key = { it.id }) { exercise ->
                    ExerciseCard(
                        exercise = exercise,
                        onClick = { selectedExercise = exercise }
                    )
                }
            }
        }
    }

    if (selectedExercise != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedExercise = null },
            sheetState = sheetState,
            containerColor = SurfaceLight
        ) {
            ExerciseDetailSheet(exercise = selectedExercise!!)
        }
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    val (categoryColor, categoryIcon, plCategoryName) = when (exercise.category) {
        ExerciseCategory.TENNIS -> Triple(SecondaryTerracotta, Icons.Rounded.SportsTennis, "TENIS")
        ExerciseCategory.STRENGTH -> Triple(PrimaryBlue, Icons.Rounded.FitnessCenter, "SIŁOWE")
        ExerciseCategory.CONDITIONING -> Triple(TertiaryEarth, Icons.AutoMirrored.Rounded.DirectionsRun, "KONDYCJA")
        ExerciseCategory.MOBILITY -> Triple(ZoneSweetSpot, Icons.Rounded.AccessibilityNew, "MOBILNOŚĆ")
        ExerciseCategory.MENTAL -> Triple(PrimaryBlue, Icons.Rounded.SelfImprovement, "MENTALNE")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceLight,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
            // Left 5.dp Category Accent Strip
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(categoryColor)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plCategoryName,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = categoryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = exercise.title,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        color = OnBackgroundLight
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = exercise.targetMuscleOrSkill,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantLight
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right Side 38.dp Category Vector Icon Badge
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(categoryColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = categoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseSpecificIllustration(
    exerciseTitle: String,
    category: ExerciseCategory,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceLight,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                val bodyColor = Color(0xFF1E242B)
                val shirtColor = accentColor
                val benchColor = Color(0xFF8C6746)
                val groundColor = Color(0xFF5A626A)

                // Background grid lines
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                drawLine(
                    color = OutlineSubtle.copy(alpha = 0.25f),
                    start = Offset(0f, height * 0.5f),
                    end = Offset(width, height * 0.5f),
                    strokeWidth = 1.5f,
                    pathEffect = dashEffect
                )

                // Ground baseline
                val groundY = height - 20f
                drawLine(
                    color = groundColor.copy(alpha = 0.4f),
                    start = Offset(15f, groundY),
                    end = Offset(width - 15f, groundY),
                    strokeWidth = 2f
                )

                val textPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#1E242B")
                    textSize = 22f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    isAntiAlias = true
                }

                val titleLower = exerciseTitle.lowercase()

                when {
                    // 1. MARTWY CIĄG NA JEDNEJ NODZE Z KETTLEBELLEM
                    titleLower.contains("martwy ciąg") || titleLower.contains("deadlift") -> {
                        val p1X = width * 0.25f
                        val p2X = width * 0.75f

                        // Step 1: Standing upright with Kettlebell
                        drawContext.canvas.nativeCanvas.drawText("1. Pozycja startowa", p1X, 26f, textPaint)
                        drawCircle(color = bodyColor, radius = 10f, center = Offset(p1X, groundY - 110f)) // Head
                        drawRoundRect(color = shirtColor, topLeft = Offset(p1X - 10f, groundY - 98f), size = Size(20f, 42f), cornerRadius = CornerRadius(5f, 5f))
                        drawLine(color = bodyColor, start = Offset(p1X - 2f, groundY - 56f), end = Offset(p1X - 2f, groundY), strokeWidth = 6f) // Standing leg
                        drawLine(color = bodyColor, start = Offset(p1X + 4f, groundY - 56f), end = Offset(p1X + 14f, groundY - 25f), strokeWidth = 5f) // Bent leg
                        drawLine(color = bodyColor, start = Offset(p1X, groundY - 90f), end = Offset(p1X + 12f, groundY - 50f), strokeWidth = 5f) // Arm
                        drawCircle(color = bodyColor, radius = 9f, center = Offset(p1X + 12f, groundY - 40f)) // Kettlebell

                        // Arrow
                        val arrowPath = Path().apply {
                            moveTo(width * 0.42f, height * 0.35f)
                            quadraticTo(width * 0.50f, height * 0.25f, width * 0.58f, height * 0.35f)
                        }
                        drawPath(path = arrowPath, color = accentColor, style = Stroke(width = 3.5f, pathEffect = dashEffect))

                        // Step 2: Single-Leg Hinge Position
                        drawContext.canvas.nativeCanvas.drawText("2. Opad tułowia jednonóż", p2X, 26f, textPaint)
                        val hY = groundY - 45f
                        drawLine(color = shirtColor, start = Offset(p2X - 25f, hY), end = Offset(p2X + 25f, hY), strokeWidth = 22f) // Torso horizontal
                        drawCircle(color = bodyColor, radius = 10f, center = Offset(p2X + 38f, hY)) // Head forward
                        drawLine(color = bodyColor, start = Offset(p2X - 25f, hY), end = Offset(p2X - 70f, hY), strokeWidth = 6f) // Rear leg extended back
                        drawLine(color = bodyColor, start = Offset(p2X, hY), end = Offset(p2X, groundY), strokeWidth = 6f) // Front standing leg
                        drawLine(color = bodyColor, start = Offset(p2X + 10f, hY), end = Offset(p2X + 10f, groundY - 10f), strokeWidth = 5f) // Arm down
                        drawCircle(color = bodyColor, radius = 9f, center = Offset(p2X + 10f, groundY - 5f)) // Kettlebell near ground
                    }

                    // 2. PRZYSIADY BUŁGARSKIE Z HANTLAMI
                    titleLower.contains("bułgarskie") || titleLower.contains("split squat") -> {
                        val pX = width * 0.50f
                        drawContext.canvas.nativeCanvas.drawText("Ugięcie kolana w zakroku z ławką", pX, 26f, textPaint)

                        // Bench on Left
                        drawRect(color = benchColor, topLeft = Offset(width * 0.15f, groundY - 35f), size = Size(70f, 10f))
                        drawLine(color = benchColor, start = Offset(width * 0.18f, groundY - 25f), end = Offset(width * 0.18f, groundY), strokeWidth = 4f)
                        drawLine(color = benchColor, start = Offset(width * 0.28f, groundY - 25f), end = Offset(width * 0.28f, groundY), strokeWidth = 4f)

                        // Athlete in Lunge
                        val aX = width * 0.45f
                        drawCircle(color = bodyColor, radius = 10f, center = Offset(aX, groundY - 90f))
                        drawRoundRect(color = shirtColor, topLeft = Offset(aX - 10f, groundY - 78f), size = Size(20f, 38f), cornerRadius = CornerRadius(5f, 5f))
                        // Rear leg elevated on bench
                        drawLine(color = bodyColor, start = Offset(aX - 6f, groundY - 40f), end = Offset(width * 0.22f, groundY - 35f), strokeWidth = 6f)
                        // Front leg bent 90°
                        drawLine(color = bodyColor, start = Offset(aX + 6f, groundY - 40f), end = Offset(aX + 28f, groundY - 20f), strokeWidth = 6f)
                        drawLine(color = bodyColor, start = Offset(aX + 28f, groundY - 20f), end = Offset(aX + 28f, groundY), strokeWidth = 6f)
                        // Dumbbells in hands
                        drawRect(color = bodyColor, topLeft = Offset(aX - 18f, groundY - 55f), size = Size(6f, 16f))
                        drawRect(color = bodyColor, topLeft = Offset(aX + 12f, groundY - 55f), size = Size(6f, 16f))
                    }

                    // 3. WIOSŁOWANIE HANTLEM W OPADZIE TUŁOWIA
                    titleLower.contains("wiosłowanie") || titleLower.contains("rowing") -> {
                        val pX = width * 0.50f
                        drawContext.canvas.nativeCanvas.drawText("Przyciąganie hantla do biodra na ławce", pX, 26f, textPaint)

                        // Bench
                        drawRect(color = benchColor, topLeft = Offset(width * 0.25f, groundY - 40f), size = Size(140f, 10f))
                        drawLine(color = benchColor, start = Offset(width * 0.30f, groundY - 30f), end = Offset(width * 0.30f, groundY), strokeWidth = 4f)
                        drawLine(color = benchColor, start = Offset(width * 0.55f, groundY - 30f), end = Offset(width * 0.55f, groundY), strokeWidth = 4f)

                        // Athlete
                        val bX = width * 0.45f
                        val bY = groundY - 40f
                        // Torso parallel to bench
                        drawLine(color = shirtColor, start = Offset(bX - 30f, bY - 15f), end = Offset(bX + 30f, bY - 15f), strokeWidth = 20f)
                        drawCircle(color = bodyColor, radius = 10f, center = Offset(bX + 42f, bY - 15f))
                        // Arm pulling dumbbell UP
                        drawLine(color = bodyColor, start = Offset(bX, bY - 15f), end = Offset(bX - 5f, bY - 35f), strokeWidth = 5f)
                        drawRect(color = bodyColor, topLeft = Offset(bX - 10f, bY - 40f), size = Size(10f, 18f))
                        // Upward Pull Arrow
                        val pullArrow = Path().apply {
                            moveTo(bX + 15f, bY - 5f)
                            lineTo(bX + 15f, bY - 30f)
                        }
                        drawPath(path = pullArrow, color = accentColor, style = Stroke(width = 4f))
                    }

                    // 4. SPIDER DRILL / PORUSZANIE W PAJĄKU
                    titleLower.contains("spider") || titleLower.contains("pająk") -> {
                        drawContext.canvas.nativeCanvas.drawText("Krok gwiaździsty od środka T do 5 narożników", width * 0.50f, 26f, textPaint)

                        // Court T-Line (top-down view)
                        val cX = width * 0.50f
                        val cY = height * 0.55f
                        drawLine(color = groundColor.copy(alpha = 0.5f), start = Offset(cX - 120f, cY), end = Offset(cX + 120f, cY), strokeWidth = 3f)
                        drawLine(color = groundColor.copy(alpha = 0.5f), start = Offset(cX, cY - 50f), end = Offset(cX, cY + 50f), strokeWidth = 3f)

                        // Center Start Dot
                        drawCircle(color = PrimaryBlue, radius = 8f, center = Offset(cX, cY))

                        // 5 Starburst sprint arrows
                        val targets = listOf(
                            Offset(cX - 100f, cY - 45f), // Top-Left
                            Offset(cX + 100f, cY - 45f), // Top-Right
                            Offset(cX - 110f, cY + 45f), // Bottom-Left
                            Offset(cX + 110f, cY + 45f), // Bottom-Right
                            Offset(cX, cY - 55f)          // Net Center
                        )

                        targets.forEach { target ->
                            drawLine(color = SecondaryTerracotta, start = Offset(cX, cY), end = target, strokeWidth = 3f, pathEffect = dashEffect)
                            drawCircle(color = SecondaryTerracotta, radius = 5f, center = target)
                        }
                    }

                    // 5. SERWIS & WOLEJ / CROSSCOURT / TENNIS DRILLS
                    category == ExerciseCategory.TENNIS -> {
                        drawContext.canvas.nativeCanvas.drawText("Trajektoria piłki & technika zamachu", width * 0.50f, 26f, textPaint)

                        val pX = width * 0.30f
                        val pY = groundY

                        // Net in perspective
                        drawLine(color = SecondaryTerracotta.copy(alpha = 0.6f), start = Offset(width * 0.60f, groundY - 75f), end = Offset(width * 0.60f, groundY), strokeWidth = 4f)

                        // Athlete with Racket
                        drawCircle(color = bodyColor, radius = 10f, center = Offset(pX, pY - 100f))
                        drawRoundRect(color = shirtColor, topLeft = Offset(pX - 10f, pY - 88f), size = Size(20f, 40f), cornerRadius = CornerRadius(5f, 5f))
                        drawLine(color = bodyColor, start = Offset(pX + 6f, pY - 80f), end = Offset(pX + 28f, pY - 60f), strokeWidth = 5f)
                        drawCircle(color = SecondaryTerracotta, radius = 12f, center = Offset(pX + 38f, pY - 55f))

                        // Ball Flight Path Arc over Net
                        val ballArc = Path().apply {
                            moveTo(pX + 38f, pY - 55f)
                            quadraticTo(width * 0.55f, height * 0.20f, width * 0.85f, groundY - 10f)
                        }
                        drawPath(path = ballArc, color = SecondaryTerracotta, style = Stroke(width = 3.5f, pathEffect = dashEffect))
                        drawCircle(color = SecondaryTerracotta, radius = 7f, center = Offset(width * 0.85f, groundY - 10f))
                    }

                    // 6. DRABINKA KOORDYNACYJNA / BIEGI WAHADŁOWE / KONDYCJA
                    category == ExerciseCategory.CONDITIONING -> {
                        drawContext.canvas.nativeCanvas.drawText("Praca stóp & zmiana kierunku biegu", width * 0.50f, 26f, textPaint)

                        // Agility Ladder or Shuttle lines
                        for (i in 0..4) {
                            val lX = 40f + i * 55f
                            drawRect(color = TertiaryEarth.copy(alpha = 0.5f), topLeft = Offset(lX, groundY - 30f), size = Size(38f, 15f), style = Stroke(width = 2f))
                        }

                        // Runner Footwork Arrow
                        val runnerX = width * 0.65f
                        drawCircle(color = bodyColor, radius = 10f, center = Offset(runnerX, groundY - 95f))
                        drawRoundRect(color = shirtColor, topLeft = Offset(runnerX - 10f, groundY - 83f), size = Size(20f, 38f), cornerRadius = CornerRadius(5f, 5f))
                        drawLine(color = bodyColor, start = Offset(runnerX - 4f, groundY - 45f), end = Offset(runnerX - 22f, groundY), strokeWidth = 5f)
                        drawLine(color = bodyColor, start = Offset(runnerX + 4f, groundY - 45f), end = Offset(runnerX + 20f, groundY - 15f), strokeWidth = 5f)
                    }

                    // 7. MOBILNOŚĆ (90/90, WAŁEK, COUCH STRETCH)
                    else -> {
                        drawContext.canvas.nativeCanvas.drawText("Pozycja rozciągająca & rotacja w stawie", width * 0.50f, 26f, textPaint)

                        // Foam Roller / Mat
                        val mX = width * 0.50f
                        drawRoundRect(color = ZoneSweetSpot.copy(alpha = 0.35f), topLeft = Offset(width * 0.18f, groundY - 10f), size = Size(width * 0.64f, 10f), cornerRadius = CornerRadius(4f, 4f))

                        // Seated / Lying Athlete Pose
                        drawCircle(color = bodyColor, radius = 10f, center = Offset(mX - 40f, groundY - 30f))
                        drawLine(color = shirtColor, start = Offset(mX - 30f, groundY - 20f), end = Offset(mX + 20f, groundY - 20f), strokeWidth = 18f)
                        drawLine(color = bodyColor, start = Offset(mX + 20f, groundY - 20f), end = Offset(mX + 50f, groundY - 10f), strokeWidth = 5f)

                        // Rotation Arc
                        drawArc(
                            color = ZoneSweetSpot,
                            startAngle = 180f,
                            sweepAngle = 90f,
                            useCenter = false,
                            topLeft = Offset(mX - 60f, groundY - 65f),
                            size = Size(70f, 70f),
                            style = Stroke(width = 3f, pathEffect = dashEffect)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseDetailSheet(exercise: Exercise) {
    val (categoryColor, categoryIcon, plCategoryName) = when (exercise.category) {
        ExerciseCategory.TENNIS -> Triple(SecondaryTerracotta, Icons.Rounded.SportsTennis, "TENIS")
        ExerciseCategory.STRENGTH -> Triple(PrimaryBlue, Icons.Rounded.FitnessCenter, "SIŁOWE")
        ExerciseCategory.CONDITIONING -> Triple(TertiaryEarth, Icons.AutoMirrored.Rounded.DirectionsRun, "KONDYCJA")
        ExerciseCategory.MOBILITY -> Triple(ZoneSweetSpot, Icons.Rounded.AccessibilityNew, "MOBILNOŚĆ")
        ExerciseCategory.MENTAL -> Triple(PrimaryBlue, Icons.Rounded.SelfImprovement, "MENTALNE")
    }

    val context = LocalContext.current
    val imageName = when {
        exercise.title.contains("crosscourt", ignoreCase = true) || exercise.title.contains("forehand", ignoreCase = true) -> "exercise_crosscourt_forehand"
        exercise.title.contains("pająk", ignoreCase = true) || exercise.title.contains("spider", ignoreCase = true) -> "exercise_spider_drill"
        exercise.title.contains("bieg", ignoreCase = true) || exercise.title.contains("wahadł", ignoreCase = true) || exercise.title.contains("suicide", ignoreCase = true) -> "exercise_bieg_wahadlowy"
        exercise.title.contains("klęk", ignoreCase = true) || exercise.title.contains("kleku", ignoreCase = true) -> "exercise_rotacja_w_kleku"
        exercise.title.contains("klatki", ignoreCase = true) || exercise.title.contains("otwieranie", ignoreCase = true) -> "exercise_otwieranie_klatki"
        exercise.title.contains("czworogłow", ignoreCase = true) || exercise.title.contains("rozciag", ignoreCase = true) || exercise.title.contains("stretch", ignoreCase = true) -> "exercise_rozciaganie_czworoglowego"
        exercise.title.contains("return", ignoreCase = true) -> "exercise_return_agresywny"
        exercise.title.contains("skakan", ignoreCase = true) -> "exercise_skoki_na_skakance"
        exercise.title.contains("drabink", ignoreCase = true) -> "exercise_drabinka_koordynacyjna"
        exercise.title.contains("serwis", ignoreCase = true) -> "exercise_sekwencja_serwis_i_wolej"
        exercise.title.contains("koźle", ignoreCase = true) || exercise.title.contains("kozieł", ignoreCase = true) || exercise.title.contains("slajs", ignoreCase = true) || exercise.title.contains("atak na nisk", ignoreCase = true) -> "exercise_atak_niski_koziel"
        exercise.title.contains("interwał", ignoreCase = true) || exercise.title.contains("10-20-30", ignoreCase = true) -> "exercise_interwaly_kortowe_10_20_30"
        exercise.title.contains("farmera", ignoreCase = true) -> "exercise_spacer_farmera"
        exercise.title.contains("bułgar", ignoreCase = true) -> "exercise_przysiady_bulgarskie"
        exercise.title.contains("wiosło", ignoreCase = true) -> "exercise_wioslowanie_hantlem"
        exercise.title.contains("lekarsk", ignoreCase = true) || exercise.title.contains("rzuty piłką", ignoreCase = true) -> "exercise_rzuty_pilka_lekarska"
        exercise.title.contains("martwy ciąg", ignoreCase = true) || exercise.title.contains("kettlebel", ignoreCase = true) -> "exercise_martwy_ciag_jednonoz"
        else -> null
    }

    val imageResId = remember(imageName) {
        if (imageName != null) {
            context.resources.getIdentifier(imageName, "drawable", context.packageName)
        } else 0
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        if (imageResId != 0) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.35f),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceLight,
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = exercise.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            ExerciseSpecificIllustration(
                exerciseTitle = exercise.title,
                category = exercise.category,
                accentColor = categoryColor
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = exercise.title,
            fontSize = 22.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = OnBackgroundLight
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Kategoria: $plCategoryName • Cel: ${exercise.targetMuscleOrSkill}",
            style = MaterialTheme.typography.titleSmall,
            color = categoryColor
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "INSTRUKCJA WYKONANIA",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
            color = OnSurfaceVariantLight
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = exercise.instructions,
            style = MaterialTheme.typography.bodyMedium,
            color = OnBackgroundLight
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}