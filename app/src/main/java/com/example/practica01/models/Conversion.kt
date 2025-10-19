package com.example.practica01.models


import java.util.Date

data class Conversion(
    val id: String = "",
    val userId: String = "",
    val timestamp: Date = Date(),
    val amount: Double = 0.0,
    val fromCurrency: String = "",
    val toCurrency: String = "",
    val result: Double = 0.0
) {
    fun getFormattedResult(): String {
        return String.format("%.2f %s equivalen a %.2f %s", amount, fromCurrency, result, toCurrency)
    }
}

data class ExchangeRate(
    val currency: String = "",
    val rateToUSD: Double = 0.0
)