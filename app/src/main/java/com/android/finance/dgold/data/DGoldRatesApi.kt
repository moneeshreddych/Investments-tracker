package com.android.finance.dgold.data

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class DGoldRatesApi {

    fun fetchLatestRates(): DGoldRatesResponse {
        val buyBody = fetchBody(SAFEGOLD_BUY_URL)
        val sellBody = fetchBody(SAFEGOLD_SELL_URL)
        return parse(buyBody, sellBody)
    }

    private fun fetchBody(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.setRequestProperty("Accept", "application/json")

        return connection.inputStream.buffered().use { input ->
            BufferedReader(InputStreamReader(input)).readText()
        }
    }

    private fun parse(buyBody: String, sellBody: String): DGoldRatesResponse {
        val buyRoot = JSONObject(buyBody)
        val sellRoot = JSONObject(sellBody)

        return DGoldRatesResponse(
            goldPrice24kBuy = buyRoot.optDouble("rate", 0.0),
            goldSellPrice24k = sellRoot.optDouble("rate", 0.0),
            rateUpdatedTime = sellRoot.optString(
                "expires_at",
                buyRoot.optString("expires_at")
            )
        )
    }

    companion object {
        private const val SAFEGOLD_BUY_URL =
            "https://website-backend.safegold.com/api/v1/metal/prices/buy/gold_9999?has_discount=0&discount_type=upi"
        private const val SAFEGOLD_SELL_URL =
            "https://website-backend.safegold.com/api/v1/metal/prices/sell/gold_9999"
    }
}
