package com.calcpro.calculator.model

/**
 * Sealed class representing all calculator operations.
 * Using sealed class ensures exhaustive when-expressions and type safety.
 */
sealed class CalculatorOperation(val symbol: String) {
    object Add : CalculatorOperation("+")
    object Subtract : CalculatorOperation("−")
    object Multiply : CalculatorOperation("×")
    object Divide : CalculatorOperation("÷")
    object Percent : CalculatorOperation("%")
}

/**
 * Sealed class representing all calculator actions/button presses.
 * This is the single source of truth for what the user can do.
 */
sealed class CalculatorAction {
    // Number input
    data class Number(val number: Int) : CalculatorAction()
    data class Decimal(val dot: String = ".") : CalculatorAction()

    // Operations
    data class Operation(val operation: CalculatorOperation) : CalculatorAction()

    // Special operations
    object Square : CalculatorAction()
    object SquareRoot : CalculatorAction()
    object ToggleSign : CalculatorAction()

    // Control actions
    object Calculate : CalculatorAction()      // = button
    object Clear : CalculatorAction()          // C button (clear current entry)
    object AllClear : CalculatorAction()       // AC button (clear everything)
    object Backspace : CalculatorAction()      // ⌫ button
}

/**
 * Data class representing the UI state of the calculator.
 * Immutable state that the ViewModel exposes to the UI.
 */
data class CalculatorState(
    val primaryDisplay: String = "0",       // Main large display
    val secondaryDisplay: String = "",       // Expression shown above (e.g., "12 + 34")
    val isError: Boolean = false,            // True when divide by zero etc.
    val isResultShown: Boolean = false       // True after = is pressed
)

/**
 * Data class representing a single calculation history entry.
 */
data class HistoryEntry(
    val expression: String,   // e.g., "12 + 5"
    val result: String,       // e.g., "17"
    val timestamp: Long = System.currentTimeMillis()
)
