package com.android.finance.news.data

import com.android.finance.news.model.Article

class NewsRepository(
    private val api: NewsApi,
    private val cacheStore: NewsCacheStore
) {

    suspend fun fetchNews(): List<Article> {
        val response = api.getFinanceNews()
        val articles = if (response.isSuccessful) {
            response.body()?.articles.orEmpty()
        } else {
            emptyList()
        }

        val filtered = dedupeAndFilter(articles)
        if (filtered.isNotEmpty()) {
            cacheStore.saveArticles(filtered)
            return filtered
        }

        return loadCachedNews()
    }

    fun loadCachedNews(): List<Article> = dedupeAndFilter(cacheStore.loadArticles())

    fun lastUpdatedAt(): Long = cacheStore.lastUpdatedAt()

    private fun dedupeAndFilter(articles: List<Article>): List<Article> {
        return articles
            .filter { it.title.isNotBlank() && it.url.isNotBlank() }
            .filter {
                val title = it.title
                title.contains("gold", true) ||
                    title.contains("inflation", true) ||
                    title.contains("interest", true) ||
                    title.contains("rupee", true) ||
                    title.contains("crude", true) ||
                    title.contains("economy", true) ||
                    title.contains("rbi", true)
            }
            .distinctBy { "${it.title.trim()}|${it.url.trim()}" }
    }
}
