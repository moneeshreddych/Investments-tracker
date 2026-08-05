package com.android.finance.dgold.ai

import com.android.finance.BuildConfig
import com.android.finance.news.model.Article
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiMarketAnalyst {

    private val generativeModel = GenerativeModel(
        modelName = "gemini-3-flash-preview",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun analyzeMarket(
        currentPrice: Double,
        priceHistory: List<Double>,
        news: List<Article>
    ): MarketInsight = withContext(Dispatchers.IO) {
        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            return@withContext MarketInsight(
                summary = "AI analysis unavailable. Please add GEMINI_API_KEY to local.properties.",
                suggestion = "Check your API configuration.",
                sentiment = "Neutral"
            )
        }

        val newsContext = news.take(5).joinToString("\n") { "- ${it.title}: ${it.description}" }
        val priceTrend = if (priceHistory.size >= 2) {
            val change = ((currentPrice - priceHistory.first()) / priceHistory.first()) * 100
            "Price has changed by ${"%.2f".format(change)}% over the tracked period."
        } else "Not enough price history."

        val prompt = """
            You are a professional financial analyst specializing in the Gold market.
            Based on the following data, provide a concise summary of the current market and a clear suggestion for the user (Buy, Sell, or Hold).
            
            Current Gold Price: ₹$currentPrice per gram
            Price Trend: $priceTrend
            
            Recent News:
            $newsContext
            
            Format your response EXACTLY like this:
            SUMMARY: [Your 2-3 sentence market analysis]
            SUGGESTION: [Buy/Sell/Hold - reason]
            SENTIMENT: [Bullish/Bearish/Neutral]
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            val text = response.text ?: ""
            parseResponse(text)
        } catch (e: Exception) {
            MarketInsight(
                summary = "Error analyzing market: ${e.message}",
                suggestion = "Please try again later.",
                sentiment = "Neutral"
            )
        }
    }

    private fun parseResponse(text: String): MarketInsight {
        val summary = text.substringAfter("SUMMARY:").substringBefore("SUGGESTION:").trim()
        val suggestion = text.substringAfter("SUGGESTION:").substringBefore("SENTIMENT:").trim()
        val sentiment = text.substringAfter("SENTIMENT:").trim()
        
        return MarketInsight(summary, suggestion, sentiment)
    }
}

data class MarketInsight(
    val summary: String,
    val suggestion: String,
    val sentiment: String
)
