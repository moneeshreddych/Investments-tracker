package com.android.finance.dgold.viewmodel

import com.android.finance.dgold.ai.MarketInsight
import com.android.finance.dgold.data.GoldPricePoint
import com.android.finance.dgold.model.Transaction

data class DGoldUiState(
    val transactions: List<TransactionSection> = emptyList(),
    val summary: DGoldSummaryUiModel = DGoldSummaryUiModel(),
    val marketRates: DGoldMarketRatesUiModel = DGoldMarketRatesUiModel(),
    val priceHistory: List<GoldPricePoint> = emptyList(),
    val priceStatus: String = "",
    val goldPrice: Double = 0.0,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val marketInsight: MarketInsight? = null,
    val isAnalyzingAi: Boolean = false
)

data class TransactionSection(
    val title: String, 
    val transactions: List<Transaction>
)

data class DGoldSummaryUiModel(
    val totalInvestedLabel: String = "",
    val totalGoldLabel: String = "",
    val currentValueLabel: String = "",
    val currentPriceLabel: String = "",
    val profitLossLabel: String = "",
    val profitPercentLabel: String = "",
    val profitArrow: String = "",
    val isProfit: Boolean = true,
    val hasHoldings: Boolean = false
)

data class DGoldMarketRatesUiModel(
    val goldBuyLabel: String = "",
    val goldSellLabel: String = "",
    val updatedAtLabel: String = ""
)
