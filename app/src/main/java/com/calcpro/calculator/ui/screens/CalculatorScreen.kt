package com.calcpro.calculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calcpro.calculator.model.CalculatorAction
import com.calcpro.calculator.model.CalculatorOperation
import com.calcpro.calculator.ui.components.*
import com.calcpro.calculator.viewmodel.CalculatorViewModel
import kotlinx.coroutines.launch

/**
 * Root screen composable.
 * Wires together the ViewModel, Display, ButtonGrid, History sheet, and Settings dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    // Feedback states (stub — wire to PreferencesManager for persistence)
    var soundEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }

    // ── Settings Dialog ────────────────────────────────────────────────────────
    if (showSettings) {
        SettingsDialog(
            soundEnabled = soundEnabled,
            vibrationEnabled = vibrationEnabled,
            onSoundToggle = { soundEnabled = it },
            onVibrationToggle = { vibrationEnabled = it },
            onDismiss = { showSettings = false }
        )
    }

    // ── History Bottom Sheet ───────────────────────────────────────────────────
    if (showHistory) {
        ModalBottomSheet(
            onDismissRequest = { showHistory = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            HistoryPanel(
                history = history,
                onClearHistory = { viewModel.clearHistory() },
                onDismiss = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        showHistory = false
                    }
                }
            )
        }
    }

    // ── Main Screen Layout ────────────────────────────────────────────────────
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
    ) {
        // Top action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = { showHistory = true }) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "View history",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
            IconButton(onClick = { showSettings = true }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // Display — takes all remaining vertical space
        CalculatorDisplay(
            state = state,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        // Button grid
        ButtonGrid(
            onAction = viewModel::onAction,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 8.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BUTTON GRID
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Full 5-row button grid layout:
 *
 * Row 1: AC  +/-  %    ÷
 * Row 2: 7   8    9    ×
 * Row 3: 4   5    6    −
 * Row 4: 1   2    3    +
 * Row 5: 0(wide)  .    =
 *
 * Plus advanced row at top:
 * Row 0: √   x²   ⌫   (empty)
 */
@Composable
private fun ButtonGrid(
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonSpacing = 8.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(buttonSpacing)
    ) {
        // ── Advanced row: √  x²  ⌫ ────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            CalculatorButton(
                symbol = "√",
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1.1f),
                buttonType = ButtonType.FUNCTION,
                fontSize = 24.sp,
                contentDescription = "Square root"
            ) { onAction(CalculatorAction.SquareRoot) }

            CalculatorButton(
                symbol = "x²",
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1.1f),
                buttonType = ButtonType.FUNCTION,
                fontSize = 22.sp,
                contentDescription = "Square"
            ) { onAction(CalculatorAction.Square) }

            CalculatorButton(
                symbol = "⌫",
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1.1f),
                buttonType = ButtonType.SPECIAL,
                fontSize = 22.sp,
                contentDescription = "Backspace"
            ) { onAction(CalculatorAction.Backspace) }

            // Empty placeholder to align with 4-column grid
            Spacer(modifier = Modifier.weight(1f))
        }

        // ── Row 1: AC  +/-  %  ÷ ─────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            CalculatorButton(
                symbol = "AC",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.SPECIAL,
                fontSize = 20.sp,
                contentDescription = "All clear"
            ) { onAction(CalculatorAction.AllClear) }

            CalculatorButton(
                symbol = "+/-",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.SPECIAL,
                fontSize = 20.sp,
                contentDescription = "Toggle sign"
            ) { onAction(CalculatorAction.ToggleSign) }

            CalculatorButton(
                symbol = "%",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.SPECIAL,
                fontSize = 24.sp,
                contentDescription = "Percent"
            ) { onAction(CalculatorAction.Operation(CalculatorOperation.Percent)) }

            CalculatorButton(
                symbol = "÷",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.OPERATOR,
                fontSize = 28.sp,
                contentDescription = "Divide"
            ) { onAction(CalculatorAction.Operation(CalculatorOperation.Divide)) }
        }

        // ── Row 2: 7  8  9  × ────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            listOf(7, 8, 9).forEach { digit ->
                CalculatorButton(
                    symbol = digit.toString(),
                    modifier = Modifier.weight(1f).aspectRatio(1.1f),
                    buttonType = ButtonType.NUMBER
                ) { onAction(CalculatorAction.Number(digit)) }
            }
            CalculatorButton(
                symbol = "×",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.OPERATOR,
                fontSize = 28.sp,
                contentDescription = "Multiply"
            ) { onAction(CalculatorAction.Operation(CalculatorOperation.Multiply)) }
        }

        // ── Row 3: 4  5  6  − ────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            listOf(4, 5, 6).forEach { digit ->
                CalculatorButton(
                    symbol = digit.toString(),
                    modifier = Modifier.weight(1f).aspectRatio(1.1f),
                    buttonType = ButtonType.NUMBER
                ) { onAction(CalculatorAction.Number(digit)) }
            }
            CalculatorButton(
                symbol = "−",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.OPERATOR,
                fontSize = 28.sp,
                contentDescription = "Subtract"
            ) { onAction(CalculatorAction.Operation(CalculatorOperation.Subtract)) }
        }

        // ── Row 4: 1  2  3  + ────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            listOf(1, 2, 3).forEach { digit ->
                CalculatorButton(
                    symbol = digit.toString(),
                    modifier = Modifier.weight(1f).aspectRatio(1.1f),
                    buttonType = ButtonType.NUMBER
                ) { onAction(CalculatorAction.Number(digit)) }
            }
            CalculatorButton(
                symbol = "+",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.OPERATOR,
                fontSize = 28.sp,
                contentDescription = "Add"
            ) { onAction(CalculatorAction.Operation(CalculatorOperation.Add)) }
        }

        // ── Row 5: 0(wide)  .  = ─────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            // Zero button — double width (weight = 2)
            CalculatorButton(
                symbol = "0",
                modifier = Modifier
                    .weight(2f)
                    .aspectRatio(2.2f),   // Slightly flatter for better fit
                buttonType = ButtonType.NUMBER,
                contentDescription = "Zero"
            ) { onAction(CalculatorAction.Number(0)) }

            CalculatorButton(
                symbol = ".",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.NUMBER,
                fontSize = 30.sp,
                contentDescription = "Decimal point"
            ) { onAction(CalculatorAction.Decimal()) }

            CalculatorButton(
                symbol = "=",
                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                buttonType = ButtonType.OPERATOR,
                fontSize = 28.sp,
                contentDescription = "Equals"
            ) { onAction(CalculatorAction.Calculate) }
        }
    }
}
