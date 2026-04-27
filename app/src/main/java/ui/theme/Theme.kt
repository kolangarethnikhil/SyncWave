package com.syncwave.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object SyncColors {
    val Background     = Color(0xFF131313)
    val CardSurface    = Color(0xFF1C1B1B)
    val CardDeep       = Color(0xFF161515)
    val BrandGold      = Color(0xFFEDCC58)
    val BrandTeal      = Color(0xFF45E8D7)
    val BrandPurple    = Color(0xFFD7C5FF)
    val PurpleVibrant  = Color(0xFFAB82FF)
    val TextPrimary    = Color(0xFFE5E2E1)
    val TextSecondary  = Color(0xFFD0C5AF)
    val TextTertiary   = Color(0xFF99907C)
    val OnGold         = Color(0xFF231B00)
    val OnTeal         = Color(0xFF003732)
    val OnPurple       = Color(0xFF3C0091)
    val StatusGreen    = Color(0xFF31D37A)
    val ErrorRed       = Color(0xFFFF6C69)
    val NavBar         = Color(0xFF0D0D0D)
    val DividerLine    = Color(0xFF252525)
}

@Composable
fun SyncWaveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary      = SyncColors.BrandGold,
            secondary    = SyncColors.BrandTeal,
            tertiary     = SyncColors.BrandPurple,
            background   = SyncColors.Background,
            surface      = SyncColors.CardSurface,
            onPrimary    = SyncColors.OnGold,
            onSecondary  = SyncColors.OnTeal,
            onBackground = SyncColors.TextPrimary,
            onSurface    = SyncColors.TextPrimary,
        ),
        content = content
    )
}