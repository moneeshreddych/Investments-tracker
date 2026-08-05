package com.android.finance.calendar.domain.calculations

import com.android.finance.calendar.domain.models.LunarData
import java.time.LocalDate
import kotlin.math.floor

object PanchangamCalculator {

    fun getAyanamsa(date: LocalDate): Double {
        val year = date.year
        val month = date.monthValue
        val day = date.dayOfMonth
        val t = (year - 1900) + (month - 1) / 12.0 + day / 365.25
        return 22.4601 + (0.013973 * t)
    }

    fun calculate(date: LocalDate, sunTropicalLon: Double, moonTropicalLon: Double): LunarData {
        val ayanamsa = getAyanamsa(date)
        
        val sunSidereal = (sunTropicalLon - ayanamsa + 360) % 360
        val moonSidereal = (moonTropicalLon - ayanamsa + 360) % 360
        
        val diff = (moonTropicalLon - sunTropicalLon + 360) % 360
        val tithiIndex = floor(diff / 12.0).toInt() % 30
        val pakshamIndex = if (tithiIndex < 15) 0 else 1
        
        val nakshatramIndex = floor(moonSidereal / (360.0 / 27.0)).toInt() % 27
        val yogamIndex = floor(((sunSidereal + moonSidereal) % 360) / (360.0 / 27.0)).toInt() % 27
        
        val karanamIndex = calculateKaranam(tithiIndex)
        val rasiIndex = floor(sunSidereal / 30.0).toInt() % 12
        
        // Simple Maasam estimation based on Sun's Rasi
        // Real logic would check if New Moon occurred in the Rasi
        val maasamIndex = (rasiIndex + 11) % 12

        return LunarData(
            tithiIndex = tithiIndex,
            nakshatramIndex = nakshatramIndex,
            yogamIndex = yogamIndex,
            karanamIndex = karanamIndex,
            rasiIndex = rasiIndex,
            sunLon = sunSidereal,
            moonLon = moonSidereal,
            ayanamsa = ayanamsa,
            maasamIndex = maasamIndex,
            pakshamIndex = pakshamIndex
        )
    }

    private fun calculateKaranam(tithiIndex: Int): Int {
        // Half-tithi logic
        // For simplicity, returning a placeholder
        return (tithiIndex * 2) % 11
    }
}
