package com.android.finance.news.ui

import com.android.finance.news.model.Article

enum class NewsImpact {
    UP,
    DOWN,
    NEUTRAL
}

object NewsImpactHelper {
    fun getImpact(title: String): NewsImpact {
        return when {
            title.contains("rise", true) -> NewsImpact.UP
            title.contains("increase", true) -> NewsImpact.UP
            title.contains("high", true) -> NewsImpact.UP
            title.contains("surge", true) -> NewsImpact.UP
            title.contains("fall", true) -> NewsImpact.DOWN
            title.contains("crash", true) -> NewsImpact.DOWN
            title.contains("decline", true) -> NewsImpact.DOWN
            title.contains("hike", true) -> NewsImpact.DOWN
            else -> NewsImpact.NEUTRAL
        }
    }

    fun getPrediction(article: Article): String? {
        val title = article.title
        return when {
            title.contains("inflation rise", true) ||
                title.contains("inflation rises", true) ||
                title.contains("inflation up", true) -> "Gold likely to increase"
            title.contains("interest rate hike", true) ||
                title.contains("rates hike", true) ||
                title.contains("rbi hike", true) -> "Gold may fall"
            else -> null
        }
    }
}
