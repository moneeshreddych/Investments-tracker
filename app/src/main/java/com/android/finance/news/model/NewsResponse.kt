package com.android.finance.news.model

data class NewsResponse(
    val articles: List<Article> = emptyList()
)

data class Article(
    val title: String = "",
    val description: String? = null,
    val url: String = "",
    val urlToImage: String? = null,
    val source: Source = Source(),
    val publishedAt: String = "",
    var aiSummary: String? = null
)

data class Source(
    val name: String = ""
)
