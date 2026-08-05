package com.android.finance.ai

import com.android.finance.BuildConfig
import com.android.finance.news.model.Article
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiWealthCoach {

    private val generativeModel = GenerativeModel(
        modelName = "gemini-3-flash-preview",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun getAdvice(history: List<Message>): String = withContext(Dispatchers.IO) {
        val chatHistory = history.map { 
            content(if (it.isUser) "user" else "model") { text(it.text) }
        }
        
        try {
            val response = generativeModel.generateContent(*chatHistory.toTypedArray())
            response.text ?: "I'm sorry, I couldn't process that."
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun summarizeArticle(article: Article): String = withContext(Dispatchers.IO) {
        val prompt = "Summarize the following news article in 3 bullet points:\nTitle: ${article.title}\nDescription: ${article.description}"
        try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Summary unavailable."
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun categorizeTransaction(rawText: String): String = withContext(Dispatchers.IO) {
        val prompt = "Categorize this bank transaction string into one of (Food, Shopping, Investment, Bills, Entertainment, Transport, Other). Respond only with the category name: $rawText"
        try {
            val response = generativeModel.generateContent(prompt)
            response.text?.trim() ?: "Other"
        } catch (e: Exception) {
            "Other"
        }
    }
}

data class Message(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
