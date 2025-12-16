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
 * Class for generating test data for hydroelectric power stations
 */
class DataGenerator {
    // List of Dnipro cascade stations
    private val stations = listOf(
        "Kyiv HPS",
        "Kaniv HPS",
        "Kremenchuk HPS",
        "Dniprodzerzhynsk HPS",
        "DniproHPS",
        "Kakhovka HPS"
    )

    // List of reservoirs
    private val reservoirs = listOf(
        "Kyiv Reservoir",
        "Kaniv Reservoir",
        "Kremenchuk Reservoir",
        "Dniprodzerzhynsk Reservoir",
        "Dnipro Reservoir",
        "Kakhovka Reservoir"
    )

    // Seasons
    private val seasons = listOf("Winter", "Spring", "Summer", "Autumn")

    /**
     * Generates operational data for hydroaggregates for a day
     * @param day The date for which data is generated
     * @return List of generated data
     */
    fun generateOperationalData(day: LocalDate): List<AggregateOperational> {
        val data = mutableListOf<AggregateOperational>()
        
        for (stationId in stations) {
            for (aggregateId in 1..15) { // 15 hydroaggregates at each station
                for (hour in 0..23) { 
                    val timestamp = LocalDateTime.of(day, LocalTime.of(hour, 0, 0))
                    
                    // Generate data with some patterns for dynamic analysis
                    val baseWaterLevel = 10.0f + Random.nextFloat() * 2.0f
                    val baseFlowRate = 200.0f + Random.nextFloat() * 50.0f
                    val basePressure = 30.0f + Random.nextFloat() * 5.0f
                    
                    // Model power changes throughout the day (peak at noon, drop at night)
                    val hourFactor = when (hour) {
                        in 0..5 -> 0.6f // Night
                        in 6..8 -> 0.7f + (hour - 6) * 0.1f // Morning rise
                        in 9..14 -> 0.9f + (hour - 9) * 0.02f // Day
                        in 15..17 -> 1.0f // Peak
                        in 18..20 -> 0.9f - (hour - 18) * 0.1f // Evening drop
                        else -> 0.7f - (hour - 21) * 0.05f // Evening
                    }
                    
                    // Random variation for realism
                    val variationFactor = 0.9f + Random.nextFloat() * 0.2f
                    
                    // Base power of the aggregate (different for different stations and aggregates)
                    val stationIndex = stations.indexOf(stationId)
                    val basePower = 50.0f + stationIndex * 10.0f + aggregateId * 2.0f
                    
                    // Resulting power considering time of day and random variation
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
     * Generates reservoir data for a day
     * @param day The date for which data is generated
     * @return List of generated data
     */
    fun generateReservoirData(day: LocalDate): List<ReservoirData> {
        val data = mutableListOf<ReservoirData>()
        
        for (reservoirId in reservoirs) {
            for (hour in 0..23) {
                val timestamp = LocalDateTime.of(day, LocalTime.of(hour, 0, 0))
                
                // Base reservoir parameters
                val reservoirIndex = reservoirs.indexOf(reservoirId)
                val baseLevel = 80.0f + reservoirIndex * 5.0f + Random.nextFloat() * 1.0f
                val baseInflow = 150.0f + Random.nextFloat() * 20.0f
                
                // Water temperature changes throughout the day
                val tempFactor = when (hour) {
                    in 0..6 -> 0.9f
                    in 7..12 -> 0.9f + (hour - 7) * 0.02f
                    in 13..18 -> 1.0f
                    else -> 1.0f - (hour - 19) * 0.02f
                }
                
                // Base temperature depends on reservoir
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
     * Generates daily station reports based on operational data
     * @param operationalData Operational data for the day
     * @return List of daily reports
     */
    fun generateDailyStationReports(operationalData: List<AggregateOperational>): List<DailyStationReport> {
        val reports = mutableListOf<DailyStationReport>()
        val date = operationalData.firstOrNull()?.date ?: LocalDate.now()
        
        // Group data by stations
        val dataByStation = operationalData.groupBy { it.stationId }
        
        for ((stationId, stationData) in dataByStation) {
            // Calculate average power
            val avgPower = stationData.map { it.power }.average().toFloat()
            
            // Total production for the day (power * time)
            // Assuming each record is one hour
            val totalProduction = stationData.sumOf { it.power.toDouble() }.toFloat() / 24
            
            // Find maximum and minimum power
            val maxPower = stationData.maxOf { it.power }
            val minPower = stationData.minOf { it.power }
            
            // Find maximum and minimum water level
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
     * Generates archive data by station
     * @param year Year
     * @return List of archive data
     */
    fun generateArchiveByStation(year: Int): List<ArchiveByStation> {
        val archives = mutableListOf<ArchiveByStation>()
        
        for (stationId in stations) {
            for (season in seasons) {
                val stationIndex = stations.indexOf(stationId) + 1
                val seasonIndex = seasons.indexOf(season) + 1
                
                // Generate data depending on season
                val seasonFactor = when(season) {
                    "Winter" -> 0.7f
                    "Spring" -> 1.2f
                    "Summer" -> 0.8f
                    "Autumn" -> 1.0f
                    else -> 1.0f
                }
                
                val basePower = 60.0f * stationIndex
                val avgPower = basePower * seasonFactor * (0.95f + Random.nextFloat() * 0.1f)
                val totalProduction = avgPower * 90 * 24 // approximately 90 days in a season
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
     * Generates archive data by season
     * @param year Year
     * @return List of archive data
     */
    fun generateArchiveBySeason(year: Int): List<ArchiveBySeason> {
        val archives = mutableListOf<ArchiveBySeason>()
        
        for (season in seasons) {
            for (stationId in stations) {
                val stationIndex = stations.indexOf(stationId) + 1
                val seasonIndex = seasons.indexOf(season) + 1
                
                // Generate data depending on season
                val seasonFactor = when(season) {
                    "Winter" -> 0.7f
                    "Spring" -> 1.2f
                    "Summer" -> 0.8f
                    "Autumn" -> 1.0f
                    else -> 1.0f
                }
                
                val basePower = 60.0f * stationIndex
                val avgPower = basePower * seasonFactor * (0.95f + Random.nextFloat() * 0.1f)
                val totalProduction = avgPower * 90 * 24 // approximately 90 days in a season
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