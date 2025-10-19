package com.example.practica01.repository

import com.example.currencyconverter.models.Conversion
import com.example.currencyconverter.models.ExchangeRate
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseRepository @Inject constructor() {
    private val db = FirebaseFirestore.getInstance()
    private val ratesCollection = "rates"
    private val historyCollection = "conversion_history"

    suspend fun getExchangeRates(): Map<String, Double> {
        return try {
            val snapshot = db.collection(ratesCollection).get().await()
            val rates = mutableMapOf<String, Double>()
            snapshot.documents.forEach { document ->
                val rate = document.toObject<ExchangeRate>()
                rate?.let {
                    rates[it.currency] = it.rateToUSD
                }
            }
            rates
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun saveConversion(conversion: Conversion): Boolean {
        return try {
            db.collection(historyCollection).add(conversion).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getUserHistory(userId: String): List<Conversion> {
        return try {
            val snapshot = db.collection(historyCollection)
                .whereEqualTo("userId", userId)
                .orderBy("timestamp")
                .get()
                .await()

            snapshot.documents.mapNotNull { document ->
                document.toObject<Conversion>()?.copy(id = document.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}