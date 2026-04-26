package com.calcpro.calculator.utils

import com.calcpro.calculator.model.CalculatorDatabase
import com.calcpro.calculator.model.HistoryEntry
import com.calcpro.calculator.model.toEntity
import com.calcpro.calculator.model.toHistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository pattern: abstracts data sources from the ViewModel.
 * ViewModel only knows about the Repository, not Room directly.
 */
class CalculatorRepository(database: CalculatorDatabase) {

    private val historyDao = database.historyDao()

    /**
     * Reactive stream of all history entries (newest first).
     * UI automatically updates when data changes.
     */
    val allHistory: Flow<List<HistoryEntry>> = historyDao.getAllHistory()
        .map { entities -> entities.map { it.toHistoryEntry() } }

    /** Save a calculation to history */
    suspend fun saveCalculation(expression: String, result: String) {
        val entry = HistoryEntry(expression = expression, result = result)
        historyDao.insertHistory(entry.toEntity())
    }

    /** Remove all history entries */
    suspend fun clearHistory() {
        historyDao.clearAllHistory()
    }
}
