package com.example.athletiq.feature.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.athletiq.ui.theme.*

@Composable
fun ProfileCreationScreenRoot(
    onNavigateToOnboarding: (username: String, email: String, password: String, firstName: String, lastName: String, dob: String) -> Unit
) {
    ProfileCreationScreen(
        onNextClick = onNavigateToOnboarding
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCreationScreen(
    onNextClick: (username: String, email: String, password: String, firstName: String, lastName: String, dob: String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }

    val isPasswordValid = password.length >= 6
    val isEmailValid = email.contains("@") && email.contains(".")
    val isFormValid = username.isNotBlank() && isPasswordValid && isEmailValid && firstName.isNotBlank() && lastName.isNotBlank() && dob.isNotBlank()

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
                        "Stwórz konto",
                        fontSize = 30.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        color = OnBackgroundLight
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFDCE6F0))
            )
        },
        bottomBar = {
            Surface(
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ZenButton(
                        onClick = { onNextClick(username, email, password, firstName, lastName, dob) },
                        text = "Dalej: Kwestionariusz",
                        enabled = isFormValid
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(topGradient)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Dane Osobowe",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold
                ),
                color = OnBackgroundLight
            )
            
            Text(
                "Wprowadź dane do logowania oraz podstawowe informacje.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariantLight
            )

            Spacer(modifier = Modifier.height(4.dp))
            
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Nazwa użytkownika", color = OnSurfaceVariantLight) },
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

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Adres e-mail", color = OnSurfaceVariantLight) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceLight,
                    unfocusedContainerColor = SurfaceLight,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = OnBackgroundLight,
                    unfocusedTextColor = OnBackgroundLight
                )
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Hasło (min. 6 znaków)", color = OnSurfaceVariantLight) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text("Pokaż".takeIf { !passwordVisible } ?: "Ukryj", color = PrimaryBlue, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceLight,
                    unfocusedContainerColor = SurfaceLight,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedTextColor = OnBackgroundLight,
                    unfocusedTextColor = OnBackgroundLight
                )
            )
            
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Imię", color = OnSurfaceVariantLight) },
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
            
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Nazwisko", color = OnSurfaceVariantLight) },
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
            
            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Data urodzenia (RRRR-MM-DD)", color = OnSurfaceVariantLight) },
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
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F5F1)
@Composable
fun ProfileCreationScreenPreview() {
    AthletiQTheme {
        ProfileCreationScreen(
            onNextClick = { _, _, _, _, _, _ -> }
        )
    }
}