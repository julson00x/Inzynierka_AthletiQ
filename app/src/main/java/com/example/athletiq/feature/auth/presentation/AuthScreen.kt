package com.example.athletiq.feature.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.athletiq.ui.theme.*

@Composable
fun AuthScreenRoot(
    onNavigateToLogin: () -> Unit,
    onNavigateToCreateAccount: () -> Unit
) {
    AuthScreen(
        onLoginClick = onNavigateToLogin,
        onCreateAccountClick = onNavigateToCreateAccount
    )
}

@Composable
fun AuthScreen(
    onLoginClick: () -> Unit,
    onCreateAccountClick: () -> Unit
) {
    val topGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFDCE6F0), // Bleached sky blue
            Color(0xFFF4E3DF), // Powdered peach blossom pink
            BackgroundLight
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(topGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ATHLETIQ",
                fontSize = 42.sp,
                fontFamily = FontFamily.Serif,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundLight,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Precyzja Biometryczna • Trening Tenisowy i Regeneracja",
                style = MaterialTheme.typography.bodyMedium.copy(
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center,
                color = OnSurfaceVariantLight
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            
            Button(
                onClick = onCreateAccountClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SecondaryTerracotta
                )
            ) {
                Text(
                    text = "Stwórz konto",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onLoginClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF2DFDB)
                )
            ) {
                Text(
                    text = "Zaloguj się",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF8C5151)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F5F1)
@Composable
fun AuthScreenPreview() {
    AthletiQTheme {
        AuthScreen(
            onLoginClick = {},
            onCreateAccountClick = {}
        )
    }
}