package com.dniprohes.service

import com.dniprohes.model.AggregateOperational
import com.dniprohes.model.ReservoirData
import com.dniprohes.model.DailyStationReport
import com.dniprohes.model.ArchiveByStation
import com.dniprohes.model.ArchiveBySeason
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.random.Random

/**
 * u041au043bu0430u0441 u0434u043bu044f u0433u0435u043du0435u0440u0430u0446u0456u0457 u0442u0435u0441u0442u043eu0432u0438u0445 u0434u0430u043du0438u0445 u0434u043bu044f u0433u0456u0434u0440u043eu0435u043bu0435u043au0442u0440u043eu0441u0442u0430u043du0446u0456u0439
 */
class DataGenerator {
    // u0421u043fu0438u0441u043eu043a u0441u0442u0430u043du0446u0456u0439 u0414u043du0456u043fu0440u043eu0432u0441u044cu043au043eu0433u043e u043au0430u0441u043au0430u0434u0443
    private val stations = listOf(
        "u041au0438u0457u0432u0441u044cu043au0430 u0413u0415u0421",
        "u041au0430u043du0456u0432u0441u044cu043au0430 u0413u0415u0421",
        "u041au0440u0435u043cu0435u043du0447u0443u0446u044cu043au0430 u0413u0415u0421",
        "u0414u043du0456u043fu0440u043eu0434u0437u0435u0440u0436u0438u043du0441u044cu043au0430 u0413u0415u0421",
        "u0414u043du0456u043fu0440u043eu0413u0415u0421",
        "u041au0430u0445u043eu0432u0441u044cu043au0430 u0413u0415u0421"
    )

    // u0421u043fu0438u0441u043eu043a u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449
    private val reservoirs = listOf(
        "u041au0438u0457u0432u0441u044cu043au0435 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0435",
        "u041au0430u043du0456u0432u0441u044cu043au0435 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0435",
        "u041au0440u0435u043cu0435u043du0447u0443u0446u044cu043au0435 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0435",
        "u0414u043du0456u043fu0440u043eu0434u0437u0435u0440u0436u0438u043du0441u044cu043au0435 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0435",
        "u0414u043du0456u043fu0440u043eu0432u0441u044cu043au0435 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0435",
        "u041au0430u0445u043eu0432u0441u044cu043au0435 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0435"
    )

    // u0421u0435u0437u043eu043du0438
    private val seasons = listOf("u0417u0438u043cu0430", "u0412u0435u0441u043du0430", "u041bu0456u0442u043e", "u041eu0441u0456u043du044c")

    /**
     * u0413u0435u043du0435u0440u0443u0454 u043eu043fu0435u0440u0430u0442u0438u0432u043du0456 u0434u0430u043du0456 u0433u0456u0434u0440u043eu0430u0433u0440u0435u0433u0430u0442u0456u0432 u0437u0430 u0434u0435u043du044c
     * @param day u0414u0430u0442u0430, u0437u0430 u044fu043au0443 u0433u0435u043du0435u0440u0443u044eu0442u044cu0441u044f u0434u0430u043du0456
     * @return u0421u043fu0438u0441u043eu043a u0437u0433u0435u043du0435u0440u043eu0432u0430u043du0438u0445 u0434u0430u043du0438u0445
     */
    fun generateOperationalData(day: LocalDate): List<AggregateOperational> {
        val data = mutableListOf<AggregateOperational>()
        
        for (stationId in stations) {
            for (aggregateId in 1..15) { // 15 u0433u0456u0434u0440u043eu0430u0433u0440u0435u0433u0430u0442u0456u0432 u043du0430 u043au043eu0436u043du0456u0439 u0441u0442u0430u043du0446u0456u0457
                for (hour in 0..23) { 
                    val timestamp = LocalDateTime.of(day, LocalTime.of(hour, 0, 0))
                    
                    // u0413u0435u043du0435u0440u0443u0454u043cu043e u0434u0430u043du0456 u0437 u043fu0435u0432u043du043eu044e u0437u0430u043au043eu043du043eu043cu0456u0440u043du0456u0441u0442u044e u0434u043bu044f u0434u0438u043du0430u043cu0456u0447u043du043eu0433u043e u0430u043du0430u043bu0456u0437u0443
                    val baseWaterLevel = 10.0f + Random.nextFloat() * 2.0f
                    val baseFlowRate = 200.0f + Random.nextFloat() * 50.0f
                    val basePressure = 30.0f + Random.nextFloat() * 5.0f
                    
                    // u041cu043eu0434u0435u043bu044eu0454u043cu043e u0437u043cu0456u043du0443 u043fu043eu0442u0443u0436u043du043eu0441u0442u0456 u043fu0440u043eu0442u044fu0433u043eu043c u0434u043eu0431u0438 (u043fu0456u043a u0432u0434u0435u043du044c, u0441u043fu0430u0434 u0432u043du043eu0447u0456)
                    val hourFactor = when (hour) {
                        in 0..5 -> 0.6f // u041du0456u0447
                        in 6..8 -> 0.7f + (hour - 6) * 0.1f // u0420u0430u043du043au043eu0432u0438u0439 u043fu0456u0434u0439u043eu043c
                        in 9..14 -> 0.9f + (hour - 9) * 0.02f // u0414u0435u043du044c
                        in 15..17 -> 1.0f // u041fu0456u043a
                        in 18..20 -> 0.9f - (hour - 18) * 0.1f // u0412u0435u0447u0456u0440u043du0456u0439 u0441u043fu0430u0434
                        else -> 0.7f - (hour - 21) * 0.05f // u0412u0435u0447u0456u0440
                    }
                    
                    // u0412u0438u043fu0430u0434u043au043eu0432u0430 u0432u0430u0440u0456u0430u0446u0456u044f u0434u043bu044f u0440u0435u0430u043bu0456u0441u0442u0438u0447u043du043eu0441u0442u0456
                    val variationFactor = 0.9f + Random.nextFloat() * 0.2f
                    
                    // u0411u0430u0437u043eu0432u0430 u043fu043eu0442u0443u0436u043du0456u0441u0442u044c u0430u0433u0440u0435u0433u0430u0442u0443 (u0440u0456u0437u043du0430 u0434u043bu044f u0440u0456u0437u043du0438u0445 u0441u0442u0430u043du0446u0456u0439 u0442u0430 u0430u0433u0440u0435u0433u0430u0442u0456u0432)
                    val stationIndex = stations.indexOf(stationId)
                    val basePower = 50.0f + stationIndex * 10.0f + aggregateId * 2.0f
                    
                    // u0420u0435u0437u0443u043bu044cu0442u0443u044eu0447u0430 u043fu043eu0442u0443u0436u043du0456u0441u0442u044c u0437 u0443u0440u0430u0445u0443u0432u0430u043du043du044fu043c u0447u0430u0441u0443 u0434u043eu0431u0438 u0442u0430 u0432u0438u043fu0430u0434u043au043eu0432u043eu0457 u0432u0430u0440u0456u0430u0446u0456u0457
                    val power = basePower * hourFactor * variationFactor
                    
                    data.add(AggregateOperational(
                        stationId = stationId,
                        date = day,
                        aggregateId = aggregateId,
                        timestamp = timestamp,
                        waterLevel = baseWaterLevel,
                        flowRate = baseFlowRate,
                        pressure = basePressure,
                        power = power
                    ))
                }
            }
        }
        
        return data
    }
    
    /**
     * u0413u0435u043du0435u0440u0443u0454 u0434u0430u043du0456 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449 u0437u0430 u0434u0435u043du044c
     * @param day u0414u0430u0442u0430, u0437u0430 u044fu043au0443 u0433u0435u043du0435u0440u0443u044eu0442u044cu0441u044f u0434u0430u043du0456
     * @return u0421u043fu0438u0441u043eu043a u0437u0433u0435u043du0435u0440u043eu0432u0430u043du0438u0445 u0434u0430u043du0438u0445
     */
    fun generateReservoirData(day: LocalDate): List<ReservoirData> {
        val data = mutableListOf<ReservoirData>()
        
        for (reservoirId in reservoirs) {
            for (hour in 0..23) {
                val timestamp = LocalDateTime.of(day, LocalTime.of(hour, 0, 0))
                
                // u0411u0430u0437u043eu0432u0456 u043fu0430u0440u0430u043cu0435u0442u0440u0438 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0430
                val reservoirIndex = reservoirs.indexOf(reservoirId)
                val baseLevel = 80.0f + reservoirIndex * 5.0f + Random.nextFloat() * 1.0f
                val baseInflow = 150.0f + Random.nextFloat() * 20.0f
                
                // u0422u0435u043cu043fu0435u0440u0430u0442u0443u0440u0430 u0432u043eu0434u0438 u0437u043cu0456u043du044eu0454u0442u044cu0441u044f u043fu0440u043eu0442u044fu0433u043eu043c u0434u043du044f
                val tempFactor = when (hour) {
                    in 0..6 -> 0.9f
                    in 7..12 -> 0.9f + (hour - 7) * 0.02f
                    in 13..18 -> 1.0f
                    else -> 1.0f - (hour - 19) * 0.02f
                }
                
                // u0411u0430u0437u043eu0432u0430 u0442u0435u043cu043fu0435u0440u0430u0442u0443u0440u0430 u0437u0430u043bu0435u0436u0438u0442u044c u0432u0456u0434 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449u0430
                val baseTemp = 15.0f + Random.nextFloat() * 3.0f
                val waterTemp = baseTemp * tempFactor
                
                data.add(ReservoirData(
                    reservoirId = reservoirId,
                    date = day,
                    timestamp = timestamp,
                    level = baseLevel,
                    inflow = baseInflow,
                    waterTemp = waterTemp
                ))
            }
        }
        
        return data
    }
    
    /**
     * u0413u0435u043du0435u0440u0443u0454 u0434u0435u043du043du0456 u0437u0432u0456u0442u0438 u043fu043e u0441u0442u0430u043du0446u0456u044fu0445 u043du0430 u043eu0441u043du043eu0432u0456 u043eu043fu0435u0440u0430u0442u0438u0432u043du0438u0445 u0434u0430u043du0438u0445
     * @param operationalData u041eu043fu0435u0440u0430u0442u0438u0432u043du0456 u0434u0430u043du0456 u0437u0430 u0434u0435u043du044c
     * @return u0421u043fu0438u0441u043eu043a u0434u0435u043du043du0438u0445 u0437u0432u0456u0442u0456u0432
     */
    fun generateDailyStationReports(operationalData: List<AggregateOperational>): List<DailyStationReport> {
        val reports = mutableListOf<DailyStationReport>()
        val date = operationalData.firstOrNull()?.date ?: LocalDate.now()
        
        // u0413u0440u0443u043fu0443u0454u043cu043e u0434u0430u043du0456 u043fu043e u0441u0442u0430u043du0446u0456u044fu0445
        val dataByStation = operationalData.groupBy { it.stationId }
        
        for ((stationId, stationData) in dataByStation) {
            // u041eu0431u0447u0438u0441u043bu044eu0454u043cu043e u0441u0435u0440u0435u0434u043du044e u043fu043eu0442u0443u0436u043du0456u0441u0442u044c
            val avgPower = stationData.map { it.power }.average().toFloat()
            
            // u0417u0430u0433u0430u043bu044cu043du0435 u0432u0438u0440u043eu0431u043du0438u0446u0442u0432u043e u0437u0430 u0434u0435u043du044c (u043fu043eu0442u0443u0436u043du0456u0441u0442u044c * u0447u0430u0441)
            // u041fu0440u0438u043fu0443u0441u043au0430u0454u043cu043e, u0449u043e u043au043eu0436u0435u043d u0437u0430u043fu0438u0441 - u0446u0435 u043eu0434u043du0430 u0433u043eu0434u0438u043du0430
            val totalProduction = stationData.sumOf { it.power.toDouble() }.toFloat() / 24
            
            // u0417u043du0430u0445u043eu0434u0438u043cu043e u043cu0430u043au0441u0438u043cu0430u043bu044cu043du0443 u0442u0430 u043cu0456u043du0456u043cu0430u043bu044cu043du0443 u043fu043eu0442u0443u0436u043du0456u0441u0442u044c
            val maxPower = stationData.maxOf { it.power }
            val minPower = stationData.minOf { it.power }
            
            // u0417u043du0430u0445u043eu0434u0438u043cu043e u043cu0430u043au0441u0438u043cu0430u043bu044cu043du0438u0439 u0442u0430 u043cu0456u043du0456u043cu0430u043bu044cu043du0438u0439 u0440u0456u0432u0435u043du044c u0432u043eu0434u0438
            val maxWaterLevel = stationData.maxOf { it.waterLevel }
            val minWaterLevel = stationData.minOf { it.waterLevel }
            
            reports.add(DailyStationReport(
                stationId = stationId,
                date = date,
                avgPower = avgPower,
                totalProduction = totalProduction,
                maxPower = maxPower,
                minPower = minPower,
                maxWaterLevel = maxWaterLevel,
                minWaterLevel = minWaterLevel
            ))
        }
        
        return reports
    }
    
    /**
     * u0413u0435u043du0435u0440u0443u0454 u0430u0440u0445u0456u0432u043du0456 u0434u0430u043du0456 u0437u0430 u0441u0442u0430u043du0446u0456u0454u044e
     * @param year u0420u0456u043a
     * @return u0421u043fu0438u0441u043eu043a u0430u0440u0445u0456u0432u043du0438u0445 u0434u0430u043du0438u0445
     */
    fun generateArchiveByStation(year: Int): List<ArchiveByStation> {
        val archives = mutableListOf<ArchiveByStation>()
        
        for (stationId in stations) {
            for (season in seasons) {
                val stationIndex = stations.indexOf(stationId) + 1
                val seasonIndex = seasons.indexOf(season) + 1
                
                // u0413u0435u043du0435u0440u0443u0454u043cu043e u0434u0430u043du0456 u0437u0430u043bu0435u0436u043du043e u0432u0456u0434 u0441u0435u0437u043eu043du0443
                val seasonFactor = when(season) {
                    "u0417u0438u043cu0430" -> 0.7f
                    "u0412u0435u0441u043du0430" -> 1.2f
                    "u041bu0456u0442u043e" -> 0.8f
                    "u041eu0441u0456u043du044c" -> 1.0f
                    else -> 1.0f
                }
                
                val basePower = 60.0f * stationIndex
                val avgPower = basePower * seasonFactor * (0.95f + Random.nextFloat() * 0.1f)
                val totalProduction = avgPower * 90 * 24 // u043fu0440u0438u0431u043bu0438u0437u043du043e 90 u0434u043du0456u0432 u0443 u0441u0435u0437u043eu043du0456
                val efficiency = 80.0f + (stationIndex * 2) + Random.nextFloat() * 5
                
                archives.add(ArchiveByStation(
                    stationId = stationId,
                    year = year,
                    season = season,
                    totalProduction = totalProduction,
                    avgPower = avgPower,
                    efficiency = efficiency
                ))
            }
        }
        
        return archives
    }
    
    /**
     * u0413u0435u043du0435u0440u0443u0454 u0430u0440u0445u0456u0432u043du0456 u0434u0430u043du0456 u0437u0430 u0441u0435u0437u043eu043du043eu043c
     * @param year u0420u0456u043a
     * @return u0421u043fu0438u0441u043eu043a u0430u0440u0445u0456u0432u043du0438u0445 u0434u0430u043du0438u0445
     */
    fun generateArchiveBySeason(year: Int): List<ArchiveBySeason> {
        val archives = mutableListOf<ArchiveBySeason>()
        
        for (season in seasons) {
            for (stationId in stations) {
                val stationIndex = stations.indexOf(stationId) + 1
                val seasonIndex = seasons.indexOf(season) + 1
                
                // u0413u0435u043du0435u0440u0443u0454u043cu043e u0434u0430u043du0456 u0437u0430u043bu0435u0436u043du043e u0432u0456u0434 u0441u0435u0437u043eu043du0443
                val seasonFactor = when(season) {
                    "u0417u0438u043cu0430" -> 0.7f
                    "u0412u0435u0441u043du0430" -> 1.2f
                    "u041bu0456u0442u043e" -> 0.8f
                    "u041eu0441u0456u043du044c" -> 1.0f
                    else -> 1.0f
                }
                
                val basePower = 60.0f * stationIndex
                val avgPower = basePower * seasonFactor * (0.95f + Random.nextFloat() * 0.1f)
                val totalProduction = avgPower * 90 * 24 // u043fu0440u0438u0431u043bu0438u0437u043du043e 90 u0434u043du0456u0432 u0443 u0441u0435u0437u043eu043du0456
                val efficiency = 80.0f + (stationIndex * 2) + Random.nextFloat() * 5
                
                archives.add(ArchiveBySeason(
                    year = year,
                    season = season,
                    stationId = stationId,
                    totalProduction = totalProduction,
                    avgPower = avgPower,
                    efficiency = efficiency
                ))
            }
        }
        
        return archives
    }
}