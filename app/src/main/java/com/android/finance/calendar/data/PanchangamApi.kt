package com.android.finance.calendar.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PanchangamApi {
    @GET("api/panchangam")
    suspend fun getPanchangam(
        @Query("date") date: String,
        @Query("location") location: String = "nellore"
    ): Response<PanchangamResponse>

    @GET("api/calendar_2026.json")
    suspend fun getCalendarYear(): Response<Map<String, PanchangamResponse>>
}
