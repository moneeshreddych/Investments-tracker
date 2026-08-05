package com.android.finance.news.data

import android.content.Context
import com.android.finance.news.model.Article
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NewsCacheStore(context: Context) {

    private val prefs = context.getSharedPreferences("finance_news_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveArticles(articles: List<Article>) {
        prefs.edit()
            .putString(KEY_ARTICLES, gson.toJson(articles))
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadArticles(): List<Article> {
        val json = prefs.getString(KEY_ARTICLES, null) ?: return emptyList()
        val type = object : TypeToken<List<Article>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun lastUpdatedAt(): Long = prefs.getLong(KEY_UPDATED_AT, 0L)

    companion object {
        private const val KEY_ARTICLES = "articles"
        private const val KEY_UPDATED_AT = "updated_at"
    }
}
