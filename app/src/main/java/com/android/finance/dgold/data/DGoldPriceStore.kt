package com.android.finance.dgold.data

import android.content.Context

class DGoldPriceStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveRates(rates: DGoldRatesResponse) {
        prefs.edit()
            .putFloat(KEY_GOLD_BUY_24K, rates.goldPrice24kBuy.toFloat())
            .putFloat(KEY_GOLD_SELL_24K, rates.goldSellPrice24k.toFloat())
            .putString(KEY_RATE_UPDATED_AT, rates.rateUpdatedTime)
            .apply()
    }

    fun loadRates(): StoredRates? {
        val buy = prefs.getFloat(KEY_GOLD_BUY_24K, -1f).toDouble()
        val sell = prefs.getFloat(KEY_GOLD_SELL_24K, -1f).toDouble()
        if (buy < 0.0 || sell < 0.0) return null

        return StoredRates(
            goldPrice24kBuy = buy,
            goldSellPrice24k = sell,
            rateUpdatedTime = prefs.getString(KEY_RATE_UPDATED_AT, "") ?: ""
        )
    }

    fun saveWidgetSnapshot(snapshot: DGoldWidgetSnapshot) {
        prefs.edit()
            .putFloat(KEY_WIDGET_TOTAL_GOLD, snapshot.totalGoldGrams.toFloat())
            .putFloat(KEY_WIDGET_CURRENT_VALUE, snapshot.currentValue.toFloat())
            .putFloat(KEY_WIDGET_PROFIT, snapshot.profit.toFloat())
            .putFloat(KEY_WIDGET_PROFIT_PERCENT, snapshot.profitPercent.toFloat())
            .putFloat(KEY_WIDGET_SELL_PRICE_24K, snapshot.sellPrice24k.toFloat())
            .putBoolean(KEY_WIDGET_HAS_HOLDINGS, snapshot.hasHoldings)
            .putString(KEY_WIDGET_UPDATED_AT, snapshot.updatedAt)
            .apply()
    }

    fun loadWidgetSnapshot(): DGoldWidgetSnapshot {
        return DGoldWidgetSnapshot(
            totalGoldGrams = prefs.getFloat(KEY_WIDGET_TOTAL_GOLD, 0f).toDouble(),
            currentValue = prefs.getFloat(KEY_WIDGET_CURRENT_VALUE, 0f).toDouble(),
            profit = prefs.getFloat(KEY_WIDGET_PROFIT, 0f).toDouble(),
            profitPercent = prefs.getFloat(KEY_WIDGET_PROFIT_PERCENT, 0f).toDouble(),
            sellPrice24k = prefs.getFloat(KEY_WIDGET_SELL_PRICE_24K, 0f).toDouble(),
            hasHoldings = prefs.getBoolean(KEY_WIDGET_HAS_HOLDINGS, false),
            updatedAt = prefs.getString(KEY_WIDGET_UPDATED_AT, "") ?: ""
        )
    }

    fun shouldSaveGoldPrice(price: Double, now: Long = System.currentTimeMillis()): Boolean {
        if (price <= 0.0) return false

        val lastPrice = prefs.getFloat(KEY_TRACKED_GOLD_PRICE, -1f).toDouble()
        val lastSavedAt = prefs.getLong(KEY_TRACKED_GOLD_SAVED_AT, 0L)
        val priceChanged = lastPrice < 0.0 || kotlin.math.abs(lastPrice - price) >= MIN_PRICE_CHANGE
        val intervalElapsed = now - lastSavedAt >= GOLD_PRICE_SAVE_INTERVAL_MS

        return priceChanged || intervalElapsed
    }

    fun markGoldPriceSaved(price: Double, savedAt: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putFloat(KEY_TRACKED_GOLD_PRICE, price.toFloat())
            .putLong(KEY_TRACKED_GOLD_SAVED_AT, savedAt)
            .apply()
    }

    fun getMinMaxPrice(): Pair<Double, Double> {
        val min = prefs.getFloat(KEY_MIN_PRICE, Float.MAX_VALUE).toDouble()
        val max = prefs.getFloat(KEY_MAX_PRICE, 0f).toDouble()
        return Pair(min, max)
    }

    fun updateMinMaxPrice(price: Double) {
        val (min, max) = getMinMaxPrice()
        val editor = prefs.edit()
        if (price < min) editor.putFloat(KEY_MIN_PRICE, price.toFloat())
        if (price > max) editor.putFloat(KEY_MAX_PRICE, price.toFloat())
        editor.apply()
    }

    data class StoredRates(
        val goldPrice24kBuy: Double,
        val goldSellPrice24k: Double,
        val rateUpdatedTime: String
    )

    companion object {
        private const val PREFS_NAME = "prices"
        private const val KEY_GOLD_BUY_24K = "dgold_buy_24k"
        private const val KEY_GOLD_SELL_24K = "dgold_sell_24k"
        private const val KEY_RATE_UPDATED_AT = "dgold_rate_updated_at"
        private const val KEY_WIDGET_TOTAL_GOLD = "dgold_widget_total_gold"
        private const val KEY_WIDGET_CURRENT_VALUE = "dgold_widget_current_value"
        private const val KEY_WIDGET_PROFIT = "dgold_widget_profit"
        private const val KEY_WIDGET_PROFIT_PERCENT = "dgold_widget_profit_percent"
        private const val KEY_WIDGET_SELL_PRICE_24K = "dgold_widget_sell_price_24k"
        private const val KEY_WIDGET_HAS_HOLDINGS = "dgold_widget_has_holdings"
        private const val KEY_WIDGET_UPDATED_AT = "dgold_widget_updated_at"
        private const val KEY_TRACKED_GOLD_PRICE = "dgold_tracked_gold_price"
        private const val KEY_TRACKED_GOLD_SAVED_AT = "dgold_tracked_gold_saved_at"
        private const val KEY_MIN_PRICE = "dgold_min_price"
        private const val KEY_MAX_PRICE = "dgold_max_price"
        private const val MIN_PRICE_CHANGE = 0.01
        private const val GOLD_PRICE_SAVE_INTERVAL_MS = 5 * 60 * 1000L
    }
}
