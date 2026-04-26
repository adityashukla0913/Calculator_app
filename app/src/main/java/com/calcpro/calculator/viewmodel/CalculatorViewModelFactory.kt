package com.calcpro.calculator.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * ViewModelFactory for CalculatorViewModel.
 *
 * Required because CalculatorViewModel takes an Application parameter
 * (it extends AndroidViewModel). Without this factory, the default
 * ViewModelProvider cannot construct it.
 *
 * Usage in Compose:
 *   val viewModel: CalculatorViewModel = viewModel()
 *   // AndroidViewModel is automatically handled by viewModel() — no factory needed
 *   // This factory is provided as a fallback / explicit injection example.
 *
 * If you add Hilt later, replace this with @HiltViewModel + @Inject constructor.
 */
class CalculatorViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            return CalculatorViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
