package com.calcpro.calculator.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// ─────────────────────────────────────────────
// MATERIAL 3 COLOR SCHEMES
// ─────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary = BtnOperator_Light,
    onPrimary = TextOnOperator,
    primaryContainer = BtnOperator_Light,
    secondary = BtnSpecial_Light,
    onSecondary = TextOnSpecial_Light,
    background = Background_Light,
    onBackground = TextPrimary_Light,
    surface = Surface_Light,
    onSurface = TextPrimary_Light,
    surfaceVariant = BtnNumber_Light,
    onSurfaceVariant = TextPrimary_Light,
    error = ErrorColor,
)

private val DarkColorScheme = darkColorScheme(
    primary = BtnOperator_Dark,
    onPrimary = TextOnOperator,
    primaryContainer = BtnOperator_Dark,
    secondary = BtnSpecial_Dark,
    onSecondary = TextOnSpecial_Dark,
    background = Background_Dark,
    onBackground = TextPrimary_Dark,
    surface = Surface_Dark,
    onSurface = TextPrimary_Dark,
    surfaceVariant = BtnNumber_Dark,
    onSurfaceVariant = TextPrimary_Dark,
    error = ErrorColor,
)

// ─────────────────────────────────────────────
// TYPOGRAPHY
// ─────────────────────────────────────────────

val CalcTypography = Typography(
    // Main display number - large and light weight
    displayLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Light,
        fontSize = 64.sp
    ),
    // Secondary display (running expression)
    bodyMedium = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 20.sp
    ),
    // Button labels
    labelLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 26.sp
    )
)

// ─────────────────────────────────────────────
// MAIN THEME COMPOSABLE
// ─────────────────────────────────────────────

@Composable
fun CalcProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Update status bar color to match app background
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CalcTypography,
        content = content
    )
}
