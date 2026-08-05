package com.android.finance.dgold.data

data class DGoldRatesResponse(
    val goldPrice24kBuy: Double,
    val goldSellPrice24k: Double,
    val rateUpdatedTime: String
)
