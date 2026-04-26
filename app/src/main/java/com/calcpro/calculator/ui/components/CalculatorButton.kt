package com.calcpro.calculator.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Enum defining the visual style/type of a calculator button.
 * Each type maps to different colors from the theme.
 */
enum class ButtonType {
    NUMBER,     // White/dark gray - regular digit buttons
    OPERATOR,   // Blue - +, -, ×, ÷, =
    SPECIAL,    // Gray - AC, C, +/-, %
    FUNCTION    // Different style for √, x², etc.
}

/**
 * Reusable CalculatorButton composable.
 *
 * Features:
 * - Press scale animation (shrinks on press, bounces back)
 * - Shadow elevation for depth
 * - Supports span (double-width for 0 button)
 * - Haptic feedback on press
 * - Accessible content description
 */
@Composable
fun CalculatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    buttonType: ButtonType = ButtonType.NUMBER,
    fontSize: TextUnit = 26.sp,
    contentDescription: String = symbol,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Scale animation: 0.94 when pressed, 1.0 when released
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = tween(durationMillis = if (isPressed) 80 else 150),
        label = "button_scale"
    )

    // Resolve colors based on button type
    val backgroundColor = when (buttonType) {
        ButtonType.NUMBER   -> MaterialTheme.colorScheme.surfaceVariant
        ButtonType.OPERATOR -> MaterialTheme.colorScheme.primary
        ButtonType.SPECIAL  -> MaterialTheme.colorScheme.secondary
        ButtonType.FUNCTION -> MaterialTheme.colorScheme.secondary
    }

    val textColor = when (buttonType) {
        ButtonType.NUMBER   -> MaterialTheme.colorScheme.onSurfaceVariant
        ButtonType.OPERATOR -> MaterialTheme.colorScheme.onPrimary
        ButtonType.SPECIAL  -> MaterialTheme.colorScheme.onSecondary
        ButtonType.FUNCTION -> MaterialTheme.colorScheme.onSecondary
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 2.dp else 6.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.15f),
                spotColor = Color.Black.copy(alpha = 0.25f)
            )
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null, // We handle our own press effect via scale
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .semantics {
                this.contentDescription = contentDescription
            }
    ) {
        Text(
            text = symbol,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
