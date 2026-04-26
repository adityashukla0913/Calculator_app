package com.calcpro.calculator.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calcpro.calculator.model.CalculatorState
import com.calcpro.calculator.utils.ClipboardHelper

/**
 * Calculator display panel showing:
 * - Secondary line: the running expression (e.g., "12 + 5 =")
 * - Primary line: the main large number
 * - Copy button: tap to copy result to clipboard
 */
@Composable
fun CalculatorDisplay(
    state: CalculatorState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCopied by remember { mutableStateOf(false) }

    // Auto-hide "Copied!" tooltip after 1.5 seconds
    LaunchedEffect(showCopied) {
        if (showCopied) {
            kotlinx.coroutines.delay(1500)
            showCopied = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomEnd),
            horizontalAlignment = Alignment.End
        ) {
            // ── Secondary display (expression line) ──────────────────
            AnimatedVisibility(
                visible = state.secondaryDisplay.isNotEmpty(),
                enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { -20 },
                exit = fadeOut(tween(150))
            ) {
                Text(
                    text = state.secondaryDisplay,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Primary display (main number) ─────────────────────────
            // Font size auto-shrinks for long numbers
            val displayFontSize = when {
                state.primaryDisplay.length > 10 -> 42.sp
                state.primaryDisplay.length > 7  -> 56.sp
                else                             -> 72.sp
            }

            AnimatedContent(
                targetState = state.primaryDisplay,
                transitionSpec = {
                    (fadeIn(tween(120)) + slideInVertically(tween(120)) { 30 })
                        .togetherWith(fadeOut(tween(80)) + slideOutVertically(tween(80)) { -30 })
                },
                label = "display_number"
            ) { displayText ->
                Text(
                    text = displayText,
                    fontSize = displayFontSize,
                    fontWeight = FontWeight.Light,
                    color = if (state.isError)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Copy button row ────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedVisibility(visible = showCopied) {
                    Text(
                        text = "Copied!",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }

                // Copy icon button - only show when not in error state
                if (!state.isError) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                ClipboardHelper.copyToClipboard(context, state.primaryDisplay)
                                showCopied = true
                            }
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy result",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
