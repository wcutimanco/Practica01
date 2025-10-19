package com.example.practica01.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.currencyconverter.models.Conversion
import com.example.currencyconverter.repository.FirebaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversionViewModel @Inject constructor(
    private val repository: FirebaseRepository
) : ViewModel() {

    private val _exchangeRates = MutableStateFlow<Map<String, Double>>(emptyMap())
    val exchangeRates: StateFlow<Map<String, Double>> = _exchangeRates.asStateFlow()

    private val _conversionResult = MutableStateFlow<String?>(null)
    val conversionResult: StateFlow<String?> = _conversionResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadExchangeRates()
    }

    private fun loadExchangeRates() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _exchangeRates.value = repository.getExchangeRates()
                if (_exchangeRates.value.isEmpty()) {
                    _exchangeRates.value = getDefaultRates()
                }
            } catch (e: Exception) {
                _exchangeRates.value = getDefaultRates()
                _errorMessage.value = "Usando tasas por defecto"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun convertCurrency(
        amount: Double,
        fromCurrency: String,
        toCurrency: String,
        userId: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val rates = _exchangeRates.value
                if (rates.isEmpty()) {
                    _errorMessage.value = "No hay tasas de cambio disponibles"
                    return@launch
                }

                val fromRate = rates[fromCurrency] ?: 1.0
                val toRate = rates[toCurrency] ?: 1.0

                val amountInUSD = amount / fromRate
                val result = amountInUSD * toRate

                val conversion = Conversion(
                    userId = userId,
                    amount = amount,
                    fromCurrency = fromCurrency,
                    toCurrency = toCurrency,
                    result = result
                )

                repository.saveConversion(conversion)

                _conversionResult.value = conversion.getFormattedResult()
                _errorMessage.value = null

            } catch (e: Exception) {
                _errorMessage.value = "Error en la conversión: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun getDefaultRates(): Map<String, Double> {
        return mapOf(
            "USD" to 1.0,
            "EUR" to 0.85,
            "PEN" to 3.7,
            "GBP" to 0.73,
            "JPY" to 110.0
        )
    }

    fun clearResult() {
        _conversionResult.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}