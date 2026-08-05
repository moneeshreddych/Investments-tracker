package com.android.finance.calendar.data.repository

import com.android.finance.calendar.data.local.EphemerisEntity
import com.android.finance.calendar.data.local.PanchangamDao
import com.android.finance.calendar.data.remote.NasaHorizonsService
import com.android.finance.calendar.domain.calculations.PanchangamCalculator
import com.android.finance.calendar.domain.models.LunarDay
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepository @Inject constructor(
    private val nasaService: NasaHorizonsService,
    private val dao: PanchangamDao
) {
    suspend fun getLunarMonth(maasamOffset: Int): List<LunarDay> {
        // High-level logic to fetch and calculate a full lunar month
        val baseDate = LocalDate.of(2026, 3, 1).plusDays(maasamOffset * 29L)
        val stopDate = baseDate.plusDays(60)
        
        // Check local cache first
        val cached = dao.getEphemerisRange(baseDate.toString(), stopDate.toString())
        if (cached.size >= 45) {
            return processEntities(cached, baseDate)
        }

        // Fetch from NASA
        val sunResponse = nasaService.getEphemeris(command = "'10'", startTime = baseDate.toString(), stopTime = stopDate.toString())
        val moonResponse = nasaService.getEphemeris(command = "'301'", startTime = baseDate.toString(), stopTime = stopDate.toString())

        if (sunResponse.isSuccessful && moonResponse.isSuccessful) {
            val sunLons = parseHorizons(sunResponse.body() ?: "")
            val moonLons = parseHorizons(moonResponse.body() ?: "")
            
            val entities = mutableListOf<EphemerisEntity>()
            for (i in 0 until minOf(sunLons.size, moonLons.size)) {
                val date = baseDate.plusDays(i.toLong()).toString()
                val entity = EphemerisEntity(date, sunLons[i], moonLons[i])
                entities.add(entity)
                dao.insertEphemeris(entity)
            }
            return processEntities(entities, baseDate)
        }
        
        return emptyList()
    }

    private fun processEntities(entities: List<EphemerisEntity>, baseDate: LocalDate): List<LunarDay> {
        val days = mutableListOf<LunarDay>()
        var foundStart = false
        for (entity in entities) {
            val date = LocalDate.parse(entity.date)
            val data = PanchangamCalculator.calculate(date, entity.sunLon, entity.moonLon)
            
            if (!foundStart && data.tithiIndex == 0) foundStart = true
            if (foundStart) {
                days.add(LunarDay(date, data))
                if (days.size >= 30) break
            }
        }
        return days
    }

    private fun parseHorizons(text: String): List<Double> {
        val longitudes = mutableListOf<Double>()
        val lines = text.split("\n")
        var startParsing = false
        for (line in lines) {
            if (line.contains("\$\$SOE")) {
                startParsing = true
                continue
            }
            if (line.contains("\$\$EOE")) break
            if (startParsing && line.isNotBlank()) {
                val parts = line.trim().split("\\s+".toRegex())
                if (parts.size >= 3) {
                    parts[2].toDoubleOrNull()?.let { longitudes.add(it) }
                }
            }
        }
        return longitudes
    }
}
