package com.android.finance

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.finance.news.data.NewsCacheStore
import com.android.finance.news.data.NewsRepository
import com.android.finance.news.data.NewsServiceFactory
import com.android.finance.news.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = NewsRepository(
        api = NewsServiceFactory.api,
        cacheStore = NewsCacheStore(application)
    )

    private val _news = MutableLiveData<List<Article>>(repo.loadCachedNews())
    val news: LiveData<List<Article>> = _news

    private val _newsStatus = MutableLiveData(buildStatus(repo.loadCachedNews(), repo.lastUpdatedAt()))
    val newsStatus: LiveData<String> = _newsStatus

    fun loadNews() {
        viewModelScope.launch(Dispatchers.IO) {
            val cached = repo.loadCachedNews()
            if (cached.isNotEmpty()) {
                _news.postValue(cached)
                _newsStatus.postValue(buildStatus(cached, repo.lastUpdatedAt()))
            }

            val articles = repo.fetchNews()
            _news.postValue(articles)
            _newsStatus.postValue(buildStatus(articles, repo.lastUpdatedAt()))
        }
    }

    private fun buildStatus(articles: List<Article>, updatedAt: Long): String {
        if (articles.isEmpty()) return "No important news"
        if (updatedAt <= 0L) return "Tracking market-moving stories"

        val time = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date(updatedAt))
        return "Updated $time"
    }
}
