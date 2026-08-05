package com.android.finance.news.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NewsServiceFactory {
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://newsapi.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: NewsApi by lazy {
        retrofit.create(NewsApi::class.java)
    }
}
