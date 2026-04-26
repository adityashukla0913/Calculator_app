package com.calcpro.calculator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.calcpro.calculator.model.*
import com.calcpro.calculator.utils.CalculatorEngine
import com.calcpro.calculator.utils.CalculatorRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * CalculatorViewModel - MVVM ViewModel
 *
 * Responsibilities:
 * - Holds ALL calculator state (no state in UI layer)
 * - Processes all user actions via [onAction]
 * - Persists history to Room via Repository
 * - Exposes state as StateFlow for Compose to observe
 *
 * Survives configuration changes (screen rotation) automatically.
 */
class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    // ─── Repository ───────────────────────────────────────────────────────────

    private val repository = CalculatorRepository(
        com.calcpro.calculator.model.CalculatorDatabase.getDatabase(application)
    )

    // ─── Internal mutable state ───────────────────────────────────────────────

    /** The current number being entered */
    private var currentNumber = ""

    /** The first operand (stored after an operator is pressed) */
    private var firstOperand: Double? = null

    /** The currently selected operation */
    private var pendingOperation: CalculatorOperation? = null

    /** True when the user just pressed = and a result is showing */
    private var resultShown = false

    // ─── Public state exposed to UI ───────────────────────────────────────────

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    /** History stream directly from Room database */
    val history: StateFlow<List<HistoryEntry>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ─── Action Handler ───────────────────────────────────────────────────────

    /**
     * Single entry point for ALL user interactions.
     * This is the core of the calculator logic.
     */
    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number    -> handleNumber(action.number)
            is CalculatorAction.Decimal   -> handleDecimal()
            is CalculatorAction.Operation -> handleOperation(action.operation)
            is CalculatorAction.Calculate -> handleCalculate()
            is CalculatorAction.Clear     -> handleClear()
            is CalculatorAction.AllClear  -> handleAllClear()
            is CalculatorAction.Backspace -> handleBackspace()
            is CalculatorAction.Square    -> handleSquare()
            is CalculatorAction.SquareRoot -> handleSquareRoot()
            is CalculatorAction.ToggleSign -> handleToggleSign()
        }
    }

    // ─── Individual Action Handlers ───────────────────────────────────────────

    private fun handleNumber(digit: Int) {
        // If a result was just shown and user starts typing new number, reset
        if (resultShown) {
            currentNumber = digit.toString()
            firstOperand = null
            pendingOperation = null
            resultShown = false
            updateDisplay()
            return
        }

        // Prevent leading zeros (e.g., "007" → "7")
        if (currentNumber == "0" && digit != 0) {
            currentNumber = digit.toString()
        } else if (currentNumber == "0" && digit == 0) {
            // Stay as "0"
        } else {
            // Limit input length to 12 digits
            if (currentNumber.replace("-", "").replace(".", "").length < 12) {
                currentNumber += digit.toString()
            }
        }

        updateDisplay()
    }

    private fun handleDecimal() {
        if (resultShown) {
            currentNumber = "0."
            resultShown = false
            updateDisplay()
            return
        }

        // Don't add duplicate decimal point
        if (!currentNumber.contains(".")) {
            currentNumber = if (currentNumber.isEmpty()) "0." else "$currentNumber."
        }
        updateDisplay()
    }

    private fun handleOperation(operation: CalculatorOperation) {
        // If there's already a pending operation and a current number, calculate intermediate result
        if (pendingOperation != null && currentNumber.isNotEmpty() && !resultShown) {
            val second = CalculatorEngine.parseNumber(currentNumber) ?: 0.0
            val first = firstOperand ?: 0.0
            val result = CalculatorEngine.calculate(first, second, pendingOperation!!)
            result.onSuccess { value ->
                firstOperand = value
                currentNumber = ""
            }.onFailure {
                showError()
                return
            }
        } else if (currentNumber.isNotEmpty()) {
            firstOperand = CalculatorEngine.parseNumber(currentNumber) ?: 0.0
            currentNumber = ""
        } else if (firstOperand == null) {
            firstOperand = 0.0
        }

        pendingOperation = operation
        resultShown = false
        updateDisplayWithOperation()
    }

    private fun handleCalculate() {
        val first = firstOperand ?: return
        val operation = pendingOperation ?: return

        // If no second number entered, use first operand (e.g., 5 + = 10)
        val secondStr = if (currentNumber.isEmpty()) {
            CalculatorEngine.formatResult(first)
        } else {
            currentNumber
        }

        val second = CalculatorEngine.parseNumber(secondStr) ?: return

        val expression = "${CalculatorEngine.formatResult(first)} ${operation.symbol} ${CalculatorEngine.formatResult(second)}"

        CalculatorEngine.calculate(first, second, operation)
            .onSuccess { result ->
                val formatted = CalculatorEngine.formatResult(result)
                _state.value = CalculatorState(
                    primaryDisplay = formatted,
                    secondaryDisplay = "$expression =",
                    isResultShown = true
                )
                // Save to history
                viewModelScope.launch {
                    repository.saveCalculation(expression, formatted)
                }
                // Update internal state
                firstOperand = result
                currentNumber = formatted
                pendingOperation = null
                resultShown = true
            }
            .onFailure { error ->
                val errorMsg = when {
                    error.message?.contains("zero") == true -> "Cannot ÷ by 0"
                    else -> "Error"
                }
                _state.value = CalculatorState(
                    primaryDisplay = errorMsg,
                    secondaryDisplay = expression,
                    isError = true
                )
                resetInternalState()
            }
    }

    private fun handleClear() {
        // C clears only current entry, keeps firstOperand and operation
        currentNumber = ""
        resultShown = false
        updateDisplay()
    }

    private fun handleAllClear() {
        resetInternalState()
        _state.value = CalculatorState(primaryDisplay = "0")
    }

    private fun handleBackspace() {
        if (resultShown || currentNumber.isEmpty()) {
            handleAllClear()
            return
        }
        currentNumber = if (currentNumber.length <= 1) "" else currentNumber.dropLast(1)
        updateDisplay()
    }

    private fun handleSquare() {
        val current = CalculatorEngine.parseNumber(currentNumber.ifEmpty { "0" }) ?: return
        val result = CalculatorEngine.square(current)
        val formatted = CalculatorEngine.formatResult(result)
        currentNumber = formatted
        _state.value = CalculatorState(
            primaryDisplay = formatted,
            secondaryDisplay = "sqr(${CalculatorEngine.formatResult(current)})",
            isResultShown = true
        )
        resultShown = true
    }

    private fun handleSquareRoot() {
        val current = CalculatorEngine.parseNumber(currentNumber.ifEmpty { "0" }) ?: return
        CalculatorEngine.squareRoot(current)
            .onSuccess { result ->
                val formatted = CalculatorEngine.formatResult(result)
                currentNumber = formatted
                _state.value = CalculatorState(
                    primaryDisplay = formatted,
                    secondaryDisplay = "√(${CalculatorEngine.formatResult(current)})",
                    isResultShown = true
                )
                resultShown = true
            }
            .onFailure {
                showError()
            }
    }

    private fun handleToggleSign() {
        val current = CalculatorEngine.parseNumber(currentNumber.ifEmpty { "0" }) ?: return
        currentNumber = CalculatorEngine.formatResult(-current)
        updateDisplay()
    }

    // ─── History ──────────────────────────────────────────────────────────────

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    // ─── Helper Methods ───────────────────────────────────────────────────────

    private fun updateDisplay() {
        val display = when {
            currentNumber.isEmpty() && firstOperand != null ->
                CalculatorEngine.formatResult(firstOperand!!)
            currentNumber.isEmpty() -> "0"
            else -> currentNumber
        }
        _state.value = CalculatorState(
            primaryDisplay = display,
            secondaryDisplay = buildSecondaryDisplay()
        )
    }

    private fun updateDisplayWithOperation() {
        val first = firstOperand ?: 0.0
        _state.value = CalculatorState(
            primaryDisplay = if (currentNumber.isEmpty())
                CalculatorEngine.formatResult(first)
            else currentNumber,
            secondaryDisplay = "${CalculatorEngine.formatResult(first)} ${pendingOperation?.symbol ?: ""}"
        )
    }

    private fun buildSecondaryDisplay(): String {
        return if (firstOperand != null && pendingOperation != null) {
            "${CalculatorEngine.formatResult(firstOperand!!)} ${pendingOperation!!.symbol}"
        } else ""
    }

    private fun showError() {
        _state.value = CalculatorState(
            primaryDisplay = "Error",
            isError = true
        )
        resetInternalState()
    }

    private fun resetInternalState() {
        currentNumber = ""
        firstOperand = null
        pendingOperation = null
        resultShown = false
    }
}
