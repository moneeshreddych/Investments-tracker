package com.android.finance.dgold.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class GoldPriceHistoryRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    fun saveGoldPrice(price: Double) {
        if (price <= 0.0) return

        val document = mapOf(
            FIELD_PRICE to price,
            FIELD_TIMESTAMP to System.currentTimeMillis()
        )

        firestore.collection(COLLECTION_GOLD_PRICES).add(document)
    }

    suspend fun getGoldHistory(): List<Pair<Long, Double>> {
        val snapshot = firestore.collection(COLLECTION_GOLD_PRICES)
            .orderBy(FIELD_TIMESTAMP, Query.Direction.ASCENDING)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            val timestamp = document.getLong(FIELD_TIMESTAMP) ?: return@mapNotNull null
            val price = document.getDouble(FIELD_PRICE) ?: return@mapNotNull null
            timestamp to price
        }
    }

    fun observeGoldHistory(
        onUpdate: (List<GoldPricePoint>) -> Unit,
        onError: (Throwable) -> Unit = { it.printStackTrace() }
    ): ListenerRegistration {
        return firestore.collection(COLLECTION_GOLD_PRICES)
            .orderBy(FIELD_TIMESTAMP, Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                val history = snapshot
                    ?.documents
                    ?.mapNotNull { document ->
                        val timestamp = document.getLong(FIELD_TIMESTAMP) ?: return@mapNotNull null
                        val price = document.getDouble(FIELD_PRICE) ?: return@mapNotNull null
                        GoldPricePoint(timestamp = timestamp, price = price)
                    }
                    .orEmpty()

                onUpdate(history)
            }
    }

    companion object {
        private const val COLLECTION_GOLD_PRICES = "gold_prices"
        private const val FIELD_PRICE = "price"
        private const val FIELD_TIMESTAMP = "timestamp"
    }
}
