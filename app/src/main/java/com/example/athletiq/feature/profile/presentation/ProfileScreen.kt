package com.example.athletiq.feature.profile.presentation

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.athletiq.feature.profile.domain.model.UserProfile
import com.example.athletiq.feature.profile.presentation.edit_profile.EditProfileScreen
import com.example.athletiq.ui.theme.*
import java.io.File

fun translateToPolish(value: String): String {
    return when (value.trim()) {
        // Sports
        "Tennis" -> "Tenis"
        "Football" -> "Piłka nożna"
        "Running" -> "Bieganie"
        "Basketball" -> "Koszykówka"
        "Gym" -> "Siłownia"
        "Other" -> "Inny"
        
        // Skill levels
        "Beginner" -> "Początkujący"
        "Intermediate" -> "Średniozaawansowany"
        "Advanced" -> "Zaawansowany"
        "Pro" -> "Profesjonalista"
        
        // Days of week
        "Monday" -> "Poniedziałek"
        "Tuesday" -> "Wtorek"
        "Wednesday" -> "Środa"
        "Thursday" -> "Czwartek"
        "Friday" -> "Piątek"
        "Saturday" -> "Sobota"
        "Sunday" -> "Niedziela"
        
        // Goals
        "Increase Agility" -> "Zwiększenie zwrotności"
        "Injury Prevention" -> "Profilaktyka kontuzji"
        "Match Endurance" -> "Wytrzymałość meczowa"
        "More Power" -> "Większa siła i moc"
        
        // Injuries
        "Shoulder" -> "Bark"
        "Knee" -> "Kolano"
        "Lower Back" -> "Dolny odcinek pleców"
        "Elbow" -> "Łokieć"
        "Ankle" -> "Staw skokowy"
        
        else -> value
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenRoot(
    viewModel: ProfileViewModel = hiltViewModel(),
    onNavigateToInjuryRegister: () -> Unit = {},
    onLoggedOut: () -> Unit = {}
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    ProfileScreen(
        profile = profile,
        allUsers = allUsers,
        onUpdateProfile = viewModel::updateProfile,
        onUpdateAvatarUri = viewModel::updateAvatarUri,
        onNavigateToInjuryRegister = onNavigateToInjuryRegister,
        onLogoutClick = {
            viewModel.logout(onLoggedOut)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    allUsers: List<UserProfile>,
    onUpdateProfile: (sport: String, skillLevel: String, availability: Set<String>, goals: Set<String>, injuries: Set<String>) -> Unit,
    onUpdateAvatarUri: (String) -> Unit = {},
    onNavigateToInjuryRegister: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    var showEditSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val destFile = File(context.filesDir, "avatar_${System.currentTimeMillis()}.jpg")
                inputStream?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                onUpdateAvatarUri(destFile.absolutePath)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val topGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFDCE6F0), // Bleached sky blue
            Color(0xFFF4E3DF), // Powdered peach blossom pink
            BackgroundLight
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(topGradient)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Header without duplicate edit icon
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                "Profil zawodnika",
                fontSize = 30.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                color = OnBackgroundLight
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Header Hero Card with Monogram Avatar
            ZenCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        val avatarFile = remember(profile.avatarUri) {
                            profile.avatarUri?.let { File(it) }
                        }

                        if (avatarFile != null && avatarFile.exists()) {
                            val bitmap = remember(profile.avatarUri) {
                                BitmapFactory.decodeFile(avatarFile.absolutePath)
                            }
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Zdjęcie profilowe",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .border(2.dp, Color(0xFFB86B63), CircleShape)
                                )
                            } else {
                                DefaultAvatarBox(firstName = profile.firstName, lastName = profile.lastName)
                            }
                        } else {
                            DefaultAvatarBox(firstName = profile.firstName, lastName = profile.lastName)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        val fullName = "${profile.firstName} ${profile.lastName}".trim()
                        Text(
                            text = fullName.ifEmpty { "Sportowiec" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = OnBackgroundLight
                        )
                        if (profile.username.isNotBlank()) {
                            Text(
                                text = "@${profile.username}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TertiaryEarth
                            )
                        }
                        if (profile.email.isNotBlank()) {
                            Text(
                                text = profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantLight
                            )
                        }
                    }
                }
            }

            // Personal Information Card (Peach Blossom Pink Accent)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(Color(0xFFB86B63))
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "DANE OSOBOWE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFFB86B63)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ProfileDetailRow(label = "Data urodzenia", value = profile.dob.ifEmpty { "Nie podano" })
                    }
                }
            }

            // Athletic Profile Card (Tight Height with Single Edit Trigger)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle)
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    // Left 5.dp SageOlive Accent Strip
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(ZoneSweetSpot)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PROFIL SPORTOWY",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                                color = ZoneSweetSpot
                            )
                            TextButton(
                                onClick = { showEditSheet = true },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text("Edytuj", color = TertiaryEarth, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        ProfileDetailRow(label = "Główny sport", value = "Tenis")
                        Spacer(modifier = Modifier.height(6.dp))
                        ProfileDetailRow(label = "Poziom ACWR", value = profile.playerLevel.polishLabel)

                        Spacer(modifier = Modifier.height(10.dp))

                        // Availability (SageOlive 0.18f background, dark green text)
                        Text(
                            text = "DOSTĘPNOŚĆ CZASOWA",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold),
                            color = OnSurfaceVariantLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (profile.trainingAvailability.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                profile.trainingAvailability.forEach { day ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ZoneSweetSpot.copy(alpha = 0.18f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ZoneSweetSpot.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = translateToPolish(day),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF2E381E),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text("Nie określono", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariantLight)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Goals (Peach Blossom Pink 0xFFF2DFDB background, dark terracotta text)
                        Text(
                            text = "CELE TRENINGOWE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold),
                            color = OnSurfaceVariantLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (profile.primaryGoals.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                profile.primaryGoals.forEach { goal ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFF2DFDB),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC98A82).copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = translateToPolish(goal),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF4A2521),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text("Nie określono", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariantLight)
                        }
                    }
                }
            }

            // Injury Register Navigation Card
            ZenCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToInjuryRegister)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SecondaryTerracotta.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Healing,
                                contentDescription = null,
                                tint = SecondaryTerracotta,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Rejestr kontuzji",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnBackgroundLight
                            )
                            Text(
                                text = "Historia urazów i aktywna ochrona",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantLight
                            )
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = OnSurfaceVariantLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Single Bottom Logout Button
            OutlinedButton(
                onClick = onLogoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryTerracotta),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = SecondaryTerracotta
                )
            ) {
                Text("Wyloguj się", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showEditSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            containerColor = SurfaceLight
        ) {
            EditProfileScreen(
                currentProfile = profile,
                onSaveProfile = { sport, skillLevel, availability, goals, injuries ->
                    onUpdateProfile(sport, skillLevel, availability, goals, injuries)
                    showEditSheet = false
                },
                onBackClick = { showEditSheet = false }
            )
        }
    }
}

@Composable
fun DefaultAvatarBox(firstName: String, lastName: String) {
    val initials = buildString {
        if (firstName.isNotBlank()) append(firstName.first().uppercaseChar())
        if (lastName.isNotBlank()) append(lastName.first().uppercaseChar())
    }.ifBlank { "AZ" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Color(0xFFE8C4BE))
            .border(2.dp, Color(0xFFB86B63), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            fontSize = 26.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF8C5151)
        )
    }
}

@Composable
fun ProfileDetailRow(label: String, value: String) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariantLight
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = OnBackgroundLight
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F5F1)
@Composable
fun ProfileScreenPreview() {
    AthletiQTheme {
        ProfileScreen(
            profile = UserProfile(username = "alex_runner", firstName = "Alex", lastName = "Morgan", sport = "Tenis"),
            allUsers = emptyList(),
            onUpdateProfile = { _, _, _, _, _ -> },
            onLogoutClick = {}
        )
    }
}