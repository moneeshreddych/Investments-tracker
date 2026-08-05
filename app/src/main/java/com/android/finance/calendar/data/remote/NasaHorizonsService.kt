package com.android.finance.calendar.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NasaHorizonsService {
    @GET("api/horizons.api")
    suspend fun getEphemeris(
        @Query("format") format: String = "text",
        @Query("COMMAND") command: String,
        @Query("CENTER") center: String = "500@399",
        @Query("MAKE_EPHEM") makeEphem: String = "YES",
        @Query("EPHEM_TYPE") ephemType: String = "OBSERVER",
        @Query("START_TIME") startTime: String,
        @Query("STOP_TIME") stopTime: String,
        @Query("STEP_SIZE") stepSize: String = "1d",
        @Query("QUANTITIES") quantities: String = "31"
    ): Response<String>
}
