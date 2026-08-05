package com.android.finance.calendar.domain.models

import java.time.LocalDate

data class LunarDay(
    val date: LocalDate,
    val data: LunarData,
    val isFestival: Boolean = false,
    val festivalName: String? = null
)

data class LunarData(
    val tithiIndex: Int,
    val nakshatramIndex: Int,
    val yogamIndex: Int,
    val karanamIndex: Int,
    val rasiIndex: Int,
    val sunLon: Double,
    val moonLon: Double,
    val ayanamsa: Double,
    val maasamIndex: Int,
    val pakshamIndex: Int, // 0 for Shukla, 1 for Krishna
    val sunrise: String = "06:00",
    val sunset: String = "18:30",
    val rahuKalam: String = "07:30 - 09:00",
    val yamagandam: String = "10:30 - 12:00",
    val gulika: String = "13:30 - 15:00"
)
