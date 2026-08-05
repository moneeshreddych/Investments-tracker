package com.android.finance.calendar

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.floor

data class LunarData(
    val tithiIndex: Int,
    val nakshatramIndex: Int,
    val yogamIndex: Int,
    val karanamIndex: Int,
    val rasiIndex: Int,
    val sunLon: Double,
    val moonLon: Double
)

object PanchangamCalculator {

    // Lahiri Ayanamsa approximation
    fun getAyanamsa(date: LocalDate): Double {
        val year = date.year
        val month = date.monthValue
        val day = date.dayOfMonth
        val t = (year - 1900) + (month - 1) / 12.0 + day / 365.25
        return 22.4601 + (0.013973 * t)
    }

    fun calculate(date: LocalDate, sunTropicalLon: Double, moonTropicalLon: Double): LunarData {
        val ayanamsa = getAyanamsa(date)
        
        // Convert Tropical to Sidereal
        val sunSidereal = (sunTropicalLon - ayanamsa + 360) % 360
        val moonSidereal = (moonTropicalLon - ayanamsa + 360) % 360
        
        // Tithi: Each 12 degrees of separation
        val diff = (moonTropicalLon - sunTropicalLon + 360) % 360
        val tithiIndex = floor(diff / 12.0).toInt()
        
        // Nakshatram: Each 13.333... degrees (360/27)
        val nakshatramIndex = floor(moonSidereal / (360.0 / 27.0)).toInt() % 27
        
        // Yogam: (Sun + Moon) / 13.333... degrees
        val yogamIndex = floor(((sunSidereal + moonSidereal) % 360) / (360.0 / 27.0)).toInt() % 27
        
        // Karanam: Half a Tithi
        // First 7 are repeating, last 4 are fixed (Shakuni, Chatushpada, Naga, Kimstughna)
        val karanamIndex = if (tithiIndex == 0) 10 // Kimstughna for first half of Padhyami
                          else if (tithiIndex >= 57) (tithiIndex - 57) + 7
                          else ((tithiIndex - 1) % 7) // Simple approximation
        
        // Rasi: Each 30 degrees
        val rasiIndex = floor(sunSidereal / 30.0).toInt() % 12
        
        return LunarData(
            tithiIndex = tithiIndex % 30,
            nakshatramIndex = nakshatramIndex,
            yogamIndex = yogamIndex,
            karanamIndex = karanamIndex % 11,
            rasiIndex = rasiIndex,
            sunLon = sunSidereal,
            moonLon = moonSidereal
        )
    }
}
