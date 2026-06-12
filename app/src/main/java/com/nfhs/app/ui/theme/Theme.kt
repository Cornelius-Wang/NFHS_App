package com.nfhs.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NfhsColorScheme: ColorScheme =
    darkColorScheme(
        primary = NfhsBlue,
        onPrimary = NfhsWhite,
        secondary = NfhsBlueBright,
        onSecondary = NfhsWhite,
        tertiary = NfhsRed,
        background = NfhsNavyDeep,
        onBackground = NfhsTextPrimary,
        surface = NfhsNavy,
        onSurface = NfhsTextPrimary,
        surfaceVariant = NfhsNavyCard,
        onSurfaceVariant = NfhsTextSecondary,
        primaryContainer = NfhsBlue,
        onPrimaryContainer = NfhsWhite,
        outline = NfhsCardBorder,
    )

@Composable
fun NFHSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NfhsColorScheme,
        typography = NfhsTypography,
        content = content,
    )
}
