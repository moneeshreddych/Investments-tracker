package com.android.finance.news.data

import com.android.finance.BuildConfig
import com.android.finance.news.model.NewsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET("v2/everything")
    suspend fun getFinanceNews(
        @Query("q") query: String = QUERY,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("language") language: String = "en",
        @Query("apiKey") apiKey: String = apiKeyOrFallback()
    ): Response<NewsResponse>

    companion object {
        private const val QUERY = "gold OR inflation OR interest rate OR RBI OR crude oil OR rupee"

        fun apiKeyOrFallback(): String {
            return BuildConfig.NEWS_API_KEY.takeIf { it.isNotBlank() }
                ?: "3153d5c83e7c4c10afa9c233d25bef39"
        }
    }
}
